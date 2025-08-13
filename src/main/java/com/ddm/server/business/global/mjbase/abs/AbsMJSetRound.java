package com.ddm.server.business.global.mjbase.abs;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_RoundPos;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_SetRound;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequestDelegate;
import com.ddm.server.business.global.mjbase.MJRobotOpCard;
import com.ddm.server.business.global.mjbase.MJRoom;
import com.ddm.server.business.global.mjbase.NextRoundOpPos;
import com.ddm.server.business.global.room.base.RoomPos;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;


public abstract class AbsMJSetRound {
	protected AbsMJSetRoom set;
	protected MJRoom room;
	protected int roundID;
	protected int startTime;
	protected int startPlayTime = 1;
	protected int endTime;
	protected int endPlayTime = 0;
	protected final int MaxOpWaitTime = 0; // 8000; 操作等待时间
	protected Hashtable<Integer, AbsMJRoundPos> roundPosDict = new Hashtable<>();
	protected boolean isSetHuEnd = false;
	protected final int midLeaveSec = 180;
	protected OpType opType = null; // 是否操作出牌
	protected List<NextRoundOpPos<AbsMJSetRound>> nextRoundOpList = new ArrayList<>();
	protected boolean IsOutCardRecieved = false; // 出牌是否已经被人接收
	protected AbsMJSetRound waitDealRound = null; // 等待接受处理的round
	protected boolean debugWait = false; //
	protected boolean ismidLeave = true;
	protected int waitOpPos; 
	
	
	private BaseMJRoom_SetRound ret;

	
	
	public int getWaitOpPos() {
		return waitOpPos;
	}

	public AbsMJSetRoom getSet() {
		return set;
	}

	public void setSet(AbsMJSetRoom set) {
		this.set = set;
	}

	public OpType getOpType() {
		return opType;
	}

	public void setOpType(OpType opType) {
		this.opType = opType;
	}

	public boolean isSetHuEnd() {
		return isSetHuEnd;
	}

	public void setSetHuEnd(boolean isSetHuEnd) {
		this.isSetHuEnd = isSetHuEnd;
	}

	public void addNextRoundOpList (NextRoundOpPos<AbsMJSetRound> next) {
		this.nextRoundOpList.add(next);
	}
	
	public int sizeNextRoundOpList () {
		return this.nextRoundOpList.size();
	}
	
	public NextRoundOpPos<AbsMJSetRound> removeNextRountOpList(int index) {
		 return this.nextRoundOpList.remove(index);
	}
	
	public int getRoundID() {
		return roundID;
	}

	public void setRoundID(int roundID) {
		this.roundID = roundID;
	}
	
	public AbsMJSetRound getWaitDealRound () {
		return this.waitDealRound;
	}

	/**
	 * 清空
	 */
	public void clear() {
		this.roundID = 1;
		this.roundPosDict.clear();
		this.nextRoundOpList.clear();
		this.waitDealRound = null;
	}

	/**
	 * 获取操作位置
	 * 
	 * @return
	 */
	public int getOpPos() {
		int ret = -1;
		for (int pos : this.roundPosDict.keySet()) {
			ret = pos;
			break;
		}
		return ret;
	}

	/**
	 * 获取这回合的操作
	 * 
	 * @return
	 */
	public AbsMJRoundPos getOpPosData() {
		AbsMJRoundPos ret = null;
		for (AbsMJRoundPos pos : this.roundPosDict.values()) {
			ret = pos;
			break;
		}
		return ret;
	}

	/**
	 * 获得前一轮
	 * 
	 * @return
	 */
	public AbsMJSetRound getPreRound() {
		if (this.roundID - 2 < 0)
			return null;
		return this.set.getHRound(this.roundID - 2);
	}

	public void tryEndRound(boolean isHu) {
		boolean allOp = true;

		// 遍历检查是否每个人都执行完毕了
		for (AbsMJRoundPos pos : this.roundPosDict.values()) {
			if (pos.getOpType() == null) {
				allOp = false;
				break;
			}
		}
		if (allOp) {
			this.endTime = CommTime.nowSecond();
		}
	}

	@SuppressWarnings("unused")
	public boolean update(int sec) {
		boolean isEnd = false;
		// 已经结束
		if (this.endTime != 0) {
			if (this.endTime >= this.startTime) {
				return true;
			}
			return false;
		}
		// 操作延时，执行默认操作
		if (MaxOpWaitTime != 0
				&& sec > startTime + startPlayTime + MaxOpWaitTime) {
			for (AbsMJRoundPos roundPos : roundPosDict.values()) {
				roundPos.op_Default();
			}
			return false;
		}

		if (debugWait)
			return false;
		return isEnd;
	}
	



	


	
	
	/**
	 * 获取本轮信息
	 * 
	 * @param pos
	 *            位置
	 * @param isT
	 *            托管状态下判断
	 * @return
	 */

	public BaseMJRoom_SetRound getNotify_RoundInfo(int pos) {
		ret = new BaseMJRoom_SetRound();
		ret.setWaitID(this.roundID);
		ret.setStartWaitSec(this.startTime);
		for (AbsMJRoundPos roundPos : this.roundPosDict.values()) {
			// 自己 或 公开
			if (pos == roundPos.getOpPos() || roundPos.isPublicWait()) {
				BaseMJRoom_RoundPos data = new BaseMJRoom_RoundPos();
				data.setOpList(roundPos.getRecieveOpTypes());		
				data.setChiList(roundPos.getPos().getmSetPos().getChiList());
				data.setTingYouList(roundPos.getPos().getmSetPos().getTingYouList());
				data.setLastOpCard(roundPos.getLastOutCard());
				data.setWaitOpPos(roundPos.getOpPos());
				data.setTingList(roundPos.getPos().getmSetPos().getTingList());
				this.waitOpPos = roundPos.getOpPos();
				ret.addOpPosList(data);
				roundPos.getPos().getmSetPos().setOpList(data.getOpList());				
				RoomPos<?> roomPos = (RoomPos<?>) this.set.getRoom().getPosMgr()
						.getPos(this.waitOpPos);
				if (null != roomPos)
					this.set.getRoom().getPosMgr()
							.clearPosLatelyOutCardTime(roomPos);
				this.set.setLastShotTime(CommTime.nowSecond());

			}
		}
		return ret;
	}
	
	
	/**
	 * 托管房间POS
	 * 
	 * @param posID
	 * @param lSetRound
	 */
	public void trusteeshipRoomPos(int posID) {
		RoomPos<?> roomPos = (RoomPos<?>) this.set.getRoom().getPosMgr().getPos(posID);
		if (null != roomPos) {
			this.set.getRoom().getPosMgr().clearPosLatelyOutCardTime(roomPos);
			if (roomPos.isTrusteeship()) {
				handCrad(posID);
			}
		}
	}

	public void handCrad(int posID) {
		if (waitOpPos != posID)
			return;
		WebSocketRequestDelegate request = new WebSocketRequestDelegate();
		AbsMJSetPos setPos = set.getMJSetPos(posID);
		if (setPos == null)
			return;
		OpType opType1 = null;
		for (OpType opType : setPos.getmSetPos().getOpList()) {
			opType1 = checkPosList(opType);
			if (null != opType1) {
				break;
			}

		}
		if (setPos.getmSetPos().getHandCard() != null) {
			if (opType1 == null)
				opType1 = OpType.Out;
			opCard(request, posID, opType1, setPos.getmSetPos().getHandCard().cardID);
		} else {
			if (opType1 == null)
				return;
			opCard(request, posID, opType1, 0);
		}
		setPos.getmSetPos().cleanOpList();
	}

	public abstract void opCard(WebSocketRequest request, int opPos, OpType opType,
			int opCard);
	public abstract void notifyStart();
		
	public abstract boolean tryStartRound();
	
	

	public void RobothandCrad(int posID) {
		MJRobotOpCard mRobotOpCard = new MJRobotOpCard(this);
		mRobotOpCard.RobothandCrad(posID);
	}

	public OpType checkPosList(OpType opType) {
		if (null == opType)
			return OpType.Out;
		if (OpType.Chi.equals(opType) || OpType.Peng.equals(opType)) {
			return OpType.Pass;
		} else if (OpType.Ting.equals(opType) || OpType.TingYouJin.equals(opType)) {
			return OpType.Out;
		}
		return opType;
	}
	
	
	public abstract AbsMJRoundPos nextPosOpType (AbsMJRoundPos nextPos);
	
	
}
