package com.ddm.server.business.global.mjbase;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequestDelegate;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRound;

import java.util.List;

/**
 * 麻将机器人打牌
 * 
 * @author Huaxing
 *
 */
public class MJRobotOpCard {
	private AbsMJSetRound setRound;
	private AbsMJSetRoom set;

	public MJRobotOpCard(AbsMJSetRound setRound) {
		this.setRound = setRound;
		this.set = this.setRound.getSet();
	}

	public void RobothandCrad(int posID) {
		if (setRound.getWaitOpPos() != posID) {
			return;
		}
		WebSocketRequestDelegate request = new WebSocketRequestDelegate();
		AbsMJSetPos mSetPos = set.getMJSetPos(posID);
		if (mSetPos == null)
			return;

		List<OpType> opTypes = mSetPos.getmSetPos().getOpList();
		if (opTypes == null || opTypes.size() <= 0) {
			return;
		}

		OpType oType = opTypes.get(0);

		if (mSetPos.getmSetPos().getHandCard() != null) {
			if (oType == null)
				oType = OpType.Out;
			// TODO 机器AI处理 by jason
			if (oType == OpType.Out) {
				this.setRound.opCard(request, posID, oType, mSetPos
						.getSetPosRobot().getAutoCard());
			} else if (oType == OpType.AnGang) {
				int cid = mSetPos.getSetPosRobot().getAnGangCid();
				if (cid == 0) {
					oType = OpType.Out;
					this.setRound.opCard(request, posID, oType, mSetPos
							.getmSetPos().getHandCard().cardID);
				} else {
					this.setRound.opCard(request, posID, oType, cid);
				}
			} else if (oType == OpType.TingYouJin || oType == OpType.Ting) {
				oType = OpType.Out;
				this.setRound.opCard(request, posID, oType, mSetPos
						.getSetPosRobot().getAutoCard());
			} else {
				this.setRound.opCard(request, posID, oType, mSetPos
						.getmSetPos().getHandCard().cardID);
			}
		} else {
			if (oType == null) {
				return;
			}

			if (oType == OpType.Chi) {
				int cid = mSetPos.getSetPosRobot().getChiCid();
				if (cid == 0) {
					oType = OpType.Pass;
					this.setRound.opCard(request, posID, oType, 0);
				} else {
					this.setRound.opCard(request, posID, oType, cid);
				}
			} else {
				this.setRound.opCard(request, posID, oType, 0);
			}
		}
		mSetPos.getmSetPos().cleanOpList();
	}

}
