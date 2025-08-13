package com.ddm.server.business.global.mj.xymj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.XYMJCfg;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class XYMJCalcPosEnd extends AbsCalcPosEnd {

	private int gangPoint = 0;
	private int jieGangPoint =0;
	private int anGangPoint = 0;
	private int diFenPoint = 0;
	private int lianZhuangPoint = 0;
	private boolean isLianZhuang = false;
	private int huPoint = 0;
	private int lianZhuang = 0;
	public void calcPosEnd(MJSetPos mSetPos) {
		XYMJRoomSet qRoomSet = (XYMJRoomSet) mSetPos.getMJSetRoom();
		this.isLianZhuang = mSetPos.getRoom().RoomCfg(XYMJCfg.LianZhuang);
		if (this.isLianZhuang) {
			this.lianZhuang = qRoomSet.lianZhuang();
			this.lianZhuangPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId() ? lianZhuang : 0;			
		}
		this.diFenPoint = qRoomSet.getXian();
		calcGang(mSetPos);
		calcHu(mSetPos);


	}
	
	public void calcPosPoint (MJSetPos mSetPos) {
		mSetPos.setEndPoint(mSetPos.getEndPoint() + mSetPos.getDeductPoint());
	}

	
	
	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private void calcGang(MJSetPos mSetPos) {
		XYMJRoom<?> xRoom = (XYMJRoom<?>) mSetPos.getRoom();
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			int fromPos = publicCards.get(1);
			if (type == OpType.JieGang.value()) {
				this.jieGangPoint += xRoom.getFangGang();
				MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(fromPos).getmSetPos();
				mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - xRoom.getFangGang());
				mSetPos.setDeductPoint(mSetPos.getDeductPoint() + xRoom.getFangGang());
			} else if (type == OpType.AnGang.value()) {
				for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum();i++) {
					MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i).getmSetPos();
					if (mjSetPos == null)
						continue;
					if (mjSetPos.getPid() == mSetPos.getPid()) {
						int anGang = 2 * (mSetPos.getMJSetRoom().getPlayerNum() - 1);
						this.anGangPoint += anGang;
						mSetPos.setDeductPoint(mSetPos.getDeductPoint() + anGang);
					} else {
						mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 2);
					}
					
					
					
				}				
			} else if (type == OpType.Gang.value()) {
				for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum();i++) {
					MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i).getmSetPos();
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
		XYMJRoom<?> xRoom = (XYMJRoom<?>) mSetPos.getRoom();
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case ZiMo:
			calcHu(mSetPos, xRoom.getZiMo());
			break;
		case TianHu:
			calcHu(mSetPos, 10);
			break;
		case QiangJin:
			calcHu(mSetPos, 2);
			break;
		case SanJinDao:
			if (mSetPos.jinTypes().get(0) == AbsMJSetCard.BAIBAN) {
				calcHu(mSetPos, 10);
			} else {
				calcHu(mSetPos, 3);
			}
			break;
		case SiJinDao:
			calcHu(mSetPos, 10);
			break;
		case DanYou:
			calcHu(mSetPos, 4);
			break;
		case ShuangYou:
			calcHu(mSetPos, 8);
			break;	
		case SanYou:
			calcHu(mSetPos, 16);
			break;
		case SanJinYou:
			calcHu(mSetPos, 6);
			break;
		case PingHu:
			calcHu(mSetPos, xRoom.getZiMo());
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
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			setDianPao(mSetPos);
			calcPoint(mSetPos, mCalcEndMap, false);
		} else if (MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())) {
			calcPoint(mSetPos, mCalcEndMap, false);
		} else {
			calcPoint(mSetPos, mCalcEndMap, true);
		}
	}



	@Override
	public int calcPoint(boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		int calcPoint = 0;
		int huMultiple = mCalcEndMap.get(HuMultiple);
		if (isZhuang) {
			calcPoint = this.diFenPoint+huMultiple + this.lianZhuang;
		} else {
			calcPoint = this.diFenPoint+huMultiple;
		}
		return calcPoint;
	}





	public int getGangPoint() {
		return gangPoint;
	}


	public int getJieGangPoint() {
		return jieGangPoint;
	}
	
	public int getAnGangPoint() {
		return anGangPoint;
	}
	
	public int getHuPoint() {
		return huPoint;
	}

	public int getLianZhuangPoint() {
		return lianZhuang;
	}

	public void setLianZhuangPoint(int lianZhuangPoint) {
		this.lianZhuangPoint = lianZhuangPoint;
	}

	public int getLian () {
		return this.lianZhuangPoint;
	}
	

}
