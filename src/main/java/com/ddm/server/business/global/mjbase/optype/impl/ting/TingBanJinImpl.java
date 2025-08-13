package com.ddm.server.business.global.mjbase.optype.impl.ting;

import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.impl.AbsTing;

import java.util.List;

public class TingBanJinImpl extends AbsTing {

	@Override
	public boolean tingHu(MJSetPos mSetPos,List<MJCard> allCardList, int cardType) {
		if (MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanZiMoHu(mSetPos,allCardList,cardType)) {
			return true;
		}
		return false;
	}
	

	

	
	
	

}
