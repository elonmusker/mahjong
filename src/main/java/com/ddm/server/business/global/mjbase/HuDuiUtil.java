package com.ddm.server.business.global.mjbase;

import com.ddm.common.server.common.utils.CommString;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 对子
 * @author Huaxing
 *
 */
public class HuDuiUtil {

	private volatile static HuDuiUtil singleton;

	private HuDuiUtil() {
	}

	public static HuDuiUtil getInstance() {
		if (singleton == null) {
			synchronized (HuDuiUtil.class) {
				if (singleton == null) {
					singleton = new HuDuiUtil();
				}
			}
		}
		return singleton;
	}



	
	/**
	 * 检查对胡
	 * @param allCardInts
	 * @param Jins
	 * @param totalJin
	 * @param cardType
	 * @return
	 */
	public boolean checkDuiHu(List<Integer> allCards, int totalJin) {		
		Collections.sort(allCards, new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
            	// 从小到大
                return o1 - o2;
            }
        });
		return check3nP2(allCards,totalJin);
	}
	
	
	public boolean check3nP2(List<Integer> allCards, int totalJin) {

		if (allCards.size() <= 0 && totalJin > 0)
			return true;

		List<String> resultList = new ArrayList<>();
		List<Integer> typeList = new ArrayList<>(); // 计算牌的品类
		int lastType = -1;
		for (int type : allCards) {
			if (type != lastType) {
				typeList.add(type);
				lastType = type;
			}
		}

		// 遍历每种牌
		for (Integer type : typeList) {
			List<Integer> dui = new ArrayList<>();
			List<Integer> leftCards = new ArrayList<>(allCards);
			leftCards.remove(type);
			dui.add(type);
			int leftJin = totalJin;
			if (leftCards.contains(type)) {
				leftCards.remove(type);
				dui.add(type);
			} else {
				if (leftJin == 0)
					continue;
				leftJin -= 1;
				dui.add(0);
			}

			List<List<Integer>> matched = new ArrayList<>();
			//
			matchThird(resultList, 0, dui, matched, leftJin, leftCards);
		}

		return resultList.size() > 0;
	}

	public void matchThird(List<String> resultList, int tabCnt,
			List<Integer> dui, List<List<Integer>> matched, int leftJin,
			List<Integer> leftCards) {
		if (leftCards.size() == 0 && leftJin % 2 == 0) {
			String end = CommString.join(",", dui);
			for (List<Integer> match : matched) {
				end += "  :  " + CommString.join(",", match);
			}
			for (int i = 1; i <= leftJin / 2; i++) {
				end += "  :  " + "0,0";
			}
			if (!resultList.contains(end))
				resultList.add(end);
			return;
		}

		if (leftCards.size() == 0) {
			return;
		}
		// 取一个值
		Integer type = leftCards.get(0);
		leftCards.remove(type);

		// 尝试匹配 3type
		List<Integer> newMatched = new ArrayList<>();
		List<Integer> newLeftCard = matchKe(new ArrayList<>(leftCards), type,
				leftJin, newMatched);
		if (null != newLeftCard) {
			List<List<Integer>> newMatchList = new ArrayList<>(matched);
			newMatchList.add(newMatched);
			int newLeftJin = leftJin - calcNum(newMatched, 0);
			matchThird(resultList, tabCnt + 1, dui, newMatchList, newLeftJin,
					newLeftCard);
		}

	}

	public List<Integer> matchKe(List<Integer> srcCards, Integer type, int jin,
			List<Integer> newMatched) {
		newMatched.add(type);
		if (srcCards.contains(type)) {
			srcCards.remove(type);
			newMatched.add(type);
		} else {
			jin -= 1;
			newMatched.add(0);
		}
		return jin >= 0 ? srcCards : null;
	}


	public int calcNum(List<Integer> total, int match) {
		int ret = 0;

		for (int i : total) {
			if (i == match)
				ret += 1;
		}

		return ret;
	}
	
	// 发牌
	public List<MJCard> popList(RandomCard randomCard ,int cnt, int i) {
		List<MJCard> popList = randomCard.getPosGoodCard().get(i);
		if (null == popList)
			return randomCard.popList(cnt,true);
		int size = cnt - popList.size();
		popList.addAll(randomCard.popList(size,true));
		return popList;
	}
	
	/**
	 * 初始化
	 * 
	 * @param allCards
	 * @param Jins
	 * @return
	 */
	public MJCardInit mjCardInit(List<MJCard> allCards,boolean isJin) {
		if (null == allCards)
			return null;
		MJCardInit mInit = new MJCardInit();
		for (MJCard mjCard : allCards) {
			if (isJin) {
				if (mjCard == null)
					continue;
			} 
			mInit.addCardInts(mjCard.type);
		}
		return mInit;
	}


	public static void main(String[] args) {

//		List<MJCardCfg> mCfgs = new ArrayList<MJCardCfg>();
//		mCfgs.add(MJCardCfg.WANG);
//		mCfgs.add(MJCardCfg.TIAO);
//		mCfgs.add(MJCardCfg.TONG);
//		mCfgs.add(MJCardCfg.FENG);
//		mCfgs.add(MJCardCfg.JIAN);
//		mCfgs.add(MJCardCfg.BAI);
//		
//		for (;;) {
//			RandomCard randomCard = new RandomCard(mCfgs,4,3);
//			for (int i = 0 ;i<8;i++) {
//				List<MJCard> allCards = HuDuiUtil.getInstance().popList(randomCard, 14, i);
//				MJCardInit mInit= HuDuiUtil.getInstance().mjCardInit(allCards,true);
//				if (HuDuiUtil.getInstance().checkDuiHu(mInit.getAllCardInts(),0 )) {
//					System.out.println(mInit.getAllCardInts().toString());
//				} 
//			}
//		}
//
	}


}
