package com.ddm.server.business.global.mjbase.hutype.abs;

import com.ddm.common.server.common.utils.CommMath;
import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 十三不靠
 * @author Huaxing
 *
 */
public abstract class AbsSSBK extends AbsHuCard{
	
	public abstract boolean checkFeng(List<Integer> cardList, int totalJin);
	
	protected boolean checkSSBK (MJCardInit mCardInit,MJSetPos mSetPos) {
		HashMap<Integer, List<Integer>> BTJAllmap= HuUtil.getInstance().checkBTJAll(mCardInit.getAllCardInts(),mSetPos.jinTypes());
		if (null == BTJAllmap) {
			if (checkSSBK(mCardInit.getAllCardInts(),mCardInit.sizeJins()))
				return true;
		} else {
			for (int i = 0 ;i<BTJAllmap.size();i++) {
				if (checkSSBK(BTJAllmap.get(i),mCardInit.sizeJins())) 
					return true;
			}
		}
			
		return false;
		
	}
	
	/**
	 * 检查用户是否胡
	 * @param allCards
	 * @param totalJin
	 * @return
	 */
	protected boolean checkSSBK (List<Integer> allCards,int totalJin) {
		Map<Boolean, List<Integer>> partitioned = allCards
				.stream().collect(Collectors.partitioningBy(e -> e >= 40));
		if (null == partitioned)
			return false;
		if (checkFeng(partitioned.get(true), totalJin)
				&& checkCard(partitioned.get(false))) {
			return true;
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
