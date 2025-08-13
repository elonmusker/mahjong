package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.hutype.SSYHuCard;

import java.util.ArrayList;
import java.util.List;

public class SSYHuCardImpl implements SSYHuCard {
	/**
	 * 检查十三幺  一万-九万 ，一条-九条，一筒-九筒
	 */
	private static List<Integer> CheckSSY  = new ArrayList<Integer>();
	static {
		CheckSSY.add(11);CheckSSY.add(19);
		CheckSSY.add(21);CheckSSY.add(29);
		CheckSSY.add(31);CheckSSY.add(39);
	}
	
	private static List<Integer> tingSSY = new ArrayList<Integer>();
	static {
		tingSSY.add(11);tingSSY.add(19);
		tingSSY.add(21);tingSSY.add(29);
		tingSSY.add(31);tingSSY.add(39);
		tingSSY.add(41);tingSSY.add(42);
		tingSSY.add(43);tingSSY.add(44);
		tingSSY.add(45);tingSSY.add(46);
		tingSSY.add(47);


	}
	
	private boolean checkSSYTing  = false;
	
	
	/**
	 * 十三幺
	 */
	public boolean checkShiSanYao (int cardType,List<MJCard> allCards,List<Integer> Jins) {
		MJCardInit  mCardInit = init(allCards,Jins);
		if (null == mCardInit)
			return false;
		
		//十三幺，牌组记录
		List<Integer> ssyList = new ArrayList<Integer>();
		//十三幺，重复数量
		List<Integer> ssyCount = new ArrayList<Integer>();
		
		for (int i = 0,size = mCardInit.getAllCardInts().size(); i<size;i++) {
			//如果 牌型 大于 40 
			if (mCardInit.getAllCardInts().get(i) > 40) {
				//检查如果没有重复的数据，则添加
				if (!ssyList.contains(mCardInit.getAllCardInts().get(i))) {
					ssyList.add(mCardInit.getAllCardInts().get(i));
				} else {
					//判断重复次数，如果 >= 1 
					if (ssyCount.size() >= 1)
						return false;
					ssyCount.add(mCardInit.getAllCardInts().get(i));
				}		
			} else {
				//检查 是否有和 checkSSY 重复的数据
				if (CheckSSY.contains(mCardInit.getAllCardInts().get(i))) {
					if (!ssyList.contains(mCardInit.getAllCardInts().get(i))) {
						ssyList.add(mCardInit.getAllCardInts().get(i));
					} else {
						if (ssyCount.size() >= 1)
							return false;
						ssyCount.add(mCardInit.getAllCardInts().get(i));
					}
					
				}
			}
		}
		ssyList.addAll(ssyCount);
		if (ssyList.size() + mCardInit.getTotalJin() != 14)
			return false;	
		
		setCheckSSYTing(true);
		return true;
	}

	
	
	/**
	 * 初始化
	 * @param allCards
	 * @param Jins
	 * @return
	 */
	public MJCardInit init (List<MJCard> allCards,List<Integer> Jins) {
		List<Integer> allCardInts = new ArrayList<>();
		int totalJin = 0;
		if (null == allCards)
			return null;
		
		for (MJCard mjCard : allCards){	
			if (mjCard == null || Jins == null)
				continue;
			if (Jins.size() <= 0)
				continue;
			if (Jins.contains(mjCard.type)){
				totalJin += 1;
				continue;
			}
			allCardInts.add(mjCard.type);
		}
		return new MJCardInit(allCardInts,totalJin);
	}

	public boolean isCheckSSYTing() {
		return checkSSYTing;
	}

	public void setCheckSSYTing(boolean checkSSYTing) {
		this.checkSSYTing = checkSSYTing;
	}
}
