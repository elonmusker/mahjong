package com.ddm.server.business.global.mjbase.hutype.zjjh;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.server.common.utils.CommMath;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsSSBK;

import java.util.List;


/**
 *  十三不靠：东、南、西、北、中、发、白任意五张各有一张，加其余至少相隔两张的牌。平胡可6张风牌；
 * @author Huaxing
 *
 */
public class SSBKImpl extends AbsSSBK implements HuCard {
	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		
		if (mSetPos.sizePublicCardList() > 0)
			return false;
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return false;

		return checkSSBK(mCardInit,mSetPos);
	}
	
	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		if (mSetPos.sizePublicCardList() > 0)
			return ReturnHuEnum.Not;
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		
		if (mCardInit.sizeJins() > 0) {
			if (checkSSBK(mCardInit,mSetPos)) {
				return ReturnHuEnum.Normal;
			}
		} else {
			if (checkSSBK(mCardInit,mSetPos)) {	
				if (mSetPos.jinTypes().get(0) >= 40) {
					//如果有财检查是否财归
					for (int i = mCardInit.getTotalJin()-1 ;i>=0;i--) {
						MJCardInit mInit =mCaiGui(mCardInit.getAllCardInts(),mCardInit.getJins(),i+1);
						if (mInit != null) {
							if (checkSSBK(mInit,mSetPos)) {
								return ReturnHuEnum.valueOf(3+i);
							}
						}
					}
				}
				return ReturnHuEnum.Normal;
			}
		}
		return ReturnHuEnum.Not;
	}
	
	

	/**
	 * 检查风牌
	 * 
	 * @param cardList
	 * @param totalJin
	 * @return
	 */
	public boolean checkFeng(List<Integer> cardList, int totalJin) {
		if (!CommMath.notHasSame(cardList))
			return false;
		int sizeCard = cardList.size();
		if (sizeCard == 5 || sizeCard == 6) {
			return true;
		} else if (sizeCard > 6) {
			return false;
		}
		for (int i = 1; i <= totalJin; i++) {
			int sCard = sizeCard + i;
			if (sCard == 5 || sCard == 6) {
				return true;
			}
		}
		return false;
	}


}
