package com.ddm.server.business.global.mjbase.hutype.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.*;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsQYS;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 豪华七对清一色
 * 
 * @author Huaxing
 *
 */
public class HYS_HDD_QDImpl extends AbsQYS {

	public boolean checkHuCard(MJSetPos mSetPos,List<MJCard> allCardList,int cardType){
		MJCardInit mCardInit = mSetPos.mjCardInit(allCardList, true);
		if (null == mCardInit)
			return false;
		if (cardType > 0) {
			if (mSetPos.jinTypes().contains(cardType)) {
				mCardInit.addJins(cardType);
			} else {
				mCardInit.addCardInts(cardType);
			}
		}
			
		if (!checkQYS(mSetPos,mCardInit,false)) {
			return false;
		}
		boolean result = MJActHuMrg.getDDHu(MJActMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
		if (!result) {
			result = HuUtil.getInstance().checkZiMoHu(mSetPos, allCardList, true, cardType);
		}
		return result;
	}

	@Override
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
		List<Integer> publicCardList = publicCardList(mSetPos, mCardInit);
		cInt.addAll(publicCardList);

		Map<Integer, Long> map = cInt.stream().collect(
				Collectors.groupingBy(p -> p, Collectors.counting()));
		if (null == map)
			return false;

		if (map.size() == 2) {
			map.remove(MJCardCfg.FENG.ordinal());
			if (map.size() == 1) {
				return true;
			}
		}
		return false;
	}
	@Override
	public void hunYiSe(int cardType, List<Integer> cInt) {
		if (MJCardCfg.WANG.ordinal() == cardType) {
			cInt.add(MJCardCfg.WANG.ordinal());
		} else if (MJCardCfg.TIAO.ordinal() == cardType) {
			cInt.add(MJCardCfg.TIAO.ordinal());
		} else if (MJCardCfg.TONG.ordinal() == cardType) {
			cInt.add(MJCardCfg.TONG.ordinal());
		}else if(MJCardCfg.FENG.ordinal() == cardType) {
			cInt.add(MJCardCfg.FENG.ordinal());
		}
	}
	
	
	public List<Integer> publicCardList(MJSetPos mSetPos, MJCardInit mCardInit) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		List<Integer> list = new ArrayList<Integer>();
		for (List<Integer> publicCards : publicCardList) {
			if (publicCards.get(0) == OpType.NiuPai.value()) {
				if (isAllJin(mSetPos.jinTypes(), publicCards)) {
					list.add(MJCardCfg.FENG.ordinal());
				} else {
					for (int card : publicCards) {
						int cardType = card / 1000;
						if (cardType > 0) {
							if (mCardInit.getJins().contains(card/100)) {
								list.add(MJCardCfg.FENG.ordinal());
							} else {
								list.add(cardType);
							}
						}
					}
				}
			}else{
				for (int card : publicCards) {
					int cardType = card / 1000;
					if (cardType > 0) {
						if (mCardInit.getJins().contains(card/100)) {
							list.add(MJCardCfg.FENG.ordinal());
						} else {
							list.add(cardType);
						}
					}
				}
			}
		}
		return list;
	}
	
	
	/**
	 * 判断是否都是进
	 * */
	public boolean isAllJin(List<Integer> jinTypes, List<Integer> publicCards){
		for (int i = 3; i < publicCards.size(); i++) {
			if (!jinTypes.contains(publicCards.get(i)/100)) {
				return false;
			}
		}
		return true;
	}
}
