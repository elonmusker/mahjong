package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsQYS;

import java.util.List;

/**
 * 检查混一色
 * @author Huaxing
 *
 */
public class CheckHYSImpl extends AbsQYS {
	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return false;
		return checkQYS(mSetPos, mCardInit, true);
	}

	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		// TODO Auto-generated method stub
		return null;
	}

	
}
