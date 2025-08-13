package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;
import com.ddm.server.business.global.mjbase.optype.TingCard;

import java.util.ArrayList;
import java.util.List;

public abstract class AbsTing implements TingCard{
	/**
	 * 听所有胡
	 * @param mSetPos 用户
	 * @param allCardList 所有牌
	 * @param cardType 头牌
	 * @return
	 */
	public abstract boolean tingHu(MJSetPos mSetPos,List<MJCard> allCardList, int cardType);
	
	/**
	 * 检查听到的牌
	 * @param mSetPos
	 * @param allCardList
	 * @return
	 */
	public List<Integer> absCheckTingCard(MJSetPos mSetPos,List<MJCard> allCardList) {
		List<Integer> ret = new ArrayList<>();
		MJCardInit mInit = mSetPos.mjCardInit(true);
		if (null == mInit)
			return ret;
		if (mSetPos.jinTypes().size() <= 0)
			return ret;

		boolean isHu = true;
		if (mSetPos.jinTypes().get(0) != AbsMJSetCard.NOT_JIN) {
			isHu = tingHu(mSetPos,allCardList,mSetPos.jinTypes().get(0));
			if (!isHu)
				return ret;
			ret.addAll(mSetPos.jinTypes());	
		}

		// 遍历其他牌
		for (int type : HuUtil.CheckTypes) {
			isHu = tingHu(mSetPos,allCardList,type);
			if (isHu) {
				if (mSetPos.jinTypes().contains(type)) {
					continue;
				} else {
					if (!ret.contains(type))
						ret.add(type);
				}

			}

		}
		return ret;
	}

	/**
	 * 检查听到的“金”牌
	 * @param mSetPos
	 * @param allCardList
	 * @return
	 */
	public List<Integer> absTingJinCard(MJSetPos mSetPos,List<MJCard> allCardList) {
		List<Integer> tings = absCheckTingCard(mSetPos,allCardList);
		if (tings.size() == mSetPos.jinTypes().size()) {
			if (mSetPos.jinTypes().containsAll(tings)) {
				tings.clear();
				return tings;
			}
		}
		return tings;
	}

	/**
	 * 检查是否有听到牌
	 * @param mSetPos
	 * @return
	 */
	public boolean absCheckTingList(MJSetPos mSetPos) {
		if (mSetPos.getHuCardTypes().size() > 0) {
			mSetPos.cleanTingList();
			return false;
		}
		
		List<Integer> tings = new ArrayList<Integer>();
		tings = tingList(mSetPos,tings, 0);
		if (tings.size() > 0) {
			mSetPos.cleanTingList();
			mSetPos.setTingList(tings);
			return true;
		}
		mSetPos.cleanTingList();
		return false;
	}

	/**
	 * 听列表
	 * 
	 * @param lists
	 *            列表
	 * @param idx
	 *            下标
	 * @return
	 */
	public List<Integer> tingList(MJSetPos mSetPos,List<Integer> lists, int idx) {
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
		List<Integer> tingList = absCheckTingCard(mSetPos,allCards);
		idx++;
		// 判断听牌数
		if (tingList.size() > 0) {
			lists.add(cardId);
			return tingList(mSetPos,lists, idx);
		}
		return tingList(mSetPos,lists, idx);
	}

	
	@Override
	public List<Integer> checkTingCard(MJSetPos mSetPos,List<MJCard> allCardList) {
		return absCheckTingCard(mSetPos,allCardList);
	}

	@Override
	public List<Integer> tingJinCard(MJSetPos mSetPos,List<MJCard> allCardList) {
		return absTingJinCard(mSetPos,allCardList);
	}
	
	@Override
	public boolean checkTingList(MJSetPos mSetPos) {
		return absCheckTingList(mSetPos);
	}

}
