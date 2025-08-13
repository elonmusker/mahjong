package com.ddm.server.business.global.mjbase.hutype.qdmj;

import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class AbsLong_QDMJ extends AbsHuCard{
	
	public static final List<Integer> WA_LONG = Arrays.asList(11,12,13,14,15,16,17,18,19);
	public static final List<Integer> TI_LONG = Arrays.asList(21,22,23,24,25,26,27,28,29);
	public static final List<Integer> TO_LONG = Arrays.asList(31,32,33,34,35,36,37,38,39);


	// 检查清一色-扣牌麻将
	public boolean checkQysKPMJ (List<Integer> allCards) {
		// 如果 碰杠的牌次数 >= 2，那么无法形成 一条龙
		boolean isTab = false;
		if (allCards.containsAll(WA_LONG)){
			isTab = checkLongHu(allCards,WA_LONG);
		} else if (allCards.containsAll(TI_LONG)){
			isTab = checkLongHu(allCards,TI_LONG);
		} else if  (allCards.containsAll(TO_LONG)){
			isTab = checkLongHu(allCards,TO_LONG);
		}
		return isTab;
	}
	
	// 去掉 一条龙，检查是否可以胡牌
	public boolean checkLongHu (List<Integer> allCards,List<Integer> cardLong) {
		List<Integer> aCards = new ArrayList<>(allCards);
		Integer mCard = null;
		Iterator<Integer> it = null;
		for (Integer cardType :cardLong) {
			it = aCards.iterator(); // 创建迭代器
			while (it.hasNext()) { // 循环遍历迭代器
				mCard = it.next();
				if (mCard == cardType) {
					it.remove();
					break;
				}
			}
		}
		
		
		if (HuUtil.getInstance().checkHu(aCards, 0)) {
			return true;
		}
		return false;
	}

	
	
	
}
