package com.ddm.server.business.global.mjbase.hutype.ygmj;

import com.ddm.common.server.common.utils.CommString;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Hu_YGUtil {

	private volatile static Hu_YGUtil singleton;
//	private static List<Integer> FengCardList;
//	private static List<Integer> JianCardList;
	private Hu_YGUtil() {
//		FengCardList = new ArrayList<>(Arrays.asList(41,42,43,44));
//		JianCardList = new ArrayList<>(Arrays.asList(45,46,47));

	}

	public static Hu_YGUtil getInstance() {
		if (singleton == null) {
			synchronized (Hu_YGUtil.class) {
				if (singleton == null) {
					singleton = new Hu_YGUtil();
				}
			}
		}
		return singleton;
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
//			System.out.println("==================Main=================");
//			System.out.println("resultList :"+resultList.toString());
//			System.out.println("dui :"+dui.toString());
//			System.out.println("matched :"+matched.toString());
//			System.out.println("leftJin :"+leftJin);
//			System.out.println("leftCards :"+leftCards.toString());
//			System.out.println("=================END-Main===============");
			matchThird(resultList, 0, dui, matched, leftJin, leftCards);
		}
//		System.out.println("resultList===Tetst  :"+resultList.toString());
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
			
//			System.out.println("==================matchKe=================");
//			System.out.println("resultList :"+resultList.toString());
//			System.out.println("tabCnt :"+tabCnt+1);
//			System.out.println("dui :"+dui.toString());
//			System.out.println("newMatchList :"+newMatchList.toString());
//			System.out.println("newLeftJin :"+newLeftJin);
//			System.out.println("newLeftCard :"+newLeftCard.toString());
//			System.out.println("=================END-matchKe===============");
			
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
			
//			System.out.println("==================matchShunLeft=================");
//			System.out.println("resultList :"+resultList.toString());
//			System.out.println("tabCnt :"+tabCnt+1);
//			System.out.println("dui :"+dui.toString());
//			System.out.println("newMatchList1 :"+newMatchList1.toString());
//			System.out.println("newLeftJin :"+newLeftJin);
//			System.out.println("newLeftCard1 :"+newLeftCard1.toString());
//			System.out.println("=================END-matchShunLeft===============");

			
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
			
//			System.out.println("==================matchShunMid=================");
//			System.out.println("resultList :"+resultList.toString());
//			System.out.println("tabCnt :"+tabCnt+1);
//			System.out.println("dui :"+dui.toString());
//			System.out.println("newMatchList2 :"+newMatchList2.toString());
//			System.out.println("newLeftJin :"+newLeftJin);
//			System.out.println("newLeftCard2 :"+newLeftCard2.toString());
//			System.out.println("=================END-matchShunMid===============");

			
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
			
//			System.out.println("==================matchShunRight=================");
//			System.out.println("resultList :"+resultList.toString());
//			System.out.println("tabCnt :"+tabCnt+1);
//			System.out.println("dui :"+dui.toString());
//			System.out.println("newMatchList3 :"+newMatchList3.toString());
//			System.out.println("newLeftJin :"+newLeftJin);
//			System.out.println("newLeftCard3 :"+newLeftCard3.toString());
//			System.out.println("=================END-matchShunRight===============");			
			matchThird(resultList, tabCnt + 1, dui, newMatchList3, newLeftJin,
					newLeftCard3);
		}
		
		
		
		//====================东南西北-左顺===============================
		// 尝试匹配 DaShun1
		List<Integer> newDaMatched1 = new ArrayList<>();
		List<Integer> newDaLeftCard1 = matchDaLeftShun1(new ArrayList<>(leftCards),
				type, leftJin, newDaMatched1);
		if (null != newDaLeftCard1) {
			List<List<Integer>> newDaMatchList1 = new ArrayList<>(matched);
			newDaMatchList1.add(newDaMatched1);
			int newLeftJin = leftJin - calcNum(newDaMatched1, 0);
			
//			System.out.println("==================matchShunRight=================");
//			System.out.println("11resultList :"+resultList.toString());
//			System.out.println("11tabCnt :"+tabCnt+1);
//			System.out.println("11dui :"+dui.toString());
//			System.out.println("11newDaMatchList1 :"+newDaMatchList1.toString());
//			System.out.println("11newLeftJin :"+newLeftJin);
//			System.out.println("11newDaLeftCard1 :"+newDaLeftCard1.toString());
//			System.out.println("=================END-matchShunRight===============");			
			matchThird(resultList, tabCnt + 1, dui, newDaMatchList1, newLeftJin,
					newDaLeftCard1);
		}

		// 尝试匹配 DaShun1
		List<Integer> newDaMatched2 = new ArrayList<>();
		List<Integer> newDaLeftCard2 = matchDaLeftShun2(new ArrayList<>(leftCards),
				type, leftJin, newDaMatched2);
		if (null != newDaLeftCard2) {
			List<List<Integer>> newDaMatchList2 = new ArrayList<>(matched);
			newDaMatchList2.add(newDaMatched2);
			int newLeftJin = leftJin - calcNum(newDaMatched2, 0);
			
//			System.out.println("==================matchShunRight=================");
//			System.out.println("22resultList :"+resultList.toString());
//			System.out.println("22tabCnt :"+tabCnt+1);
//			System.out.println("22dui :"+dui.toString());
//			System.out.println("22newDaMatchList2 :"+newDaMatchList2.toString());
//			System.out.println("22newLeftJin :"+newLeftJin);
//			System.out.println("22newLeftCard3 :"+newDaLeftCard2.toString());
//			System.out.println("=================END-matchShunRight===============");			
			matchThird(resultList, tabCnt + 1, dui, newDaMatchList2, newLeftJin,
					newDaLeftCard2);
		}

		
		//====================东南西北-中顺===============================
		// 尝试匹配 DaShun1
		List<Integer> newDaMMatched1 = new ArrayList<>();
		List<Integer> newDaMLeftCard1 = matchDaShunMid1(new ArrayList<>(leftCards),
				type, leftJin, newDaMMatched1);
		if (null != newDaMLeftCard1) {
			List<List<Integer>> newDaMMatchList1 = new ArrayList<>(matched);
			newDaMMatchList1.add(newDaMMatched1);
			int newLeftJin = leftJin - calcNum(newDaMMatched1, 0);
			
//			System.out.println("==================matchShunRight=================");
//			System.out.println("resultList :"+resultList.toString());
//			System.out.println("tabCnt :"+tabCnt+1);
//			System.out.println("dui :"+dui.toString());
//			System.out.println("newMatchList3 :"+newMatchList3.toString());
//			System.out.println("newLeftJin :"+newLeftJin);
//			System.out.println("newLeftCard3 :"+newLeftCard3.toString());
//			System.out.println("=================END-matchShunRight===============");			
			matchThird(resultList, tabCnt + 1, dui, newDaMMatchList1, newLeftJin,
					newDaMLeftCard1);
		}

		// 尝试匹配 DaShun1
		List<Integer> newDaMMatched2 = new ArrayList<>();
		List<Integer> newDaMLeftCard2 = matchDaShunMid2(new ArrayList<>(leftCards),
				type, leftJin, newDaMMatched2);
		if (null != newDaMLeftCard2) {
			List<List<Integer>> newDaMMatchList2 = new ArrayList<>(matched);
			newDaMMatchList2.add(newDaMMatched2);
			int newLeftJin = leftJin - calcNum(newDaMMatched2, 0);
			
//			System.out.println("==================matchShunRight=================");
//			System.out.println("resultList :"+resultList.toString());
//			System.out.println("tabCnt :"+tabCnt+1);
//			System.out.println("dui :"+dui.toString());
//			System.out.println("newMatchList3 :"+newMatchList3.toString());
//			System.out.println("newLeftJin :"+newLeftJin);
//			System.out.println("newLeftCard3 :"+newLeftCard3.toString());
//			System.out.println("=================END-matchShunRight===============");			
			matchThird(resultList, tabCnt + 1, dui, newDaMMatchList2, newLeftJin,
					newDaMLeftCard2);
		}

		
		
		//====================东南西北-右顺===============================
		// 尝试匹配 DaShun1
		List<Integer> newDaRMatched1 = new ArrayList<>();
		List<Integer> newDaRLeftCard1 = matchDaShunMid1(new ArrayList<>(leftCards),
				type, leftJin, newDaRMatched1);
		if (null != newDaRLeftCard1) {
			List<List<Integer>> newDaRMatchList1 = new ArrayList<>(matched);
			newDaRMatchList1.add(newDaRMatched1);
			int newLeftJin = leftJin - calcNum(newDaRMatched1, 0);
			
//			System.out.println("==================matchShunRight=================");
//			System.out.println("resultList :"+resultList.toString());
//			System.out.println("tabCnt :"+tabCnt+1);
//			System.out.println("dui :"+dui.toString());
//			System.out.println("newMatchList3 :"+newMatchList3.toString());
//			System.out.println("newLeftJin :"+newLeftJin);
//			System.out.println("newLeftCard3 :"+newLeftCard3.toString());
//			System.out.println("=================END-matchShunRight===============");			
			matchThird(resultList, tabCnt + 1, dui, newDaRMatchList1, newLeftJin,
					newDaRLeftCard1);
		}

		// 尝试匹配 DaShun1
		List<Integer> newDaRMatched2 = new ArrayList<>();
		List<Integer> newDaRLeftCard2 = matchDaShunMid2(new ArrayList<>(leftCards),
				type, leftJin, newDaRMatched2);
		if (null != newDaRLeftCard2) {
			List<List<Integer>> newDaRMatchList2 = new ArrayList<>(matched);
			newDaRMatchList2.add(newDaRMatched2);
			int newLeftJin = leftJin - calcNum(newDaRMatched2, 0);
			
//			System.out.println("==================matchShunRight=================");
//			System.out.println("resultList :"+resultList.toString());
//			System.out.println("tabCnt :"+tabCnt+1);
//			System.out.println("dui :"+dui.toString());
//			System.out.println("newMatchList3 :"+newMatchList3.toString());
//			System.out.println("newLeftJin :"+newLeftJin);
//			System.out.println("newLeftCard3 :"+newLeftCard3.toString());
//			System.out.println("=================END-matchShunRight===============");			
			matchThird(resultList, tabCnt + 1, dui, newDaRMatchList2, newLeftJin,
					newDaRLeftCard2);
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
		if (type % 10 + 1 > 9 || type % 10 + 2 > 9) {
			return null;
		}
		
		if (type + 1 == 45 || type + 2 == 45) {
			return null;
		}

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
		if (type % 10 + 1 > 9 || type % 10 - 1 < 1) {
			return null;
		}
		
		if (type  + 1 == 45 || type - 1 == 44) {
			return null;
		}

		
		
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
		if (type % 10 - 1 < 1 || type % 10 - 2 < 1) {
			return null;
		}

		if (type - 1 == 44 || type - 2 == 44) {
			return null;
		}
		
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

	
	
	
	public List<Integer> matchDaLeftShun1(List<Integer> srcCards, Integer type,
			int jin, List<Integer> newMatched) {
		// 如果 < 40 不是大牌，或者 >= 45 ，不是 中发白
		if (type < 40 || type >=45)
			return null;
		if (type + 2 > 44 || type + 3 > 44) {
			return null;
		}
		
			newMatched.add(type);
			Integer right1 = type + 2;
			if (srcCards.contains(right1)) {
				srcCards.remove(right1);
				newMatched.add(right1);
			} else {
				jin -= 1;
				newMatched.add(0);
			}
	
			Integer right2 = type + 3;
			if (srcCards.contains(right2)) {
				srcCards.remove(right2);
				newMatched.add(right2);
			} else {
				jin -= 1;
				newMatched.add(0);
			}
		return jin >= 0 ? srcCards : null;
	}

	
	
	public List<Integer> matchDaLeftShun2(List<Integer> srcCards, Integer type,
			int jin, List<Integer> newMatched) {
		// 如果 < 40 不是大牌，或者 >= 45 ，不是 中发白
		if (type < 40 || type >=45)
			return null;
		if (type + 1 > 44 || type + 3 > 44) {
			return null;
		}
		
			newMatched.add(type);
			Integer right1 = type + 1;
			if (srcCards.contains(right1)) {
				srcCards.remove(right1);
				newMatched.add(right1);
			} else {
				jin -= 1;
				newMatched.add(0);
			}
	
			Integer right2 = type + 3;
			if (srcCards.contains(right2)) {
				srcCards.remove(right2);
				newMatched.add(right2);
			} else {
				jin -= 1;
				newMatched.add(0);
			}
		return jin >= 0 ? srcCards : null;
	}

	
	
	public List<Integer> matchDaShunMid1(List<Integer> srcCards, Integer type,
			int jin, List<Integer> newMatched) {	
		// 如果 < 40 不是大牌，或者 >= 45 ，不是 中发白
		if (type < 40 || type >=45)
			return null;

		if (type + 2 > 44 || type - 1 < 41) {
			return null;
		}

		
		
		newMatched.add(type);
		Integer right1 = type + 2;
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

	public List<Integer> matchDaShunMid2(List<Integer> srcCards, Integer type,
			int jin, List<Integer> newMatched) {
		// 如果 < 40 不是大牌，或者 >= 45 ，不是 中发白
		if (type < 40 || type >=45)
			return null;

		if (type + 1 > 44 || type - 2 < 41) {
			return null;
		}

		
		
		newMatched.add(type);
		Integer right1 = type + 1;
		if (srcCards.contains(right1)) {
			srcCards.remove(right1);
			newMatched.add(right1);
		} else {
			jin -= 1;
			newMatched.add(0);
		}

		Integer left1 = type - 2;
		if (srcCards.contains(left1)) {
			srcCards.remove(left1);
			newMatched.add(left1);
		} else {
			jin -= 1;
			newMatched.add(0);
		}
		return jin >= 0 ? srcCards : null;
	}
	
	
	
	
	public List<Integer> matchDaShunRight1(List<Integer> srcCards, Integer type,
			int jin, List<Integer> newMatched) {
		// 如果 < 40 不是大牌，或者 >= 45 ，不是 中发白
		if (type < 40 || type >=45)
			return null;

		if (type  - 2 < 41 || type  - 3 < 41) {
			return null;
		}

		newMatched.add(type);
		Integer left1 = type - 2;
		if (srcCards.contains(left1)) {
			srcCards.remove(left1);
			newMatched.add(left1);
		} else {
			jin -= 1;
			newMatched.add(0);
		}

		Integer left2 = type - 3;
		if (srcCards.contains(left2)) {
			srcCards.remove(left2);
			newMatched.add(left2);
		} else {
			jin -= 1;
			newMatched.add(0);
		}

		return jin >= 0 ? srcCards : null;
	}

	public List<Integer> matchDaShunRight2(List<Integer> srcCards, Integer type,
			int jin, List<Integer> newMatched) {
		// 如果 < 40 不是大牌，或者 >= 45 ，不是 中发白
		if (type < 40 || type >=45)
			return null;

		if (type  - 1 < 41 || type  - 3 < 41) {
			return null;
		}

		newMatched.add(type);
		Integer left1 = type - 1;
		if (srcCards.contains(left1)) {
			srcCards.remove(left1);
			newMatched.add(left1);
		} else {
			jin -= 1;
			newMatched.add(0);
		}

		Integer left2 = type - 3;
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
	


	

	
	public static void main(String[] args) {
		
//		16 16 21 22 23 25 26 27 41 42 43 44 44 44
		List<Integer> allCards = new ArrayList<>();
		allCards.add(16);
		allCards.add(16);
		
		
		allCards.add(21);
		allCards.add(22);
		allCards.add(23);
	
		allCards.add(25);
		allCards.add(26);
		allCards.add(27);
//		
		allCards.add(41);
		allCards.add(42);
		allCards.add(43);
//		
		allCards.add(44);
		allCards.add(44);
		allCards.add(41);



		if (Hu_YGUtil.getInstance().checkHu(allCards, 0)) {
			System.out.println("OK");
		} else {
			System.out.println("NO");
		}
		

	}


}
