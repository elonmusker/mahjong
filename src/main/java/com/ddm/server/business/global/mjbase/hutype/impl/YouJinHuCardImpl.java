package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpAType;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.YouJinHuCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 游金白板替金
 * @author Huaxing
 *
 */
public class YouJinHuCardImpl implements YouJinHuCard {
	
	/**
	 * 听游金
	 * 
	 * @return
	 */
	public boolean tingYouJin(MJSetPos setPos) {
		List<Integer> lists = new ArrayList<Integer>();
		lists = tingYouList(setPos, lists, 0);		
		List<Integer> jinList = getJinList(lists, setPos.jinTypes());
		if (jinList.size() > 0) {
			setPos.setTingYouList(jinList);
			return true;
		} else if (lists.size() > 0) {
			if (OpAType.ShuangYou.equals(setPos.getOpType()) || OpAType.SanYou.equals(setPos.getOpType())) {
				setPos.cleanTingYouList();
				return false;
			}
			setPos.setTingYouList(lists);
			return true;
		}
		setPos.cleanTingYouList();
		return false;
	}

	/**
	 * 获取金列表
	 * 
	 * @param lists
	 * @return
	 */
	private List<Integer> getJinList(List<Integer> lists, List<Integer> Jins) {
		List<Integer> jinList = new ArrayList<Integer>();
		for (int i = 0, size = lists.size(); i < size; i++) {
			int cardType = lists.get(i) / 100;
			if (Jins.contains(cardType))
				jinList.add(lists.get(i));
		}
		return jinList;
	}

	/**
	 * 听游金列表
	 * 
	 * @param lists
	 *            列表
	 * @param idx
	 *            下标
	 * @return
	 */
	private List<Integer> tingYouList(MJSetPos mSetPos, List<Integer> lists,
			int idx) {
		// 获取所有牌
		List<MJCard> allCards = mSetPos.allCards();
		// 如果牌的下标 == 所有牌 -1
		if (allCards.size() == idx)
			return lists;
		// 获取牌ID
		int cardId = allCards.get(idx).cardID;
		// 移除一张牌
		allCards.remove(idx);
		// 听牌
		List<Integer> tingList = MJActMrg.getTing(MJ_Ting.BaiBan.value()).checkTingCard(mSetPos,allCards);
		idx++;
		// 判断听牌数
		if (tingList.size() >= 34) {
			lists.add(cardId);
			return tingYouList(mSetPos, lists, idx);
		}
		return tingYouList(mSetPos, lists, idx);
	}

	public boolean isYouJin(MJSetPos setPos,int youNum) {	
		if (!setPos.isOutJinCard())
			return false;
		
		List<Integer> outCardList = new ArrayList<Integer>(setPos.getOutCardIDs());
		List<Integer> integers = new ArrayList<Integer>();
		//遍历出所有打出的花
		for (int j = 0; j < outCardList.size(); j++) {
			if ((outCardList.get(j) / 100) >= setPos.getMJSetCard().getHuaType()) {
				integers.add(outCardList.get(j));
			}
		}
		//移除所有打出的花
		outCardList.removeAll(integers);
		//获取打出的中牌数（除花）
		int outCardSize = outCardList.size();
		if (outCardSize <= 0)
			return false;
		int startOutCard = outCardSize - youNum;
		if (startOutCard < 0)
			return false;
		int count = 0;
		//起始位置，结束位置
		List<Integer> cardNum = outCardList.subList(startOutCard,outCardSize);
		Collections.reverse(cardNum);
		for (int cardId : cardNum) {
			int cardType = cardId / 100;
			if (cardType == 0)
				break;
			if (setPos.jinTypes().contains(cardType)) {
				count++;
			} else {
				break;
			}
		}
		
		if (youNum == 2 && count == 1) {
			setPos.setOpType(OpAType.ShuangYou);
			return true;
		} else if (youNum == 3 && count == 2) {
			setPos.setOpType(OpAType.SanYou);
			return true;
		}
		
		return false;

	}
		
	public boolean checkDanYou (MJSetPos setPos) {
		if (setPos.getHuCardTypes().size() >= 34)
			if (setPos.isJinCard() > 0 && MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanZiMoHu(setPos, setPos.allCards(),0)) {
				return true;
			} else {
				return false;
			}
		return false;
	}
	
	public boolean checkYouJin (MJSetPos setPos,int youJin) {
		if (youJin == 1) {
			return checkDanYou(setPos);
		} else {
			List<Integer> tings = MJActMrg.getTing(MJ_Ting.BaiBan.value()).checkTingCard(setPos,setPos.allCards());
			if (setPos.getHuCardTypes().size() >= 34 || tings.size() >= 34) {
				if (isYouJin(setPos,youJin)) {
					if (setPos.isJinCard() > 0 && MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanZiMoHu(setPos, setPos.allCards(), 0)) {
						return true;
					} else {
						setPos.cleanOpType();
						return false;
					}
				}
			}
			setPos.cleanOpType();
			return false;
		}
	}
	


}
