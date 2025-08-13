package com.ddm.server.business.global.mjbase.optype.impl.ting;

import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.impl.AbsTing;

import java.util.List;

public class TingNormalImpl extends AbsTing  {
	
	public boolean tingHu(MJSetPos mSetPos,List<MJCard> allCardList, int cardType) {
		return MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos,allCardList,true, cardType);
	}
	
	



}
