package com.ddm.server.business.global.room.base;

import BaseTask.SyncTask.SyncTask;
import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.PaymentRoomCardType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.iclass.*;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomPosMgr;
import com.ddm.server.business.global.room.delegate.DissolveRoom;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.Trusteeship;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerHelpRoom;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.database.game.bo.GameRoomBO;

import java.util.ArrayList;
import java.util.List;

/**
 * 麻将使用
 * @author Administrator
 *
 * @param <T>
 */
public abstract class BaseRoom<T> extends RoomDelegateAbstract<T> {
	private int dPos = 0; // 庄位 逆时针排序
	public boolean isPublic = true; // 明牌
	public List<List<Integer>> forceCardTypeList = new ArrayList<>(); // 强制庄家发牌
	protected ArrayList<Long>  m_XiPaiPidList = new ArrayList<Long>(); //洗牌pid 大于0标识洗牌玩家pid
	
	/**
	 * 初始化房间
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public void initRoomInfo(long ownerID, String key, BaseRoomConfigure bRoomConfigure, int posID) {
		super.initRoomInfo(ownerID, key, bRoomConfigure, posID);
		m_GameRoomBO = new GameRoomBO();
		
		m_GameRoomBO.setClubID(bRoomConfigure.getClubID());
		m_GameRoomBO.setOwnner(getOwnerID());
		m_GameRoomBO.setGameType(bRoomConfigure.getGameType().value());
		m_GameRoomBO.setRoomType(bRoomConfigure.getPrizeType().value());
		m_GameRoomBO.setRoomKey(key);
		m_GameRoomBO.setCreateType(bRoomConfigure.getCreateType());
		
		createInit(ownerID, key);
		
		this.m_posMgr = new RoomPosMgr(this);
		//如果不是代开发。
		if (bRoomConfigure.getCreateType() == CreateType.ARENA.value())  {
		
		} else if (bRoomConfigure.getCreateType() != CreateType.HELP.value()) {
			// 房主自动进入房间
			this.enterRoom(ownerID, posID,0);
			// 房主自动ready
			this.m_posMgr.getPos(0).setReady(true);
		} else {
			//代开发
			//添加代开房。
			this.addHelpRoom();
		}
		//实例化托管类
		this.m_trusteeship = new Trusteeship(this);
		// 检查超时托管
		this.m_trusteeship.checkOvertimeAmbient(bRoomConfigure.getGameType(), bRoomConfigure.getPrizeType());

		for (int i = 0; i < this.getPlayerNum(); i++) {
			forceCardTypeList.add(new ArrayList<>());
		}
		
		this.startTimer(getTimerTime());
		
	}

	// 开启定时器
	public void startTimer(long timer) {
		SyncTaskManager.task(new SyncTask() {
			@Override
			public void run() {
				boolean end = update();
				if (!end) {
					SyncTaskManager.task(this, getTimerTime());
				} else {
					arenaEndRoom();
				}
			}
		}, 0);
	}



	// 每200ms更新1次
	public synchronized boolean update() {
		lock();

		boolean isClosed = false;
		int curSec = CommTime.nowSecond();

		// 检测房间是否过期
		switch (this.m_roomState) {
		case Init:
			// 房间超时
			if (curSec - this.getCreateSec() >= m_RoomSurvivalTime) {
				doDissolveRoom(false);
			}

			// 练习场，发牌等待。
			if (!isGoldCard())
				break;
			// 练习场，所有用户准备后，开始游戏
			goldAllReay();

			break;
		case Playing:
			// 正在解散中
			if (null != this.m_dissolveRoom) {

				// 设置托管状态，发起解散
				this.m_trusteeship.setTrusteeshipState(TrusteeshipState.Dissolve);
				boolean needDissolve = this.m_dissolveRoom.isDelay(curSec) || this.m_dissolveRoom.isAllAgree();
				if (needDissolve) {
					this.m_trusteeship.setTrusteeshipState(TrusteeshipState.Wait);
					doDissolveRoom(false);
					break;
				}
			}
			// 第一局
			if (null == this.getCurSet()) {
				this.startNewSet();
				break;
			}
			// 检查用户超时
			getPosMgr().checkOverTime(this.m_trusteeship.getServerTrusteeshipTime());

			// 当前局
			boolean isSetClosed = this.getCurSetUpdate(curSec);
			if (isSetClosed) {
				// 添加历史局
				addHistorySet();

				// room超时，不进行下一局
				if (curSec - this.getCreateSec() >= m_RoomLifeTime) {
					this.endRoom();
					break;
				}
				// 房间满局
				if (this.getCurSetID() >= getCount()) {
					this.endRoom();
					break;
				}
				// 比赛场-继续游戏
				this.arenaContinue(curSec);
				// 设置托管状态，继续游戏
				this.m_trusteeship.setTrusteeshipState(TrusteeshipState.Continue);

				// 新一局大家都准备好了
				if (this.m_posMgr.isAllContinue()) {
					this.m_trusteeship.setTrusteeshipState(TrusteeshipState.Wait);
					this.startNewSet();
					break;
				}
			} else {
				this.m_arenaSec = CommTime.nowSecond();
			}
			break;
		case End:
			boolean needClose = curSec - this.m_endSec >= m_RoomCloseTime;
			if (needClose) {
				isClosed = true;
			}
			this.m_trusteeship.setTrusteeshipState(TrusteeshipState.End);
			break;
		default:
			isClosed = true;
			break;
		}

		unlock();
		return isClosed;
	}



	/**
	 * 获取练习场的基础分
	 * 
	 * @return
	 */
	public int getBaseMark() {
		if (null != bRoomConfigure)
			return bRoomConfigure.getBaseMark();
		return 0;
	}
	
	
	/**
	 * 获取练习场最低分数
	 * @return
	 */
	public  int getMinGold(){
		if (null != bRoomConfigure)
			return bRoomConfigure.getMin();
		return 0;
	}
	
	/**
	 * 获取练习场最高分数
	 * @return
	 */
	public  int getMaxGold(){
		if (null != bRoomConfigure)
			return bRoomConfigure.getMax();
		return 0;
	}



	public int getDPos() {
		return this.dPos;
	}

	public void setDPos(int dPos) {
		this.dPos = dPos;
	}



	/**
	 * 获取当前局数的状况
	 * 
	 * @param sec
	 * @return
	 */
	public abstract boolean getCurSetUpdate(int sec);

	/**
	 * 开始新一局
	 */
	public abstract void startNewSet();

	/**
	 * 添加历史局
	 */
	public abstract void addHistorySet();


	/**
	 * 继续游戏
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 */
	@Override
	public void continueGame(WebSocketRequest request, long pid) {
		lock();
		do {
			// 房间状态
			if (this.m_roomState != RoomState.Playing) {
				request.error(ErrorCode.NotAllow, "roomState:" + this.m_roomState);
				break;
			}

			// 操作位置判断
			RoomPosDelegateAbstract<?> pos = this.m_posMgr.getPosByPid(pid);
			if (null == pos) {
				request.error(ErrorCode.NotAllow, "not find your pos:" + pos);
				break;
			}
			// 如果玩家处于托管状态则，不能手动点击继续游戏。
			if (pos.isTrusteeship()) {
				request.error(ErrorCode.NotAllow, "not find Trusteeship");
				break;
			}

			pos.setContinue();
			request.response();
			break;
		} while (false);
		unlock();
	}

	/**
	 * 解散房间
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 */
	@Override
	public boolean dissolveRoom(WebSocketRequest request, long pid) {
		lock();
		boolean flag = false;
		do {
			if (this.m_roomState == RoomState.Init) {
				
				if(CreateType.HELP.value() != this.bRoomConfigure.getCreateType()){
					// 房主可以解散
					if (this.getControllerID()  != pid) {
						if(null != request) request.error(ErrorCode.NotAllow, "dissolveRoom ownnerID:" + this.ownerID);
						break;
					}
				}else{
					// 房主可以解散
					if (this.getOwnerID()  != pid) {
						if(null != request) request.error(ErrorCode.NotAllow, "dissolveRoom ownnerID:" + this.ownerID);
						break;
					}
				}
				
				this.doDissolveRoom(true);
				if(null != request) request.response();
				flag = true;
				break;
			}

			// 游戏阶段，可以发起投票
			if (this.m_roomState == RoomState.Playing) {
				// 检查发起解散是否存在
				if (m_dissolveRoom != null) {
					// 如果时间超时
					if (m_dissolveRoom.isDelay()) { 
						// 清空。
						m_dissolveRoom = null;
					}
				}
				
				if (null == m_dissolveRoom) {
					RoomPosDelegateAbstract<?> pos = this.m_posMgr.getPosByPid(pid);
					if (pos != null) {
						pos.setDissolveRoom(true);
						m_dissolveRoom = new DissolveRoom(pos.posID, this.getPlayerNum());
						notify2All(SBase_StartVoteDissolve.make(getRoomID(), pos.posID, m_dissolveRoom.getEndSec(),
								this.getGameType()));
					} else {
						if(null != request) request.error(ErrorCode.NotAllow, "not in any pos");
						break;
					}
				} else {
					request.error(ErrorCode.DissolveRoom_Already_Exists, "dissolveRoom Already exists");
					break;
				}
			}

			// 结束阶段，不可以操作
			if (this.m_roomState == RoomState.End) {
				if(null != request) request.error(ErrorCode.NotAllow, "dissolveRoom stateEnd");
				break;
			}
			flag = true;
			if(null != request) request.response();
			break;
		} while (false);

		unlock();
		return flag;
	}

	/**
	 * 解散房间同意
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 */
	@Override
	public void dissolveRoomAgree(WebSocketRequest request, long pid) {
		lock();
		do {
			if (null == m_dissolveRoom) {
				request.response();
				break;
			}
			RoomPosDelegateAbstract<?> pos = this.m_posMgr.getPosByPid(pid);
			if (pos == null) {
				request.error(ErrorCode.ExitROOM_ERROR_NOTFINDROOM, "not in pos");
				break;
			}
//麻将游戏中玩家不能中途加入与退出
//			if (!pos.isPlayTheGame()) {
//				request.error(ErrorCode.ExitROOM_ERROR_NOTFINDROOM, "you not playing the game");
//				break;
//			}
			pos.setDissolveRoom(true);
			m_dissolveRoom.deal(pos.posID, true);
			request.response();
			notify2All(SBase_PosDealVote.make(getRoomID(), pos.posID, true, this.getGameType()));
		} while (false);

		unlock();
	}

	/**
	 * 解散房间拒绝
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 */
	@Override
	public void dissolveRoomRefuse(WebSocketRequest request, long pid) {
		lock();
		do {
			if (null == m_dissolveRoom) {
				request.response();
				break;
			}
			RoomPosDelegateAbstract<?> pos = this.m_posMgr.getPosByPid(pid);
			if (pos == null) {
				request.error(ErrorCode.NotAllow, "not in pos");
				break;
			}

			m_dissolveRoom.deal(pos.posID, false);
			notify2All(SBase_PosDealVote.make(getRoomID(), pos.posID, false, this.getGameType()));
			if (m_dissolveRoom.isRefused()) {
				m_dissolveRoom = null;
			}
			this.m_trusteeship.setTrusteeshipState(TrusteeshipState.Normal);
			getPosMgr().clearAllDissolveRoom();
			request.response();

		} while (false);

		unlock();
	}

	/**
	 * 玩家准备
	 * 
	 * @param request
	 * @param isReady
	 *            是否准备
	 * @param pid
	 *            用户ID
	 * @param posIndex
	 *            位置
	 */
	@Override
	public void playerReady(WebSocketRequest request, boolean isReady, long pid, int posIndex) {
		lock();
		do {
			//如果不是代开房
			if (CreateType.NORMAL.value() == getRoomConfigure().getCreateType()) {
				if (pid == this.ownerID) {
					request.error(ErrorCode.NotAllow, "you are ownner, mustReady:");
					break;
				}
			}
			RoomPosDelegateAbstract<?> pos = this.m_posMgr.getPos(posIndex);
			if (null == pos) {
				request.error(ErrorCode.NotAllow, "S2103ReadyRoom not find posIndex:" + posIndex);
				break;
			}

			pos.playerReady(request, isReady, pid);
		} while (false);
		unlock();
	}

	/**
	 * 房间语音
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 * @param url
	 *            语音地址
	 */
	@Override
	public void opRoomVoice(WebSocketRequest request, long pid, String url) {
		lock();
		do {
			RoomPosDelegateAbstract<?> pos = this.m_posMgr.getPosByPid(pid);
			if (pos == null) {
				request.error(ErrorCode.NotAllow, "not in pos");
				break;
			}
			request.response();
			notify2All(SPlayer_Voice.make(getRoomID(), pos.posID, url));
		} while (false);
		unlock();
	}
	

	/**
	 * 
	 * 通知玩家获取定位
	 * 
	 * @param request
	 * @param pid
	 * @param url
	 */
	@Override
	public void opRoomGetLoaction(WebSocketRequest request, long pid, double Latitude, double Longitude) {
		lock();
		do {
			RoomPosDelegateAbstract<?> pos = this.m_posMgr.getPosByPid(pid);
			if (pos == null) {
				request.error(ErrorCode.NotAllow, "not in pos");
				break;
			}
			request.response();
			notify2All(SGet_Location.make(getRoomID(), pos.posID, Latitude, Longitude));
		} while (false);
		unlock();
	}

	/**
	 * 踢出房间
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 * @param posIndex
	 *            位置
	 */
	@Override
	public void kickOut(WebSocketRequest request, long pid, int posIndex) {
		lock();
		do {
			if (this.bRoomConfigure.getCreateType() != CreateType.CLUB.value()) {
				if (this.ownerID != pid) {
					request.error(ErrorCode.NotAllow, "curRoomOwner:" + this.ownerID);
					break;
				}
			}
			
			if (this.m_roomState != RoomState.Init) {
				request.error(ErrorCode.NotAllow, "curRoomState:" + this.m_roomState);
				break;
			}
			RoomPosDelegateAbstract<?> pos = this.m_posMgr.getPos(posIndex);
			if (pos == null) {
				request.error(ErrorCode.NotAllow, "pos == null ");
				break;
			}
			//代开房踢出房间检查
			long oID =  this.exitHelpRoom(pos.pid);
			pos.leave(true,oID);
			// 改变一下玩家状态
			this.setHelpRoom();
			request.response();
		} while (false);
		unlock();
	}

	/**
	 * 通知所有人
	 * 
	 * @param msg
	 */
	@Override
	public void notify2All(BaseSendMsg msg) {
		ArrayList<Long> pidList = this.getPosMgr().getAllPlayer();
		for (long pid : pidList) {
			if (0 == pid)
				continue;

			Player player = PlayerMgr.getInstance().getOnlinePlayerByPid(pid);
			if (null != player) {
				player.pushProto(msg.getOpName(), msg);
			}
		}

	}

	/**
	 * 通知指定位置的人
	 * 
	 * @param pos
	 * @param msg
	 */
	@Override
	public void notify2Pos(int pos, BaseSendMsg msg) {
		long pid = this.m_posMgr.getPos(pos).pid;
		if (0 == pid)
			return;
		Player player = PlayerMgr.getInstance().getOnlinePlayerByPid(pid);
		if (null != player) {
			player.pushProto(msg.getOpName(), msg);
		}
	}

	/**
	 * 房间解散
	 * 
	 * @param ownnerForce
	 *            是否房主
	 */
	public void doDissolveRoom(boolean ownnerForce) {

		if (getHistorySet() < 1 && this.getPrizeType() == PrizeType.RoomCard) {
			// 第一局， 没有结束，返还开局扣除的房卡
			Player player = PlayerMgr.getInstance().getPlayer(this.ownerID);
			if (this.getPaymentRoomCardType() != PaymentRoomCardType.PaymentRoomCardType_HomeOwerPay.value()) {
				this.returnRoomCrad();
			} else {
				this.giveBack(player);			
			}
		}
		// 丢弃当前牌局
		setCurSet(null);
		this.endRoom();
		this.notify2All(SBase_Dissolve.make(getRoomID(), ownnerForce, this.getGameType()));
	}
	
	
	/**
	 * 房间解散
	 * 
	 */
	public void doDissolveRoom() {
		// 第一局， 没有结束，返还开局扣除的房卡
		Player player = PlayerMgr.getInstance().getPlayer(this.ownerID);
		if (this.getPaymentRoomCardType() != PaymentRoomCardType.PaymentRoomCardType_HomeOwerPay.value()) {
			this.returnRoomCrad();
		} else {
			this.giveBack(player);
		}
		// 丢弃当前牌局
		setCurSet(null);
		this.endRoom();
		this.notify2All(SBase_Dissolve.make(getRoomID(), false, this.getGameType()));
	}

	/**
	 * 房卡回退
	 * @param player
	 */
	private void giveBack (Player player) {
		if (this.getRoomConfigure().getCreateType() == CreateType.HELP.value() && this.getPaymentRoomCardType() == PaymentRoomCardType.PaymentRoomCardType_HomeOwerPay.value()) {
			player.getFeature(PlayerHelpRoom.class).helpRoomGiveBack(getRoomID(), this.getRoomConfigure());
		} else {
			player.getFeature(PlayerRoom.class).giveBack(getRoomConfigure());
		}
	}

	/**
	 * 房间托管
	 * 
	 * @param request
	 * @param pid
	 */
	@Override
	public void opRoomTrusteeship(WebSocketRequest request, long pid, boolean trusteeship) {
		lock();
		do {
			if (!this.m_trusteeship.roomTrusteeship(request, pid, trusteeship, false))
				break;
		} while (false);
		unlock();
	}


	/**
	 * 平方房卡返回所有人的房卡
	 * 
	 * @param roomPlayer
	 * @param roomCard
	 */
	public void returnRoomCrad() {
		ArrayList<Long> pidList = this.getPosMgr().getAllPlayer();
		for (long pid : pidList) {
			if (0 == pid)
				continue;
			Player player = PlayerMgr.getInstance().getPlayer(pid);
			if (null != player) {
				this.giveBack(player);
			}
		}
	}


	/**
	 * 设置房间托管状态
	 * @param trusteeshipState
	 */
	public void setTrusteeshipState(TrusteeshipState trusteeshipState) {
		this.m_trusteeship.setTrusteeshipState(trusteeshipState);
	}

	/**
	 * 启动定时器
	 */
	@Override
	public void startTrusteeShipTime() {
		this.m_trusteeship.startTrusteeShipTime();
	}
	
	@Override
	public long getTrusteeshipUpdateTime() {
		// TODO 自动生成的方法存根
		return 3500;
	}
	
	@Override
	public S1102_EnterRoom getEnterRoomInfo() {
		return S1102_EnterRoom.make(this.getRoomID(), 0, this.getGameType(), 0);
	}
	
	public ClassType getClassType() {
		return ClassType.MJ;
	}
}
