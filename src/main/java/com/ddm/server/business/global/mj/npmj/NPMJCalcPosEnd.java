package com.ddm.server.business.global.mj.npmj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.NPMJCfg.NPMJDiFen;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJCardEnum.NPMJPoint;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class NPMJCalcPosEnd extends AbsCalcPosEnd {
	
	private int gangPoint = 0;
	private int jieGangPoint =0;
	private int anGangPoint = 0;
	private int jinGangPoint = 0;
	private int tianHuPoint = 0;
	private int lianZhuangPoint = 0;
	private int diFenPoint = 0;
	
	public void calcPosEnd (MJSetPos mSetPos) {
		NPMJRoomSet qRoomSet = (NPMJRoomSet) mSetPos.getMJSetRoom();
		this.lianZhuangPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId() ? qRoomSet.lianZhuang() : 0;
		this.diFenPoint = NPMJDiFen.diFen.value();
		this.deductPoint = mSetPos.getDeductPoint();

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
			int fromPos = publicCards.get(1);
			if (type == OpType.JieGang.value()) {
				this.jieGangPoint += 3;
				MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(fromPos)
						.getmSetPos();
				mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 1);
			} else if (type == OpType.AnGang.value()) {
				this.anGangPoint +=2;
			} else if (type == OpType.Gang.value()) {
				this.gangPoint +=1;
			} 
		}
	}
	

	
	private void calcHu (MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case PingHu:
			calcHu(mSetPos,NPMJPoint.PingHu.value());
			break;
		case ZiMo:
			calcHu(mSetPos,NPMJPoint.ZiMo.value());
			break;
		case DDHu:
			calcHu(mSetPos,NPMJPoint.DDHu.value());
			break;
		case DiHu:
			calcHu(mSetPos,NPMJPoint.DiHu.value());
			break;
		case TianHu:
			calcHu(mSetPos,NPMJPoint.ZiMo.value());
			break;
		case QingYiSe:
			calcHu(mSetPos,NPMJPoint.QingYiSe.value());
			break;
		case QGH:
			calcHu(mSetPos,NPMJPoint.ZiMo.value());
			break;
		default:
			break;
		}
	}
	
	public static final int HuPoint = 1;
	public static final int HuMultiple = 2;

	private void calcHu (MJSetPos mSetPos,int hu) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		mCalcEndMap.put(HuMultiple, 2);
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			setDianPao(mSetPos);
			mCalcEndMap.put(HuMultiple, 1);
			mCalcEndMap.put(HuPoint, hu);
			calcPoint(mSetPos,mCalcEndMap,false);
		} else if (MJHuOpType.TianHu.equals(mSetPos.getmHuOpType())) {
			this.tianHuPoint = NPMJPoint.TianHu.value();
			mCalcEndMap.put(HuPoint, hu + this.tianHuPoint);
			calcPoint(mSetPos,mCalcEndMap,true);
		} else {
			mCalcEndMap.put(HuPoint, hu);
			calcPoint(mSetPos,mCalcEndMap,true);
		}
		
		
	}
		
	@Override
	public int calcPoint(boolean isZhuang,HashMap<Integer, Integer> mCalcEndMap) {
		int huPoint = mCalcEndMap.get(HuPoint);
		int huMultiple = mCalcEndMap.get(HuMultiple);
		int calcPoint = 0;
		if(isZhuang) {
			calcPoint = (jinGangPoint + gangPoint + anGangPoint) * huMultiple + this.diFenPoint * huPoint;
		} else {
			calcPoint = (jinGangPoint + gangPoint + anGangPoint) * huMultiple + this.diFenPoint * huPoint;
		}
		return calcPoint;
	}
	
	public void calcAllPoint (MJSetPos mSetPos) {
		int calcPoint = this.gangPoint + this.anGangPoint + this.jinGangPoint;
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


	public int getJieGangPoint() {
		return jieGangPoint;
	}


	public void setJieGangPoint(int jieGangPoint) {
		this.jieGangPoint = jieGangPoint;
	}







	
	
	
	
}
