package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpAType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.PTMJCfg;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.YouJinHuCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 莆田麻将 游金
 * @author Huaxing
 *
 */
public class YouJinPTImpl implements YouJinHuCard {
	
	/**
	 * 听游金
	 * 
	 * @return
	 */
	public boolean tingYouJin(MJSetPos setPos) {
		if (OpType.DanYou.equals(setPos.getOpType())) {
			return false;
		}
		
		List<Integer> lists = new ArrayList<Integer>();
		lists = tingYouList(setPos, lists, 0);		
		List<Integer> jinList = getJinList(lists, setPos.jinTypes());
		if (jinList.size() > 0) {
			lists.removeAll(jinList);
			if (lists.size() > 0) {
				setPos.setTingYouList(lists);
				return true;
			}
		} else if (lists.size() > 0) {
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
		List<Integer> tingList = null;
		if (mSetPos.getRoom().RoomCfg(PTMJCfg.BaiBanTiJin)) {
			tingList = MJActMrg.getTing(MJ_Ting.BaiBan.value()).checkTingCard(mSetPos,allCards);
		} else {
			tingList = MJActMrg.getTing(MJActMrg.NORMAL).checkTingCard(mSetPos,allCards);
		}
		idx++;
		// 判断听牌数
		if (tingList.size() >= 34) {
			lists.add(cardId);
			return tingYouList(mSetPos, lists, idx);
		}
		return tingYouList(mSetPos, lists, idx);
	}

		
	public boolean checkDanYou (MJSetPos setPos) {
		if (setPos.getHuCardTypes().size() >= 34) {
			boolean isHu = false;
			if (setPos.getRoom().RoomCfg(PTMJCfg.BaiBanTiJin)) {
				isHu = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanZiMoHu(setPos, setPos.allCards(),0);
			} else {
				isHu = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(setPos, setPos.allCards(),true,0);
			}
			if (setPos.isJinCard() > 0 && isHu) {
				setPos.setOpType(OpAType.DanYou);
				return true;
			} else {
				setPos.setOpType(OpAType.Not);
				return false;
			}
		}
		setPos.setOpType(OpAType.Not);
		return false;
	}
	
	public boolean checkYouJin (MJSetPos setPos,int youJin) {
		if (youJin == 1) {
			return checkDanYou(setPos);
		} else if (youJin == 3) {
			if (setPos.isJinCard() >= 3) {
				return checkDanYou(setPos);
			}
		}
		return false; 
	}
	


}