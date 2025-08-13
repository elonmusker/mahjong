package com.ddm.server.business.global.lymj;

import com.ddm.common.server.common.utils.CommString;
import com.ddm.server.business.global.mjbase.MJCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 龙岩麻将
 * 半自摸胡牌算法
 * @author Huaxing
 *
 */
public class LYMJHuUtil {
	
	public static List<Integer> CheckTypes = new ArrayList<>();
	static {
		for (int i = 1; i <= 9; i++){
			for (int j = 1; j <= 4; j++){
				int type = j * 10 + i;
				if (type >47) {
					continue;
				}
				CheckTypes.add(type);
			}
		}
	}
	
	/**
	 * 检查十三幺  一万-九万 ，一条-九条，一筒-九筒
	 */
	public static List<Integer> CheckSSY  = new ArrayList<Integer>();
	static {
		CheckSSY.add(11);CheckSSY.add(19);
		CheckSSY.add(21);CheckSSY.add(29);
		CheckSSY.add(31);CheckSSY.add(39);
	}
	
	public static List<Integer> tingSSY = new ArrayList<Integer>();
	static {
		tingSSY.add(11);tingSSY.add(19);
		tingSSY.add(21);tingSSY.add(29);
		tingSSY.add(31);tingSSY.add(39);
		tingSSY.add(41);tingSSY.add(42);
		tingSSY.add(43);tingSSY.add(44);
		tingSSY.add(45);tingSSY.add(46);
		tingSSY.add(47);


	}
	
	public List<String> resultList = new ArrayList<>();
	public List<Integer> allCards = new ArrayList<>();
	public int totalJin = 0;
	private int LYMJ;
	private List<Integer> tingList = new ArrayList<Integer>();
	
	private boolean checkSSYTing  = false;
	
	
	
	

	public boolean isCheckSSYTing() {
		return checkSSYTing;
	}

	public void setCheckSSYTing(boolean checkSSYTing) {
		this.checkSSYTing = checkSSYTing;
	}

	public LYMJHuUtil(LYMJSetPos posInfo,int LYMJ, boolean is7Dui){
		this.LYMJ = LYMJ;
		this.is7Dui = is7Dui;
		
		if (null == posInfo)
			return; 
		for (MJCard mjCard : posInfo.privateCards){
			if (mjCard.type == LYMJ){
				totalJin += 1;
				continue;
			}
			this.allCards.add(mjCard.type);
		}
		if (posInfo.handCard != null){
			if (posInfo.handCard.type == LYMJ) {
				totalJin += 1;
			}else {
				this.allCards.add(posInfo.handCard.type);
			}
		}
		
	}
	
	public LYMJHuUtil(List<MJCard> privateCards,MJCard handCard,int LYMJ,boolean is7Dui) {
		this.LYMJ = LYMJ;
		this.is7Dui = is7Dui;

		for (MJCard mjCard : privateCards){
			if (mjCard.type == LYMJ){
				totalJin += 1;
				continue;
			}
			this.allCards.add(mjCard.type);
		}
		if (handCard != null){
			if (handCard.type == LYMJ)
				totalJin += 1;
			else
				this.allCards.add(handCard.type);
		}


	}
	
	
	public void filterJin(){
		List<Integer> noJin = new ArrayList<>();
		for (Integer tmp : this.allCards){
			if (tmp == LYMJ) {
				this.totalJin += 1;
				continue;
			}
			noJin.add(tmp);
		}
		this.allCards = noJin;
	}
	
	/**
	 * 遍历的方式，对每个待选项，测试听牌
	 * 优点：简单
	 * 缺点：大量复制List，需要优化
	 */
	public List<Integer> checkTing(){
		List<Integer> ret = new ArrayList<>();
		// 缓存待测试数据
		List<Integer> allCards = new ArrayList<>(this.allCards);
		int totalJin = this.totalJin;
		
		// 重置测试数据，测试万能牌
		this.allCards = new ArrayList<>(allCards);
		this.totalJin = totalJin;
		try {
			boolean isHu = checkHu(LYMJ);
			if (!isHu)
				return ret;
		} catch (Exception e) {
			e.printStackTrace();
		}
		ret.add(LYMJ);
		
		// 遍历其他牌
		for (int type : CheckTypes){
			this.allCards = new ArrayList<>(allCards);
			this.totalJin = totalJin;
			try {
				boolean isHu = checkHu(type);
				if (isHu) {
					if (LYMJ == type) {
						continue;
					} else {
						ret.add(type);	
					}
					
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		tingList = ret;
		return ret;
	}
	
	/**
	 * TODO 测试万能牌，再根据万能牌的补位，推算可以替换的牌
	 * 优点：只需要测试一次万能牌
	 * 缺点：对每种情况需要再分析补位牌型，算法更为复杂
	 */
	public void checkTingEx(){

		List<Integer> allCards = new ArrayList<>(this.allCards);
		int totalJin = this.totalJin;

		this.allCards = new ArrayList<>(allCards);
		this.totalJin = totalJin;
		try {
			boolean isHu = checkHu(LYMJ);
			if (!isHu)
				return;
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	public boolean checkHu(int cardType){
		return checkHu(cardType, true);
	}
	public boolean checkHu(int cardType, boolean DDHu){
		resultList.clear();

		filterJin();
		
		if (0 != cardType){
			if (LYMJ != cardType)
				this.allCards.add(cardType);
			else {
				this.totalJin += 1;
			}
		}

		sortAllCards();
		if (allCards.size() == 0 && totalJin > 0)
			return true;
		
		if (checkShiSanYao(0)) {
			return true;
		}
		
		if (check7Dui(true) && DDHu){
			return true;
		}
		
		if (check3nP2()){
			return true;
		}
		

	
		return false;
	}
	
	public boolean is7Dui = false;
	public boolean check7Dui(boolean isSort){
		if (! is7Dui)
			return false;
		
		if (!isSort) {
			sortAllCards();
		}
		
		int Duicnt = 0;
//		int needJin = 0;
		for (int index = 0; index < this.allCards.size(); index++){
			int curType = this.allCards.get(index);
			int nextType = 0; //默认0
			if (index + 1 < this.allCards.size())
				nextType = this.allCards.get(index + 1);
			
			if (curType == nextType){
				index += 1;
				Duicnt++;
			}

		}
	    if((Duicnt + totalJin)>=7)
	    	return true;
		return false;
	}
	
	/**
	 *  检测三金倒
	 * @param cardType
	 * @param check3JinDao
	 * @return
	 */
	public boolean checkSanJinDao(int cardType){
		
		resultList.clear();

		filterJin();
		
		if (0 != cardType){
			if (LYMJ != cardType)
				this.allCards.add(cardType);
			else {
				this.totalJin += 1;
			}
		}
		sortAllCards();
		
		
		if (check3JinDao()){
			return true;
		}
		return false;
	}

	private void sortAllCards() {
		Collections.sort(this.allCards, new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
            	// 从小到大
                return o1 - o2;
            }
        });
	}
	
	
	// 
	public boolean check3nP2(){	
		List<Integer> baiList = checkBaiBan();
		if (baiList == null) {
			baiList = this.allCards;
		}
		
		List<Integer> typeList = new ArrayList<>(); // 计算牌的品类
		int lastType = -1;
		for (int type : baiList){
			if (type != lastType){
				typeList.add(type);
				lastType = type;
			}
		}
		
		// 遍历每种牌
		for (Integer type : typeList){
			List<Integer> dui = new ArrayList<>();
			List<Integer> leftCards = new ArrayList<>(baiList);
			leftCards.remove(type);
			dui.add(type);
			int leftJin = totalJin;
			if (leftCards.contains(type)){
				leftCards.remove(type);
				dui.add(type);
			}
			else {
				if (leftJin == 0)
					continue;
				leftJin -= 1;
				dui.add(0);
			}
			
			List<List<Integer>> matched = new ArrayList<>();
			// 
			matchThird(0, dui, matched, leftJin, leftCards);
		}
		
//		for (String str : resultList){
//			CommLogD.info("cardType:{}, end:{}", cardType, str);
//		}
//		if (resultList.size() == 0){
//			CommLogD.info("cardType:{}, end:{}", cardType, "no hu");
//		}
		return resultList.size() > 0;
	}
	
	public void matchThird(int tabCnt, List<Integer> dui, List<List<Integer>> matched, int leftJin, List<Integer> leftCards){
		if (leftCards.size() == 0 && leftJin % 3 == 0){
			String end = CommString.join(",", dui);
			for (List<Integer> match : matched){
				end += "  :  " + CommString.join(",", match);
			}
			for (int i = 1; i <= leftJin/3; i++){
				end += "  :  " + "0,0,0";
			}
			if (!resultList.contains(end))
				resultList.add(end);
			return;
		}
		
		if (leftCards.size() == 0){
			return;
		}
		// 取一个值
		Integer type = leftCards.get(0);
		leftCards.remove(type);
		
		// 尝试匹配 3type
		List<Integer> newMatched = new ArrayList<>();
		List<Integer> newLeftCard = matchKe(new ArrayList<>(leftCards), type, leftJin, newMatched);
		if (null != newLeftCard){
			List<List<Integer>> newMatchList = new ArrayList<>(matched);
			newMatchList.add(newMatched);
			int newLeftJin = leftJin - calcNum(newMatched, 0);
			matchThird(tabCnt+1, dui, newMatchList, newLeftJin, newLeftCard);
		}
		// 尝试匹配 shun1
		List<Integer> newMatched1 = new ArrayList<>();
		List<Integer> newLeftCard1 = matchShunLeft(new ArrayList<>(leftCards), type, leftJin, newMatched1);
		if (null != newLeftCard1){
			List<List<Integer>> newMatchList1 = new ArrayList<>(matched);
			newMatchList1.add(newMatched1);
			int newLeftJin = leftJin - calcNum(newMatched1, 0);
			matchThird(tabCnt+1, dui, newMatchList1, newLeftJin, newLeftCard1);
		}
		// 尝试匹配 shun2
		List<Integer> newMatched2 = new ArrayList<>();
		List<Integer> newLeftCard2 = matchShunMid(new ArrayList<>(leftCards), type, leftJin, newMatched2);
		if (null != newLeftCard2){
			List<List<Integer>> newMatchList2 = new ArrayList<>(matched);
			newMatchList2.add(newMatched2);
			int newLeftJin = leftJin - calcNum(newMatched2, 0);
			matchThird(tabCnt+1, dui, newMatchList2, newLeftJin, newLeftCard2);
		}
		// 尝试匹配 shun3
		List<Integer> newMatched3 = new ArrayList<>();
		List<Integer> newLeftCard3 = matchShunRight(new ArrayList<>(leftCards), type, leftJin, newMatched3);
		if (null != newLeftCard3){
			List<List<Integer>> newMatchList3 = new ArrayList<>(matched);
			newMatchList3.add(newMatched3);
			int newLeftJin = leftJin - calcNum(newMatched3, 0);
			matchThird(tabCnt+1, dui, newMatchList3, newLeftJin, newLeftCard3);
		}
	}
	
	
	public List<Integer> matchKe(List<Integer> srcCards, Integer type, int jin, List<Integer> newMatched){
		newMatched.add(type);
		if (srcCards.contains(type)) {
			srcCards.remove(type);
			newMatched.add(type);
		}
		else {
			jin -= 1;
			newMatched.add(0);
		}
		if (srcCards.contains(type)) {
			srcCards.remove(type);
			newMatched.add(type);
		}
		else {
			jin -= 1;
			newMatched.add(0);
		}
		return jin >= 0 ? srcCards : null;
	}
	
	public List<Integer> matchShunLeft(List<Integer> srcCards, Integer type, int jin, List<Integer> newMatched){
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
		}
		else {
			jin -= 1;
			newMatched.add(0);
		}
		
		Integer right2 = type + 2;
		if (srcCards.contains(right2)) {
			srcCards.remove(right2);
			newMatched.add(right2);
		}
		else {
			jin -= 1;
			newMatched.add(0);
		}
		return jin >= 0 ? srcCards : null;
	}
	
	public List<Integer> matchShunMid(List<Integer> srcCards, Integer type, int jin, List<Integer> newMatched){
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
		}
		else {
			jin -= 1;
			newMatched.add(0);
		}

		Integer left1 = type - 1;
		if (srcCards.contains(left1)) {
			srcCards.remove(left1);
			newMatched.add(left1);
		}
		else {
			jin -= 1;
			newMatched.add(0);
		}
		return jin >= 0 ? srcCards : null;
	}
	
	public List<Integer> matchShunRight(List<Integer> srcCards, Integer type, int jin, List<Integer> newMatched){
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
		}
		else {
			jin -= 1;
			newMatched.add(0);
		}

		Integer left2 = type - 2;
		if (srcCards.contains(left2)) {
			srcCards.remove(left2);
			newMatched.add(left2);
		}
		else {
			jin -= 1;
			newMatched.add(0);
		}
		
		return jin >= 0 ? srcCards : null;
	}
	
	public int calcNum(List<Integer> total, int match){
		int ret = 0;
		
		for (int i : total){
			if (i == match)
				ret += 1;
		}
		
		return ret;
	}
	
	public boolean check3JinDao(){
		return this.totalJin >= 3;
	}
	
	/**
	 * 检查听金
	 * 如果只听到一个牌，并且是金，那么就返回f
	 * @return
	 */
	public boolean check2Jin() {
		
		if (tingList.size() ==1) {
			if (tingList.get(0) == LYMJ) {
				return false;
			}
		} else if (tingList.size() <= 0) {
			return false;
		}
		return true;
	}
	
	
	
	
	/**
	 * 检查白板
	 * @return
	 */
	public List<Integer> checkBaiBan () {
		//判断金的大小，是否属于1\2\3中
		List<Integer> baiBans = new ArrayList<Integer>();
		List<Integer> baList = new ArrayList<Integer>();
		baList.addAll(allCards);
		//如果金大于40就没必要进行接下去的判断了。
		if (LYMJ > 40) {
			return null;
		}
		//检查是否有白板
		for (int i=0 ;i<baList.size();i++) {
			if (baList.get(i) == LYMJSetCard.BAIBAN)
				baiBans.add(baList.get(i));
		}
		//检查白板的数量
		if (baiBans.size() <= 0)
			return null;
		//去除所有的白板
		baList.removeAll(baiBans);
		//将数组中的白板去掉，换成金的数字
		for (int i = 0;i<baiBans.size();i++) {
			baList.add(LYMJ);
		}
		//对结果进行排序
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
	 * 十三幺
	 */
	public boolean checkShiSanYao (int cardType) {
		
		if (0 != cardType){
			if (LYMJ != cardType)
				this.allCards.add(cardType);
			else {
				this.totalJin += 1;
			}
		}
		
		//十三幺，牌组记录
		List<Integer> ssyList = new ArrayList<Integer>();
		//十三幺，重复数量
		List<Integer> ssyCount = new ArrayList<Integer>();
		
		for (int i = 0,size = allCards.size(); i<size;i++) {
			//如果 牌型 大于 40 
			if (allCards.get(i) > 40) {
				//检查如果没有重复的数据，则添加
				if (!ssyList.contains(allCards.get(i))) {
					ssyList.add(allCards.get(i));
				} else {
					//判断重复次数，如果 >= 1 
					if (ssyCount.size() >= 1)
						return false;
					ssyCount.add(allCards.get(i));
				}		
			} else {
				//检查 是否有和 checkSSY 重复的数据
				if (CheckSSY.contains(allCards.get(i))) {
					if (!ssyList.contains(allCards.get(i))) {
						ssyList.add(allCards.get(i));
					} else {
						if (ssyCount.size() >= 1)
							return false;
						ssyCount.add(allCards.get(i));
					}
					
				}
			}
		}
		ssyList.addAll(ssyCount);
		if (ssyList.size() + totalJin != 14)
			return false;	
		
		setCheckSSYTing(true);
		return true;
	}
	

}

