package com.ddm.server.business.global.mjbase.hutype.hbyx;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_DDHu;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsQYS;

import java.util.List;

/**
 * 豪华七对清一色
 * 
 * @author Huaxing
 *
 */
public class HYS_HDD_HBYXImpl extends AbsQYS {

	
	
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos,List<MJCard> allCardList,int cardType,OpHuEnum opHuEnum) {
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
			
		if (!checkQYS(mSetPos,mCardInit,false)) {
			return ReturnHuEnum.Not;
		}
		if (ReturnHuEnum.Normal.equals(MJActHuMrg.getDDHu(MJ_DDHu.HHDDHu_HBYX.value()).checkHuCard(mSetPos, allCardList, cardType, opHuEnum)))
			return ReturnHuEnum.Normal;
		return ReturnHuEnum.Not;

	}

	
	
}
