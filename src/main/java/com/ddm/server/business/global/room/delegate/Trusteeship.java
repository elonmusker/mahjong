package com.ddm.server.business.global.room.delegate;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.iclass.SBase_PosDealVote;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.data.AbstractRefDataMgr;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequestDelegate;
import com.ddm.server.core.config.refdata.ref.RefTrusteeshipTime;

import java.util.Timer;
import java.util.TimerTask;

public class Trusteeship {
	private RoomDelegateAbstract<?> room = null; // 父节点
	private TrusteeshipState trusteeshipState = TrusteeshipState.Wait;
	
	private Timer timer = null;
	private TimerTask timerTask = null;
	private int serverTrusteeshipTime = 0;// 服务器的托管时间
	private long trusteeshipMS = 0;//
	private int InitTime = 5000;
	private int ContinueTime = 15000; // 托管，继续游戏等待。
	private int DissolveTime = 5000; // 托管，解散游戏等待
	
	public Trusteeship( RoomDelegateAbstract<?> room) {
		this.room = room;
	}
	
	
	/**
	 * 检查超时托管
	 */
	public void checkOvertimeAmbient(GameType gameType, PrizeType prizeType) {
		String prizeStr = prizeType == PrizeType.Gold ? "2" : "1";
		String gameTypeValue = (gameType.value() + 1) + "0" + prizeStr;
		int id = Integer.parseInt(gameTypeValue);
		RefTrusteeshipTime trusteeshipTime = AbstractRefDataMgr.get(RefTrusteeshipTime.class, id);
		if (null != trusteeshipTime) {
			serverTrusteeshipTime = trusteeshipTime.ServerTime;
			
			CommLogD.info("checkOvertimeAmbient serverTrusteeshipTime="+serverTrusteeshipTime);
		}
	}
	
	
	/**
	 * 托管定时器
	 */
	private void trusteeshipTime() {
		// 托管
		timerTask = new TimerTask() {
			@Override
			public void run() {
				switch (trusteeshipState) {
				// 正常打牌状态
				case Normal:
					if (CommTime.nowMS() > trusteeshipMS + InitTime) {
						for (RoomPosDelegateAbstract<?> romPos : room.getPosMgr().posList) {
							if(romPos.isRobot()){
								room.roomTrusteeship(romPos.posID);
								continue;
							}
							if (romPos.isTrusteeship()) {
								room.roomTrusteeship(romPos.posID);
							}
						}
					}
					break;
				// 继续下一局
				case Continue:
					if (CommTime.nowMS() > trusteeshipMS + ContinueTime) {
						checkTrusteeship(true);
					}
					break;
				// 解散房间
				case Dissolve:
					if (CommTime.nowMS() > trusteeshipMS + DissolveTime) {
						checkTrusteeship(false);
					}
					break;
				case Wait:
					break;
				case End:
					// 结束当前任务
					cancel();
					cancelTimer();
					break;
				default:
					break;
				}

			}
		};
//		timer.schedule(timerTask, 100, this.room.getTrusteeshipUpdateTime());// 设定指定的时间time,此处为2000毫秒
		timer.schedule(timerTask, 100, 500);// 设定指定的时间time,此处为2000毫秒

	}
	
	
	/**
	 * 房间托管
	 */
	public boolean roomTrusteeship(WebSocketRequest request, long pid, boolean trusteeship, boolean isOwn) {
		RoomPosDelegateAbstract<?> pos = this.room.getPosMgr().getPosByPid(pid);
		if (pos == null) {
			request.error(ErrorCode.NotAllow, "not in pos");
			return false;
		}

		if (this.room.getState() != RoomState.Playing) {
			request.error(ErrorCode.NotAllow, "roomState:" + this.room.getState());
			return false;
		}

		// 如果玩家进入托管，启动定时器。
		if (trusteeship) {
			startTrusteeShipTime();
		}
		pos.setTrusteeship(trusteeship, isOwn);
		if (!trusteeship) {
			// 如果所有玩家取消托管，关闭定时器
			if (this.room.getPosMgr().notAllTrusteeship()) {
				cancelTimer();
			}
			this.room.cancelTrusteeship(pos);
		}
		request.response();
		return true;
	}
	
	
	/**
	 * 离线定时托管
	 * 
	 * @param room
	 * @param pid
	 * @param isLostConnect
	 */
	@SuppressWarnings({ })
	public void timerTrusteeship( long pid, boolean isLostConnect) {
		try {
			this.room.lock();
			WebSocketRequestDelegate request = new WebSocketRequestDelegate();
			if (!isLostConnect) {
				RoomPosDelegateAbstract<?> rPos = this.room.getPosMgr().getPosByPid(pid);
				if (null != rPos) {
					if (rPos.isTrusteeship()) {
						this.roomTrusteeship(request, pid, isLostConnect, true);
						CommLogD.info("Player bindConnect Pid : {}", pid);
					}
				}
			}
		} catch (Exception exception) {
			CommLogD.error("RoomMgr LostConnect TimerTrusteeship RoomId：{}, Pid：{}, isLostConnect：{}, Exception：{}",
					this.room.getRoomID(), pid, isLostConnect, exception.getMessage());
		} finally {
			this.room.unlock();
		}
	}
	
	
	/**
	 * 检查关于房间托管
	 * 
	 * @param pid
	 * @param t
	 *            T: 继续游戏，F:同意解散
	 */
	public void checkTrusteeship(boolean t) {
		// 检查是否有处于托管状态的玩家
		for (RoomPosDelegateAbstract<?> romPos : this.room.getPosMgr().posList) {
			if (romPos.isTrusteeship()) {
				if (t && !romPos.isGameReady()) {
					// 判断玩家的游戏是否处于结束状态，并且还有可用局数。
					// 默认玩家继续游戏
					romPos.setContinue();
				} else if (!t && !romPos.isDissolveRoom()) {
					// 检查是否有人发起解散房间
					// 默认同意解散房间
					romPos.setDissolveRoom(true);
					this.room.getDissolveRoom().deal(romPos.posID, true);
					this.room.notify2All(SBase_PosDealVote.make(this.room.getRoomID(), romPos.posID, true, this.room.getGameType()));
				}
			}
		}
	}
	
	/**
	 * 比赛场继续游戏
	 */
	public void arenaContinue ( ) {
		for (RoomPosDelegateAbstract<?> romPos : this.room.getPosMgr().posList) {
			// 检查玩家是否存在
			if (null == romPos)
				continue;
			if (!romPos.isGameReady()) {
				// 判断玩家的游戏是否处于结束状态，并且还有可用局数。
				// 默认玩家继续游戏
				romPos.setContinue();
			} 
		}
	}
	
	
	
	/**
	 * 关闭定时器
	 */
	public void cancelTimer() {
		// 结束当前任务
		if (timerTask != null) {
			timerTask.cancel();
			timerTask = null;
		}
		// 结束定时器
		if (timer != null) {
			timer.cancel();
			timer.purge();
			timer = null;
		}
	}

	/**
	 * 启动定时器
	 */
	public void startTrusteeShipTime() {
		if (timer == null) {
			timer = new Timer();
			trusteeshipTime();
		}
	}
	
	/**
	 * 获取房间托管状态
	 * 
	 * @return
	 */
	public TrusteeshipState getTrusteeshipState() {
		return trusteeshipState;
	}

	/**
	 * 设置房间托管状态
	 * 
	 * @param trusteeshipState
	 */
	public void setTrusteeshipState(TrusteeshipState trusteeshipState) {
		if (this.trusteeshipState != trusteeshipState) {
			this.trusteeshipState = trusteeshipState;
			this.trusteeshipMS = CommTime.nowMS();
		}
	}


	/**
	 * @return serverTrusteeshipTime
	 */
	public int getServerTrusteeshipTime() {
		return serverTrusteeshipTime;
	}


	/**
	 * @param serverTrusteeshipTime 要设置的 serverTrusteeshipTime
	 */
	public void setServerTrusteeshipTime(int serverTrusteeshipTime) {
		this.serverTrusteeshipTime = serverTrusteeshipTime;
	}
}
