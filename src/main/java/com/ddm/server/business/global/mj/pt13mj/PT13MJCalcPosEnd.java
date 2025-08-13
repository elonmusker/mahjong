package com.ddm.server.business.global.mj.pt13mj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.PT13MJCfg;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class PT13MJCalcPosEnd extends AbsCalcPosEnd {
	private int jieGangPoint = 0;
	private int gangPoint = 0;
	private int anGangPoint = 0;
//	private int lianZhuangPoint = 0;
	private int diFenPoint = 0;
	private int huPoint = 0;
	private int huaPoint = 0;
	private boolean isLianZhuang = false;
	private int lianZhuang = 0;

	public void calcPosEnd(MJSetPos mSetPos) {
		PT13MJRoomSet qRoomSet = (PT13MJRoomSet) mSetPos.getMJSetRoom();
		this.isLianZhuang = mSetPos.getRoom().RoomCfg(
				PT13MJCfg.LianZhuangJiaFen);
		if (this.isLianZhuang) {
			this.lianZhuang = qRoomSet.lianZhuang();
//			this.lianZhuangPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos
//					.getPosId() ? qRoomSet.lianZhuang() : 0;
		}
		this.diFenPoint = qRoomSet.getXian();
		calcGang(mSetPos);
		calcHu(mSetPos);
	}

	public void calcPosPoint(MJSetPos mSetPos) {
		mSetPos.setEndPoint(mSetPos.getEndPoint() + mSetPos.getDeductPoint());
	}

	private void calcHua(MJSetPos mSetPos) {
		if (mSetPos.sizeHua() == 0)
			return;
		if (mSetPos.sizeHua() == 4) {
			this.huaPoint += 5;
		} else {
			this.huaPoint += mSetPos.sizeHua();
		}

	}

	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private void calcGang(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			int fromPos = publicCards.get(1);
			if (type == OpType.JieGang.value()) {
				this.jieGangPoint += 1;
				MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(fromPos)
						.getmSetPos();
				mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 1);
				mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);
			} else if (type == OpType.AnGang.value()) {
				for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum(); i++) {
					MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i)
							.getmSetPos();
					if (mjSetPos == null)
						continue;
					if (mjSetPos.getPid() == mSetPos.getPid()) {
						int anGang = 2 * (mSetPos.getMJSetRoom().getPlayerNum() - 1);
						this.anGangPoint += anGang;
						mSetPos.setDeductPoint(mSetPos.getDeductPoint()
								+ anGang);
					} else {
						mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 2);
					}

				}
			} else if (type == OpType.Gang.value()) {
				for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum(); i++) {
					MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i)
							.getmSetPos();
					if (mjSetPos == null)
						continue;
					if (mjSetPos.getPid() == mSetPos.getPid()) {
						int gang = 1 * (mSetPos.getMJSetRoom().getPlayerNum() - 1);
						this.gangPoint += gang;
						mSetPos.setDeductPoint(mSetPos.getDeductPoint() + gang);
					} else {
						mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 1);
					}
				}
			}

		}
	}

	private void calcHu(MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case ZiMo:
			calcHu(mSetPos, 1);
			break;
		case TianHu:
			calcHu(mSetPos, 2);
			break;
		case PingHu:
			calcHu(mSetPos, 1);
			break;
		case QGH:
			calcHu(mSetPos, 1);
			break;
		default:
			break;
		}

	}

	public static final int HuMultiple = 1;

	private void calcHu(MJSetPos mSetPos, int Multiple) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		mCalcEndMap.put(HuMultiple, Multiple);
		this.huPoint = Multiple;
		calcHua(mSetPos);
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			setDianPao(mSetPos);
			calcPoint(mSetPos, mCalcEndMap, false);
		} else  {
			calcPoint(mSetPos, mCalcEndMap, true);
		}
	}

	@Override
	public int calcPoint(boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		int calcPoint = 0;
		int calcHu = mCalcEndMap.get(HuMultiple);
		if (isZhuang) {
			calcPoint = this.lianZhuang + calcHu + this.huaPoint
					+ this.diFenPoint;
		} else {
			calcPoint = calcHu + this.huaPoint + this.diFenPoint;
		}
		return calcPoint;
	}

	public int getGangPoint() {
		return gangPoint;
	}

	public int getAnGangPoint() {
		return anGangPoint;
	}

	public int getJieGangPoint() {
		return jieGangPoint;
	}

	public int getHuaPoint() {
		return huaPoint;
	}

	public int getHuPoint() {
		return huPoint;
	}

	public int getLianZhuang() {
		return lianZhuang;
	}

}
