package com.ddm.server.business.global.mj.zjjhmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.ZJJHMJCfg.ZJJHMJWf;
import com.ddm.server.business.global.mjbase.MJCalcEnum.ZJJH_CalcEnum;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 浙江金华麻将
 * 
 * @author Huaxing
 *
 */
public class ZJJHMJCalcPosEnd extends AbsCalcPosEnd {

	private int diFenPoint = 0;
//	private int huPoint = 0;
	private List<ZJJH_CalcEnum> overlyingOpType = new ArrayList<ZJJH_CalcEnum>();
	private boolean isHaiDi = false;

	public void calcPosEnd(MJSetPos mSetPos) {
		ZJJHMJRoomSet qRoomSet = (ZJJHMJRoomSet) mSetPos.getMJSetRoom();
		ZJJHMJSetPos zSetPos = (ZJJHMJSetPos) mSetPos.getMJSetPos();
		this.overlyingOpType = zSetPos.getOverlyingOpType();
		this.diFenPoint = qRoomSet.getZhuang();
		this.isHaiDi = qRoomSet.isHaiDi();

		calcHu(mSetPos);

	}

	private int getOverlying(MJSetPos mSetPos) {
		ZJJHMJSetPos zSetPos = (ZJJHMJSetPos) mSetPos.getMJSetPos();

		if (mSetPos.getRoom().getWanfa() == ZJJHMJWf.BuKaiFang.ordinal()) {
			if (zSetPos.getOverlying() > 3) {
				return (int) Math.pow(2, 3);
			}
			return (int) Math.pow(2, zSetPos.getOverlying());
		} else {
			return (int) Math.pow(2, zSetPos.getOverlying());
		}

	}
	
	private void calcHu(MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			this.overlyingOpType.clear();
			break;
		default:
			calcHu(mSetPos, getOverlying(mSetPos));
			break;
		}
	}

	public static final int HuMultiple = 2;

	private void calcHu(MJSetPos mSetPos, int hu) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		mCalcEndMap.put(HuMultiple, hu);
//		this.huPoint = hu;
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			setDianPao(mSetPos);
			if (this.isHaiDi) {
				haiDi(mSetPos, mCalcEndMap);
			} else {
				PingHu(mSetPos, mCalcEndMap);
			}
		} else if (MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())) {
			JH_calcPoint(mSetPos, mCalcEndMap, false);
		} else {
			JH_calcPoint(mSetPos, mCalcEndMap, true);
		}
	}

	public int calcPoint(boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		int hu = mCalcEndMap.get(HuMultiple);
		if (isZhuang) {
			return (diFenPoint * 2) * hu;
		} else {
			return (diFenPoint) * hu;
		}

	}

	public void JH_calcPoint(MJSetPos mSetPos,
			HashMap<Integer, Integer> mCalcEndMap, boolean isAll) {
		AbsMJSetPos aSetPos = null;
		if (isAll) {
			if (mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId()) {
				int calcPoint = calcPoint(true, mCalcEndMap);
				for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum(); i++) {
					aSetPos = mSetPos.getMJSetRoom().getMJSetPos(i);
					if (null == aSetPos)
						continue;
					if (aSetPos.getmSetPos().getPosId() == mSetPos.getPosId()) {
						mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint)
								* (mSetPos.getMJSetRoom().getPlayerNum() - 1));
					} else {
						aSetPos.getmSetPos().setEndPoint(
								aSetPos.getmSetPos().getEndPoint() - calcPoint);
					}
				}
			} else {
				for (int index = 1; index < mSetPos.getMJSetRoom()
						.getPlayerNum(); index++) {
					int posD = (mSetPos.getPosId() + index)
							% mSetPos.getMJSetRoom().getPlayerNum();
					aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
					if (mSetPos.getMJSetRoom().getDPos() == aSetPos
							.getmSetPos().getPosId()) {
						int calcPoint = calcPoint(true, mCalcEndMap);
						mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
						aSetPos.getmSetPos().setEndPoint(
								aSetPos.getmSetPos().getEndPoint() - calcPoint);
					} else {
						int calcPoint = calcPoint(true, mCalcEndMap);
						mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
						aSetPos.getmSetPos().setEndPoint(
								aSetPos.getmSetPos().getEndPoint() - calcPoint);

					}
				}
			}
		} else {
			if (mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId()) {
				int calcPoint = calcPoint(true, mCalcEndMap);
				aSetPos = mSetPos.getMJSetRoom().getMJSetPos(
						mSetPos.getMJSetRoom().getLastOpPos());
				mSetPos.setEndPoint(mSetPos.getEndPoint() + (calcPoint));
				aSetPos.getmSetPos().setEndPoint(
						aSetPos.getmSetPos().getEndPoint() - (calcPoint));
			} else {
				if (mSetPos.getMJSetRoom().getLastOpPos() == mSetPos
						.getMJSetRoom().getDPos()) {
					int calcPoint = calcPoint(true, mCalcEndMap);
					aSetPos = mSetPos.getMJSetRoom().getMJSetPos(
							mSetPos.getMJSetRoom().getLastOpPos());
					mSetPos.setEndPoint(mSetPos.getEndPoint() + (calcPoint));
					aSetPos.getmSetPos().setEndPoint(
							aSetPos.getmSetPos().getEndPoint() - (calcPoint));
				} else {
					int calcPoint = calcPoint(true, mCalcEndMap);
					aSetPos = mSetPos.getMJSetRoom().getMJSetPos(
							mSetPos.getMJSetRoom().getLastOpPos());
					mSetPos.setEndPoint(mSetPos.getEndPoint() + (calcPoint));
					aSetPos.getmSetPos().setEndPoint(
							aSetPos.getmSetPos().getEndPoint() - (calcPoint));
				}
			}
		}
	}

	public void PingHu(MJSetPos mSetPos, HashMap<Integer, Integer> mCalcEndMap) {
		AbsMJSetPos aSetPos = null;
		for (int index = 1; index < mSetPos.getMJSetRoom().getPlayerNum(); index++) {
			int posD = (mSetPos.getPosId() + index)
					% mSetPos.getMJSetRoom().getPlayerNum();
			aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
			if (mSetPos.getMJSetRoom().getLastOpPos() == aSetPos.getmSetPos()
					.getPosId()) {
				int calcPoint = calcPoint(true, mCalcEndMap);
				mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
				aSetPos.getmSetPos().setEndPoint(
						aSetPos.getmSetPos().getEndPoint() - calcPoint);
			} else {
				int calcPoint = calcPoint(false, mCalcEndMap);
				mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
				aSetPos.getmSetPos().setEndPoint(
						aSetPos.getmSetPos().getEndPoint() - calcPoint);

			}
		}
	}

	public void haiDi(MJSetPos mSetPos, HashMap<Integer, Integer> mCalcEndMap) {
		AbsMJSetPos aSetPos = null;
		for (int index = 1; index < mSetPos.getMJSetRoom().getPlayerNum(); index++) {
			aSetPos = mSetPos.getMJSetRoom().getMJSetPos(
					mSetPos.getMJSetRoom().getLastOpPos());
			if (mSetPos.getMJSetRoom().getLastOpPos() == aSetPos.getmSetPos()
					.getPosId()) {
				int calcPoint = calcPoint(true, mCalcEndMap);
				mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
				aSetPos.getmSetPos().setEndPoint(
						aSetPos.getmSetPos().getEndPoint() - calcPoint);
			} else {
				int calcPoint = calcPoint(false, mCalcEndMap);
				mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
				aSetPos.getmSetPos().setEndPoint(
						aSetPos.getmSetPos().getEndPoint() - calcPoint);

			}
		}
	}
	
	public static void main(String[] args) {
		System.out.println((int) Math.pow(2, 2));
	}
}
