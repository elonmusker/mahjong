package com.ddm.server.business.global.mjbase.hutype.impl;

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
public class HaoHuaDDHuImpl extends AbsHuCard implements HuCard {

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
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		if (mSetPos.sizePublicCardList() > 0)
			return ReturnHuEnum.Not;
		if (!isGang(mCardInit.getAllCardInts()))
			return ReturnHuEnum.Not;

		if (mCardInit.sizeJins() == 0) {
			// 如果无财
			if (HuDuiUtil.getInstance().checkDuiHu(mCardInit.getAllCardInts(),
					mCardInit.getTotalJin())) {
				return ReturnHuEnum.Not_Jin;
			}
		} else {
			if (HuDuiUtil.getInstance().checkDuiHu(mCardInit.getAllCardInts(),
					mCardInit.getTotalJin())) {
				// 如果有财检查是否财归
				for (int i = mCardInit.getTotalJin() - 1; i >= 0; i--) {
					MJCardInit mInit = mCaiGui(mCardInit.getAllCardInts(),
							mCardInit.getJins(), i + 1);
					if (mInit != null) {
						if (HuDuiUtil.getInstance().checkDuiHu(
								mInit.getAllCardInts(), mInit.sizeJins())) {
							return ReturnHuEnum.valueOf(3 + i);
						}
					}
				}
				return ReturnHuEnum.Normal;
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
