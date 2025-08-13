package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsQYS;

import java.util.List;

/**
 * 混一色
 * 
 * @author Huaxing
 *
 */
public class HunYiSeImpl extends AbsQYS {

	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return false;
		return checkHYS(mSetPos, mCardInit);
	}

	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return ReturnHuEnum.Not;

		if (mCardInit.sizeJins() == 0) {
			if (checkHYS(mSetPos, mCardInit)) {
				return ReturnHuEnum.Not_Jin;
			}
		} else {
			if (checkHYS(mSetPos, mCardInit)) {
				// 如果有财检查是否财归
				for (int i = mCardInit.getTotalJin() - 1; i >= 0; i--) {
					MJCardInit mInit = mCaiGui(mCardInit.getAllCardInts(),
							mCardInit.getJins(), i + 1);
					if (mInit != null) {
						if (checkHYS(mSetPos, mInit)) {
							return ReturnHuEnum.valueOf(3 + i);
						}
					}
				}
				return ReturnHuEnum.Normal;
			}
		}

		return ReturnHuEnum.Not;

	}

	private boolean checkHYS(MJSetPos mSetPos, MJCardInit mCardInit) {
		if (!checkQYS(mSetPos, mCardInit, true)) {
			return false;
		}
		List<Integer> allInt = HuUtil.getInstance().checkDanBaiBan(
				mCardInit.getAllCardInts(), mSetPos.jinTypes());
		if (null == allInt) {
			allInt = mCardInit.getAllCardInts();
		}
		
		if (HuUtil.getInstance().checkBaiBanHuCard(allInt,
				mCardInit.getTotalJin(), mSetPos.jinTypes())) {
			return true;
		}
		return false;
	}


}
