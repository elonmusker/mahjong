package com.ddm.server.business.global.mjbase.hutype.zjjh;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.*;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 财神头：有两张财神时，而这两张财神不起替牌作用，只当普通的刻子，3倍
 * @author Huaxing
 *
 */
public class CaiShenTouImpl extends AbsHuCard implements HuCard{

	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return false;
		
		return checkCST(mSetPos,mCardInit);
	}

	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		if (checkCST(mSetPos,mCardInit)) {
			return ReturnHuEnum.Cai_Gui2;
		}
		return ReturnHuEnum.Not;
	}

	private boolean checkCST (MJSetPos mSetPos,MJCardInit mCardInit) {
		if (mCardInit.getTotalJin() == 2) {
			return checkHu(mSetPos,mCardInit);
		} else if (mCardInit.getTotalJin() == 3) {
			MJCardInit mInit = mCaiGui(mCardInit.getAllCardInts(),mCardInit.getJins(),2);
			return checkHu(mSetPos,mInit);
		}
		return false;
	}

	private boolean checkHu (MJSetPos mSetPos,MJCardInit mCardInit) {
		List<Integer> checkHuList = new ArrayList<Integer>();
		int jinNum = 0;
		if (mCardInit.sizeJins() == 2) {
			checkHuList.addAll(mCardInit.getAllCardInts());
			checkHuList.addAll(mCardInit.getJins());
			jinNum = 0;
		} else {
			checkHuList.addAll(mCardInit.getAllCardInts());
			jinNum = 1;
		}
		
		
		if (!MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanHuCard(checkHuList,jinNum, mSetPos.jinTypes())) {
			if (mSetPos.sizePublicCardList() > 0 ) 
				return false;
 			if (!HuDuiUtil.getInstance().checkDuiHu(checkHuList, jinNum)) {
 				return false;
			}
		}
		return true;

		
		
	}

}
