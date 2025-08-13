package com.ddm.server.business.global.mj.ssmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.SSMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.SSMJCfg.SSMJWf;
import com.ddm.server.business.global.mjbase.MJCardEnum.SSMJPoint;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * 石狮
 * @author Huaxing
 *
 */
public class SSMJCalcPosEnd extends AbsCalcPosEnd {
	
	private int huaPoint = 0;
	private int gangPoint = 0;
	private int anGangPoint = 0;
	private int jinPoint = 0;
	@SuppressWarnings("unused")
	private int lianZhuangPoint = 0;
	@SuppressWarnings("unused")
	private int diFenPoint = 0;
	
	private int zhuang;
	private int xian;
	
	public void calcPosEnd (MJSetPos mSetPos) {
		SSMJRoomSet qRoomSet = (SSMJRoomSet) mSetPos.getMJSetRoom();
		this.zhuang = qRoomSet.getZhuang() + qRoomSet.lianZhuang();
		this.xian = qRoomSet.getXian();
		this.lianZhuangPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId() ? qRoomSet.lianZhuang() : 0;
		this.diFenPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId() ? qRoomSet.getZhuang() : xian;
		calcJin(mSetPos);
		calcHua(mSetPos);
		
		if (mSetPos.getMJSetRoom().getRoom().RoomCfg(SSMJCfg.HuaGang))
			calcHuaGang(mSetPos);
		
		calcGang(mSetPos);
		calcHu(mSetPos);
		
		
		
	}
	
	/**
	 * 计算花
	 * @param mSetPos
	 */
	private void calcHua (MJSetPos mSetPos) {
		this.huaPoint += mSetPos.sizeHua();
	}
	
	private void calcHuaGang (MJSetPos mSetPos) {
		List<Integer> cxqd = Arrays.asList(5501, 5601, 5701, 5801);
		List<Integer> mlzj = Arrays.asList(5101, 5201, 5301, 5401);
		
		List<Integer> huaList = new ArrayList<Integer>(mSetPos.getHuaList());
		if (huaList.containsAll(cxqd)) {
			huaList.removeAll(cxqd);
			this.gangPoint += 2;
		} else if (huaList.containsAll(mlzj)) {
			huaList.removeAll(mlzj);
			this.gangPoint += 2;
		}
		int  huaSize = huaList.size() + this.jinPoint ;
		huaSize -= 4;
		if (huaSize == 0) {
			this.gangPoint += 1;
		} else if (huaSize > 0) {
			this.gangPoint += huaSize;
		}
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
		this.jinPoint += mSetPos.isJinCard();
	}
	
	private void calcHu (MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case DanYou:
			calcHu(mSetPos,SSMJPoint.DanYou.value(),SSMJPoint.DanYouPint.value());
			break;
		case ShuangYou:
			calcHu(mSetPos,SSMJPoint.ShuangYou.value(),SSMJPoint.ShuangYouPint.value());
			break;
		case SanYou:
			calcHu(mSetPos,SSMJPoint.SanYou.value(),SSMJPoint.SanYouPint.value());
			break;
		case TianHu:
			calcHu(mSetPos,SSMJPoint.TianHu.value(),0);
			break;
		case SanJinDao:
			calcHu(mSetPos,SSMJPoint.SanJinDao.value(),0);
			break;
		case PingHu:
			calcHu(mSetPos,SSMJPoint.PingHu.value(),0);
			break;
		case ZiMo:
			calcHu(mSetPos,SSMJPoint.ZiMo.value(),0);
			break;
		case QGH:
			calcHu(mSetPos,SSMJPoint.QGH.value(),0);
		default:
			break;
		}
	}
	public static final int HuPoint = 1;
	public static final int HuMultiple = 2;
	private void calcHu (MJSetPos mSetPos,int hu,int huPoint) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		mCalcEndMap.put(HuMultiple, hu);
		mCalcEndMap.put(HuPoint, huPoint);

		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			setDianPao(mSetPos);
			if (SSMJWf.Dan.ordinal() == mSetPos.getMJSetRoom().getRoom().getWanfa()) {
				calcPoint(mSetPos,mCalcEndMap,false);
			} else if (SSMJWf.Quan.ordinal() == mSetPos.getMJSetRoom().getRoom().getWanfa()) {
				calcPoint(mSetPos,mCalcEndMap,true);
			}
		} else if (MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())) {
			calcPoint(mSetPos,mCalcEndMap,false);
		} else {
			calcPoint(mSetPos,mCalcEndMap,true);
		}
	}
		
	@Override
	public int calcPoint(boolean isZhuang,HashMap<Integer, Integer> mCalcEndMap) {
		int calcPoint = 0;
		if(isZhuang) {
			calcPoint = (this.zhuang + this.huaPoint + this.gangPoint + this.anGangPoint + this.jinPoint ) * mCalcEndMap.get(HuMultiple) + mCalcEndMap.get(HuPoint);
		} else {
			calcPoint = (this.xian + this.huaPoint + this.gangPoint + this.anGangPoint + this.jinPoint ) * mCalcEndMap.get(HuMultiple) + mCalcEndMap.get(HuPoint);
		}
		return calcPoint;
	}
	
	public int getHuaPoint() {
		return huaPoint;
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







	
	
	
	
}
