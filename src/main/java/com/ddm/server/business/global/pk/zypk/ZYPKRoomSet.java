package com.ddm.server.business.global.pk.zypk;

import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoomSet_Pos;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Set;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKSet_Pos;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_Backups;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.*;
import com.ddm.common.proto.c2s.iclass.zypk.*;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.core.database.game.bo.GameSetBO;

import java.util.*;

/**
 * 自由扑克一局游戏逻辑
 * 
 * @author huaxing
 *
 */

public  class ZYPKRoomSet {
	/**房间*/
	private ZYPKRoom<?> room = null;
	/**开始游戏时间*/
	private long startMS = 0;
	/**游戏状态*/
	protected SetState state = SetState.Waiting;
	/**牌管理*/
	private ZYPKSetCard setCard = null;
	/**数据库*/
	public GameSetBO bo = null;
	/**庄家位置*/
	protected int dPos = 0;	//庄家位置
	/**控牌者*/
	private int kongPaiPos = -1;//控牌位置
	/**回合初始化*/
	private ZYPKSetSound curRound = null;
	/**回合记录*/
	private List<ZYPKSetSound> historyRound = new ArrayList<>();
	/**延迟发牌时间*/
	protected int InitTime = 0;// 延迟发牌的时间
	/**线程管理器*/
	private TimerTask timerTask = null;
	/**线程管理*/
	private Timer timer = null;
	/**抢庄列表*/
	private List<Integer> qiangZhuangList = new ArrayList<Integer>();
	/**抢庄map*/
	private HashMap<Integer, Integer> qiangZhuangMap = new HashMap<Integer, Integer>();
	/**选庄状态*/
	private ZYPK_XuanZhuang xZhuang = ZYPK_XuanZhuang.Not;
	/**公共牌*/
	private ArrayList<Byte> publicCardList = new ArrayList<Byte>();
	/**留牌*/
	private ArrayList<Byte> liuPaiList = new ArrayList<Byte>();
	/**玩家列表*/
	private ArrayList<Boolean> playerList = new ArrayList<Boolean>();
	/**玩家观看列表*/
	private ArrayList<Boolean> playerWatchList = new ArrayList<Boolean>();
	/**玩家人数*/
	private int playerNum = 0;
	/**押注筹码*/
	private int yaChouMa = 0;

	/**备份玩家的上次操作*/
	private HashMap<Long, ZYPK_Backups> backupsMap = new HashMap<Long, ZYPK_Backups>();
	/**轮庄时候使用*/
	private int nextDpos = 0;
	@SuppressWarnings("rawtypes")
	public ZYPKRoomSet(ZYPKRoom room) {
		this.room = room;
		this.room.notify2All(SZYPK_RoomStart.make(this.room.getRoomID(),ZYPK_Notice.RoomStart));
		this.xuanZhuang();
	}

	/**
	 * 获取房间信息
	 * @return
	 */
	public ZYPKRoom<?> getRoom() {
		return room;
	}

	/**
	 * 获取指定回合的信息
	 * @param roundId 回合ID
	 * @return
	 */
	public ZYPKSetSound getHistoryRound(int roundId) {
		return historyRound.get(roundId);
	}

	/**
	 * 获取牌数量
	 * @return
	 */
	public int getCardSize () {
		return this.setCard.getPKCardSize();
	}
	

	/**
	 * 当前几个人在玩
	 * @return
	 */
	public int getPlayingCount(){
		int count = 0;
		for(boolean flag : this.getPlayerList(false)){
			if(flag) count++;
		}
		return count;
	}

	
	/**
	 * 每200ms更新1次 秒
	 * @param sec
	 * @return
	 */
	public boolean update(int sec) {
		boolean isClose = false;
		
		if (this.state == SetState.Init) {
			if (CommTime.nowMS() > this.startMS + this.InitTime) {
				this.state = SetState.Playing;
				if (!this.startNewRound()) {
				}
			}
		} else if (this.state == SetState.Playing) {
		} else if (this.state == SetState.End) {			
		} else if (this.state == SetState.Waiting) {
		}
		return isClose;
	}
	
	
	/**
	 * 选庄
	 * 1、进行游戏数据初始化。
	 * 2、按照房主设置进行 控牌提示、发牌提示、确认庄家
	 * 3、游戏正式开始
	 */
	public void xuanZhuang () {
		this.room.addCurSetID();
		// 初始化整个游戏
		this.initSetCard();
		//发牌前-确认庄家
		if (ZYPK_XuanZhuang.FaPai_Q.equals(this.room.xuanZhunag())) {
			//发牌前 定庄家
			if (!this.startTimer()) this.startKongPai();
		} else {
			//先发牌
			this.startKongPai();	
		}
	}

	
	/**
	 * 设置玩家状态并且洗底牌
	 */
	@SuppressWarnings("unchecked")
	private void initSetCard() {
		// 设置参与游戏的玩家
		setClean();
		// 初始玩家信息
		initPlayer();
		for(RoomPosDelegateAbstract<?> pos : this.room.getPosMgr().posList){
			ZYPKRoomPos<?> roomPos = (ZYPKRoomPos<?>) pos;
			if((pos.isReady && this.room.getSetNum() == 1) || (this.room.getSetNum() > 1 && pos.pid != 0)){
				//检查玩家状态是否已经玩过
				if (!roomPos.isPlayTheGame()) {
					//是否玩过游戏
					roomPos.setPlayTheGame(true);
					//初始化筹码
					roomPos.setChouMa(this.room.getChouMaNum());
					this.getPlayerList(false).set(roomPos.posID, true);
					this.playerNum++;
				} else {
					this.getPlayerList(false).set(roomPos.posID, true);
					this.playerNum++;
				}
				// 清除玩家的数据信息
				roomPos.cleanRoomPos();
			}
		}
		// 克隆一份在玩的玩家数据
		this.playerWatchList = (ArrayList<Boolean>) this.getPlayerList(false).clone();
		// 获取在玩的人数
//		this.playerNum = this.getPlayerList(false).size();
		// 洗底牌
		this.setCard = new ZYPKSetCard(this.room);
		//初始化扑克牌
		this.setCard.init();
		
	}
	
	/**
	 * 开启新的回合
	 * @return
	 */
	public boolean startNewRound() {	
		//如果游戏回合存在,则新增记录
		if (this.curRound != null) {
			this.historyRound.add(this.curRound);
		}
		// 否则，新建一个回合
		this.curRound = new ZYPKSetSound(this,this.historyRound.size() + 1); // 开启第一轮
		// 回合开始
		return this.curRound.tryStartRound();
	}
	
	/**
	 * 开始控牌设置
	 */
	public void startKongPai() {
		//检查 当前一局的选庄状态  是否发牌后确认庄家
		if (ZYPK_XuanZhuang.FaPai_H.equals(this.xZhuang)) {
			// 发牌进行留牌
			this.liuPaiList();
			// 更改游戏状态
			this.state = SetState.Init;
			this.startMS = CommTime.nowMS();
			return;
		}
		
		
		// 获取当前选择的控牌状态
		ZYPK_KongPai kongPaiZYPK = ZYPK_KongPai.valueOf(this.room.cfg.kongPai);
		// 通知 所有人 庄家控牌还是房主控牌
		if (this.room.isZhuangkongPai()) {
			this.kongPaiPos = this.dPos;
		} else {
			this.kongPaiPos = 0;
		}
		// 进行控牌权限通知
		this.room.notify2All(SZYPK_KongPai.make(this.room.getRoomID(),kongPaiZYPK, this.kongPaiPos));
	}
	
	/**
	 * 清除状态
	 */
	private void setClean () {
		this.curRound = null;
		this.timerTask = null;
		this.timer = null;
		this.bo = null;
		this.historyRound.clear();
		//清除人数
		this.playerNum = 0;
		//清除玩家列表
		this.playerList.clear();
		this.playerWatchList.clear();
		this.qiangZhuangList.clear();
		this.qiangZhuangMap.clear();
		this.publicCardList.clear();
		this.liuPaiList.clear();
		this.xZhuang = ZYPK_XuanZhuang.Not;
		this.kongPaiPos = -1;
		this.state = SetState.Waiting;
		this.yaChouMa = 0;
		this.nextDpos = 0;
	}

	/**
	 * 初始玩家信息
	 * @param roomPos
	 */
	private void initPlayer() {
		for (int i = 0 ;i<this.room.getPlayerNum();i++) {
			//初始化玩家位置
			this.getPlayerList(false).add(false);
		}
	}
	
	/**
	 * 检查是否有该玩家位置
	 * @param pos
	 * @return
	 */
	private boolean checkPos(int pos) {
		for (int i = 0 ;i<this.room.getPlayerNum();i++) {
			if (!this.getPlayerList(false).get(i)) continue;
			if (i == pos) {
				return true;
			}
		}
		return false;
	}
	

	/**
	 * 获取通知设置
	 * @param pid 用户ID
	 * @return
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public ZYPKRoom_Set getNotify_set(long pid) {
		ZYPKRoom_Set ret = new ZYPKRoom_Set();
		ret.roomID = this.room.getRoomID();
		ret.setID = this.room.getCurSetID();
		ret.startTime = this.startMS;
		ret.state = this.state == SetState.Waiting ? SetState.Init:this.state;// 牌局状态
		ret.kongPaiPos = this.kongPaiPos;
		if (this.room.isZhunag()) {
			ret.dPos = this.dPos;
		} else {
			ret.dPos = -1;
		}
		ret.publicCardList = this.publicCardList;
		ret.cardSize = this.setCard.getPKCardSize();
		ret.liuPaiNum = this.room.getLiuPaiNum();
		ret.liuPaiList = this.liuPaiList;
		// 每个玩家的牌面
		ret.posInfo = new ArrayList<>();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (!this.getPlayerList(false).get(i)) continue;
			ZYPKRoomPos<?> roomPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(i);
			ZYPKSet_Pos zSetPos = NotifyCard(roomPos,pid,roomPos.posID);		
			ZYPKRoomSet_Pos roomSet_Pos = new ZYPKRoomSet_Pos();
			roomSet_Pos.setPid(roomPos.pid);
			roomSet_Pos.setPosID(roomPos.posID);
			roomSet_Pos.setPoint(roomPos.point);
			roomSet_Pos.setoPpai(roomPos.getoPpai());
			roomSet_Pos.setQiPai(roomPos.getQiPai());
			roomSet_Pos.setBeiShu(roomPos.getBeiShu());
			roomSet_Pos.setYaZhu(roomPos.getYaZhu());
			roomSet_Pos.setPrivateCards(zSetPos.privateCards);
			roomSet_Pos.setOutCards(zSetPos.outCards);
			roomSet_Pos.setPlayTheGame(roomPos.isPlayTheGame());
			if (Op_KanPai.Ming.equals(roomPos.getoPpai()) && roomPos.getLiPais().size() > 0) {
				roomSet_Pos.setLiPais(roomPos.getLiPais());
			}
			ret.posInfo.add(roomSet_Pos);
		}
		// 检查是否轮流操作
		if (this.room.isLunLiu()) {
			ZYPKRoomPos<?> roomPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPosByPid(pid);
			if (null != roomPos && roomPos.isPlayTheGame()) {
				if (this.state == SetState.Playing && null != curRound) {
					ret.setRound = curRound.getNotify_RoundInfo(roomPos.posID);
				}
			}
		}
		
		return ret;
	}
	
	/**
	 * 玩家牌状态
	 * @param roomPos
	 * @param pid
	 * @return
	 */
	private ZYPKSet_Pos NotifyCard(ZYPKRoomPos<?> roomPos,long pid,int posId) {
		return roomPos.getNotifyCard(pid,posId);
	}
	
	
	/**
	 * 进行抢庄操作
	 * 抢庄
	 */
	public void onQiangZhuang (WebSocketRequest request, CZYPK_QiangZhuang onQiangZhuang) {
		if (null == onQiangZhuang) {
			request.error(ErrorCode.NotAllow, "CZYPK_QiangZhuang not null");
			return; 
		}
		//onQiangZhuang.opType == 1 抢庄
		if (!this.qiangZhuangList.contains(onQiangZhuang.pos) &&  onQiangZhuang.opType == 1) {
			//返回通知
			request.response(SZYPK_Zhuang.make(this.room.getRoomID(),ZYPK_QiangZhuang.Qiang));
			//----------------
			this.qiangZhuangList.add(onQiangZhuang.pos);
		} else {
			request.response();	
		}
		this.qiangZhuangMap.put(onQiangZhuang.pos, onQiangZhuang.opType);
		if (this.qiangZhuangMap.size() >= this.playerNum) {
			randomDPos();
		}		
	}

	
	/**
	 * 开启定时器
	 */
	private boolean startTimer() {
		//是否庄家模式
		if (!this.room.isZhunag()) return false;
		
		if (ZYPK_Zhuang.SuiJi.equals(this.room.getZhuangZYPK())) {
			//随机坐庄
			this.dPos = this.setCard.randomSaizi(this.room.getPlayerNum());
			this.dPos = this.nextOpPos(this.dPos,false);
			return false;
		} else if (ZYPK_Zhuang.Luan.equals(this.room.getZhuangZYPK())) {
			//轮流坐庄
			if(this.nextDpos <= 0) {
				this.dPos = -1;
				this.nextDpos++;
			}
			this.dPos = this.nextOpPos(this.dPos,false);
			return false;
		} else if (ZYPK_Zhuang.GuDing.equals(this.room.getZhuangZYPK())) {
			this.dPos = this.room.getDPos();
			return false;
		}
		//-----------------------------------------------------
		this.room.notify2All(SZYPK_Zhuang.make(this.room.getRoomID(),ZYPK_QiangZhuang.Strat_Qiang));
		//-----------------------------------------------------
		//开启线程
		this.timer = new Timer();
		this.timerTask = new TimerTask() {
			@Override
			public void run() {
				randomDPos();
				cancel();
				
			}
		};
		this.timer.schedule(this.timerTask, 15 * 1000);
		return true;
	}
	
	/**
	 * 关闭定时器
	 */
	private void cancelTimer() {
		// 结束当前任务
		if (this.timerTask != null) {
			this.timerTask.cancel();
			this.timerTask = null;
		}
		// 结束定时器
		if (this.timer != null) {
			this.timer.cancel();
			this.timer.purge();
			this.timer = null;
		}
	}
	
	/**
	 * 通过抢庄人列表随机获取一个。
	 */
	private void randomDPos () {
		this.dPos = this.setCard.randomDPos(this.qiangZhuangList, this.playerNum);
		this.dPos = this.nextOpPos(this.dPos,false);
		this.startMS = CommTime.nowMS();
		this.room.notify2All(SZYPK_Zhuang.make(this.room.getRoomID(),ZYPK_QiangZhuang.End_Qiang,this.dPos));
		startKongPai();
		cancelTimer();
		

	}

	
	

	/**
	 * 控牌操作
	 * @param request
	 * @param onKongPai
	 */
	public void onKongPai(WebSocketRequest request, CZYPK_KongPai onKongPai) {
		if (null == onKongPai) {
			request.error(ErrorCode.NotAllow, "onKongPai not null");
			return; 
		}
		// 检查 当前控牌者是否存在
		if (!checkPos(onKongPai.pos)) {
			request.error(ErrorCode.NotAllow, "onKongPai !checkPos(onKongPai.pos) {} ",onKongPai.pos);
			return; 
		}
		// 检查 当前控牌者是否正确
		if (this.kongPaiPos != onKongPai.pos) {
			request.error(ErrorCode.NotAllow, "kongPaiPos != onKongPai.pos");
			return;
		}
		
		// 进行控牌操作
		switch (Op_KongPai.valueOf(onKongPai.opType)) {
		case FaPai:
			// 进行发牌操作，可发 公共牌和私有牌，
			// 公共牌叠加，私有牌覆盖
			if (onKongPai.publicCount > 0) {
				this.publicCardList.addAll(this.setCard.popList(onKongPai.publicCount));
				this.room.notify2All(SZYPK_Notice.make(this.room.getRoomID(), ZYPK_Notice.PublicCard,this.publicCardList));
			} else {
				// 发牌
				faPai(onKongPai.privateCount);
			}
			break;
		case XiPai:

			//洗牌，通知清空所有牌，牌局清空
			if (!this.xiPai(request))
				return;
			break;
		case ShouPai:
			//收牌，清空桌上的牌
			shouPai();
			break;
		default:
			break;
		}
		request.response();
	}
	
	/**
	 * 发牌
	 */
	private void faPai(int privateCardNum) {
		//初始化玩家身上的手牌
		for (int j = 0; j < this.room.getPlayerNum(); j++) {
			if (!this.getPlayerList(false).get(j)) continue;
			ZYPKRoomPos<?> roomPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos((this.dPos + j)% this.playerNum);
			if (null == roomPos)
				continue;
			//初始玩家身上的牌
			roomPos.isKan(this.room.isAnNiu(ZYPK_AnNiu.KanPai));
			roomPos.init(this.setCard.popList(privateCardNum)); 
			
		}

		//开始发牌
		for (int i = 0,size = this.getPlayerList(true).size(); i < size; i++) {
			if (!this.getPlayerList(true).get(i)) continue;
			long pid = this.room.getPosMgr().getPos(i).pid;
			this.room.notify2Pos(i, SZYPK_SetStart.make(this.room.getRoomID(), this.getNotify_set(pid)));
		}		
		//检查发牌前或者无庄家,并且是第一次发牌
		if ((ZYPK_XuanZhuang.FaPai_Q.equals(this.room.xuanZhunag()) || ZYPK_XuanZhuang.Not.equals(this.room.xuanZhunag())) && ZYPK_XuanZhuang.Not.equals(this.xZhuang)) {
			this.state = SetState.Init;
			this.startMS = CommTime.nowMS();
			this.xZhuang = ZYPK_XuanZhuang.FaPai_Q;
		}
		
		//检查是否发牌后确认庄家,并且是第一次发牌
		if (ZYPK_XuanZhuang.FaPai_H.equals(this.room.xuanZhunag()) && ZYPK_XuanZhuang.Not.equals(this.xZhuang)) {
			//设置 当前一局的选庄状态 为发牌后确认庄家
			this.xZhuang = ZYPK_XuanZhuang.FaPai_H;
			if (!this.startTimer()) this.startKongPai();
		}

	}
	
	/**
	 * 留牌列表
	 */
	private void liuPaiList () {
		// 检查是否需要留牌
		if (this.room.getLiuPaiNum() <= 0)
			return;
		// 检查是否还有牌
		this.liuPaiList = this.setCard.popList(this.room.getLiuPaiNum());
		if (null == liuPaiList || this.liuPaiList.size() <= 0)
			return;
		ZYPKRoomPos<?> roomPos = null;
		int value = -1;
		// 如果是发牌后确认庄家或者无庄家模式，则房主获得留牌
//		if (ZYPK_XuanZhuang.FaPai_H.equals(this.room.xuanZhunag()) || ZYPK_XuanZhuang.Not.equals(this.room.xuanZhunag())) {
//			roomPos = (ZYPKRoomPos<?>) this.getRoom().getPosMgr().getPos(0);
//			value = 0;
//		} else {
			roomPos = (ZYPKRoomPos<?>) this.getRoom().getPosMgr().getPos(this.dPos);
			value = this.dPos;
//		}
		// 通知留牌给了谁。
		this.room.notify2All(SZYPK_Notice.make(this.room.getRoomID(), ZYPK_Notice.LiuPai, value,this.liuPaiList));
		roomPos.addAllPrivateCards(this.liuPaiList);
			
	}
	
	
	/**
	 * 洗牌
	 */
	public boolean xiPai (WebSocketRequest request) {
		// 进行洗牌操作，检查是否有玩家房卡数量不足。
		List<Integer> posList = this.room.lackRoomCard();
		if (null == posList || posList.size() > 0) {
			request.error(ErrorCode.NotEnough_CheckRoomCard, posList.toString());
			return false;
		}
		this.room.notify2All(SZYPK_Clean.make(this.room.getRoomID(),0, Op_KongPai.XiPai));
		//洗牌通知
		xuanZhuang();
		return true;
	}
	
	/**
	 * 收牌
	 */
	private void shouPai () {
		this.room.notify2All(SZYPK_Clean.make(this.room.getRoomID(),this.setCard.getPKCardSize(), Op_KongPai.ShouPai));
		//清除公共牌
		this.publicCardList.clear();
		this.liuPaiList.clear();
		this.yaChouMa = 0;
		//清除所有人的私有牌
		ZYPKRoomPos<?> roomPos = null;
		for (int i = 0 ;i<this.room.getPlayerNum();i++) {
			if (!this.getPlayerList(false).get(i)) continue;
			roomPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(i);
			roomPos.shouRoomPos(this.room.isAnNiu(ZYPK_AnNiu.KanPai));
		}
	}

	
	
	/**
	 * 玩家操作
	 * @param request
	 * @param onPlayerOp
	 */
	public void onPlayerOp (WebSocketRequest request, CZYPK_PlayerOp onPlayerOp) {
		//检查是否有操作实体
		if (null == onPlayerOp) {
			request.error(ErrorCode.NotAllow, "onPlayerOp not null");
			return; 
		}
		//检查玩家位置是否存在
		if (!checkPos(onPlayerOp.pos)) {
			request.error(ErrorCode.NotAllow, "onPlayerOp !checkPos(onPlayerOp.pos)");
			return; 
		}
		//检查是否可以操作
		if (!isOp(request,onPlayerOp.pos)) return;
		
		//获取玩家信息
		ZYPKRoomPos<?> roomPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(onPlayerOp.pos);
		if (null == roomPos) {
			request.error(ErrorCode.NotAllow, "roomPos not null");
			return;
		}

		
		Op_Player opPlayer = Op_Player.valueOf(onPlayerOp.opType);
		switch (opPlayer) {
		case Op:
			//检查该玩家是否弃牌
			if (roomPos.getQiPai()) {
				request.error(ErrorCode.NotAllow, "roomPos qiPai {} ",roomPos.posID);
				return;
			}
			//操作按钮
			onAnNiu(request,opPlayer,onPlayerOp,roomPos);
			break;
		case Pass:
			//过
			if (null != this.curRound) {
				this.curRound.opCard(request, opPlayer, ZYPK_AnNiu.Not, onPlayerOp);
			}
			this.startNewRound();
			this.backupsMap.remove(roomPos.pid);
			break;
		case Back:
			//撤回	
			if (this.backupsMap.containsKey(roomPos.pid)) {
				if (this.back(roomPos)) {
					if (null != this.curRound) {
						this.curRound.opCard(request, opPlayer, ZYPK_AnNiu.Not, onPlayerOp);
					}
				}
			}
			break;
		default:
			break;
		}
		request.response();
	}
	
	
	/**
	 * 回退操作
	 * @param roomPos
	 * @return
	 */
	public boolean back (ZYPKRoomPos<?> roomPos) {
		ZYPK_Backups backups = this.backupsMap.get(roomPos.pid);
		if (null == backups)
			return false;
		
		roomPos.setPrivateCards(backups.getPrivateCards());
		roomPos.setOutCards(backups.getOutCards());
		roomPos.setMingBuCards(backups.getMingBuCards());
		roomPos.setBeiShu(backups.getBeiShu());
		roomPos.setYaZhu(backups.getYaZhu());
		roomPos.setoPpai(backups.getoPpai());
		roomPos.setQiPai(backups.isQiPai());
		roomPos.setKanPaiList(backups.getKanPaiList());
		roomPos.setLiPais(backups.getLiPais());
		// 如果是补牌或明牌补牌，则检查 复位
		if(ZYPK_AnNiu.BuPai.equals(backups.getAnNiu()) || ZYPK_AnNiu.BuMingPai.equals(backups.getAnNiu())) {
			Byte cardByte = backups.getCardBype();
			if (null == cardByte)
				return false;
			if (this.setCard == null)
				return false;
			this.setCard.addLeftCard(cardByte);
		}
		return true;
		
	}
	
	
	/**
	 * 赠送筹码
	 * @param request
	 * @param onGive
	 */
	public void onGive(WebSocketRequest request, CZYPK_Give onGive){
		if (null == onGive) {
			request.error(ErrorCode.NotAllow, "onGive not null");
			return; 
		}				
		//获取自己玩家信息
		ZYPKRoomPos<?> roomPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(onGive.pos);
		if (null == roomPos) {
			request.error(ErrorCode.NotAllow, "onGive roomPos not null");
			return;
		}
		
		//获取目标玩家信息
		ZYPKRoomPos<?> targetRoomPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(onGive.targetPos);
		if (null == targetRoomPos) {
			request.error(ErrorCode.NotAllow, "onGive targetRoomPos not null");
			return;
		}
		
		if (onGive.chouMa < 0) {
			request.error(ErrorCode.NotAllow, "onGive onGive.chouMa < 0");
			return;
		}
		
		//扣除自己筹码
		if (roomPos.removeGive(onGive.chouMa)) {
			//赠送目标筹码
			targetRoomPos.getGive(onGive.chouMa);
			this.room.notify2All(SZYPK_Give.make(onGive.roomID, onGive.pos, onGive.chouMa, onGive.targetPos));
			request.response();
		} else {
			request.error(ErrorCode.NotEnough_ChouMa, "NotEnough_ChouMa onGive.chouMa "+roomPos.point);
		}
	}
	
	/**
	 * 通用按钮
	 * @param request 
	 * @param onAnNiu
	 */
	public void onAnNiu(WebSocketRequest request,Op_Player opPlayer,CZYPK_PlayerOp onPlayerOp,ZYPKRoomPos<?> roomPos){
		//检查按钮的操作类型是否正确
		ZYPK_AnNiu anNiu = ZYPK_AnNiu.valueOf(onPlayerOp.anNiuType);
		if (ZYPK_AnNiu.Not.equals(anNiu)) {
			request.error(ErrorCode.NotAllow, "onOpenCard not ZYPK_AnNiu.Not");
			return;
		}

		//检查筹码或倍数 < 0
		if (onPlayerOp.addBet < 0) {
			request.error(ErrorCode.NotAllow, "onPlayerOp.addBet < 0");
			return;
		}
		this.backupsMap.put(roomPos.pid, this.newBackups(roomPos, anNiu,onPlayerOp));
		switch (anNiu) {
		case BuPai://补牌		
			if (!this.buPai(request,roomPos,anNiu)){
				return;
			}
			break;
		case BuMingPai://补明牌
			if (!this.buPai(request,roomPos,anNiu)){
				return;
			}
			break;
		case OutCard://出牌
			if (!this.outCard(request, roomPos, onPlayerOp.cardList)) {
				return;
			}
			break;
		case KanPai://看牌
			roomPos.setoPpai(Op_KanPai.Kan);
			break;
		case MingPai://明牌
			roomPos.setoPpai(Op_KanPai.Ming);
			break;
		case BiPai://比牌
			if (!biPai(request,roomPos,onPlayerOp.comporePos)){
				return;
			}
			break;
		case GenZhu://跟注
			if (!this.yaZhu(request,roomPos,onPlayerOp.addBet,anNiu)){
				return;
			}
			break;
		case YaZhu://压注
			if (!this.yaZhu(request,roomPos,onPlayerOp.addBet,anNiu)){
				return;
			}
			break;
		case QiPai://弃牌
			roomPos.qiPai();
			break;
		case JiaBei://加倍
			roomPos.addJiaBei(onPlayerOp.addBet);
			break;
		case LiPai://理牌
			if (!this.liPai(request,roomPos,onPlayerOp.liPais)) {
				return;
			}
			break;
		default:
			break;
		}
		if (null != this.curRound) {
			this.curRound.opCard(request, opPlayer, anNiu, onPlayerOp);
		}
		request.response();
	}

	/**
	 * 补牌
	 * @param request 请求数据
	 * @param roomPos 玩家信息
	 * @param isMing 是否明牌
	 */
	private boolean buPai (WebSocketRequest request,ZYPKRoomPos<?> roomPos,ZYPK_AnNiu anNiu) {
		Byte cardByte = this.setCard.pop();
		if (null == cardByte) {
			//牌数已经用完。
			request.error(ErrorCode.NotAllow, "onOpenCard buPai null == cardByte");
			return false;
		} else {
			ZYPK_Backups backups = this.backupsMap.get(roomPos.pid);
			if (null != backups) {
				backups.addCardBype(cardByte);
			}
			if (ZYPK_AnNiu.BuMingPai.equals(anNiu)) {
				roomPos.addMingPrivateCard(cardByte);
			} else {
				roomPos.addCard(cardByte);
			}
		}
		return true;
	}
	
	/**
	 * 出牌
	 * @param request
	 * @param roomPos
	 * @param cardList
	 * @return
	 */
	private boolean outCard (WebSocketRequest request,ZYPKRoomPos<?> roomPos,ArrayList<Byte> cardList) {
		if (null == cardList || cardList.size() <= 0) {
			request.error(ErrorCode.NotAllow, "OutCard null == cardList || cardList.size() <= 0");
			return false;
		}
		
		if (!roomPos.deleteCard(cardList)) {
			request.error(ErrorCode.NotAllow, "OutCard error");
			return false;
		}
		return true;
	}
	
	/**
	 * 押注，跟注
	 * @param request
	 * @param roomPos
	 * @param addBet
	 * @param anNiu
	 */
	private boolean yaZhu (WebSocketRequest request,ZYPKRoomPos<?> roomPos,int addBet,ZYPK_AnNiu anNiu) {
		switch (anNiu) {
		case GenZhu:
			//跟注
			roomPos.addJiaZhu(this.yaChouMa);
			return true;
		case YaZhu:
			//押注
			roomPos.addJiaZhu(addBet);
			this.yaChouMa = addBet;
			return true;
		default:
			request.error(ErrorCode.NotAllow, "yaZhu ZYPK_AnNiu anNiu");
			return false;
		}
	}
	
	/**
	 * 比牌
	 * @param request
	 * @param roomPos
	 * @param comporePos
	 */
	private boolean biPai (WebSocketRequest request,ZYPKRoomPos<?> roomPos,int comporePos) {
		//获取玩家信息
		ZYPKRoomPos<?> comporeRoomPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(comporePos);
		if (null == comporeRoomPos) {
			request.error(ErrorCode.NotAllow, "comporeRoomPos not null");
			return false;
		}
		if(comporeRoomPos.getQiPai()) {
			request.error(ErrorCode.NotAllow, "roomPos qiPai {} ",comporeRoomPos.posID);
			return false;
		}
		
		roomPos.addKanPai(comporeRoomPos.posID);
		comporeRoomPos.addKanPai(roomPos.posID);	
		return true;
	}
	
	/**
	 * 玩家理牌操作的检测
	 * 理牌
	 * 1、检查提交的理牌数据是否正确
	 */
	private boolean liPai (WebSocketRequest request,ZYPKRoomPos<?> roomPos,ArrayList<ArrayList<Byte>> liPais) {
		// 检查客户端理牌数据是否存在，理牌大小是否 <= 0
		if (null == liPais || liPais.size() <= 0) {
			request.error(ErrorCode.NotAllow, "roomPos not liPai");
			return false;
		}
		// 检查玩家手牌是否存在
		if (roomPos.getPrivateCards().size() <= 0) {
			request.error(ErrorCode.NotAllow, "PrivateCards <= 0");
			return false;
		}
		
		// 检查玩家手牌数据和理牌数据是否一致
		// 检查的牌数
		int checkNum = 0;
		for (ArrayList<Byte> liPaiList : liPais) {
			for (Byte liPai: liPaiList) {
				if (!roomPos.getPrivateCards().contains(liPai)){
					request.error(ErrorCode.NotAllow, "liPai contains ");
					return false;
				}
				checkNum++;
			}
		}
		// 检查的牌数如果 != 手牌的数量 则返回错误
		if (checkNum != roomPos.getPrivateCards().size()) {
			request.error(ErrorCode.NotAllow, "liPai checkNum");
			return false;
		}
		
		roomPos.setLiPais(liPais);
		return true;	
	}
	
	
	/**
	 * 检查用户是否可以操作
	 * @param pos
	 * @return
	 */
	private boolean isOp (WebSocketRequest request,int pos) {
		if (null == this.curRound) {
			request.error(ErrorCode.NotAllow,"null == this.curRound");
			return false;
		}
		if (this.room.isLunLiu()) {
			if (pos != this.curRound.getOpPos()) {
				System.out.println("pos : "+pos +",this.curRound.getOpPos() : "+this.curRound.getOpPos());
				request.error(ErrorCode.NotAllow,"pos != this.curRound.getOpPos()");
				return false;
			}
			return true;
		} else {
			return true;
		}
	}
	
	
	/**
	 * 下一个位置
	 * @param opPos 位置
	 * @param isQiPai 是否弃牌
	 * @return
	 */
	public int nextOpPos (int opPos,boolean isQiPai) {
		int nextOpPos = 0;
		ZYPKRoomPos<?> zypkPos= null;
		for (int i = opPos ;i < this.room.getPlayerNum() ; i++) {
			nextOpPos = (i + 1) % this.room.getPlayerNum();
			if (this.getPlayerList(false).get(nextOpPos)) {
				if (isQiPai) {
					zypkPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(nextOpPos);
					if (zypkPos.getQiPai()) continue;
				}
				return nextOpPos;
			}
		}
		return nextOpPos;
	}

	
	/**
	 * 新建备份空间
	 * @param roomPos
	 * @return
	 */
	public ZYPK_Backups newBackups (ZYPKRoomPos<?> roomPos,ZYPK_AnNiu anNiu,CZYPK_PlayerOp onPlayerOp) {
		if (null == roomPos) 
			return null;
		ZYPK_Backups backups = new ZYPK_Backups();
		backups.setAnNiu(anNiu);
		backups.setBeiShu(roomPos.getBeiShu());
		backups.setKanPaiList(roomPos.getKanPaiList());
		backups.setMingBuCards(roomPos.getMingBuCards());
		backups.setoPpai(roomPos.getoPpai());
		backups.setOutCards(roomPos.getOutCards());
		backups.setPrivateCards(roomPos.getPrivateCards());
		backups.setQiPai(roomPos.isQiPai());
		backups.setYaZhu(roomPos.getYaZhu());
		backups.setComporePos(onPlayerOp.comporePos);
		backups.setAddBet(onPlayerOp.addBet, this.yaChouMa);
		backups.setLiPais(roomPos.getLiPais());	
		return backups;
	}


	/**
	 * 获取押注筹码
	 * @return
	 */
	public int getYaChouMa() {
		return yaChouMa;
	}
	
	/**
	 * 获取 备份数据
	 * @param pid
	 * @return
	 */
	public ZYPK_Backups getBackups (long pid) {
		ZYPK_Backups backups = this.backupsMap.get(pid);	
		if (null == backups)
			return null;
		return backups;
	}
	
	
	
	/**
	 * 是否使用玩家观看列表
	 * @param isWatchPlayer T:可旁观玩家列表，F:实际游戏玩家列表
	 * @return
	 */
	public ArrayList<Boolean> getPlayerList (boolean isWatchPlayer) {
		if (isWatchPlayer) {
			return this.playerWatchList;
		} else {
			return this.playerList;
		}	
	}
	
	/**
	 * 设置观看玩家
	 * @param pos
	 */
	public void setPlayerWatch(int pos) {
		if (this.playerWatchList.size() <= 0) {
			return;
		}
		this.playerWatchList.set(pos,true);
	}
	
	
	/**
	 * 设置观看玩家
	 * @param pos
	 */
	public void cleanPlayerWatch(int pos) {
		if (this.playerWatchList.size() <= 0) {
			return;
		}
		this.playerWatchList.set(pos,false);
	}

	
}
