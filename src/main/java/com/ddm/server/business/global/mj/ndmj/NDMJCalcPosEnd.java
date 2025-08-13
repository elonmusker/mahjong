package com.ddm.server.business.global.mj.ndmj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.NDMJWf;
import com.ddm.common.cenum.mj.MJCEnum.NDMJWf.NDMJDiFen;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJCardEnum.NDMJPoint;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class NDMJCalcPosEnd extends AbsCalcPosEnd {
	
	private int gangPoint = 0;
	private int anGangPoint = 0;
	private int jinGangPoint = 0;
	private int jinPoint = 0;
	private int lianZhuangPoint = 0;
	private int diFenPoint = 0;
	private int zhuang;
	
	public void calcPosEnd (MJSetPos mSetPos) {
		NDMJRoomSet qRoomSet = (NDMJRoomSet) mSetPos.getMJSetRoom();
		this.zhuang = qRoomSet.lianZhuang();
		this.lianZhuangPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId() ? qRoomSet.lianZhuang() : 0;
		this.diFenPoint = NDMJDiFen.diFen.value();
		calcJin(mSetPos);
		calcGang(mSetPos);
		calcHu(mSetPos);
		calcAllPoint(mSetPos);
		
		
	}
	

	/**
	 * 计算杠
	 * @param mSetPos
	 */
	private void calcGang (MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			if (type == OpType.JieGang.value()) {
				this.gangPoint +=1;
			} else if (type == OpType.AnGang.value()) {
				this.anGangPoint +=2;
			} else if (type == OpType.Gang.value()) {
				this.gangPoint +=1;
			} 
		}
	}
	
	/**
	 * 计算金
	 * @param mSetPos
	 */
	private void calcJin (MJSetPos mSetPos) {
		int jinNum = mSetPos.isJinCard() ;
		if (HuType.NotHu.equals(mSetPos.getHuType()) && jinNum == 4) {
			this.jinGangPoint = 6;
		} else {
			this.jinPoint += jinNum;
		}
		
	}
	
	private void calcHu (MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case PingHu:
			calcHu(mSetPos,NDMJPoint.PingHu.value());
			break;
		case ZiMo:
			calcHu(mSetPos,NDMJPoint.ZiMo.value());
			break;
		case DDHu:
			calcHu(mSetPos,NDMJPoint.DDHu.value());
			break;
		case SanJinDao:
			calcHu(mSetPos,NDMJPoint.SanJinDao.value());
			break;
		case SiJinDao:
			calcHu(mSetPos,NDMJPoint.SiJinDao.value());
			break;
		case DiHu:
			calcHu(mSetPos,NDMJPoint.DiHu.value());
			break;
		case TianHu:
			calcHu(mSetPos,NDMJPoint.TianHu.value());
			break;
		case JinQue:
			calcHu(mSetPos,NDMJPoint.JinQue.value());
			break;
		case JinLong:
			calcHu(mSetPos,NDMJPoint.JinLong.value());
			break;
		case QingYiSe:
			calcHu(mSetPos,NDMJPoint.QingYiSe.value());
			break;
		case JinGang:
			calcHu(mSetPos,NDMJPoint.JinGang.value());
			break;
		default:
			break;
		}
	}
	
	public static final int HuPoint = 1;
	public static final int HuMultiple = 2;

	private void calcHu (MJSetPos mSetPos,int hu) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		
		mCalcEndMap.put(HuPoint, hu);
		mCalcEndMap.put(HuMultiple, 1);
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			setDianPao(mSetPos);
			if (NDMJWf.Dan.ordinal() == mSetPos.getMJSetRoom().getRoom().getWanfa()) {
				calcPoint(mSetPos,mCalcEndMap,false);
			} else if (NDMJWf.Quan.ordinal() == mSetPos.getMJSetRoom().getRoom().getWanfa()) {
				calcPoint(mSetPos,mCalcEndMap,true);
			}
		} else {
			mCalcEndMap.put(HuMultiple, 2);
			calcPoint(mSetPos,mCalcEndMap,true);
		}
	}
		
	@Override
	public int calcPoint(boolean isZhuang,HashMap<Integer, Integer> mCalcEndMap) {
		int huPoint = mCalcEndMap.get(HuPoint);
		int huMultiple = mCalcEndMap.get(HuMultiple);
		int calcPoint = 0;
		if(isZhuang) {
			calcPoint = (zhuang + jinPoint + jinGangPoint + gangPoint + anGangPoint) * huMultiple + this.diFenPoint * huPoint;
		} else {
			calcPoint = (jinPoint + jinGangPoint + gangPoint + anGangPoint) * huMultiple + this.diFenPoint * huPoint;
		}
		return calcPoint;
	}
	
	public void calcAllPoint (MJSetPos mSetPos) {
		int calcPoint = this.gangPoint + this.anGangPoint + this.jinPoint + this.jinGangPoint;
		AbsMJSetPos aSetPos = null;
		for (int i = 0 ; i < mSetPos.getRoom().getPlayerNum();i++) {
			int posD = (mSetPos.getPosId() + i) % mSetPos.getMJSetRoom().getPlayerNum();
			aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
			if (null == aSetPos)
				continue;
			if (HuType.NotHu.equals(aSetPos.getmSetPos().getHuType())){
				mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
				aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - calcPoint);
			}	
		}
	}


	public int getGangPoint() {
		return gangPoint;
	}

	public int getJinPoint() {
		return jinPoint;
	}

	public int getAnGangPoint() {
		return anGangPoint;
	}


	public int getJinGangPoint() {
		return jinGangPoint;
	}


	public void setJinGangPoint(int jinGangPoint) {
		this.jinGangPoint = jinGangPoint;
	}


	public int getLianZhuangPoint() {
		return lianZhuangPoint;
	}


	public void setLianZhuangPoint(int lianZhuangPoint) {
		this.lianZhuangPoint = lianZhuangPoint;
	}







	
	
	
	
}
