package com.ddm.server.business.global.mjbase.hutype.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.HuDuiUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 豪华对对胡
 * 
 * @author Huaxing
 *
 */
public class HHDD_QDImpl extends AbsHuCard implements HuCard {

	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return false;
		if (mSetPos.sizePublicCardList() > 0)
			return false;
		if (!isGang(mCardInit.getAllCardInts()))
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
		int jinCard = 0;
		if (cardType > 0) {
			if (OpHuEnum.Jin.equals(opHuEnum)) {
				if (mSetPos.jinTypes().contains(cardType)) {
					totalJin += 1;
				} else {
					allCards.add(cardType);
				}
			} else {
				if (mSetPos.jinTypes().contains(cardType))
					jinCard += 1;
				allCards.add(cardType);
			}
		}

		if (jinCard + totalJin == 4) {
			for (int i = jinCard; i < 4; i++) {
				allCards.add(mSetPos.jinTypes().get(0));
			}

			if (HuDuiUtil.getInstance().checkDuiHu(allCards, 0)) {
				return ReturnHuEnum.Normal;
			} else {
				Integer JCard = mSetPos.jinTypes().get(0);
				for (int i = jinCard; i < 4; i++) {
					allCards.remove(JCard);
				}
				if (isGang(allCards)) {
					if (HuDuiUtil.getInstance().checkDuiHu(allCards, totalJin)) {
						return ReturnHuEnum.Normal;
					}
				}
			}

		} else {
			if (isGang(allCards)) {
				if (HuDuiUtil.getInstance().checkDuiHu(allCards, totalJin)) {
					return ReturnHuEnum.Normal;
				}
			}
			
			if (totalJin > 0) {
				if (HuDuiUtil.getInstance().checkDuiHu(allCards, totalJin)) {
					Map<Integer, Long> map = allCards.stream().collect(
							Collectors.groupingBy(p -> p, Collectors.counting()));
					if (null == map)
						return ReturnHuEnum.Not;
					
					boolean isGang = false;
					for (Long gang : map.values()) {
						if (gang + totalJin == 4) {
							isGang = true;
						}
					}
					return  isGang ? ReturnHuEnum.Normal : ReturnHuEnum.Not;
				}
			}

		}

		return ReturnHuEnum.Not;

	}

	private boolean isGang(List<Integer> allCards) {
		Map<Integer, Long> map = allCards.stream().collect(
				Collectors.groupingBy(p -> p, Collectors.counting()));
		if (null == map)
			return false;
		boolean isGang = false;
		for (Long gang : map.values()) {
			if (gang == 4) {
				isGang = true;
				break;
			}
		}
		if (!isGang)
			return false;
		return isGang;
	}
}
