package com.ddm.server.business.global.arena.abs;

import BaseTask.SyncTask.SyncTask;
import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.cenum.ArenaEnum.ArenaStage;
import com.ddm.common.cenum.ArenaEnum.FormatTypeEnum;
import com.ddm.common.cenum.ArenaEnum.RatioEnum;
import com.ddm.common.cenum.ArenaEnum.StartGameEnum;
import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.arena.ArenaPlayerItem;
import com.ddm.common.proto.c2s.cclass.arena.ArenaPlayerRoomInfo;
import com.ddm.common.proto.c2s.cclass.arena.ArenaRewardInfo;
import com.ddm.common.proto.c2s.cclass.arena.AwardRecordInfo;
import com.ddm.common.proto.c2s.cclass.email.EMail_Reward;
import com.ddm.common.proto.c2s.cclass.email.EMail_define.EMail_Attachment_Status;
import com.ddm.common.proto.c2s.cclass.email.EMail_define.EMail_Status;
import com.ddm.common.proto.c2s.iclass.arena.SArena_JoinGameRoom;
import com.ddm.common.proto.c2s.iclass.arena.SArena_RoundEmpty;
import com.ddm.common.proto.c2s.iclass.arena.SArena_StartGame;
import com.ddm.common.server.common.utils.CommMath;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.Lists;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.server.business.global.arena.ArenaMgr;
import com.ddm.server.business.global.eMail.EMailConfigMgr;
import com.ddm.server.business.global.eMail.EMailMgr;
import com.ddm.server.business.global.room.ArenaRoomMgr;
import com.ddm.server.business.global.room.base.RoomClassMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerRedBag;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.database.game.bo.ArenaAwardRecordBO;
import com.ddm.server.core.database.game.bo.ArenaBO;
import com.ddm.server.core.database.game.bo.RedBagRecordBO;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.*;

/**
 * 竞技场游戏管理配置
 * 
 * 通知 轮空的玩家
 * 
 * @author Huaxing
 *
 */
public abstract class BaseArenaGame {
	// 轮数通知
	protected final static int PUSH_ROUND = 1;
	// 奖励列表信息
	private List<ArenaRewardInfo> arenaRewardInfos = new ArrayList<>();
	// 参加排名
	protected Hashtable<Long, ArenaPlayerItem> playerItemMap = new Hashtable<>();
	// 最终的排名
	private Hashtable<Long, ArenaPlayerItem> finalPlayerItemMap = new Hashtable<>();
	// 玩家ID 对应 房间Key
	private Hashtable<Long, ArenaPlayerRoomInfo> pidToRoomKey = new Hashtable<>();
	// 比赛场
	protected ArenaBO aBo = null;
	// 用户列表ID
	private ArrayList<Long> playerLists = null;
	// 竞技场房间管理
	private List<Long> roomIds = new ArrayList<>();
	// 比赛场类型
	private FormatTypeEnum formatTypeEnum = FormatTypeEnum.Not;
	// 比赛场游戏状态
	private ArenaStage gameStateEnum = ArenaStage.NOT;
	// 公共房间配置
	private BaseRoomConfigure roomConfigure;

	// 获取奖励大小
	protected int sizeRewardInfo = 0;
	// 参数人数
	private int sizePlayer = 0;
	// 开始时间
	private int startTime =0;
	// 获奖记录列表
	private List<AwardRecordInfo> aRecordInfos = new ArrayList<>();
	// 开始局通知状态
	protected StartGameEnum startGame = StartGameEnum.InitSet;
	// 是否所有房间结束
	private boolean isEndAllRoom = false;
	public void init (ArenaBO aBo,List<Long> playerLists) {
		this.aBo =aBo;
		this.playerLists = new ArrayList<>(playerLists);
		this.sizePlayer = playerLists.size();
		this.startTime = CommTime.nowSecond();
		// 比赛场房间配置
		this.roomCfg(aBo);
	}
	
	/**
	 * 比赛场房间配置
	 * @param aBo
	 */
	public void roomCfg (ArenaBO aBo) {
		// 检查赛制规则
		if (!this.formatInfo()) {
			//TODO 通知无法开赛，返回 报名费用
			ArenaMgr.getInstance().removeArena(this.getaBo().getId());
			return;
		}
		
		String gameCfg = aBo.getArenaCfg();
		// 检查游戏配置是否存在
		if (!StringUtils.isNotStrNull(gameCfg)) {
			//TODO 通知无法开赛，返回 报名费用
			ArenaMgr.getInstance().removeArena(this.getaBo().getId());
			return;
		}
		// 实例化 公共房间配置
		this.roomConfigure = new BaseRoomConfigure();
		// 房间类型-金币类型
		this.roomConfigure.setPrizeType(PrizeType.Gold);

		// 游戏类型-房间配置的游戏类型
		this.roomConfigure.setGameType(GameType.valueOf(aBo.getGameType()));
		// 设置比赛场ID
		this.roomConfigure.setArenaID(this.aBo.getId());
		// 解析游戏配置
		this.roomConfigure = RoomClassMgr.getInstance().RoomConfigure(this.roomConfigure, gameCfg);		
		if (null == this.roomConfigure) {
			//游戏配置不正确
			//TODO 通知无法开赛，返回 报名费用
			ArenaMgr.getInstance().removeArena(this.getaBo().getId());
			return;
		}
		// 房间创建类型-比赛场
		this.roomConfigure.setCreateType(CreateType.ARENA.value());
		this.gameStateEnum =ArenaStage.START;
		// 设置公共房间配置
		this.setBaseRoomConfig(this.roomConfigure);
		// 比赛场游戏
		this.arenaGame(this.roomConfigure,RatioEnum.InitPoint);
	}
	
	
	
	/**
	 * 比赛场游戏
	 * @param aid
	 * @param roomConfigure
	 */
	public void arenaGame (BaseRoomConfigure roomConfigure,RatioEnum ratioEnum) {
		// 获取比赛场参赛人员
		// 检查 参赛人数 是否出现问题
		if (null == this.playerLists || 0 == this.playerLists.size()) {
			// 结束比赛场
			ArenaMgr.getInstance().removeArena(this.aBo.getId());
			return;
		}
		// 检查 参赛人数 是否足够
		if (this.playerLists.size() < roomConfigure.getPlayerNum()) {
			// 结束比赛场
			ArenaMgr.getInstance().removeArena(this.aBo.getId());
			return;
		}
		this.pidToRoomKey.clear();
		// 打撒人员队列
		List<Long> aPidList = CommMath.getRandomList(this.playerLists);
		// 按照每个房间人员分组
		List<List<Long>> pidList= Lists.averageAssign(aPidList,  roomConfigure.getPlayerNum());
		for (List<Long> longs:pidList) {
			//每组人数和房间人数是否一致
			if (longs.size() ==  roomConfigure.getPlayerNum()) {
				//加入或创建比赛场赛事
				this.joinArenaGame(longs,roomConfigure,ratioEnum);
			} else {
				this.roundEmptyPlayerList(longs);
				//本轮轮空
				this.roundEmptyNotice(longs);
			}
			
		}
	}
	
	/**
	 * 加入或创建比赛场赛事
	 * @param longs
	 * @param roomConfigure
	 */
	protected void joinArenaGame (List<Long> longs,BaseRoomConfigure roomConfigure,RatioEnum ratioEnum) {
		//第一个玩家为房主，组长
		long ownerID = longs.get(0);
		// 创建房间
		RoomDelegateAbstract<?> createArenaRoom = ArenaRoomMgr.getInstance().createArenaRoom(ownerID,roomConfigure);
		if (null == createArenaRoom) {
			// 房间创建失败
			ArenaMgr.getInstance().removeArena(this.getaBo().getId());
			return;
		}
		long roomID = createArenaRoom.getRoomID();
		// 检查roomID 是否存在
		if (!this.roomIds.contains(roomID)) {
			this.roomIds.add(roomID);
		}
		this.isEndAllRoom = false;
		// 通知所有的玩家ID 指定的 RoomKey
		this.noticeAllPidToRoomKey(longs,createArenaRoom.getRoomKey(),ratioEnum);
		// 超时自动加入房间
		SyncTaskManager.task(new SyncTask() {
			@Override
			public void run() {
				// 检查房间状态是否处于初始状态
				if (RoomState.Init.equals(createArenaRoom.getState())) {
					autoJoinRoom(longs, createArenaRoom.getRoomKey(), ratioEnum);
				}
			}
		}, 15000);

	}
	
	/**
	 * 通知所有的玩家ID 指定的 RoomKey
	 */
	public void noticeAllPidToRoomKey(List<Long> longs,String roomKey,RatioEnum ratioEnum) {
		long otPid = 0L;
		Player otherPlayer = null;
		for (int i = 0; i < this.roomConfigure.getPlayerNum(); i++) {
			// 遍历所有玩家
			otPid = longs.get(i);
			otherPlayer = PlayerMgr.getInstance().getPlayer(otPid);
			if (null == otherPlayer)
				continue;
			this.pidToRoomKey.put(otPid, new ArenaPlayerRoomInfo(roomKey, ratioEnum));
			// 加入游戏房间通知
			otherPlayer.pushProto(SArena_JoinGameRoom.make(aBo.getArenaName(),this.startGame));
		}
	}

	/**
	 * 自动加入房间
	 */
	public void autoJoinRoom (List<Long> longs,String roomKey,RatioEnum ratioEnum) {
		long otPid = 0L;
		Player otherPlayer = null;
		// 其他组员，进入房间。
		for (int i = 0; i < this.roomConfigure.getPlayerNum(); i++) {
			otPid = longs.get(i);
			otherPlayer = PlayerMgr.getInstance().getPlayer(otPid);
			manualJoinRoom(otherPlayer);
		}

	}
	/**
	 * 手动加入房间
	 * @param otherPlayer
	 */
	public boolean manualJoinRoom (Player otherPlayer) {
		int otherInitPoint = 0;
		RoomDelegateAbstract<?> joinArenaRoom = null;
		if (null == otherPlayer)
			return false;
		// 检查玩家是否已经有了房间
		if (otherPlayer.getFeature(PlayerRoom.class).getCurRoomID() >0)
			return false;
		// 获取玩家对应的房间信息
		ArenaPlayerRoomInfo aRoomInfo = this.pidToRoomKey.get(otherPlayer.getPid());
		if (null == aRoomInfo)
			return false;
		// 初始分数
		otherInitPoint = this.getPosInitPoint(otherPlayer.getPid(),this.roomConfigure.getInitPoint(),aRoomInfo.getRatioEnum());
		// 根据房间号，进入房间。
		joinArenaRoom = ArenaRoomMgr.getInstance().findAndEnterArena(otherPlayer.getPid(),aRoomInfo.getRoomKey(),otherInitPoint);
		if (null == joinArenaRoom) {
			// 加入房间失败。
			return false;
		}
		// 通知玩家可以进入房间
		otherPlayer.pushProto(SArena_StartGame.make(joinArenaRoom.getRoomID(),this.startGame,joinArenaRoom.getGameType()));
		return true;
	}
	
	/**
	 * 初始分数
	 * @param pid 用户ID
	 * @param initPoint 初始分数
	 * @param isRatio 是否带系数
	 * @return
	 */
	public abstract int getPosInitPoint (long pid,int initPoint,RatioEnum ratioEnum);
	
	/**
	 * 添加赛事玩家项
	 * @param roomId 房间ID 
	 * @param pid 玩家ID
	 * @param point 分数
	 */
	public void addAPlayerItem (long pid,int point) {
		// 获取玩家选项
		ArenaPlayerItem aPlayerItem = this.playerItemMap.get(pid);
		// 检查玩家项是否存在
		if (null == aPlayerItem) {
			// 新增一个 玩家项
			this.playerItemMap.put(pid, new ArenaPlayerItem(pid,point));
		} else {
			// 更新指定玩家项
			aPlayerItem.setPoint(point);
			this.playerItemMap.put(pid, aPlayerItem);
		}		
	}
	
	
	/**
	 * 按分数排序
	 * 分数从大到小
	 */
	public List<ArenaPlayerItem> rankingOrder () {
		// 更新玩家项
		List<ArenaPlayerItem> aPlayerItems = new ArrayList<>(this.playerItemMap.values());
		// 检查玩家项列表是否存在。
		if (null == aPlayerItems || aPlayerItems.size() <= 0)
			return null;
		//按分数排位
		Collections.sort(aPlayerItems, new Comparator<ArenaPlayerItem>() {   
		    public int compare(ArenaPlayerItem o1, ArenaPlayerItem o2) {      
		        return (o2.getPoint() - o1.getPoint()); 
		    }
		}); 
		return aPlayerItems;
	}

	

	/**
	 * 比赛场邮箱奖励发放
	 * @param pid 用户ID
	 * @param ranking 排名
	 */
	protected void arenaEmailReward(long pid,int ranking,String eMailRewardsJson) {
		// 长Pid 转 短Pid。
		int sortId = Integer.parseInt(StringUtils.Longid2Sortid(pid));
		// 获取邮箱配置文件
		EMailConfigMgr configMgr = EMailMgr.getInstance().getConfigMgr();
		// 获取邮箱内容
		String titleInfo = String.format(configMgr.getArenaTitle(),this.aBo.getArenaName(),ranking);
		String msgInfo = String.format(configMgr.getArenaMsgInfo(), this.aBo.getArenaName(),ranking);
		EMailMgr.getInstance().onInsertEMail(sortId, titleInfo,msgInfo , configMgr.getArenaSender(), 
				EMail_Status.EMAIL_STATUS_NOMARL.value(), 
				EMail_Attachment_Status.EMAIL_ATTACHMENT_STATUS_HAVE.value(), 
				eMailRewardsJson);
	}
	
	

	/**
	 * 淘汰
	 * @param point
	 */
	protected void eliminate (int state) {
		List<ArenaPlayerItem> aPlayerItems = this.rankingOrder();
		if (null == aPlayerItems)
			return;
		Player player = null;
		ArenaPlayerItem aPlayerItem = null;
		int rankingInt = 0;
		for(Iterator<ArenaPlayerItem> aPlayerItemIt=aPlayerItems.iterator();aPlayerItemIt.hasNext();){
			aPlayerItem = aPlayerItemIt.next();
			if (aPlayerItem == null)
				continue;
			// 当前排名
			rankingInt++;
			// 玩家排名
			aPlayerItem.setRanking(rankingInt);
			player= PlayerMgr.getInstance().getPlayer(aPlayerItem.getPid());
			// 检查玩家是否存在
			if (null == player) {
				// 移除玩家选项
				this.removePlayerItems(aPlayerItem.getPid(),aPlayerItem);
				continue;
			} else {
				// 比赛排位
				if (!this.arenaRanking(player,aPlayerItem,state))
					continue;
				// 移除玩家选项
				this.removePlayerItems(aPlayerItem.getPid(),aPlayerItem);
			}
		}
	}
	
	/**
	 * 比赛排位
	 * @param player 玩家
	 * @param aPlayerItem 分数排名
	 * @param basicPoint 
	 * @param state
	 */
	protected abstract boolean arenaRanking (Player player,ArenaPlayerItem aPlayerItem,int state);
	
	/**
	 * 移除玩家选项
	 * @param pid
	 */
	protected void removePlayerItems(Long pid,ArenaPlayerItem aPlayerItem)  {
		// 检查 对象是否为空
		if (null == pid || 0L == pid)
			return;
		// 移除玩家ID项
		this.playerLists.remove(pid);
		// 玩家项
		this.playerItemMap.remove(pid);
		this.finalPlayerItemMap.put(pid, aPlayerItem);
		ArenaMgr.getInstance().cleanPlayerArena(pid);
	}
	
	/**
	 * 移除房间ID
	 * @param roomId
	 * @return
	 */
	public void removeRoomId(Long roomId) {
		if (null == roomId || 0L == roomId)
			return;
		// 移除房间ID
		if (this.roomIds.remove(roomId)) {
			if (this.roomIds.size() <= 0 && !this.isEndAllRoom) {
				this.isEndAllRoom = true;
				// 继续
				this.startGame = StartGameEnum.Continue;
				SyncTaskManager.task(new SyncTask() {
					@Override
					public void run() {
						//赛制类型设置
						formatType();	
					}
				}, 5000);
				
			}
		}
	}
	
	/**
	 * 赛制配置
	 */
	private boolean formatInfo () {
		this.formatTypeEnum = FormatTypeEnum.valueOf(this.aBo.getFormat_type());
		// 检查赛制类型是否正确
		if (FormatTypeEnum.Not.equals(this.formatTypeEnum))
			return false;
		
		String formatCfg = this.aBo.getFormat_state();
		// 检查是否有赛制规则
		if (!StringUtils.isNotStrNull(formatCfg)) {
			return false;
		}
		// 解析奖励信息
		this.arenaRewardInfos = new Gson().fromJson(this.aBo.getArenaPrize(), new TypeToken<List<ArenaRewardInfo>>(){}.getType());
		// 获取奖励列表信息
		this.sizeRewardInfo =this.sizeArenaRewardInfos();
		// 解析赛制规则
		formatInfoCfg(formatCfg);
		return true;
	}
	

	
//	/**
//	 * 通知所有人继续游戏
//	 */
//	protected void  arenaContinueNotice(int type) {
//		Player player = null ;
//		// 遍历玩家
//		for (Long pid :this.getPlayerLists()) {
//			if (null == pid || pid <= 0L)
//				continue;
//			// 获取用户
//			player = PlayerMgr.getInstance().getPlayer(pid);
//			if (null == player)
//				continue;
//			// 通知玩家
//			this.arenaPushProto(player,type);
//		}
//	}

	/**
	 * 通知所有轮空的玩家
	 */
	protected void roundEmptyNotice (List<Long> rEmptys) {
		Player player = null ;
		// 遍历玩家
		for (Long pid :rEmptys) {
			if (null == pid || pid <= 0L)
				continue;
			// 获取用户
			player = PlayerMgr.getInstance().getPlayer(pid);
			if (null == player)
				continue;
			// 通知玩家
			player.pushProto(SArena_RoundEmpty.make(this.aBo.getArenaName(),this.aBo.getId()));
		}

	}
	
	
	/**
	 * 获取奖励信息
	 * @param ranking
	 */
	protected ArenaRewardInfo getRewardInfo (int ranking) {
		ArenaRewardInfo aRewardInfo = null;
		for (int i =0; i<this.sizeRewardInfo;i++) {
			aRewardInfo = this.arenaRewardInfos.get(i);
			// 如果奖励信息 == null
			if (null == aRewardInfo)
				continue;
			// 找到排名
			if (ranking == aRewardInfo.getRanking()) {
				return aRewardInfo;
			}
		}
		return null;
	}
	
	/**
	 * 发放奖励
	 * @param aPlayerItem 玩家项
	 */
	protected void  grantReward (ArenaPlayerItem aPlayerItem) {
		String emailJson = "";
		AwardRecordInfo aRecordInfo = null;
		// 检查玩家排名是否符合奖励要求。
		// 如果符合要求，通过邮件发送奖励
		if (aPlayerItem.getRanking() <= this.sizeRewardInfo) {
			// 获取奖励信息
			// 获取奖品信息
			ArenaRewardInfo aRewardInfo;
			aRewardInfo = this.getRewardInfo(aPlayerItem.getRanking());
			if (aRewardInfo != null) {
				emailJson = new Gson().toJson(aRewardInfo.geteMailRewards());
				aRecordInfo = new AwardRecordInfo();
				aRecordInfo.setPid(aPlayerItem.getPid());
				aRecordInfo.setRanking(aPlayerItem.getRanking());
				aRecordInfo.setMatchPoint(aPlayerItem.getPoint());
				aRecordInfo.seteMailRewards(aRewardInfo.geteMailRewards());
				this.aRecordInfos.add(aRecordInfo);
				// 比赛场邮箱奖励发放
				this.arenaEmailReward(aPlayerItem.getPid(), aPlayerItem.getRanking(),emailJson);
				// 比赛场奖励列表
				for (EMail_Reward eMailReward: aRecordInfo.geteMailRewards()) {
					// 如果奖励 == null,则跳过
					if (null == eMailReward)
						continue;
					// 检查是否红包类型
					if (eMailReward.prizeType == PrizeType.RedEnvelope.value()) {
						if(eMailReward.count <= 0 )
							return;
						this.insertRedEnvelopeRecordBO(aPlayerItem.getPid(),aPlayerItem.getRanking(),eMailReward.count);
						break;
					}
				}
			}
		}
	}
	
	
	/**
	 * 添加红包记录
	 * @param pid
	 * @param ranking
	 * @param money
	 */
	private void insertRedEnvelopeRecordBO(long pid,int ranking,int money) {
		RedBagRecordBO rEnvelopeRecordBO = new RedBagRecordBO();
		rEnvelopeRecordBO.setPid(pid);
		rEnvelopeRecordBO.setascription_id(this.aBo.getId());
		rEnvelopeRecordBO.setascription_type(1);
		rEnvelopeRecordBO.setState(0);
		rEnvelopeRecordBO.setcreate_time(CommTime.nowSecond());
		rEnvelopeRecordBO.setact_name(this.aBo.getArenaName());
		rEnvelopeRecordBO.setMoney(money);
		EMailConfigMgr configMgr = EMailMgr.getInstance().getConfigMgr();
		String arenaWishing = String.format(configMgr.getArenaWishing(),this.aBo.getArenaName(),ranking);
		rEnvelopeRecordBO.setsend_name(configMgr.getArenaSendName());
		rEnvelopeRecordBO.setWishing(arenaWishing);
		rEnvelopeRecordBO.setorder_number(CommTime.nowMS());
		rEnvelopeRecordBO.setupdate_time(CommTime.nowSecond());
		rEnvelopeRecordBO.insert();
		Player player = PlayerMgr.getInstance().getPlayer(pid);
		if (null == player)
			return;
		player.getFeature(PlayerRedBag.class).addPlayerRedBag(rEnvelopeRecordBO);
		
	}
	
	/**
	 * 添加奖励记录
	 */
	protected void insertAwardRecordBO () {
		String emailJson = "";
		// 比赛场奖励记录
		ArenaAwardRecordBO awardRecordBO = new ArenaAwardRecordBO();
		awardRecordBO.setAid(this.aBo.getId());
		awardRecordBO.setRound(this.aBo.getArena_round());
		awardRecordBO.setNumber(this.sizePlayer);
		awardRecordBO.setStartTime(this.startTime);
		emailJson = new Gson().toJson(this.aRecordInfos);
		awardRecordBO.setAwardRecord(emailJson);
		awardRecordBO.setUpdateTime(CommTime.nowSecond());
		awardRecordBO.insert();
	}
	
	protected void roundEmptyPlayerList(List<Long> pids) {
		
	}
	
	/**
	 * 赛制类型
	 */
	protected abstract void formatType();

	/**
	 * 通知的消息体
	 * 
	 * @param type 通知类型
	 */
	protected abstract void arenaPushProto (Player player,int type);
		
	/**
	 * 设置公共房间配置
	 * @param roomConfigure
	 */
	protected abstract void setBaseRoomConfig (BaseRoomConfigure roomConfigure);
	
	/**
	 * 解析赛制规则配置
	 * @param formatCfg 
	 */
	protected abstract void formatInfoCfg(String formatCfg);

	/**
	 * 比赛场-赛制 赛制状态1.定局积分赛(默认)2.打立出局赛.3.瑞士移位赛
	 * @return
	 */
	public FormatTypeEnum getFormatTypeEnum() {
		return formatTypeEnum;
	}
	
	/**
	 * 比赛场游戏状态
	 * @return
	 */
	public ArenaStage getArenaStage() {
		return gameStateEnum;
	}
	
	/**
	 * 设置比赛场游戏状态
	 * @param gameStateEnum
	 */
	public void setArenaStage(ArenaStage gameStateEnum) {
		this.gameStateEnum = gameStateEnum;
	}

	/**
	 * 公共房间配置
	 * @return
	 */
	public BaseRoomConfigure getRoomConfigure() {
		return roomConfigure;
	}

	/**
	 * 设置公共房间配置
	 */
	public void setRoomConfigure (BaseRoomConfigure roomConfigure) {
		this.roomConfigure = roomConfigure;
		
	}
	
	/**
	 * 用户列表ID
	 * @return
	 */
	public ArrayList<Long> getPlayerLists() {
		return playerLists;
	}

	/**
	 * 获取比赛数据
	 * @return
	 */
	public ArenaBO getaBo() {
		return aBo;
	}

	/**
	 * 获取房间ID列表
	 * @return
	 */
	public List<Long> getRoomIds() {
		return roomIds;
	}
	
	/**
	 * 获取比赛场玩家项
	 * @param pid 通过用户ID
	 * @return
	 */
	public ArenaPlayerItem getArenaPlayerItem(long pid) {
		return this.playerItemMap.get(pid);
	}

	/**
	 * 奖励信息列表
	 * @return
	 */
	public List<ArenaRewardInfo> getArenaRewardInfos() {
		return arenaRewardInfos;
	}
	
	/**
	 * 奖励信息列表Size
	 * @return
	 */
	public int sizeArenaRewardInfos() {
		return this.arenaRewardInfos.size();
	}

}

