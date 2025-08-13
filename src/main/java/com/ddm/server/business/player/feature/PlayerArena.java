package com.ddm.server.business.player.feature;

import com.ddm.common.cenum.ArenaEnum.*;
import com.ddm.common.cenum.CEnum.RechargeType;
import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.arena.*;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.iclass.arena.SArena_ItemDetails;
import com.ddm.common.proto.c2s.iclass.arena.SArena_Items;
import com.ddm.common.proto.c2s.iclass.arena.SArena_Notice;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequestDelegate;
import com.ddm.server.business.global.arena.ArenaMgr;
import com.ddm.server.business.global.club.ClubMember;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.database.game.bo.ArenaBO;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 玩家比赛场操作
 * 
 * @author Administrator
 *
 */
public class PlayerArena extends Feature {
	// 房卡返回
	private String name;
	private long aid = 0L;
	private long offlineId = 0L;
	// 报名状态 默认 空状态
	private EnrollEnum enrollState = EnrollEnum.Not;
//	private int startCondition = 0;
	private int round = 0;
	private HashMap<Long, ArenaEnrollCount> enrollLimitMap = new HashMap<>();
	private List<LeveLInfo> leveLInfos = new ArrayList<>();
	public PlayerArena(Player player) {
		super(player);
	}

	@Override
	public void loadDB() {		
	}

	public long getAid() {
		return this.aid;
	}
	
	public String getName() {
		return this.name;
	}
	
	public int getRound() {
		return round;
	}

	public EnrollEnum getEnrollState() {
		return enrollState;
	}

	/**
	 * 检查玩家比赛场状态
	 * @return
	 */
	public String checkPlayerArenaState () {
		// 检查 玩家是否加入比赛场
		if(this.aid <= 0)
			return "";
		// 检查 玩家加入的比赛场是否存在
		ArenaBO aBo = ArenaMgr.getInstance().getArenaBO(this.aid);
		if (null == aBo) {
			return  "";
		}
		
		if (aBo.getArenaState() == ArenaStateEnum.START.value()) {
			return aBo.getArenaName();
		}
		
		if (aBo.getArenaStartType() ==  ArenaStartEnum.NUMBER.value()) {
			// 检查比赛场是否 人数开赛
			
			return aBo.getArenaName();
		} else if (aBo.getArenaStartType() ==  ArenaStartEnum.TIME.value()) {
			// 检查比赛场是否 时间开赛
			// 如果时间开赛，距离开赛时间是否 <= 30分组
			if (CommTime.minTimeDifference(aBo.getStartCondition()) <= ArenaMgr.MIN_THIRTY) {
				return aBo.getArenaName();
			}
		}
		return "";
	}
	
	
	/**
	 * 设置玩家竞技场状态
	 * @param aid 
	 * @param startCondition 启动条件
	 * @param arenaStartType 开始类型
	 */
	public void setPlayerArena(long aid,int startCondition,int arenaStartType,int round,String name) {
		if (aid == 0L)
			return;
		// 玩家 开始条件
		if (startCondition == 0)
			return;
		// 比赛场 开始类型
		if (arenaStartType == 0)
			return;
		// 设置赛场ID
		this.aid = aid;
		// 设置开始类型
		this.round = round;
		// 设置玩家为 报名 状态
		this.enrollState = EnrollEnum.ENROLL;
		this.name = name;
	}
	
	/**
	 * 清除玩家竞技场状态
	 */
	public void cleanPlayerArena() {
		// 清除玩家身上赛场状态 
		// 赛场ID
		this.aid = 0L;
		// 赛场轮数
		this.round = 0;
		// 开始类型
		// 报名状态
		this.enrollState = EnrollEnum.Not;
		this.name = "";
	}
 
	/**
	 * 删除比赛场，取消玩家报名
	 * @param aBo
	 */
	public void deleteArenaQuitEnroll (ArenaBO aBo) {
		this.quitEnrollLmit(aBo.getId(), aBo.getTime_type());
		// 回退参赛费
		this.gain(aBo);
	}
	
	
	/**
	 * 取消报名
	 * 如果比赛已经开始,你已经加入比赛，则无法取消比赛。
	 * @param request
	 */
	public void quitEnroll (WebSocketRequest request) {
		// 检查比赛场数据是否存在
		ArenaBO aBo = isArenaBO(request,this.aid);
		if (null == aBo) {
			return;
		}
		this.quitEnrollLmit(aBo.getId(), aBo.getTime_type());
		// 回退参赛费
		this.gain(aBo);
		long aidTemp = this.aid;
		// -----------------------------------------------------------------------------
		ArenaMgr.getInstance().removePlayerArena(this.player.getPid(), true);
		// 返回玩家当前状态
		request.response(SArena_Notice.make(this.enrollState,aidTemp));
	}
	
	/**
	 * 回退参赛费
	 * @param aBo
	 */
	private void gain (ArenaBO aBo) {
		// 回退房卡
		if (PrizeType.RoomCard.value() == aBo.getPrizeType()) {
			this.player.getFeature(PlayerCurrency.class).gain(PrizeType.RoomCard, aBo.getArenaCost(), ItemFlow.Arena, aBo.getGameType(), RechargeType.Platform.value(), ResOpType.Arena);
		} else {
			this.player.getFeature(PlayerCurrency.class).gain(PrizeType.Gold, aBo.getArenaCost(), ItemFlow.Arena, aBo.getGameType(), 0, ResOpType.Arena);
		}
	}
	
	/**
	 * 报名
	 * @param request
	 * @param aid
	 * @return
	 */
	public ArenaBO addEnroll(WebSocketRequest request,long aid) {
		// 检查玩家是否已经报名
		if (this.aid > 0L) {
			request.error(ErrorCode.ARENA_ENROLL, "addEnroll this.aid > 0L");
			return null;
		}
		// 检查比赛场数据是否存在
		ArenaBO aBo = isArenaBO(request,aid);
		if (null == aBo) {
			request.error(ErrorCode.NotAllow, "addEnroll not null == aBo");
			return null;
		}
		
		// 如果玩家报名状态不为空
		if (!EnrollEnum.Not.equals(this.enrollState)) {
			request.error(ErrorCode.NotAllow, "addEnroll not enrollState {}",this.enrollState);
			return null;
		}
		
		// 检查比赛场报名限制
		if (!checkEnrollLimit(aBo.getId(), aBo.getTime_type(), aBo.getTime_state())) {
			request.error(ErrorCode.ARENA_ENEOLL_LIMIT, "ARENA_ENEOLL_LIMIT");
			return null;
		}

		
		return aBo;
	}
	
	
	/**
	 * 参加报名
	 * 如果比赛已经开始，则无法加入比赛。
	 * 如果已经加入比赛，则无法重复加入。
	 * @param aid
	 */
	public void addEnrollRequest(WebSocketRequest request,long aid) {
		// 报名
		ArenaBO aBo = this.addEnroll(request, aid);
		if(null == aBo)
			return;
		
		// 检查如果是专属场，通过比赛场ID加入的。
		if (aBo.getArenaType() == ArenaTypeEnum.Exclusive.value()) {
			// 检查用户是否加入该比赛场指定的俱乐部。
			if (!this.checkPlayerIdentity(aBo)) {
				quitEnrollLmit(aBo.getId(), aBo.getTime_type());
				request.error(ErrorCode.ARENA_NOT_QUALIFICATION, "ARENA_NOT_QUALIFICATION");
				return;
			}
		}
		
		
		// 扣除参赛费用
		if (!this.consume(aBo,request)) {
			return;
		}
		// -----------------------------------------------------------------------------
		ArenaMgr.getInstance().addPlayerArena(this.player.getPid(), aid, true);
		// 返回玩家当前状态
		request.response(SArena_Notice.make(this.enrollState,this.aid));
	}
	
	/**
	 *  参加报名，专属场
	 *  如果比赛已经开始，则无法加入比赛。
	 *  如果已经加入比赛，则无法重复加入。
	 *  @param 比赛场ID
	 *  @param 比赛场专属Key
	 */
	public void addEnrollExclusiveKey (WebSocketRequest request,long aid,int arenaKey) {
		// 报名
		ArenaBO aBo = this.addEnroll(request, aid);
		if(null == aBo)
			return;
		// 检查输入的专属Key是否正确
		if (aBo.getExclusiveKey() != arenaKey) {
			quitEnrollLmit(aBo.getId(), aBo.getTime_type());
			request.error(ErrorCode.ARENA_EXCLUSIVE_KEY_NOT,"ARENA_EXCLUSIVE_KEY_NOT");
			return;
		}
		
		// 检查用户是否加入该比赛场指定的俱乐部。
		if (!this.checkPlayerIdentity(aBo)) {
			quitEnrollLmit(aBo.getId(), aBo.getTime_type());
			request.error(ErrorCode.ARENA_NOT_QUALIFICATION, "ARENA_NOT_QUALIFICATION");
			return;
		}
		
		// 扣除参赛费用
		if (!this.consume(aBo,request)) {
			return;
		}
		// -----------------------------------------------------------------------------
		ArenaMgr.getInstance().addPlayerArena(this.player.getPid(), aid, true);
		// 返回玩家当前状态
		request.response(SArena_Notice.make(this.enrollState,aid));
			
	}
	
	
	/**
	 * 扣除参赛费用
	 * @param aBo
	 * @return
	 */
	private boolean consume (ArenaBO aBo,WebSocketRequest request) {
		if (PrizeType.RoomCard.value() == aBo.getPrizeType()) {
			// 扣除房卡
			if (!this.player.getFeature(PlayerCurrency.class).checkAndConsume(aBo.getArenaCost(), ItemFlow.Arena, aBo.getGameType(), ResOpType.Arena, false)) {
				quitEnrollLmit(aBo.getId(), aBo.getTime_type());
				request.error(ErrorCode.NotEnough_RoomCard, "consume  aBo.getPrizeType() error");
				return false;
			}
			// 并且清空玩家身上的房卡
			this.player.getFeature(PlayerRoom.class).getReturnRoomCard().cleanReturnRoomCard();
		} else {
			int gold = this.player.getPlayerBO().getGold();
			// 检查金币是否足够
			if (gold < aBo.getArenaCost()) {
				quitEnrollLmit(aBo.getId(), aBo.getTime_type());
				request.error(ErrorCode.NotEnough_Gold, "consume  aBo.getPrizeType() error");
				return false;
			}
			// 扣除金币
			this.player.getFeature(PlayerCurrency.class).consume(PrizeType.Gold, aBo.getArenaCost(), ItemFlow.Arena, aBo.getGameType(), 0, ResOpType.Arena);
		}
		return true;
	}
	

	/**
	 * 查询游戏类型分组
	 * 获取游戏列表
	 * @param request
	 * @param courtType 1：大众场，2：专属场
	 * @param gameType 游戏类型
	 */
	public void queryGameTypeGroupingBy (WebSocketRequest request,int courtType,int gameType) {
		List<ArenaBO> arenaBOs = ArenaMgr.getInstance().gameTypeGroupingBy(courtType,gameType);
		if (null == arenaBOs) {
			request.error(ErrorCode.NotAllow,"queryGameTypeGroupingBy null == arenaBOs");
			return;
		}
		//比赛场ID
		long aBoId = 0L;
		//比赛场列表项
		ArenaItem aItem = null;
		//玩家人数
		List<Long> aLongs = null;
		//比赛场列表
		List<ArenaItem> aItems = new ArrayList<ArenaItem>();
		for (ArenaBO aBo :arenaBOs) {
			// 如果类型是专属场
			// 如果赛场类型是专属场
			if (aBo.getArenaType() == ArenaTypeEnum.Exclusive.value()) {
				if (!StringUtils.isNotStrNull(aBo.getLevel_list()) || aBo.getLevel_list().equals("not")) {
					continue;
				}
				// 检查一下玩家身份
				if (!checkPlayerIdentity(aBo)) {
					continue;
				}
			} 

			aItem = new ArenaItem();
			aBoId = aBo.getId();
			aItem.setAid(aBoId);
			aItem.setArenaStartType(aBo.getArenaStartType());
			aItem.setCost(aBo.getArenaCost());
			aItem.setPrizeType(aBo.getPrizeType());
			aItem.setIcon(aBo.getArenaIcon());
			aItem.setName(aBo.getArenaName());
			aItem.setStartCondition(aBo.getStartCondition());
			aItem.setState(aBoId == this.aid && this.aid > 0L ? 1:0);
			aLongs = ArenaMgr.getInstance().queryArenaPlayer(aBoId);
			aItem.setNumber(null == aLongs ? 0:aLongs.size());
			aItem.setCreateTime(aBo.getcreate_time());
			aItems.add(aItem);
		}
		request.response(SArena_Items.make(aItems));
	}
		
	/**
	 * 获取 比赛项详情
	 * @param request
	 * @param aid 比赛场ID
	 */
	public void arenaItemDetails (WebSocketRequest request,long aid) {
		if (0L == aid) {
			request.error(ErrorCode.NotAllow,"!(aid == 0L)");
			return;
		}
		ArenaBO aBo = ArenaMgr.getInstance().getArenaBO(aid);
		if (null == aBo) {
			request.error(ErrorCode.NotAllow,"null == aBo");
			return;
		}
		request.response(SArena_ItemDetails.make(this.arenaItemDetails(aBo)));
	}
	
	/**
	 * 获取 比赛场详情
	 * @param request
	 * @param arenaKey 专属Key
	 */
	public void arenaItemDetails(WebSocketRequest request,int arenaKey) {
		ArenaBO ArenaKeyBo =ArenaMgr.getInstance().getArenaKey(arenaKey);
		if (null == ArenaKeyBo) {
			request.error(ErrorCode.ARENA_EXCLUSIVE_KEY_NOT,"ARENA_EXCLUSIVE_KEY_NOT");
			return;
		}
		request.response(SArena_ItemDetails.make(this.arenaItemDetails(ArenaKeyBo)));
	}
	
	/**
	 * 比赛场详情
	 * @param aBo
	 * @return
	 */
	public ArenaItemDetails arenaItemDetails(ArenaBO aBo) {
		//比赛场详情
		ArenaItemDetails aItemDetails = new ArenaItemDetails();
		// ---概况
		ArenaSurvey aSurvey = new ArenaSurvey();		
		//比赛场名称
		aSurvey.setArenaName(aBo.getArenaName());
		//开赛条件
		aSurvey.setStartCondition(aBo.getStartCondition());
		//开赛类型
		aSurvey.setArenaStartType(aBo.getArenaStartType());
		//参赛费用
		aSurvey.setArenaCost(aBo.getArenaCost());
		//消耗类型
		aSurvey.setPrizeType(aBo.getPrizeType());
		//玩家参加次数限制,1:无限次,2:按日,3:按周
		aSurvey.setTimeType(aBo.getTime_type());
		//与time_type匹配,次数
		aSurvey.setTimeState(aBo.getTime_state());

		// ---规则
		ArenaExplain aExplain = new ArenaExplain();
		//赛制规则
		aExplain.setFormatState(aBo.getFormat_state());
		//赛制类型
		aExplain.setFormatType(aBo.getFormat_type());
		//游戏规则
		aExplain.setGameCfg(aBo.getArenaCfg());
		//游戏类型
		aExplain.setGameType(aBo.getGameType());
		
		//比赛场ID
		aItemDetails.setAid(aBo.getId());
		// 比赛规则
		aItemDetails.setArenaExplain(aExplain);
		// 比赛奖励
		aItemDetails.setArenaPrize(aBo.getArenaPrize());
		// 比赛概况
		aItemDetails.setArenaSurvey(aSurvey);
		// 是否报名
		aItemDetails.setState(aBo.getId() == this.aid && this.aid > 0L ? 1:0);
		return aItemDetails;

	}
	
	
	
	
	/**
	 * 检查比赛场
	 * @param request
	 * @param aid
	 * @return
	 */
	public ArenaBO isArenaBO (WebSocketRequest request,long aid) {
		// 检查比赛场ID
		if (aid == 0L) {
			request.error(ErrorCode.NotAllow,"aid == 0L");
			return null;
		}
		// 检查比赛场是否存在
		ArenaBO aBo = ArenaMgr.getInstance().getArenaBO(aid);
		if (null == aBo) {
			request.error(ErrorCode.NotAllow,"null == aBo");
			return null;
		}
		// 检查比赛场的状态是否 等待状态。
		if (ArenaStateEnum.WAIT.value() != aBo.getArenaState()) {
			request.error(ErrorCode.ARENA_NOT_WAIT,"ArenaStateEnum.WAIT.value() != aBo.getArenaState()");
			return null;
		}
		return aBo;
	}

	/**
	 * 连接或离线
	 * @param isSession T 连接，F 离线
	 */
	public void bindOrloseSession (boolean isSession) {
		ArenaBO aBo = null;
		if (isSession) {
			//玩家连接的处理
			aBo = orloseSessionBO(this.offlineId);
			if (null == aBo)
				return;
			if (!checkEnrollLimit(aBo.getId(), aBo.getTime_type(), aBo.getTime_state())) 
				return;
			
			this.consume(aBo,new WebSocketRequestDelegate());
			ArenaMgr.getInstance().addPlayerArena(this.player.getPid(), this.offlineId, true);
			this.offlineId = 0L;
		} else {
			aBo = orloseSessionBO(this.aid);
			if (null == aBo)
				return;
			this.offlineId = this.aid;
			//玩家离线的处理
			this.quitEnrollLmit(aBo.getId(), aBo.getTime_type());
			this.gain(aBo);
			ArenaMgr.getInstance().removePlayerArena(this.player.getPid(),true);
		}
	}
	
	
	public ArenaBO orloseSessionBO (long sessionAid) {
		// 检查比赛场是否存在
		ArenaBO aBo = ArenaMgr.getInstance().getArenaBO(sessionAid);
		if (null == aBo)
			return null;
		// 检查是否 人数开赛
		if (ArenaStartEnum.NUMBER.value() != aBo.getArenaStartType())
			return null;
		
		if (aBo.getArenaState() != ArenaStateEnum.WAIT.value()) {
			return null;
		}
		return aBo;
	}
	
	/**
	 * 检查比赛场报名限制
	 * @param request
	 * @param aid
	 * @param timeType
	 * @param timeState
	 * @return
	 */
	public boolean checkEnrollLimit (long aid,int timeType,int timeState) {
		// 如果次数限制 不是无限
		if (timeType >TimeTypeEnum.Normal.value()) {
			ArenaEnrollCount aCount = this.enrollLimitMap.get(aid);
			if (null == aCount) {
				this.enrollLimitMap.put(aid, new ArenaEnrollCount(1, CommTime.nowSecond()));
			} else  {
				if (TimeTypeEnum.Everyday.value() == timeType) {
					//如果是同一天，检查是否超过次数
					if (CommTime.isSameDayWithInTimeZone(aCount.getEnrollTime(), CommTime.nowSecond())) {
						if (aCount.getCount() >=timeState) {
							// 检查是否次数受限
							
							return false;
						} else {
							// 次数+1
							aCount.setCount(aCount.getCount()+1);
						}
					} else {
						// 重置次数
						aCount.setCount(1);
						// 重置报名时间
						aCount.setEnrollTime(CommTime.nowSecond());
					}
				} else if (TimeTypeEnum.Weekly.value() == timeType) {
					//如果是同一周，检查是否超过次数
					if (CommTime.checkTimeThisWeek(aCount.getEnrollTime())) {
						if (aCount.getCount() >=timeState) {
							// 检查是否次数受限
							return false;
						} else {
							// 次数+1
							aCount.setCount(aCount.getCount()+1);
						}
					} else {
						// 重置次数
						aCount.setCount(1);
						// 重置报名时间
						aCount.setEnrollTime(CommTime.nowSecond());
					}
				}
				this.enrollLimitMap.put(aid, aCount);
			}	
		}
		return true;
	}
	
	/**
	 * 取消报名限制
	 * @param aid
	 * @param timeType
	 */
	public void quitEnrollLmit (long aid,int timeType) {
		// 如果次数限制 不是无限
		if (timeType >TimeTypeEnum.Normal.value()) {
			ArenaEnrollCount aCount = this.enrollLimitMap.get(aid);
			if (null != aCount) {
				// 次数 - 1
				aCount.setCount(aCount.getCount()-1);
				this.enrollLimitMap.put(aid, aCount);
			}
		}
	}
	
	/**
	 * 检查玩家身份
	 */
	public boolean checkPlayerIdentity(ArenaBO aBo) {
		if (!StringUtils.isNotStrNull(aBo.getLevel_list()) || aBo.getLevel_list().equals("not")) {
			return true;
		}
		
		this.leveLInfos = new Gson().fromJson(aBo.getLevel_list(), new TypeToken<List<LeveLInfo>>(){}.getType());
		if (null == leveLInfos || this.leveLInfos.size() <= 0)
			return false;
		for (LeveLInfo leveLInfo : this.leveLInfos) {
			if (leveLInfo.getLevel() == LeveLEnum.TopAgentsId.value() && this.player.getTop_agents_id()>0) {
				//检查是否顶级
				if (this.player.getTop_agents_id() == leveLInfo.getLevelId()) {
					return true;
				}
			} else if (leveLInfo.getLevel() == LeveLEnum.OnelevelAgentsId.value() && this.player.getOnelevel_agents_id() >0) {
				//检查是否一级
				if (this.player.getOnelevel_agents_id() == leveLInfo.getLevelId()) {
					return true;
				}
			} else if (leveLInfo.getLevel() == LeveLEnum.FamilyID.value() && this.player.getFamiliID()>0) {
				//检查是否会长
				if (this.player.getFamiliID() == leveLInfo.getLevelId()) {
					return true;
				}
			} else if (leveLInfo.getLevel() == LeveLEnum.Referer.value() && this.player.getReferer()>0) {
				//检查是否副会
				if (this.player.getReferer() == leveLInfo.getLevelId()) {
					return true;
				}
			} else if (leveLInfo.getLevel() == LeveLEnum.Club.value()) {
				//检查是否俱乐部
				ClubMember clubMember = ClubMgr.getInstance().getClubMemberMgr().find(this.player.getId(), leveLInfo.getLevelId(), Club_Player_Status.PLAYER_JIARU);
				if (null != clubMember) {
					System.out.println("Club");
					return true;
				}
			}
		}
		return false;
	}
}
