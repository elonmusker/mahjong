package com.ddm.server.business.global.mjbase.abs;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.server.business.global.mjbase.MJSetPos;

import java.util.HashMap;

public abstract class AbsCalcPosEnd {
	protected int deductPoint = 0;
	protected int dianGangPoint = 0;
	public abstract int calcPoint (boolean isZhuang,HashMap<Integer, Integer> mCalcEndMap);
	
	/**
	 * 计算胡分数
	 * @param mSetPos
	 * @param mCalcEndMap
	 * @param isAll
	 */
	public void calcPoint (MJSetPos mSetPos,HashMap<Integer, Integer> mCalcEndMap,boolean isAll) {
		AbsMJSetPos aSetPos = null;
		if (isAll) {
			//是否全赔
			if (mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId()) {
				//庄家
				//庄家，胡
				int calcPoint = calcPoint(true,mCalcEndMap);
				for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum();i++) {
					aSetPos = mSetPos.getMJSetRoom().getMJSetPos(i);
					if (null == aSetPos)
						continue;
					if (aSetPos.getmSetPos().getPosId() == mSetPos.getPosId()) {
						//庄家赢，分数
						mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint) * (mSetPos.getMJSetRoom().getPlayerNum() - 1));
					} else {
						//闲家输，分数
						aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - calcPoint);
					}
				}				
			} else {
				//闲家
				//闲家，胡
				for (int index = 1; index < mSetPos.getMJSetRoom().getPlayerNum(); index++) {
					int posD = (mSetPos.getPosId() + index) % mSetPos.getMJSetRoom().getPlayerNum();
					aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
					if (mSetPos.getMJSetRoom().getDPos() == aSetPos.getmSetPos().getPosId()) {
						int calcPoint = calcPoint(true,mCalcEndMap);
						//赢的闲家，加分
						mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
						//输的庄家，扣分
						aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - calcPoint);
					} else {
						int calcPoint = calcPoint(false,mCalcEndMap);
						//赢的闲家，加分
						mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
						//输的闲家，扣分
						aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - calcPoint);
											
					}
				}
			}
		} else {			
			//是否单赔
			if (mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId()) {
				//庄家，胡
				//闲家点炮
				int calcPoint = calcPoint(true,mCalcEndMap);
				aSetPos = mSetPos.getMJSetRoom().getMJSetPos(mSetPos.getMJSetRoom().getLastOpPos());
				//赢的庄家，加分
				mSetPos.setEndPoint(mSetPos.getEndPoint() + (calcPoint));	
				//输的闲家，扣分
				aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - (calcPoint));
			} else {
				//闲家，胡
				if (mSetPos.getMJSetRoom().getLastOpPos() == mSetPos.getMJSetRoom().getDPos()) {
					//庄家点炮
					int calcPoint = calcPoint(true,mCalcEndMap);
					aSetPos = mSetPos.getMJSetRoom().getMJSetPos(mSetPos.getMJSetRoom().getLastOpPos());
					//赢的闲家，加分
					mSetPos.setEndPoint(mSetPos.getEndPoint() + (calcPoint));	
					//输的庄家，扣分
					aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - (calcPoint));
				} else {
					//闲家点炮
					int calcPoint = calcPoint(false,mCalcEndMap);
					aSetPos = mSetPos.getMJSetRoom().getMJSetPos(mSetPos.getMJSetRoom().getLastOpPos());
					//赢的闲家，加分
					mSetPos.setEndPoint(mSetPos.getEndPoint() + (calcPoint));	
					//输的闲家，扣分
					aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - (calcPoint));
				}	
			}
		}
	}

	public int getDianGangPoint() {
		return dianGangPoint;
	}

	public void setDianGangPoint(int dianGangPoint) {
		this.dianGangPoint -= dianGangPoint;
	}

	/**
	 * 设置点炮用户
	 * @param mSetPos
	 */
	public void setDianPao (MJSetPos mSetPos) {
		AbsMJSetPos aSetPos = mSetPos.getMJSetRoom().getMJSetPos(mSetPos.getMJSetRoom().getLastOpPos());
		aSetPos.getmSetPos().setHuType(HuType.DianPao);
	}
	
	
}
