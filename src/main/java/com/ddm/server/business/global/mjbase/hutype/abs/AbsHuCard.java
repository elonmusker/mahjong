package com.ddm.server.business.global.mjbase.hutype.abs;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;

import java.util.List;

/**
 * 胡
 * @author Huaxing
 *
 */
public abstract class AbsHuCard implements HuCard {

	/**
	 * 获取玩家牌型数据和金数量
	 * 
	 * @param mSetPos
	 *            玩家
	 * @param allCardList
	 *            手上牌
	 * @param cardType
	 *            头牌
	 * @param isJin
	 *            是否金
	 * @return
	 */
	public MJCardInit mCardInit(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, boolean isJin) {
		MJCardInit mCardInit = mSetPos.mjCardInit(allCardList, isJin);
		if (null == mCardInit)
			return mCardInit;
		if (cardType > 0) {
			if (isJin) {
				if (mSetPos.jinTypes().contains(cardType)) {
					mCardInit.addJins(cardType);
				} else {
					mCardInit.addCardInts(cardType);
				}
			} else {
				mCardInit.addCardInts(cardType);
			}		
		}
		
		return mCardInit;
	}

	
	/**
	 * 获取玩家牌型数据和金数量
	 * 
	 * @param mSetPos
	 *            玩家
	 * @param allCardList
	 *            手上牌
	 * @param cardType
	 *            头牌
	 * @param isJin
	 *            是否金
	 * @return
	 */
	public MJCardInit mCardInit(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, boolean isJin,boolean isOutCardJin) {
		MJCardInit mCardInit = mSetPos.mjCardInit(allCardList, isJin);
		if (null == mCardInit)
			return mCardInit;
		if (cardType > 0) {
			if (isOutCardJin) {
				if (mSetPos.jinTypes().contains(cardType)) {
					mCardInit.addJins(cardType);
				} else {
					mCardInit.addCardInts(cardType);
				}
			} else {
				mCardInit.addCardInts(cardType);
			}		
		}
		
		return mCardInit;
	}

	
	/**
	 * 财归
	 * 
	 * @param mSetPos
	 *            玩家
	 * @param allCardList
	 *            手上牌
	 * @param cardType
	 *            头牌
	 * @param isJin
	 *            是否金
	 * @return
	 */
	public MJCardInit mCaiGui(List<Integer> allCardInts,List<Integer> jins, int jinNum) {
		MJCardInit mCardInit = new MJCardInit(allCardInts, jins);
		if (mCardInit.sizeJins() == 0)
			return null;
		if (mCardInit.sizeJins() >= jinNum) {
			for (int i = 0 ;i<jinNum;i++) {
				if (mCardInit.sizeJins() >0) {
					mCardInit.addCardInts(mCardInit.getJins().remove(0));
				}
			}
			return mCardInit;
		}
		return null;
	}	

	/**
	 * 是否胡所有牌
	 * @param mSetPos
	 * @return
	 */
	public boolean isAllHu (MJSetPos mSetPos) {
		return mSetPos.sizeHuCardTypes() >= 34;
	}
	
	
	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {		
		return false;
	}

	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		return ReturnHuEnum.Not;
	}


}
