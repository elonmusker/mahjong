package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.JinGangHu;

import java.util.List;

/**
 * 金杠
 * @author Huaxing
 *
 */
public class JinGangHuImpl implements JinGangHu{

	@Override
	public boolean checkJinGang(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		MJCardInit mCardInit = mSetPos.mjCardInit(allCardList, true);
		if (null == mCardInit)
			return false;
		List<Integer> allCards = mCardInit.getAllCardInts();
	 	int totalJin = mCardInit.getTotalJin();
	 	
	 	if (cardType > 0) {
	 		if (mSetPos.jinTypes().contains(cardType)) {
	 			totalJin += 1;
	 		} else {
	 			allCards.add(cardType);
	 		}
	 	}
	 	
	 	if (totalJin >= 4) {
			return HuUtil.getInstance().checkZiMoHu(mSetPos,allCardList, true,cardType);
	 	}
		return false;
	}

}
