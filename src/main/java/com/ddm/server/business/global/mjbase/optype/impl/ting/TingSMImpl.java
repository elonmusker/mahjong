package com.ddm.server.business.global.mjbase.optype.impl.ting;

import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.impl.AbsTing;

import java.util.List;

public class TingSMImpl extends AbsTing {



	public boolean tingHu(MJSetPos mSetPos,List<MJCard> allCardList, int cardType) {
		if (MJActHuMrg.getQingYiSe(MJActHuMrg.NORMAL).checkHuCard(mSetPos,allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getJinLongHu(MJActHuMrg.NORMAL).checkLongQue(mSetPos,allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getJinQueHu(MJActHuMrg.NORMAL).checkJinQue(mSetPos,allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getWuShuiHu(MJActHuMrg.NORMAL).checkWuShuiHu(mSetPos, allCardList, 5, cardType)) {
			return true;
		} else if (MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanZiMoHu(mSetPos,allCardList,cardType)) {
			return true;

		}
		return false;
	}
	
	


	
	
	

}
