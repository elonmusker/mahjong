package com.ddm.server.business.global.mjbase.hutype.abs;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class AbsQYS extends AbsHuCard{
	
	
	protected boolean checkQYS(MJSetPos mSetPos, MJCardInit mCardInit,boolean isBaiBan) {
		List<Integer> allInt = null;
		if (isBaiBan) {
			allInt = HuUtil.getInstance().checkDanBaiBan(mCardInit.getAllCardInts(), mSetPos.jinTypes());
		} else {
			allInt = mCardInit.getAllCardInts();
		}
		if (null == allInt) {
			allInt = mCardInit.getAllCardInts();
		}		
		List<Integer> cInt = new ArrayList<Integer>();
		for (int cardId : allInt) {
			int cardt = cardId / 10;
			hunYiSe(cardt, cInt);
		}
		List<Integer> publicCardList = publicCardList(mSetPos);
		cInt.addAll(publicCardList);

		Map<Integer, Long> map = cInt.stream().collect(
				Collectors.groupingBy(p -> p, Collectors.counting()));
		if (null == map)
			return false;

		if (map.size() == 1) {
			return true;
		}
		return false;
	}

	public void hunYiSe(int cardType, List<Integer> cInt) {
		if (MJCardCfg.WANG.ordinal() == cardType) {
			cInt.add(MJCardCfg.WANG.ordinal());
		} else if (MJCardCfg.TIAO.ordinal() == cardType) {
			cInt.add(MJCardCfg.TIAO.ordinal());
		} else if (MJCardCfg.TONG.ordinal() == cardType) {
			cInt.add(MJCardCfg.TONG.ordinal());
		}
	}

	public List<Integer> publicCardList(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		List<Integer> list = new ArrayList<Integer>();
		for (List<Integer> publicCards : publicCardList) {
			for (int card : publicCards) {
				int cardType = card / 1000;
				if (cardType > 0) {
					list.add(cardType);
				}
			}
		}
		return list;
	}

}
