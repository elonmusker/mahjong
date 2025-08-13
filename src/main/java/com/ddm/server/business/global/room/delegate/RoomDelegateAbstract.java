package com.ddm.server.business.global.room.delegate;

import BaseThread.BaseMutexInstance;
import com.ddm.common.cenum.CEnum.*;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.RefererEnum.RefererListState;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.RoomHXSDKChatInfo;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.arena.ArenaRoomCfg;
import com.ddm.common.proto.c2s.iclass.S1102_EnterRoom;
import com.ddm.common.proto.c2s.iclass.SBase_GetRoomInfo;
import com.ddm.common.proto.c2s.iclass.SBase_LostConnect;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequestDelegate;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.rank.RankMgr;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.Robot;
import com.ddm.server.business.player.Robot.RobotMgr;
import com.ddm.server.business.player.feature.PlayerHelpRoom;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.database.game.bo.GameRoomBO;
import com.ddm.server.core.database.game.bo.RefererReceiveListBO;
import com.ddm.server.core.network.proto.ChatMessage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/*
 * 房间接口
 * @author zaf
 * **/
public abstract class RoomDelegateAbstract<T> {
	private List<ChatMessage> ChatList = new ArrayList<>();//游戏房间里面的聊天记录
	protected String roomKey = ""; // 房间key
	protected long ownerID = 0;// 创建者
	protected BaseRoomConfigure bRoomConfigure;//游戏的公共配置
	protected int curSetID = 0; // 当前局数
	protected final BaseMutexInstance _lock = new BaseMutexInstance();
	protected DissolveRoom m_dissolveRoom = null;//解散房间管理
	protected GameRoomBO 	m_GameRoomBO;//游戏房间数据库
	public long helpRoomPid = 0L;//（代） 房主，拥有开始游戏权限
	protected 		int 		m_createSec = 0;// 创建时间
	protected RoomHXSDKChatInfo m_HXSDKChatInfo = new RoomHXSDKChatInfo();
	public Trusteeship m_trusteeship = null;//游戏托管管理
	protected 	long 		m_startMS = 0;
	protected 	int 		m_InitTime = 5000;
	protected RoomPosMgrDelegateAbstract<?> m_posMgr = null;
	protected RoomState m_roomState = RoomState.Init; // 房间状态
	protected final int m_RoomLifeTime = 3 * 3600; // 房间开始后生存时间，过期自动解散 有效期3小时
	protected final int m_RoomSurvivalTime = 1 * 3600; // 房间生存时间，过期自动解散 有效期1小时
	protected final int m_RoomCloseTime = 60; // 房间结束存在时间 60s
	protected 	int 		m_endSec = 0;// 结算时间
	protected final static int ArenaContinueTime = 15; //比赛场继续游戏
	protected int m_arenaSec = 0; 
	/**
	 * 获取聊天记录
	 * @return
	 */
	public List<ChatMessage> getChatList() {
		return ChatList;
	}

	/**
	 * 设置聊天记录
	 * @param chatList
	 */
	public void setChatList(List<ChatMessage> chatList) {
		ChatList = chatList;
	}

	/**
	 * 添加代开房
	 */
	public void addHelpRoom () {
		if (this.bRoomConfigure.getCreateType() == CreateType.HELP.value()) {
			Player player = PlayerMgr.getInstance().getPlayer(this.ownerID);
			if (null == player) {
				CommLogD.error("addHelpRoom null == player");
				return;
			}
			player.getFeature(PlayerHelpRoom.class).addHelpRoomList(this);
		}
	}
	
	/**
	 * 设置代开房  通知开房的玩家
	 */
	public void setHelpRoom() {
		if (this.bRoomConfigure.getCreateType() == CreateType.HELP.value()) {
			Player player = PlayerMgr.getInstance().getPlayer(this.ownerID);
			if (null == player) {
				CommLogD.error("setHelpRoom null == player");
				return;
			}
			player.getFeature(PlayerHelpRoom.class).setHelpRoomItemPlayer(this);
		}
	}
	
	/**
	 * 移除该房间代开记录
	 */
	public void removeHelpRoom() {
		if (this.bRoomConfigure.getCreateType() == CreateType.HELP.value()) {
			Player player = PlayerMgr.getInstance().getPlayer(this.ownerID);
			if (null == player) {
				CommLogD.error("removeHelpRoom null == player");
				return;
			}
			player.getFeature(PlayerHelpRoom.class).removeHelpRoomItem(this.m_GameRoomBO);
		}
	}

	
	/**
	 * 加入代开房房间
	 */
	public void joinHelpRoom (RoomPosDelegateAbstract<?> pos) {
		//检查是否代开房的房间
		if (this.getRoomConfigure().getCreateType() != CreateType.NORMAL.value()) {
			//改变一下玩家状态
			this.setHelpRoom();
			//如果房间控制者ID == 0 ，获取第0位 用户列表
			if (this.helpRoomPid == 0L) {
				this.helpRoomPid = pos.pid;
				pos.setReady(true);
			}
		}
	}
	
	/**
	 * 踢出或离开代开房房间
	 * @param pid
	 */
	public long exitHelpRoom (long pid) {
		// 检查是否代开房的房间
		if (this.getRoomConfigure().getCreateType() != CreateType.NORMAL.value()) {
			// 代开房控制者ID
 			if (this.helpRoomPid == pid) {
				List<Long> pids =this.getPosMgr().getAllPlayer();
				if (pids.size() <= 1) {
					this.helpRoomPid = 0L;
					return 0L;
				} else {
					pids.remove(pid);
					this.helpRoomPid = pids.get(0);
					RoomPosDelegateAbstract<?> rAbstract = this.getPosMgr().getPosByPid(this.helpRoomPid);
					rAbstract.setReady(true);
					return this.helpRoomPid;
				}
			}
		}
		return 0L;
	}
	
	
	
	/**
	 * 练习场
	 */
	protected void goldReady(RoomPosDelegateAbstract<?> pos) {
		if (this.getPrizeType() == PrizeType.Gold) {
			// 设置用户准备
			pos.setReady(true);
			// 记录所有用户准备后的时间
			if (getPosMgr().isAllReady()) {
				this.m_startMS = CommTime.nowMS();
			}
		}
	}

	/**
	 * 练习场，发牌等待。
	 */
	public boolean isGoldCard() {
		if (this.getPrizeType() == PrizeType.Gold) {
			// 判断等待时间
			if (CommTime.nowMS() <= this.m_startMS + m_InitTime) {
				return false;
			}
		}
		return true;
	}

	/**
	 * 练习场，全部准备后开始游戏
	 */
	public void goldAllReay() {
		if (this.getPrizeType() == PrizeType.Gold) {
			// 如果所有用户都准备了
			if (getPosMgr().isAllReady()) {
				WebSocketRequestDelegate request = new WebSocketRequestDelegate();
				if (this.m_roomState != RoomState.Init) {
					request.error(ErrorCode.NotAllow, "m_roomState:" + this.m_roomState);
					return;
				}
				// 切换状态
				this.m_roomState = RoomState.Playing;
				startGameBase(request, ownerID, getPosMgr());
				request.response();
			}
		}
	}
	public boolean enterRoom( long pid, int posID) {
		return this.enterRoom(pid,posID,0);
	}
	/**
	 * 主动进入房间
	 * 
	 * @param pid
	 *            用户ID
	 * @return
	 */
	public boolean enterRoom( long pid, int posID,int initPoint) {
		boolean ret = true;
		lock();
		do {
			//加入房间的其他条件 条件不满足不进入
			if (!this.enterRoomOtherCondition(pid)) {
				ret = false;
				break;
			}
			RoomPosDelegateAbstract<?> posPre = this.m_posMgr.getPosByPid(pid);
			//检查玩家是否已在房间
			if (null != posPre){
				ret = false;
				break;
			}

			RoomPosDelegateAbstract<?> pos;
			//检查位置是否正确
			if (posID >= 0) {
				//获取位置的玩家信息
				pos = this.m_posMgr.getPos(posID);
				//检查位置是否有玩家
				if (pos.pid != 0) {
					ret = false;
					break;
				}
			} else {
				pos = this.m_posMgr.getEmptyPos();
				//检查是否有空位
				if (null == pos) {
					ret = false;
					break;
				}
			}
			//进入座位。
			pos.seat(pid,initPoint);
			//检查玩家是否机器人。
			if (pid < RobotMgr.getInstance().limitID && pid != 0) {
				Robot rb = RobotMgr.getInstance().getRobot((int) pid);
				//机器人是否存在
				if (null != rb) {
					//进入练习场
					goldReady(pos);
				}

			} else {
				Player player = PlayerMgr.getInstance().getPlayer(pid);
				//获取玩家信息
				if (null != player) {
					//设置玩家当前游戏
					player.setCurrentGameType(getGameType().value());
					//正式进入房间
					player.getFeature(PlayerRoom.class).onEnterRoom(getRoomID());
					//进入练习场
					goldReady(pos);
					//加入代开房房间
					this.joinHelpRoom(pos);
				}
			}

		} while (false);
		unlock();
		return ret;
	}

	/**
	 * 加入房间的其他条件 条件不满足不进入
	 * */
	public boolean enterRoomOtherCondition(long pid){
		if (m_roomState != RoomState.Init) {
			return false;
		}
		return true;
	}

	
	/**
	 * 开始游戏的其他条件 条件不满足不进入
	 * */
	public boolean startGameOtherCondition(WebSocketRequest request, long pid) {
		// 判断是否都已经准备
		if (!this.m_posMgr.isAllReady()) {
			request.error(ErrorCode.NotAllow, "not all pos ready:");
			return false;
		}
		return true;
	}
	

	/**
	 * 代开房第一个玩家开始
	 * @param request
	 * @param pid
	 * @param posMgr
	 */
	public boolean helpRoomStartGame (WebSocketRequest request, long pid,RoomPosMgrDelegateAbstract<?> posMgr) {
		//检查是否有房间控制者
		if (this.helpRoomPid <= 0L) {
			request.error(ErrorCode.NotAllow, "this.helpRoomPid <= 0L:" + helpRoomPid);
			return false;
		}
		//如果玩家ID != 房间控制者
		if (pid != this.helpRoomPid) {
			request.error(ErrorCode.NotAllow, "not room helpRoomPid:" + helpRoomPid);
			return false;
		}
		// 如果房间状态不是初始状态
		if (this.getState() != RoomState.Init) {
			request.error(ErrorCode.NotAllow, "roomState:" + this.getState());
			return false;
		}
		// 判断是否都已经准备
		if (!this.startGameOtherCondition(request, pid)) {
			return false;
		}

		return true;

	}

	
	
	/**
	 * 开始游戏
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 */
	public void startGame(WebSocketRequest request, long pid) {
		do {
			lock();
			// 检查创建类型 != 正常状态
			if (CreateType.NORMAL.value() != getRoomConfigure().getCreateType()) {
				//代开房第一个玩家开始
				if (!this.helpRoomStartGame(request,pid,this.m_posMgr)) {
					break;
				}
			} else {
				//玩家不是房主
				if (pid != this.ownerID) {
					request.error(ErrorCode.NotAllow, "not room ownner:" + this.ownerID);
					break;
				}
				//检查房间状态
				if (this.getState() != RoomState.Init) {
					request.error(ErrorCode.NotAllow, "m_roomState:" + this.getState());
					break;
				}
				// 判断是否都已经准备
				if (!this.startGameOtherCondition(request, pid)) {
					break;
				}
			}
			ClubMgr.getInstance().createNewSetRoom(this.bRoomConfigure.getClubID(), this.bRoomConfigure.getGameIndex());
			// 切换状态
			this.m_roomState = RoomState.Playing;
			//开始游戏
			this.startGameBase(request, pid, m_posMgr);
			//设置代开房 通知开房的玩家
			this.setHelpRoom();
			request.response();
			break;
		} while (false);

		unlock();
	}

	/*
	 * 主动离开房间的其他条件 条件不满足不退出
	 * */
	public boolean exitRoomOtherCondition(WebSocketRequest request, long pid, int posIndex){
		// 游戏已经开始，不能自由离开
		if (this.m_roomState != RoomState.Init) {
			request.error(ErrorCode.ExitROOM_ERROR, "curState:" + this.m_roomState);
			return false;
		}
		return true;
	}

	/**
	 * 主动离开房间
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 * @param posIndex
	 *            位置
	 * @return
	 */
	
	public boolean exitRoom(WebSocketRequest request, long pid, int posIndex) {
		lock();
		boolean flag = false;
		do {
			// 游戏已经开始，不能自由离开
			if (!this.exitRoomOtherCondition(request, pid, posIndex)) {
				break;
			}
			
			if (this.getRoomConfigure().getCreateType() == CreateType.NORMAL.value()) {
				// 房主不能离开
				if (this.ownerID == pid) {
					if (ownerExitRoom(pid)) {
						request.response();
						break;
					} else if (this.getPrizeType() != PrizeType.Gold) {
						request.error(ErrorCode.ExitROOM_ERROR, "you are ownner:");
						break;
					}
					request.error(ErrorCode.ExitROOM_ERROR, "owner Exit Room Error Pid : " + pid);
					break;
				}
			}

			RoomPosDelegateAbstract<?> pos = this.m_posMgr.getPos(posIndex);
			if (null == pos) {
				request.error(ErrorCode.ExitROOM_ERROR, "err posIndex:" + posIndex);
				break;
			}

			if (pid != pos.pid) {
				request.error(ErrorCode.ExitROOM_ERROR, "posPID:" + pos.pid);
				break;
			}
			//中途加入没有玩过游戏的返回房卡
			this.giveBackOnMidWay();
			//代开房离开房间检查
			long oID =  this.exitHelpRoom(pos.pid);
			flag = pos.leave(false,oID);
			// 改变一下玩家状态
			this.setHelpRoom();
		} while (false);

		unlock();
		return flag;
	}

	/**
	 * 中途加入的有没有玩游戏的退房卡
	 */
	public void giveBackOnMidWay() {
		
	}
	
	/**
	 * 金币场-房主离开设置
	 */
	public boolean ownerExitRoom(long pid) {
		if (this.getPrizeType() != PrizeType.Gold)
			return false;
		// 判断离开的人是否房主
		if (this.ownerID != pid)
			return false;
		// 是房主，判断房间还有多少人.
		int size = getPosMgr().getAllPlayerGold().size();
		// 如果房间人数，大于 1 房主退出，并且下家做房住
		if (size > 1) {
			for (Long pids : getPosMgr().getAllPlayerGold()) {
				if (this.ownerID == pids) {
					if (!isLeave(pids))
						continue;
				}
				m_GameRoomBO.saveOwnner(pids);
				this.ownerID = pids;
				// 是否离开房间
				break;
			}
		} else {
			// 是否离开房间
			if (!isLeave(this.ownerID))
				return false;
			this.endRoom();

		}
		return true;
	}

	/**
	 * 掉线
	 * **/
	public void  lostConnect(long pid, boolean isLostConnect) {
		RoomPosDelegateAbstract<?> pos = this.getPosMgr().getPosByPid(pid);
		if (pos != null) {
			this.m_trusteeship.timerTrusteeship( pid, isLostConnect);
			pos.isLostConnect = isLostConnect;
			CommLogD.info("SBase_LostConnect {},pid {}", isLostConnect, pid);
			
			for (int i = 0;i< getPlayerNum();i++) {
				 if (m_posMgr.getPos(i).pid == pid)
					 continue;
				this.notify2Pos(i, SBase_LostConnect.make(this.getRoomID(), pid, isLostConnect, this.getGameType()));
			}
		}
	}
	
	
	
	/**
	 * 是否离开房间
	 * 
	 * @param pid
	 * @return
	 */
	private boolean isLeave(long pid) {
		RoomPosDelegateAbstract<?> pos = this.getPosMgr().getPosByPid(pid);
		if (null == pos)
			return false;
		if (pid != pos.pid)
			return false;
		pos.leave(false,0L);
		return true;
	}

	/**
	 * 房间结束 结算界面
	 */
	public void endRoom() {
		CommLogD.info("endRoom:{}", getRoomID());
		if (this.m_roomState == RoomState.End)
			return;
		if (this.m_roomState == RoomState.Playing) {
			calcEnd();
		}
		this.m_roomState = RoomState.End;

		setEndRoom();
		if(this.getHistorySet() > 0) this.getPosMgr().onWinnerPay(false);
		// 房间管理注销
		this.forceCloseRoom();
	}
	
	/**
	 * 强制关闭房间
	 */
	public void forceCloseRoom() {
		// 房间管理注销
		RoomMgr.getInstance().removeRoom(this.getRoomID(), this.getPrizeType(),this.getCreateType());
		this.m_trusteeship.setTrusteeshipState(TrusteeshipState.End);
		this.m_trusteeship.cancelTimer();
		// 用户身上注销
		List<Long> allPlayer = getPosMgr().getAllPlayer();
		this.m_posMgr.onClose(allPlayer);
//		this.removeHelpRoom();
	}
	
	public void arenaEndRoom () {
		if (this.m_roomState == RoomState.End){
			RoomMgr.getInstance().getArenaRoomPoint(this);
		}
	}

	/**
	 * 推广领取列表
	 */
	public void refererReceiveList() {
		if (getCurSetID() < 3)
			return;
		HashMap<String, Object> conditions = null;
		RefererReceiveListBO rListBO = null;
		for (RoomPosDelegateAbstract<?> pos : getPosMgr().posList) {
			conditions = new HashMap<String, Object>();
			conditions.put("pid", pos.pid);
			conditions.put("receive", RefererListState.MustNot.value());
			rListBO = BM.getBM(RefererReceiveListBO.class).findOne(conditions);
			if (rListBO == null)
				continue;
			RankMgr.getInstance().addRefererRank(rListBO);
			int count = rListBO.getCompleteCount() + 1;
			if (count == 4)
				rListBO.setReceive(RefererListState.Allow.value());
			rListBO.setCompleteCount(count);
			rListBO.saveAll();
		}
	}

	
	/**
	 * 比赛场-继续游戏
	 */
	protected void arenaContinue (int curSec) {
		if(PrizeType.Gold.equals(getPrizeType()) && CreateType.ARENA.value() == getCreateType().value()) {
			if (curSec - this.m_arenaSec  >= ArenaContinueTime) {
				// 比赛场-继续游戏
				this.m_trusteeship.arenaContinue();
			}
		}
	}
	
	/**
	 * 所有人的初始积分
	 */
	protected void initAllPoint () {
		for (RoomPosDelegateAbstract<?> roomPos:this.getPosMgr().posList) {
			if (null == roomPos)
				continue;
			roomPos.point = this.bRoomConfigure.getInitPoint();
		}
	}
	
	/**
	 * 开始游戏
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 */
	public abstract void startGameBase(WebSocketRequest request, long pid, RoomPosMgrDelegateAbstract<?> m_posMgr2);
	/**
	 * 房间ID
	 * */
	public abstract long getRoomID();
	
	/**
	 * 房间状态
	 */
	public RoomState getState() {
		return m_roomState;
	}
	
	/**
	 * 启动定时器
	 */
	public abstract void startTrusteeShipTime();
	
	/**
	 * 设置定时器时间
	 * @return
	 */
	public abstract int getTimerTime();
	
	/**
	 * 玩家取消托管
	 */
	public abstract void cancelTrusteeship(RoomPosDelegateAbstract<?> pos);

	/**
	 * 房间托管设置
	 */
	public abstract void roomTrusteeship(int pos);

	/**
	 * 机器人处理
	 */
	public abstract void RobotDeal(int pos);
	
	/**
	 * 获取托管循环时间
	 * */
	public abstract long getTrusteeshipUpdateTime();
	
	
	/**
	 * 创建初始化房间
	 * @param ownerID
	 * @param key
	 * @param cfg
	 */
	public abstract void createInit(long ownerID, String key);
	
	
	/**
	 * 解散房间
	 */
	public abstract void doDissolveRoom();
	
	/**
	 * 继续游戏
	 * @param request
	 * @param pid   用户ID
	 */
	public abstract void continueGame(WebSocketRequest request, long pid) ;
	
	
	/**
	 * 解散房间同意
	 * @param request
	 * @param pid 用户ID
	 */
	public abstract void dissolveRoomAgree(WebSocketRequest request, long pid);
	
	
	/**
	 * 解散房间拒绝
	 * @param request
	 * @param pid 用户ID
	 */
	public abstract void dissolveRoomRefuse(WebSocketRequest request, long pid);
	
	/**
	 * 踢出房间
	 * @param request
	 * @param pid 用户ID
	 * @param posIndex 位置
	 */
	public abstract void kickOut(WebSocketRequest request, long pid, int posIndex);
	
	/**
	 * 初始化房间
	 */
	public void  initRoomInfo(long ownerID, String key, BaseRoomConfigure bRoomConfigure, int posID){
		_lock.reduceMutexLevel();
		setOwnerID(ownerID);
		this.bRoomConfigure = bRoomConfigure;
		this.roomKey = key;
	}
	/**
	 * 进入房间
	 * */
//	public  abstract boolean  enterRoom( long pid, int posID);
	
	/**
	 * 进入房间的信息
	 * */
	public abstract S1102_EnterRoom getEnterRoomInfo();

	
	/**
	 * 解散房间
	 * @param request
	 * @param pid 用户ID
	 */
	public abstract boolean dissolveRoom(WebSocketRequest request, long pid);
	
		
	/**
	 *获取位置管理器   沿用原来的
	 * **/
	public RoomPosMgrDelegateAbstract<?> getPosMgr() {
		return this.m_posMgr;
	}
	
	/**
	 * 获取历史局数
	 */
	public abstract int getHistorySet();
	
	/**
	 * 通知所有人
	 */
	public abstract void notify2All(BaseSendMsg msg);

	/**
	 * 通知指定位置的人
	 */
	public abstract void notify2Pos(int pos, BaseSendMsg msg);
	
	/**
	 * 获取所有显示信息
	 */
	public abstract T getAllDisplayInfo(long pid);
	
	/**
	 * 房间托管
	 */
	public abstract void opRoomTrusteeship(WebSocketRequest request, long pid, boolean trusteeship);
	
	/**
	 * 房间语音
	 * @param request
	 * @param pid    用户ID
	 * @param url    语音地址
	 */
	public abstract void opRoomVoice(WebSocketRequest request, long pid, String url);
	

	
	/**
	 * 玩家准备
	 * @param request
	 * @param isReady     是否准备
	 * @param pid 用户ID
	 * @param posIndex  位置
	 */
	public abstract void playerReady(WebSocketRequest request, boolean isReady, long pid, int posIndex);
	
	/**
	 * 
	 * 通知玩家获取定位
	 */
	public abstract void opRoomGetLoaction(WebSocketRequest request, long pid, double Latitude, double Longitude);
	
	/**
	 * 获取记录
	 */
	public abstract T getRecord();
	
	
	/**
	 * 设置当前局
	 */
	public abstract void setCurSet(T curSet);

	/**
	 * 获取当前局数
	 */
	public abstract T getCurSet();
	
	
	/**
	 * 设置结束房间
	 */
	public abstract void setEndRoom();

	/**
	 * 结算
	 */
	public abstract void calcEnd();
	
	/**
	 * 洗牌
	 * */
	public abstract boolean onXiPai(long pid);
	
	
	public void initBaseRoomConfigure(BaseRoomConfigure bRoomConfigure) {
		if (this.bRoomConfigure == null) {
			this.bRoomConfigure = bRoomConfigure;
		}
	}
	
	
	/**
	 *  获取当前局数
	 * @return this.curSetID
	 */
	public int getCurSetID() {
		return this.curSetID;
	}
	
	/**
	 * 房间key
	 */
	public String getRoomKey(){
		return this.roomKey;
	}
	
	/**
	 * 房间创建者
	 */
	public  long getOwnerID(){
		return this.ownerID;
	}
	
	
	/**
	 * 设置房间创建者
	 * @param ownerID
	 */
	public void setOwnerID(long ownerID){
		this.ownerID = ownerID;
	}
	
	/**
	 * 锁
	 */
	public void lock() {
		_lock.lock();
	}

	/**
	 * 解锁
	 */
	public void unlock() {
		_lock.unlock();
	}
	
	/**
	 * 获取房间人数
	 */
	public int getPlayerNum() {
		return this.bRoomConfigure.getPlayerNum();
	}
	
	/**
	 * 设置房间人数
	 * 
	 * @return
	 */
	public void setPlayerNum(int playerNum) {
		this.bRoomConfigure.setPlayerNum(playerNum);
	}
	
	/**
	 * 消耗类型
	 * @return
	 */
	public PrizeType getPrizeType() {
		return this.bRoomConfigure.getPrizeType();
	}
	
	/**
	 * 创建类型
	 * @return
	 */
	public CreateType getCreateType() {
		return CreateType.valueOf(this.bRoomConfigure.getCreateType());
	}
	
	/**
	 * 获取房卡付费类型
	 */
	public int getPaymentRoomCardType() {
		return this.bRoomConfigure.getPaymentRoomCardType();
	}

	/**
	 * 获取房间局数
	 */
	public int getCount() {
		return this.bRoomConfigure.getSetCount();
	}
	
	/**
	 * 游戏分支
	 * @return
	 */
	public int getSign() {
		return this.bRoomConfigure.getSign();
	}
	
	/**
	 * 游戏类型
	 * @return
	 */
	public GameType getGameType() {
		return this.bRoomConfigure.getGameType();
	}
	
	/**
	 * 房间低分
	 * @return
	 */
	public abstract int getBaseMark();
	
	
	/**
	 * 房间最低分数
	 * @return
	 */
	public abstract int getMinGold();
	
	/**
	 * 房间最高分数
	 * @return
	 */
	public abstract int getMaxGold();

	/**
	 * 游戏选项 创建房间
	 * @return
	 */
	public ItemFlow getItemFlow(){
		return this.bRoomConfigure.getItemFlow();
	}

	/**
	 * 获取房间解散管理
	 * @return m_dissolveRoom
	 */
	public DissolveRoom getDissolveRoom() {
		return m_dissolveRoom;
	}
		
	/**
	 * 获取房间的数据库数据
	 * @return
	 */
	public GameRoomBO getGameRoomBo() {
		return m_GameRoomBO;
	}
	
	/**
	 * 游戏类型，扑克或麻将
	 * @return
	 */
	public ClassType getClassType() {
		return this.bRoomConfigure.getClassType();
	}

	/**
	 * 获取房间的公共配置
	 * @return bRoomConfigure
	 */
	public BaseRoomConfigure getRoomConfigure() {
		return bRoomConfigure;
	}

	/**
	 * 获取环信语音信息
	 * @return m_HXSDKChatInfo
	 */
	public RoomHXSDKChatInfo getHXSDKChatInfo() {
		return m_HXSDKChatInfo;
	}

	/**
	 * 设置环信语音信息
	 * @param m_HXSDKChatInfo 要设置的 m_HXSDKChatInfo
	 */
	public void setHXSDKChatInfo(RoomHXSDKChatInfo m_HXSDKChatInfo) {
		this.m_HXSDKChatInfo = m_HXSDKChatInfo;
	}
	
		
	/**
	 * 房间公共结算
	 * @return
	 */
	public abstract Object getRoomEndResult();
	
	/**
	 * 获取控制着
	 * */
	public long getControllerID(){
		long ownerID = 0;
		//检查创建房间的类型，如果不是正常情况
		if (this.getRoomConfigure().getCreateType() != CreateType.NORMAL.value()) {
			//设置当前房间的控制者
			ownerID = this.helpRoomPid;
		} else {
			//如果是正常情况，房主作为控制者
			ownerID = this.getPosMgr().getPos(0).pid;
		}
		return ownerID;
	}
	
	/**
	 * 在获取房间信息时获取俱乐部创建者
	 * */
	public long getOwnerIDOnGetRoomInfo(){
		long ownerID = 0;
		//如果是 俱乐部
		if (this.getRoomConfigure().getCreateType() == CreateType.CLUB.value()) {
			//没有房间控制者
			ownerID = 0;
		} else {
			//否则房主
			ownerID = this.ownerID;
		}
		return ownerID;
	}
	
	/**
	 * 获取创建游戏时间
	 * @return
	 */
	public int getCreateSec() {
		return m_createSec;
	}

	/**
	 * 设置创建游戏时间
	 * @param createSec
	 */
	public void setCreateSec(int createSec) {
		this.m_createSec = createSec;
	}
	
	/**
	 * 获取俱乐部ID
	 * @return clubID 
	 * */
	public long getClubID(){
		return bRoomConfigure.getClubID();
	}
	
	/**
	 * 获取比赛场ID
	 * @return
	 */
	public long getArenaID() {
		return bRoomConfigure.getArenaID();
	}

	/**
	 * 获取比赛场房间配置
	 * @return
	 */
	public ArenaRoomCfg getArenaRoomCfg () {
		ArenaRoomCfg aRoomCfg = bRoomConfigure.getaRoomCfg();
		if (null != aRoomCfg) {
			return aRoomCfg;
		} else {
			return new ArenaRoomCfg();
		}
	}
	
	/**
	 * 设置房间公用的信息
	 * */
	public void getBaseRoomInfo(SBase_GetRoomInfo roomInfo) {
		roomInfo.roomID = this.getRoomID(); // ID
		roomInfo.key = this.getRoomKey(); // ID
		roomInfo.createSec = this.getCreateSec(); // 创建时间
		roomInfo.prizeType = getPrizeType();
		roomInfo.state = this.getState(); // 状态
		roomInfo.setID = this.curSetID; // 进行到第几个局了
		roomInfo.ownerID = getPosMgr().getPos(0).pid; // 进行到第几个局了
		roomInfo.createID = this.getOwnerIDOnGetRoomInfo();
		roomInfo.posList = getPosMgr().getNotify_PosList(); // 玩家信息
		roomInfo.createType = bRoomConfigure.getCreateType();
		roomInfo.aRoomCfg =  this.getArenaRoomCfg();
		if (null != m_dissolveRoom) {
			roomInfo.dissolve = m_dissolveRoom.getNotify();
		} else {
			roomInfo.dissolve = new Room_Dissolve();
		}
		
		roomInfo.chatInfo = this.getHXSDKChatInfo();
	}
	
	/**
	 * 清空房间结束
	 */
	public abstract void cleanEndRoom();
}
