package com.ddm.server.business.global.mjbase.hutype.hbyx;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class PiHu_HBYXImpl extends AbsHuCard {
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {		
		MJCardInit mCardInit = mSetPos.mjCardInit(allCardList, true);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		if (cardType > 0) {
			if (OpHuEnum.Jin.equals(opHuEnum)) {
				if (mSetPos.jinTypes().contains(cardType)) {
					mCardInit.addJins(cardType);
				} else {
					mCardInit.addCardInts(cardType);
				}
			} else {
				mCardInit.addCardInts(cardType);
			}		
		}

		List<Integer> allCards = mCardInit.getAllCardInts();
		Collections.sort(allCards, new Comparator<Integer>() {
			@Override
			public int compare(Integer o1, Integer o2) {
				// 从小到大
				return o1 - o2;
			}
		});
		
		if (HuUtil.getInstance().check3nP2(allCards, mCardInit.getTotalJin())) {
			return ReturnHuEnum.Normal;
		} else {
			return ReturnHuEnum.Not;
		}

		
	}

}
