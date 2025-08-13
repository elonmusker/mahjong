package com.ddm.server.business.global.mjbase;

import com.ddm.common.server.common.utils.CommString;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;

import java.util.*;

public class HuUtil {
	public static List<Integer> CheckTypes = new ArrayList<>();
	static {
		for (int i = 1; i <= 9; i++) {
			for (int j = 1; j <= 4; j++) {
				int type = j * 10 + i;
				if (type > 47) {
					continue;
				}
				CheckTypes.add(type);
			}
		}
	}

	public static List<Integer> CheckType = new ArrayList<>();
	static {
		for (int i = 1; i <= 9; i++) {
			for (int j = 1; j <= 3; j++) {
				int type = j * 10 + i;
				CheckType.add(type);
			}
		}
	}

	private volatile static HuUtil singleton;

	private HuUtil() {
	}

	public static HuUtil getInstance() {
		if (singleton == null) {
			synchronized (HuUtil.class) {
				if (singleton == null) {
					singleton = new HuUtil();
				}
			}
		}
		return singleton;
	}

	public boolean checkBaiBanHuCard(List<Integer> allCardInts, int totalJin,List<Integer> Jins) {
		if (Jins.size() <= 0)
			return false;
		List<Integer> danBaiBanList = checkDanBaiBan(allCardInts, Jins);
		if (null == danBaiBanList)
			danBaiBanList = allCardInts;
		return check3nP2(danBaiBanList, totalJin);
	}

	
	public boolean checkBaiBanZiMoHu(MJSetPos mSetPos,List<MJCard> allCardList,int cardType) {
		MJCardInit mCardInit= mSetPos.mjCardInit(allCardList,true);
		if (null == mCardInit)
			return false;
		int totalJin = mCardInit.getTotalJin();
		List<Integer> allCards = new ArrayList<Integer>(mCardInit.getAllCardInts());
		if (0 != cardType){
			if (!mSetPos.jinTypes().contains(cardType))
				allCards.add(cardType);
			else {
				totalJin += 1;
			}
		}

		Collections.sort(allCards, new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
            	// 从小到大
                return o1 - o2;
            }
        });
		return checkBaiBanHuCard(allCards,totalJin,mSetPos.jinTypes());
	}
	
	public boolean checkZiMoHu(MJSetPos mSetPos,List<MJCard> allCardList,boolean isJin,int cardType) {
		MJCardInit mCardInit= mSetPos.mjCardInit(allCardList,isJin);
		if (null == mCardInit)
			return false;
		int totalJin = mCardInit.getTotalJin();
		List<Integer> allCards = new ArrayList<Integer>(mCardInit.getAllCardInts());
		if (isJin) {
			if (0 != cardType){
				if (!mSetPos.jinTypes().contains(cardType))
					allCards.add(cardType);
				else {
					totalJin += 1;
				}
			}
		} else {
			if (0 != cardType)
				allCards.add(cardType);
		}
		Collections.sort(allCards, new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
            	// 从小到大
                return o1 - o2;
            }
        });
		
		return check3nP2(allCards,totalJin);
	}

	
	/**
	 * 普通自摸
	 * @param allCardInts
	 * @param Jins
	 * @param totalJin
	 * @param cardType
	 * @return
	 */
	public boolean checkZiMoHu(List<Integer> allCardInts,List<Integer> Jins,int totalJin,int cardType) {
		List<Integer> allCards = new ArrayList<Integer>(allCardInts);
		if (0 != cardType){
			if (!Jins.contains(cardType))
				allCards.add(cardType);
			else {
				totalJin += 1;
			}
		}
		
		Collections.sort(allCards, new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
            	// 从小到大
                return o1 - o2;
            }
        });
		return check3nP2(allCards,totalJin);
	}
	
	/**
	 * 胡
	 * @param allCardInts
	 * @param Jins
	 * @param totalJin
	 * @param cardType
	 * @return
	 */
	public boolean checkHu(List<Integer> allCards, int totalJin) {		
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
		if (leftCards.size() == 0 && leftJin % 3 == 0) {
			String end = CommString.join(",", dui);
			for (List<Integer> match : matched) {
				end += "  :  " + CommString.join(",", match);
			}
			for (int i = 1; i <= leftJin / 3; i++) {
				end += "  :  " + "0,0,0";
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
		// 尝试匹配 shun1
		List<Integer> newMatched1 = new ArrayList<>();
		List<Integer> newLeftCard1 = matchShunLeft(new ArrayList<>(leftCards),
				type, leftJin, newMatched1);
		if (null != newLeftCard1) {
			List<List<Integer>> newMatchList1 = new ArrayList<>(matched);
			newMatchList1.add(newMatched1);
			int newLeftJin = leftJin - calcNum(newMatched1, 0);
			matchThird(resultList, tabCnt + 1, dui, newMatchList1, newLeftJin,
					newLeftCard1);
		}
		// 尝试匹配 shun2
		List<Integer> newMatched2 = new ArrayList<>();
		List<Integer> newLeftCard2 = matchShunMid(new ArrayList<>(leftCards),
				type, leftJin, newMatched2);
		if (null != newLeftCard2) {
			List<List<Integer>> newMatchList2 = new ArrayList<>(matched);
			newMatchList2.add(newMatched2);
			int newLeftJin = leftJin - calcNum(newMatched2, 0);
			matchThird(resultList, tabCnt + 1, dui, newMatchList2, newLeftJin,
					newLeftCard2);
		}
		// 尝试匹配 shun3
		List<Integer> newMatched3 = new ArrayList<>();
		List<Integer> newLeftCard3 = matchShunRight(new ArrayList<>(leftCards),
				type, leftJin, newMatched3);
		if (null != newLeftCard3) {
			List<List<Integer>> newMatchList3 = new ArrayList<>(matched);
			newMatchList3.add(newMatched3);
			int newLeftJin = leftJin - calcNum(newMatched3, 0);
			matchThird(resultList, tabCnt + 1, dui, newMatchList3, newLeftJin,
					newLeftCard3);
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
		if (srcCards.contains(type)) {
			srcCards.remove(type);
			newMatched.add(type);
		} else {
			jin -= 1;
			newMatched.add(0);
		}
		return jin >= 0 ? srcCards : null;
	}

	public List<Integer> matchShunLeft(List<Integer> srcCards, Integer type,
			int jin, List<Integer> newMatched) {
		if (type > 40) {
			return null;
		}

		if (type % 10 + 1 > 9 || type % 10 + 2 > 9)
			return null;

		newMatched.add(type);
		Integer right1 = type + 1;
		if (srcCards.contains(right1)) {
			srcCards.remove(right1);
			newMatched.add(right1);
		} else {
			jin -= 1;
			newMatched.add(0);
		}

		Integer right2 = type + 2;
		if (srcCards.contains(right2)) {
			srcCards.remove(right2);
			newMatched.add(right2);
		} else {
			jin -= 1;
			newMatched.add(0);
		}
		return jin >= 0 ? srcCards : null;
	}

	public List<Integer> matchShunMid(List<Integer> srcCards, Integer type,
			int jin, List<Integer> newMatched) {
		if (type > 40) {
			return null;
		}
		if (type % 10 + 1 > 9 || type % 10 - 1 < 1)
			return null;

		newMatched.add(type);
		Integer right1 = type + 1;
		if (srcCards.contains(right1)) {
			srcCards.remove(right1);
			newMatched.add(right1);
		} else {
			jin -= 1;
			newMatched.add(0);
		}

		Integer left1 = type - 1;
		if (srcCards.contains(left1)) {
			srcCards.remove(left1);
			newMatched.add(left1);
		} else {
			jin -= 1;
			newMatched.add(0);
		}
		return jin >= 0 ? srcCards : null;
	}

	public List<Integer> matchShunRight(List<Integer> srcCards, Integer type,
			int jin, List<Integer> newMatched) {
		if (type > 40) {
			return null;
		}
		if (type % 10 - 1 < 1 || type % 10 - 2 < 1)
			return null;

		newMatched.add(type);
		Integer left1 = type - 1;
		if (srcCards.contains(left1)) {
			srcCards.remove(left1);
			newMatched.add(left1);
		} else {
			jin -= 1;
			newMatched.add(0);
		}

		Integer left2 = type - 2;
		if (srcCards.contains(left2)) {
			srcCards.remove(left2);
			newMatched.add(left2);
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
	
	
	/**
	 * 检查白板
	 * 
	 * @return
	 */
	public List<Integer> checkDanBaiBan(List<Integer> allCardInts,
			List<Integer> Jins) {
		if (Jins.size() <= 0)
			return null;
		// 判断金的大小，是否属于1\2\3中
		List<Integer> baiBans = new ArrayList<Integer>();
		List<Integer> baList = new ArrayList<Integer>();
		baList.addAll(allCardInts);
		// 如果金大于40就没必要进行接下去的判断了。
		if (Jins.get(0) > 40) {
			return null;
		}
		// 检查是否有白板
		for (int i = 0; i < baList.size(); i++) {
			if (baList.get(i) == AbsMJSetCard.BAIBAN)
				baiBans.add(baList.get(i));
		}
		// 检查白板的数量
		if (baiBans.size() <= 0)
			return null;
		// 去除所有的白板
		baList.removeAll(baiBans);
		// 将数组中的白板去掉，换成金的数字
		for (int i = 0; i < baiBans.size(); i++) {
			baList.add(Jins.get(0));
		}
		// 对结果进行排序
		Collections.sort(baList, new Comparator<Integer>() {
			@Override
			public int compare(Integer o1, Integer o2) {
				// 从小到大
				return o1 - o2;
			}
		});
		return baList;
	}

	/**
	 * 检查白板
	 * 
	 * @return
	 */
	public HashMap<Integer, List<Integer>> checkBTJAll(List<Integer> allCardInts,
			List<Integer> Jins) {
		if (Jins.size() <= 0)
			return null;
		// 判断金的大小，是否属于1\2\3中
		List<Integer> baiBans = new ArrayList<Integer>();
		List<Integer> baList = new ArrayList<Integer>();
		baList.addAll(allCardInts);
		// 如果金大于40就没必要进行接下去的判断了。
		if (Jins.get(0) > 40) {
			return null;
		}
		// 检查是否有白板
		for (int i = 0; i < baList.size(); i++) {
			if (baList.get(i) == AbsMJSetCard.BAIBAN)
				baiBans.add(baList.get(i));
		}
		// 检查白板的数量
		if (baiBans.size() <= 0)
			return null;
		// 去除所有的白板		
		baList.removeAll(baiBans);
		// 检查出白板替金的所有情况

		HashMap<Integer, List<Integer>> BTJallListMap = new HashMap<Integer, List<Integer>>();
		HashMap<Integer, List<Integer>> BTJallMap = baiBanTiJin(baiBans,Jins.get(0));
		List<Integer> BTJList =null;
		List<Integer> BTJs = null;
		for (int i = 0,size = BTJallMap.size(); i<size;i++) {
			BTJList = new ArrayList<Integer>();
			BTJs =BTJallMap.get(i);
			BTJList.addAll(baList);
			BTJList.addAll(BTJs);
			BTJallListMap.put(i, BTJList);
		}
		return BTJallListMap;
	}
	
	/**
	 * 判断所有白板替金的情况。
	 * 将白板替金的所以情况都列出来，便于遍历。
	 * @param baiBans
	 * @return
	 */
	private HashMap<Integer, List<Integer>> baiBanTiJin(List<Integer> baiBans,int JinCard) {
		HashMap<Integer, List<Integer>> mHashMap = new HashMap<Integer, List<Integer>>();
		List<Integer> aList = new ArrayList<Integer>();		
		if (baiBans.size() == 1) {
			aList.add(JinCard);
			mHashMap.put(0, aList);
			aList = new ArrayList<Integer>();
			aList.add(AbsMJSetCard.BAIBAN);
			mHashMap.put(1, aList);
		} else if (baiBans.size() == 2) {
			aList.add(JinCard);
			aList.add(JinCard);
			mHashMap.put(0, aList);
			aList = new ArrayList<Integer>();
			aList.add(AbsMJSetCard.BAIBAN);
			aList.add(AbsMJSetCard.BAIBAN);
			mHashMap.put(1, aList);
			aList = new ArrayList<Integer>();
			aList.add(JinCard);
			aList.add(AbsMJSetCard.BAIBAN);
			mHashMap.put(2, aList);
		} else if (baiBans.size() == 3) {
			aList.add(JinCard);
			aList.add(JinCard);
			aList.add(JinCard);
			mHashMap.put(0, aList);
			aList = new ArrayList<Integer>();
			aList.add(JinCard);
			aList.add(JinCard);
			aList.add(AbsMJSetCard.BAIBAN);
			mHashMap.put(1, aList);
			aList = new ArrayList<Integer>();
			aList.add(JinCard);
			aList.add(AbsMJSetCard.BAIBAN);
			aList.add(AbsMJSetCard.BAIBAN);
			mHashMap.put(2, aList);
			aList = new ArrayList<Integer>();
			aList.add(AbsMJSetCard.BAIBAN);
			aList.add(AbsMJSetCard.BAIBAN);
			aList.add(AbsMJSetCard.BAIBAN);
			mHashMap.put(3, aList);
		}else if (baiBans.size() == 4) {
			aList.add(JinCard);
			aList.add(JinCard);
			aList.add(JinCard);
			aList.add(JinCard);
			mHashMap.put(0, aList);
			aList = new ArrayList<Integer>();
			aList.add(JinCard);
			aList.add(JinCard);
			aList.add(JinCard);
			aList.add(AbsMJSetCard.BAIBAN);
			mHashMap.put(1, aList);
			aList = new ArrayList<Integer>();
			aList.add(JinCard);
			aList.add(JinCard);
			aList.add(AbsMJSetCard.BAIBAN);
			aList.add(AbsMJSetCard.BAIBAN);
			mHashMap.put(2, aList);
			aList = new ArrayList<Integer>();
			aList.add(JinCard);
			aList.add(AbsMJSetCard.BAIBAN);
			aList.add(AbsMJSetCard.BAIBAN);
			aList.add(AbsMJSetCard.BAIBAN);
			mHashMap.put(3, aList);
			aList = new ArrayList<Integer>();
			aList.add(AbsMJSetCard.BAIBAN);
			aList.add(AbsMJSetCard.BAIBAN);
			aList.add(AbsMJSetCard.BAIBAN);
			aList.add(AbsMJSetCard.BAIBAN);
			mHashMap.put(4, aList);
		}
//		aList.clear();
		return mHashMap;
	}

	
	public static void main(String[] args) {
		
		for (;;) {
			List<Integer> allCardInts = new ArrayList<Integer>();
			allCardInts.add(21);
			allCardInts.add(21);
			allCardInts.add(47);
			allCardInts.add(21);
			allCardInts.add(47);
			allCardInts.add(47);
			allCardInts.add(47);
			List<Integer> Jins = new ArrayList<Integer>();
			Jins.add(13);

			System.out.println(HuUtil.getInstance().checkBTJAll(allCardInts, Jins).toString());
		}
		

	}


}
