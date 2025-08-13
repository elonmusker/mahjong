package com.ddm.server.business.global.mjbase.hutype.ygmj;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.YGMJCfg.YGMJWf;
import com.ddm.common.server.common.utils.CommMath;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 *  1、德国七星十三烂：手中14张牌中，东南西北中发白各一张，其余的牌（万筒条）间隔大于2，比如（147、148、149、158、159、169、258、259、269、369），且没有宝牌（或者宝牌当自身在用）；
 *	2、带宝七星十三烂：手中14张牌中，东南西北中发白各一张，其余的牌（万筒条）间隔大于2，比如（147、148、149、158、159、169、258、259、269、369），有宝牌，且宝牌没当自身在用；
 *	2、德国十三烂：手中14张牌中，（万筒条）间隔大于2，比如（147、148、149、158、159、169、258、259、269、369），且没有宝牌（或者宝牌当自身在用）；
 *	3、带宝十三烂：手中14张牌中，（万筒条）间隔大于2，比如（147、148、149、158、159、169、258、259、269、369），有宝牌，且宝牌没当自身在用；
 * @author Huaxing
 *
 */
public class SSLHu_YGImpl extends AbsHuCard implements HuCard {
	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		//检查是否吃碰杠
		if (mSetPos.sizePublicCardList() > 0)
			return false;
		boolean isWanfa = mSetPos.getRoom().getWanfa() == YGMJWf.DBH.ordinal() ? true : false;
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, isWanfa);
		if (null == mCardInit)
			return false;
		return checkSSL(mCardInit.getAllCardInts(),mCardInit.getTotalJin(),false);
	}
	
	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		//检查是否吃碰杠
		if (mSetPos.sizePublicCardList() > 0)
			return ReturnHuEnum.Not;
		boolean isWanfa = mSetPos.getRoom().getWanfa() == YGMJWf.DBH.ordinal() ? true : false;
		// 检查是否平胡，并且胡任意牌。
		if (this.isAllHu(mSetPos) && cardType > 0) {
			isWanfa = false;
		}
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, isWanfa,false);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		
		if (mCardInit.sizeJins() == 0) {
			if (checkSSL(mCardInit.getAllCardInts(),mCardInit.getTotalJin(),true)) {
				//德国七星十三烂
				return ReturnHuEnum.QX_SSL_Not;
			} else if (checkSSL(mCardInit.getAllCardInts(),mCardInit.getTotalJin(),false)) {
				//德国十三烂
				return ReturnHuEnum.SSL_Not;
			}
		} else {
			if (checkSSL(mCardInit.getAllCardInts(),mCardInit.getTotalJin(),false)) {	
				
				//如果有财检查是否财归
				MJCardInit mInit =mCaiGui(new ArrayList<>(mCardInit.getAllCardInts()),mCardInit.getJins(),mCardInit.getTotalJin());
				if (mInit != null) {
					if (checkSSL(mInit.getAllCardInts(),mInit.sizeJins(),true)) {
						//德国七星十三烂
						return ReturnHuEnum.QX_SSL_Not;
					} else if (checkSSL(mInit.getAllCardInts(),mInit.sizeJins(),false)) {
						//德国十三烂
						return ReturnHuEnum.SSL_Not;
					}
				}
				//带宝七星十三烂
				if (checkSSL(mCardInit.getAllCardInts(),mCardInit.getTotalJin(),true)) {
					return ReturnHuEnum.QX_SSL_Jin;
				}
				//带宝十三烂
				return ReturnHuEnum.SSL_Jin;
			}
		}
		return ReturnHuEnum.Not;
	}
	
	
	
	/**
	 * 检查十三烂
	 * @param allCards
	 * @param totalJin
	 * @return
	 */
	private boolean checkSSL (List<Integer> allCards,int totalJin,boolean isQX) {
		Map<Boolean, List<Integer>> partitioned = allCards
				.stream().collect(Collectors.partitioningBy(e -> e >= 40));
		if (null == partitioned)
			return false;
		if (checkFeng(partitioned.get(true), totalJin,isQX)
				&& checkCard(partitioned.get(false))) {
			return true;
		}
		return false;
	}
	
	/**
	 * 检查风牌
	 * 检查是否东南西北中发白各一张
	 * @param cardList
	 * @param totalJin
	 * @param 是否 七星
	 * @return
	 */
	public boolean checkFeng(List<Integer> cardList, int totalJin,boolean isQX) {
		//检查是否有重复的牌
		if (!CommMath.notHasSame(cardList))
			return false;
		int sizeCard = cardList.size();
		//如果7张大牌，七星
		if (sizeCard == 7 && isQX) {
			return true;
		} else if (sizeCard > 0 && !isQX) {
			return true;
		}
		for (int i = 1; i <= totalJin; i++) {
			int sCard = sizeCard + i;
			if (sCard >0 && !isQX) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 检查牌间距
	 * 
	 * @param cardList
	 * @return
	 */
	public boolean checkCard(List<Integer> cardList) {
		if (!CommMath.notHasSame(cardList))
			return false;
		CommMath.getSort(cardList, false);
		
		int cardTypeI = 0;
		int cardTypeJ = 0;
		for (int i = 0, sizeI = cardList.size(); i < sizeI; i++) {
			for (int j = i + 1, sizeJ = cardList.size(); j < sizeJ; j++) {
				cardTypeI = cardList.get(i) / 10;
				cardTypeJ = cardList.get(j) / 10;
				if (cardTypeI != cardTypeJ) {
					continue;
				}
				if (cardList.get(i) - cardList.get(j) <= 2) {
					return false;
				}
				
				break;
			}
		}
		return true;
	}	
}
