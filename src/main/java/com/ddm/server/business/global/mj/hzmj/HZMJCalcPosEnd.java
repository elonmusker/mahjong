package com.ddm.server.business.global.mj.hzmj;

import com.ddm.common.cenum.mj.MJCEnum.HZMJCfg.HZZhuaMa;
import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class HZMJCalcPosEnd extends AbsCalcPosEnd {
	private int zhongMa = 0;
	private int gangPoint = 0;
	private int anGangPoint = 0;
	private int lianZhuangPoint = 0;
	private int jieGangPoint = 0; 
	private int eachHuPoint = 0;
	private List<Integer> maCardList = new ArrayList<>(); //扎码的牌
	public void calcPosEnd (MJSetPos mSetPos) {
		calcGang(mSetPos);
		calcHuPoint(mSetPos);
		calcHu(mSetPos);
	}
	
	public void calcPosPoint (MJSetPos mSetPos) {
		mSetPos.setEndPoint(mSetPos.getEndPoint() + mSetPos.getDeductPoint());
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
				MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(fromPos).getmSetPos();
				mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 3);
				mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 3);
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
	

	
	private void calcHu (MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
			break;
		case QGH:
		case ZiMo:
		case DDHu:
		case FHZ:
			calcHu(mSetPos,2);
			break;
		default:
			break;
		}
	}
	

	private void calcHu (MJSetPos mSetPos,int hu) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		if (MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())) {
			calcPoint(mSetPos,mCalcEndMap,false);
		} else {
			calcPoint(mSetPos,mCalcEndMap,true);
		}
	}
		
	@Override
	public int calcPoint(boolean isZhuang,HashMap<Integer, Integer> mCalcEndMap) {
		return this.eachHuPoint;
	}
	





	// 结算胡牌得分
	public void calcHuPoint(MJSetPos mSetPos){
		if (mSetPos.getHuType() == HuType.NotHu){
			return;
		}
		HuType hType = mSetPos.getHuType();
		HZMJSetCard hSetCard= (HZMJSetCard) mSetPos.getMJSetRoom().getMJSetCard();
		
		// 计算无鬼加码
		int addMa = 0;

		
		// 计算中码
		// 4红中
		this.zhongMa = hSetCard.calcZhongMaCnt(addMa, hType == HuType.FHZ);
		this.maCardList = hSetCard.calcZhongMaList(addMa, hType == HuType.FHZ);
		HZMJRoom<?> hRoom = (HZMJRoom<?>) mSetPos.getMJSetRoom().getRoom();
		// 总码数 对应分数
		if (hRoom.isZhuaMa(HZZhuaMa.Ymqz)){
			this.eachHuPoint = zhongMa + 2;
		}
		else {
			this.eachHuPoint = 2 * zhongMa + 2;
		}
	}



	public int getGangPoint() {
		return gangPoint;
	}


	public int getAnGangPoint() {
		return anGangPoint;
	}

	public int getLianZhuangPoint() {
		return lianZhuangPoint;
	}

	public void setLianZhuangPoint(int lianZhuangPoint) {
		this.lianZhuangPoint = lianZhuangPoint;
	}


	public int getEachHuPoint() {
		return eachHuPoint;
	}


	public void setEachHuPoint(int eachHuPoint) {
		this.eachHuPoint = eachHuPoint;
	}


	public int getZhongMa() {
		return zhongMa;
	}


	public int getJieGangPoint() {
		return jieGangPoint;
	}


	public List<Integer> getMaCardList() {
		return maCardList;
	}
	
	
	
}
