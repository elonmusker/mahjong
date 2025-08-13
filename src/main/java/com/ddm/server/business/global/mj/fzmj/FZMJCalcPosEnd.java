package com.ddm.server.business.global.mj.fzmj;

import com.ddm.common.cenum.mj.MJCEnum.FZMJCfg.FZMJWf;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJCardEnum.FZMJPoint;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;

import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class FZMJCalcPosEnd extends AbsCalcPosEnd {
	


	
	private int huaPoint = 0;
	private int gangPoint = 0;
	private int jinPoint = 0;
	private int huPoint = 0;
	private int diFenPoint = 0;
	@SuppressWarnings("unused")
	private int lianZhuangPoint = 0;
	
	private int xian = 0;
	private int zhuang = 0;
	
	public void calcPosEnd (MJSetPos mSetPos) {
		FZMJRoomSet fRoomSet = (FZMJRoomSet) mSetPos.getMJSetRoom();
		this.xian = fRoomSet.getXian();
		this.zhuang = fRoomSet.getZhuang() + fRoomSet.lianZhuang();
		this.lianZhuangPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId() ? fRoomSet.lianZhuang() : 0;
		this.diFenPoint = this.xian;
		

		
		calcHua(mSetPos);
		calcGang(mSetPos);
		calcJin(mSetPos);
		calcHu(mSetPos);
	}
	
	/**
	 * 计算花
	 * @param mSetPos
	 */
	private void calcHua (MJSetPos mSetPos) {
	
		List<Integer> cxqd = Arrays.asList(5501, 5601, 5701, 5801);
		List<Integer> mlzj = Arrays.asList(5101, 5201, 5301, 5401);
		
		List<Integer> huaList = new ArrayList<Integer>(mSetPos.getHuaList());
		if (huaList.containsAll(cxqd)) {
			huaList.removeAll(cxqd);
			this.huaPoint += 6;
		} else if (huaList.containsAll(mlzj)) {
			huaList.removeAll(mlzj);
			this.huaPoint += 6;
		}
		
		List<Integer> huaGang = new ArrayList<Integer>();
		for (int hua : huaList) {
			int huaType = hua/100;
			huaGang.add(huaType);
		}
		
		Map<Integer, Long> huaMap = huaGang.stream().collect(
				Collectors.groupingBy(p -> p, Collectors.counting()));
		if (null == huaMap)
			return;
		
		Iterator<Entry<Integer, Long>> entries = huaMap.entrySet().iterator();   
		while (entries.hasNext()) {  
		    Entry<Integer, Long> entry = entries.next();  
		    if (entry.getValue() == 4) {
		    	this.huaPoint +=6;
		    } else {
		    	this.huaPoint +=entry.getValue();
		    }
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
				this.gangPoint +=2;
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
			break;
		case QingYiSe:
			calcHu(mSetPos,FZMJPoint.QingYiSe.value()*this.diFenPoint);
			break;
		case HunYiSe:
			calcHu(mSetPos,FZMJPoint.HunYiSe.value()*this.diFenPoint);
			break;
		case JinLong:
			calcHu(mSetPos,FZMJPoint.JinLong.value()*this.diFenPoint);
			break;
		case JinQue:
			calcHu(mSetPos,FZMJPoint.JinQue.value()*this.diFenPoint);
			break;
		case WHuaWGang:
			calcHu(mSetPos,FZMJPoint.WHuaWGang.value()*this.diFenPoint);
			break;
		case YiZhangHua:
			calcHu(mSetPos,FZMJPoint.YiZhangHua.value()*this.diFenPoint);
			break;
		case TianHu:
			calcHu(mSetPos,FZMJPoint.TianHu.value()*this.diFenPoint);
			break;
		case QiangJin:
			calcHu(mSetPos,FZMJPoint.QiangJin.value()*this.diFenPoint);
			break;
		case SanJinDao:
			calcHu(mSetPos,FZMJPoint.SanJinDao.value()*this.diFenPoint);
			break;
		case PingHu:
			calcHu(mSetPos,FZMJPoint.PingHu.value());
			break;
		case ZiMo:
			calcHu(mSetPos,FZMJPoint.ZiMo.value());
			break;
		default:
			break;
		}
	}
		
	public static final int HuPoint = 1;
	public static final int HuDouble = 2;
	public static final int HuMultiple = 3;

	private void calcHu (MJSetPos mSetPos,int huPoint) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		this.huPoint = huPoint;
		mCalcEndMap.put(HuPoint, huPoint);
		mCalcEndMap.put(HuDouble, 1);
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			mCalcEndMap.put(HuMultiple, 1);
			if (FZMJWf.Quan.ordinal() == mSetPos.getMJSetRoom().getRoom().getWanfa()) {
				calcPoint (mSetPos,mCalcEndMap,true);
			} else {
				if (FZMJWf.Dan.ordinal() == mSetPos.getMJSetRoom().getRoom().getWanfa()) {
					calcPoint (mSetPos,mCalcEndMap,false);
				} else {
					mCalcEndMap.put(HuDouble, 2);
					calcPoint (mSetPos,mCalcEndMap,false);
				}
			}
		} else {
			mCalcEndMap.put(HuMultiple, 2);
			calcPoint (mSetPos,mCalcEndMap,true);
		}
	}
	
	@Override
	public int calcPoint(boolean isZhuang,HashMap<Integer, Integer> mCalcEndMap) {
		int huDouble = mCalcEndMap.get(HuDouble);
		int huMultiple = mCalcEndMap.get(HuMultiple);
		int huPoint = mCalcEndMap.get(HuPoint);
		int countPoint = this.huaPoint + this.jinPoint + this.gangPoint;
		int calcPoint = 0;
		if (isZhuang) {
			calcPoint = ((countPoint + this.zhuang ) * huMultiple + huPoint)* huDouble;
		} else {
			calcPoint = ((countPoint + this.xian ) * huMultiple + huPoint) * huDouble;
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


	public int getHuPoint() {
		return huPoint;
	}



	
	
	
	
}
