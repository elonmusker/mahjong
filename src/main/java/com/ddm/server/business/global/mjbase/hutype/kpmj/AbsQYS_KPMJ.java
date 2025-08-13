package com.ddm.server.business.global.mjbase.hutype.kpmj;

import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.Arrays;
import java.util.List;

public abstract class AbsQYS_KPMJ extends AbsHuCard{
	
	public static final List<Integer> WA_LONG = Arrays.asList(11,12,13,14,15,16,17,18,19);
	public static final List<Integer> TI_LONG = Arrays.asList(21,22,23,24,25,26,27,28,29);
	public static final List<Integer> TO_LONG = Arrays.asList(31,32,33,34,35,36,37,38,39);


	// 检查清一色-扣牌麻将
	public boolean checkQysKPMJ (List<Integer> allCards) {
		// 如果 碰杠的牌次数 >= 2，那么无法形成 一条龙
		boolean isTab = false;
		if (allCards.containsAll(WA_LONG)){
			isTab = true;
		} else if (allCards.containsAll(TI_LONG)){
			isTab = true;
		} else if  (allCards.containsAll(TO_LONG)){
			isTab = true;
		}
		return isTab;
	}
}
