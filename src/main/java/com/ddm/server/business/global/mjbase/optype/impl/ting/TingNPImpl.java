package com.ddm.server.business.global.mjbase.optype.impl.ting;

import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.impl.AbsTing;

import java.util.List;

public class TingNPImpl extends AbsTing {



	public boolean tingHu(MJSetPos mSetPos,List<MJCard> allCardList, int cardType) {
		if (MJActHuMrg.getQingYiSe(MJActHuMrg.NORMAL).checkHuCard(mSetPos,allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getDDHu(MJActHuMrg.NORMAL).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos,allCardList,true, cardType)) {
			return true;
		}
		return false;
	}
	
	

	
	
	

}
