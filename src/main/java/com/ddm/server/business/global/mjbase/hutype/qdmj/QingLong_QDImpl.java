package com.ddm.server.business.global.mjbase.hutype.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.server.common.utils.CommMath;
import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 边坎吊
 * 平胡：普通平胡
 * 
 * @author Administrator
 *
 */
public class QingLong_QDImpl extends AbsLong_QDMJ  implements HuCard {
	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		MJCardInit mCardInit = this.mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return false;
		if (HuUtil.getInstance().checkHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin())) {
			// 检查是否纯色龙
			
			if (this.checkQysKPMJ(mCardInit.getAllCardInts(), mCardInit.getTotalJin(), mCardInit.getJins())) {
				return true;
			} else {
				return false;
			}
		}
		return false;
	}

	// 检查清一色-扣牌麻将
	public boolean checkQysKPMJ (List<Integer> allCards, int totalJin,List<Integer> jins) {
		// 如果 碰杠的牌次数 >= 2，那么无法形成 一条龙
		boolean isTab = false;
		List<Integer> listCards = new ArrayList<>(allCards);
		listCards.addAll(jins);
		if (isContainsAll(listCards, WA_LONG, totalJin, jins)){
			isTab = checkLongHu(listCards,WA_LONG, totalJin, jins);
		} else if (isContainsAll(listCards, TI_LONG, totalJin, jins)){
			isTab = checkLongHu(listCards,TI_LONG, totalJin, jins);
		} else if  (isContainsAll(listCards, TO_LONG, totalJin, jins)){
			isTab = checkLongHu(listCards,TO_LONG, totalJin, jins);
		}
		return isTab;
	}
	
	/**
	 * 判断链表里面是否有某一数组
	 * */
	public boolean isContainsAll(List<Integer> allCards,List<Integer> cardLong, int totalJin,List<Integer> jins) {
		Iterator<Integer> it = null;
		Integer mCard = null;
		List<Integer> cardLongs = new ArrayList<>(cardLong);
		for (Integer cardType :allCards) {
			it = cardLongs.iterator(); // 创建迭代器
			while (it.hasNext()) { // 循环遍历迭代器
				mCard = it.next();
				if (mCard == cardType) {
					it.remove();
					break;
				}
			}
		}
		if (cardLongs.size() <= totalJin) {
			return true;
		}
		return false;
	}
	
	// 去掉 一条龙，检查是否可以胡牌
	public boolean checkLongHu (List<Integer> allCards,List<Integer> cardLong, int totalJin,List<Integer> jins) {
		List<Integer> aCards = new ArrayList<>(allCards);
		Integer mCard = null;
		Iterator<Integer> it = null;
		int count = 0;
		for (Integer cardType :cardLong) {
			it = aCards.iterator(); // 创建迭代器
			while (it.hasNext()) { // 循环遍历迭代器
				mCard = it.next();
				if (mCard == cardType) {
					it.remove();
					count++;
					break;
				}
			}
		}
		
		count = getJinCount(aCards, jins) - cardLong.size() + count;
		if (HuUtil.getInstance().checkHu(aCards, count)) {
			System.out.println("sss");
			return true;
		}
		return false;
	}
	
	public int getJinCount(List<Integer> aCards,List<Integer> jins) {
		int count = 0;
		for (int i = 0; i < aCards.size() ; ) {
			if (jins.contains(aCards.get(i))) {
				count++;
				aCards.remove(i);
			}else{
				i++;
			}
		}
		return count;
	}
		
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {	
		MJCardInit mCardInit = this.mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		// 检查胡
		if (HuUtil.getInstance().checkHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin())) {
			
			// 检查是否纯色龙
			if (this.checkQysKPMJ(mCardInit.getAllCardInts())) {
				return ReturnHuEnum.QYS_Long;
			} else {
				return ReturnHuEnum.Normal;
			}
			
		}
		return ReturnHuEnum.Not;
	}

	/**
	 * 首牌
	 * @return
	 */
	public int handCard (MJSetPos mSetPos,int cardType) {
		//检查牌类型 > 0
		if (cardType > 0) {
			return cardType;
		}  else {
			// 获取首牌
			return mSetPos.getHandCard().type;
		}	
	}
	
	/**
	 * 检查边坎吊
	 */
	public ReturnHuEnum checkBKT (List<Integer> srcCards,int type) {
		CommMath.getSort(srcCards, true);
		//检查左顺子
		if (this.matchShunLeft(srcCards,type)) {
			return ReturnHuEnum.Bian_Hu;
		}
		//检查中间顺子
		if (this.matchShunMid(srcCards,type)) {
			return ReturnHuEnum.Kan_Hu;
		}
		//检查右顺子
		if (this.matchShunRight(srcCards,type)) {
			return ReturnHuEnum.Bian_Hu;
		}
		return ReturnHuEnum.Diao_Hu;
	}
	 
	
	/**
	 * 检查吊
	 * @param srcCards 牌
	 * @param type 类型
	 * @return
	 */
	public boolean matchHang(List<Integer> srcCards, Integer type) {
		List<Integer> newMatched = new ArrayList<>();
		newMatched.add(type);
		newMatched.add(type);
		
		// 检查顺子，是否有对子牌
		if (srcCards.containsAll(newMatched)) {
			return true;
		} else {
			return false;
		}
	}

	
	/**
	 * 检查左顺子
	 * @param srcCards 牌
	 * @param type 类型
	 * @return
	 */
	public boolean matchShunLeft(List<Integer> srcCards, Integer type) {
		List<Integer> newMatched = new ArrayList<>();
		if (type % 10 + 1 > 9 || type % 10 + 2 > 9)
			return false;
		if (type % 10 != 7)
			return false;
			
		Integer right1 = type + 1;
		Integer right2 = type + 2;
		newMatched.add(type);
		newMatched.add(right1);
		newMatched.add(right2);
		// 检查顺子，是否牌靠左边
		if (srcCards.containsAll(newMatched)) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 检查中间顺子
	 * @param srcCards 牌
	 * @param type 类型
	 * @return
	 */
	public boolean matchShunMid(List<Integer> srcCards, Integer type) {
		List<Integer> newMatched = new ArrayList<>();
		if (type % 10 + 1 > 9 || type % 10 - 1 < 1)
			return false;
		Integer right1 = type + 1;
		Integer left1 = type - 1;
		newMatched.add(right1);
		newMatched.add(type);
		newMatched.add(left1);
		// 检查顺子，是否牌靠中间
		if (srcCards.containsAll(newMatched)) {
			return true;
		} else {
			return false;
		}
	}
	
	/**
	 * 检查右顺子
	 * @param srcCards 牌
	 * @param type 类型
	 * @return
	 */
	public boolean matchShunRight(List<Integer> srcCards, Integer type) {
		List<Integer> newMatched = new ArrayList<>();
		if (type % 10 - 1 < 1 || type % 10 - 2 < 1)
			return false;
		
		if (type % 10 != 3)
			return false;
		
		Integer left1 = type - 1;
		Integer left2 = type - 2;
		newMatched.add(left1);
		newMatched.add(left2);
		newMatched.add(type);
		// 检查顺子，是否牌靠右边
		if (srcCards.containsAll(newMatched)) {
			return true;
		} else {
			return false;
		}
	}	

}
