package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.List;

public class CaiGuiHuImpl extends AbsHuCard  {	
	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		MJCardInit mCardInit = mCardInit(mSetPos,allCardList,cardType,true);
		if (null == mCardInit) 
			return ReturnHuEnum.Not;
		if (mCardInit.sizeJins() == 0) {
			if (HuUtil.getInstance().checkBaiBanHuCard(mCardInit.getAllCardInts(),mCardInit.getTotalJin(), mSetPos.jinTypes()))
				return ReturnHuEnum.Not_Jin;
		} else {
			if (HuUtil.getInstance().checkBaiBanHuCard(mCardInit.getAllCardInts(),mCardInit.getTotalJin(), mSetPos.jinTypes())) {
				// 如果有财检查是否财归
				for (int i = mCardInit.getTotalJin() - 1; i >= 0; i--) {
					MJCardInit mInit = mCaiGui(mCardInit.getAllCardInts(),mCardInit.getJins(), i + 1);
					if (mInit != null) {
						if (HuUtil.getInstance().checkBaiBanHuCard(mInit.getAllCardInts(),mInit.getTotalJin(), mSetPos.jinTypes()))
							return ReturnHuEnum.valueOf(3 + i);
						}
					}
				return ReturnHuEnum.Normal;
			}
			
		}
		return ReturnHuEnum.Not;
	}
}
