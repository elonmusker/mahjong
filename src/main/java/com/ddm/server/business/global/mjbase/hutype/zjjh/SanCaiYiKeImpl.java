package com.ddm.server.business.global.mjbase.hutype.zjjh;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.*;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 金华麻将
 * 三财一刻：有三张财神时，而这三正财神不起替牌作用，只当普通刻子。3倍
 * @author Huaxing
 *
 */
public class SanCaiYiKeImpl extends AbsHuCard implements HuCard{
	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return false;
		if (mCardInit.getTotalJin() == 3) {
			return checkHu(mSetPos,mCardInit);
		}
		return false;
	}

	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		
		if (mCardInit.getTotalJin() == 3) { 
			if (checkHu(mSetPos,mCardInit)) {
				return ReturnHuEnum.Cai_Gui3;
			}
		}
		return ReturnHuEnum.Not;
	}


	private boolean checkHu (MJSetPos mSetPos,MJCardInit mCardInit) {
		List<Integer> allCards = new ArrayList<Integer>();
		allCards.addAll(mCardInit.getAllCardInts());
		allCards.addAll(mCardInit.getJins());
		if (!MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanHuCard(allCards, 0, mSetPos.jinTypes())) {
			if (!checkChi(mSetPos)) 
				return false;
 			if (!HuKeUtil.getInstance().checkKeHu(allCards, 0)) 
 				return false;
		}
		return true;
	}
	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private boolean checkChi(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			if (type == OpType.Chi.value()) {
				return false;
			}
		}
		return true;
	}

}
