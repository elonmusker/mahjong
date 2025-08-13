package com.ddm.server.business.global.mjbase.optype.impl.ting;

import com.ddm.common.cenum.mj.MJOpEnum.MJ_DDHu;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_SSBK;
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
public class TingZJJHImpl extends AbsTing {


	public boolean tingHu(MJSetPos mSetPos,List<MJCard> allCardList, int cardType) {		
		if (MJActHuMrg.getDaPengDui(MJActHuMrg.NORMAL).checkHuCard(mSetPos,allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getDDHu(MJ_DDHu.HHDDHu.value()).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getDDHu(MJActHuMrg.NORMAL).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getSsbk(MJActHuMrg.NORMAL).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getSsbk(MJ_SSBK.SSBK_Qing.value()).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getHunYiSe(MJActHuMrg.NORMAL).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getLuanFeng(MJActHuMrg.NORMAL).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanZiMoHu(mSetPos, allCardList, cardType)) {
			return true;
		}
		return false;
	}
	
	



	
	
	

}
