package com.ddm.server.business.global.mjbase.optype.impl.ting;

import com.ddm.common.cenum.mj.MJOpEnum.MJ_DDHu;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_DaDuiPeng;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.impl.AbsTing;

import java.util.List;

/**
 * 南平光泽
 * @author Huaxing
 *
 */
public class TingNPGZImpl extends AbsTing {



	public boolean tingHu(MJSetPos mSetPos,List<MJCard> allCardList, int cardType) {		
		if (MJActHuMrg.getDaPengDui(MJ_DaDuiPeng.DaSanYuan.value()).checkHuCard(mSetPos,allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getDDHu(MJ_DDHu.HHDDHu.value()).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getQingYiSe(MJActHuMrg.NORMAL).checkHuCard(mSetPos,allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getDDHu(MJActHuMrg.NORMAL).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getDaPengDui(MJActHuMrg.NORMAL).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos, allCardList, false, cardType) && mSetPos.sizePrivateCard() == 1) {
			return true;
		} else if (MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos, allCardList, false, cardType)) {
			return true;
		}
		
		return false;
	}
	
	



	
	
	

}
