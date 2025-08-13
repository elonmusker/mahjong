package com.ddm.server.business.global.mjbase.hutype.hbyx;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.HuDuiUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.List;

/**
 * 对对胡
 * 
 * @author Huaxing
 *
 */
public class DDHu_HBYXImpl extends AbsHuCard implements HuCard {

	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		// 检查是否有碰杠吃
		if (mSetPos.sizePublicCardList() > 0)
			return false;
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return false;
		return HuDuiUtil.getInstance().checkDuiHu(mCardInit.getAllCardInts(),
				mCardInit.getTotalJin());

	}

	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		// 检查是否有碰杠吃
		if (mSetPos.sizePublicCardList() > 0)
			return ReturnHuEnum.Not;
		MJCardInit mCardInit = mSetPos.mjCardInit(allCardList, true);
		if (null == mCardInit)
			return ReturnHuEnum.Not;

		List<Integer> allCards = mCardInit.getAllCardInts();
		int totalJin = mCardInit.getTotalJin();
		if (cardType > 0) {
			if (OpHuEnum.Jin.equals(opHuEnum)) {
				if (mSetPos.jinTypes().contains(cardType)) {
					totalJin += 1;
				} else {
					allCards.add(cardType);
				}
			} else {
				allCards.add(cardType);
			}
		}
		
		
		if (HuDuiUtil.getInstance().checkDuiHu(allCards,totalJin)) {
			return ReturnHuEnum.Normal;
		}
		return ReturnHuEnum.Not;

	}
}
