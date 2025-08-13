package com.ddm.server.business.global.mjbase;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.utils.CommMath;

import java.util.*;
import java.util.stream.Collectors;

public class RandomCard {
	public final static int CARD_SIZE = 144;
	private final int POS_ODDS = 100;
	
	public List<MJCard> leftCards = new LinkedList<>(); // 麻将牌编号
	private final int not = 0;
	private int normalMoCnt = 0; // 正常摸牌数量
	private int gangMoCnt = 0; // 杠牌后，倒序摸牌数量
	private Hashtable<Integer, MJCard> id2Cards = new Hashtable<>();
	public final int SaiziCnt = 2; // 筛子数量
	public List<Integer> Saizi = new ArrayList<>(); // 筛子点数
	private int startPaiPos = 0; // 开始拿牌的位置
	private int startPaiDun = 0; // 开始拿牌的蹲位
	private int playerNum; // 人数
	private Random random; // 随机

	// ---------------------------------------------------------------------------------------------
	private Hashtable<MJCardCfg, List<Integer>> cfgTable = new Hashtable<MJCardCfg, List<Integer>>();
	// 风牌，箭牌，白板
	private List<MJCardCfg> kePai = new ArrayList<MJCardCfg>();
	private List<MJCardCfg> ShunPai = new ArrayList<MJCardCfg>();
	private List<List<Integer>> goodList = new ArrayList<List<Integer>>();
	@SuppressWarnings("unused")
	private Hashtable<Integer, List<Integer>> posGoodtype = new Hashtable<Integer, List<Integer>>();
	private Hashtable<Integer, List<MJCard>> posGoodCard = new Hashtable<Integer, List<MJCard>>();
	
	Map<Integer, Integer> PlayerMap = new HashMap<Integer, Integer>();
	private int xiPaiNum = 0; 
	public RandomCard(List<MJCardCfg> mCfgs, int playerNum,int xiPaiNum) {
		this.playerNum = playerNum;
		this.xiPaiNum = xiPaiNum;
		this.defaultOdds(-6,4);
		this.randomSaizi();
		this.init(mCfgs);
	}

	public RandomCard() {

	}

	public List<MJCard> getLeftCards() {
		return this.leftCards;
	}

	public MJCard removeLeftCards(int index) {
		return this.leftCards.remove(index);
	}

	public MJCard getCardByID(int id) {
		return this.id2Cards.get(id);
	}

	public List<List<Integer>> getGoodList() {
		return goodList;
	}

	public List<Integer> removeGoodList() {
		if (sizeGoodList() <= 0)
			return null;
		return this.goodList.remove(0);
	}

	public List<Integer> removeGoodList(int cnt) {
		List<Integer> allGoodList = new ArrayList<Integer>();
		for (int i = 0; i < cnt; i++) {
			allGoodList.addAll(removeGoodList());
		}
		return allGoodList;
	}

	public int sizeGoodList() {
		return this.goodList.size();
	}

	public MJCard removeLeftCardType(int cardType) {
		MJCard mCard = null;
		Iterator<MJCard> it = this.leftCards.iterator(); // 创建迭代器
		while (it.hasNext()) { // 循环遍历迭代器
			mCard = it.next();
			if (mCard.type == cardType) {
				it.remove();
				return mCard;
			}
		}
		return null;
	}

	public MJCard removeLeftCardId(int cardId) {
		MJCard mCard = null;
		Iterator<MJCard> it = this.leftCards.iterator(); // 创建迭代器
		while (it.hasNext()) { // 循环遍历迭代器
			mCard = it.next();
			if (mCard.cardID == cardId) {
				it.remove();
				return mCard;
			}
		}
		return null;
	}

	public int getNormalMoCnt() {
		return this.normalMoCnt;
	}

	public int getGangMoCnt() {
		return gangMoCnt;
	}

	public void setGangMoCnt(int gangMoCnt) {
		if (this.gangMoCnt == gangMoCnt)
			return;
		this.gangMoCnt = gangMoCnt;
	}

	public void setNormalMoCnt(int normalMoCnt) {
		if (this.normalMoCnt == normalMoCnt)
			return;
		this.normalMoCnt = normalMoCnt;
	}

	public Hashtable<Integer, MJCard> getId2Cards() {
		return this.id2Cards;
	}

	// 随机筛子
	private void randomSaizi() {
		int totalPoint = 0;
		int totalMin = 6;
		for (int i = 0; i < SaiziCnt; i++) {
			int tmp = CommMath.randomInt(1, 6);
			this.Saizi.add(tmp);
			totalPoint += tmp;
			totalMin = Math.min(totalMin, tmp);
		}
		this.startPaiDun = totalMin;
		this.startPaiPos = (totalPoint - 1) % this.playerNum;
	}

	public int getStartPaiPos() {
		return this.startPaiPos;
	}

	public int getStartPaiDun() {
		return this.startPaiDun;
	}

	private void init(List<MJCardCfg> mCfgs) {
		random = new Random();
		this.leftCards = new ArrayList<>();
		this.wang(mCfgs);
		this.tiao(mCfgs);
		this.tong(mCfgs);
		this.fengTou(mCfgs);
		this.jianPai(mCfgs);
		this.hongZhong(mCfgs);
		this.faCai(mCfgs);
		this.baiBan(mCfgs);
		this.hua(mCfgs);

		this.normalMoCnt = CARD_SIZE - this.leftCards.size();
		for (int i = 0; i < this.leftCards.size(); i++) {
			MJCard card = this.leftCards.get(i);
			this.id2Cards.put(card.cardID, card);
		}
		
		if (!Config.DE_DEBUG()) {
//			if (ChanceSelect.chanceSelect(ChanceSelect.GoodCardMap) == 0 && this.playerNum == 4) {
//				goodCard(ChanceSelect.chanceSelect(ChanceSelect.PlayerFourMap));
//				randomGoodCardPos();
//				posGoodCard();
//				// 好牌
//				System.out.println(posGoodtype.toString());
//				System.out.println(PlayerMap.toString());
//			}
			
			this.leftCards = CommMath
					.getRandomList((ArrayList<MJCard>) this.leftCards);
			
			for (int i = 0;i<this.xiPaiNum;i++) {
				this.leftCards = CommMath
						.getRandomList((ArrayList<MJCard>) this.leftCards);
			}
			
		}


	}

	public int getSize() {
		return this.leftCards.size();
	}

	/**
	 * 随机取牌
	 * 
	 * @return
	 */
	public MJCard dispatch() {
		return this.leftCards.remove(random.nextInt(getSize()));
	}

	/**
	 * 随机取牌
	 * 
	 * @return
	 */
	public MJCard randomCard() {
		return this.leftCards.get((random.nextInt(getSize())));
	}

	public void addLeftCard(MJCard mCard) {
		if (null == mCard)
			return;
		this.leftCards.add(mCard);
	}
	
	/**
	 * 玩家牌
	 * 
	 * @param cnt
	 * @return
	 */
	public List<MJCard> popList(int cnt,boolean isNormal) {
		List<MJCard> popList = new ArrayList<MJCard>();
		for (int i = 0; i < cnt; i++) {
			popList.add(dispatch());
		}
		if (isNormal)
			this.normalMoCnt += cnt;
		else 
			this.gangMoCnt += cnt;
		return popList;
	}

	private int wang(List<MJCardCfg> mCfgs) {
		if (mCfgs.contains(MJCardCfg.WANG)) {
			initCard(11, 19, MJCardCfg.WANG);
			this.kePai.add(MJCardCfg.WANG);
			this.ShunPai.add(MJCardCfg.WANG);
			return not;
		} else {
			return 36;
		}
	}

	private int tiao(List<MJCardCfg> mCfgs) {
		if (mCfgs.contains(MJCardCfg.TIAO)) {
			this.initCard(21, 29, MJCardCfg.TIAO);
			this.kePai.add(MJCardCfg.TIAO);
			this.ShunPai.add(MJCardCfg.TIAO);
			return not;
		} else {
			return 36;
		}
	}

	private int tong(List<MJCardCfg> mCfgs) {
		if (mCfgs.contains(MJCardCfg.TONG)) {
			this.initCard(31, 39, MJCardCfg.TONG);
			this.kePai.add(MJCardCfg.TONG);
			this.ShunPai.add(MJCardCfg.TONG);
			return not;
		} else {
			return 36;
		}
	}

	private int fengTou(List<MJCardCfg> mCfgs) {
		if (mCfgs.contains(MJCardCfg.FENG)) {
			this.initCard(41, 44, MJCardCfg.FENG);
			this.kePai.add(MJCardCfg.FENG);
			return not;
		} else {
			return 16;
		}
	}

	private int jianPai(List<MJCardCfg> mCfgs) {
		if (mCfgs.contains(MJCardCfg.JIAN)) {
			this.initCard(45, 46, MJCardCfg.JIAN);
			this.kePai.add(MJCardCfg.JIAN);
			return not;
		} else {
			return 8;
		}
	}

	
	private int hongZhong(List<MJCardCfg> mCfgs) {
		if (mCfgs.contains(MJCardCfg.ZHONG)) {
			this.initCard(45, 45, MJCardCfg.ZHONG);
			this.kePai.add(MJCardCfg.ZHONG);
			return not;
		} else {
			return 4;
		}
	}

	
	private int faCai(List<MJCardCfg> mCfgs) {
		if (mCfgs.contains(MJCardCfg.FA)) {
			this.initCard(46, 46, MJCardCfg.FA);
			this.kePai.add(MJCardCfg.FA);
			return not;
		} else {
			return 4;
		}
	}

	
	private int baiBan(List<MJCardCfg> mCfgs) {
		if (mCfgs.contains(MJCardCfg.BAI)) {
			this.initCard(47, 47, MJCardCfg.BAI);
			this.kePai.add(MJCardCfg.BAI);
			return not;
		} else {
			return 4;
		}
	}

	private int hua(List<MJCardCfg> mCfgs) {
		if (mCfgs.contains(MJCardCfg.HUA)) {
			for (int i = 51; i <= 58; i++) {
				this.leftCards.add(new MJCard(i * 100 + 1));
			}
			return not;
		} else {
			return 8;
		}
	}

	/**
	 * 初始牌
	 * 
	 * @param start
	 *            起始
	 * @param end
	 *            结束
	 * @param cfg
	 *            类型
	 */
	private void initCard(int start, int end, MJCardCfg cfg) {
		List<Integer> tmp = new ArrayList<Integer>();
		for (int i = start; i <= end; i++) {
			int cardId1 = i * 100 + 1;
			int cardId2 = i * 100 + 2;
			int cardId3 = i * 100 + 3;
			int cardId4 = i * 100 + 4;
			tmp.add(cardId1 / 100);
			tmp.add(cardId2 / 100);
			tmp.add(cardId3 / 100);
			tmp.add(cardId4 / 100);
			this.leftCards.add(new MJCard(cardId1));
			this.leftCards.add(new MJCard(cardId2));
			this.leftCards.add(new MJCard(cardId3));
			this.leftCards.add(new MJCard(cardId4));
		}
		cfgTable.put(cfg, tmp);
	}

	/**
	 * 好牌
	 */
//	private void goodCard(int i) {
//		if (goodList.size() == i)
//			return;
//		MJCType mCType = ChanceSelect.chanceSelect(ChanceSelect.MJCtypeMap);
//		if (null == mCType || MJCType.SHUN == mCType) {
//			MJCardCfg mCfg = this.ShunPai.get(this.random.nextInt(this.ShunPai
//					.size()));
//			List<Integer> cardList = cfgTable.get(mCfg);
//			int size = cardList.size();
//			int card = cardList.get(random.nextInt(size));
//			shunZi(cardList, card);
//		} else if (MJCType.KE == mCType){
//			MJCardCfg mCfg = this.kePai.get(this.random.nextInt(this.kePai
//					.size()));
//			List<Integer> cardList = cfgTable.get(mCfg);
//			int size = cardList.size();
//			int card = cardList.get(random.nextInt(size));
//			keZi(cardList, card);
//		} else if (MJCType.DUIZI == mCType) {
//			MJCardCfg mCfg = this.kePai.get(this.random.nextInt(this.kePai
//					.size()));
//			List<Integer> cardList = cfgTable.get(mCfg);
//			int size = cardList.size();
//			int card = cardList.get(random.nextInt(size));
//			duiZi(cardList, card);
//		}
//		goodCard(i);
//	}

	/**
	 * 找出对子
	 */
	public boolean duiZi(List<Integer> pCards, int cardType) {
		Map<Integer, Long> map = pCards.stream().collect(
				Collectors.groupingBy(p -> p, Collectors.counting()));
		if (null == map)
			return false;
		if (map.keySet().contains(cardType) && map.get(cardType) >= 3) {
			List<Integer> tmp = new ArrayList<Integer>();
			Iterator<Integer> it = pCards.iterator(); // 创建迭代器
			while (it.hasNext()) { // 循环遍历迭代器
				if (it.next() == cardType) {
					if (tmp.size() == 2)
						break;
					tmp.add(cardType);
					it.remove();
				}
			}
			goodList.add(tmp);
			return true;
		}
		return false;
	}
	
	/**
	 * 找出刻子牌
	 */
	public boolean keZi(List<Integer> pCards, int cardType) {
		Map<Integer, Long> map = pCards.stream().collect(
				Collectors.groupingBy(p -> p, Collectors.counting()));
		if (null == map)
			return false;
		if (map.keySet().contains(cardType) && map.get(cardType) >= 3) {
			List<Integer> tmp = new ArrayList<Integer>();
			Iterator<Integer> it = pCards.iterator(); // 创建迭代器
			while (it.hasNext()) { // 循环遍历迭代器
				if (it.next() == cardType) {
					if (tmp.size() == 3)
						break;
					tmp.add(cardType);
					it.remove();
				}
			}
			goodList.add(tmp);
			return true;
		}
		return false;
	}

	/**
	 * 找出顺子牌
	 */
	public boolean shunZi(List<Integer> pCards, int cardType) {
		List<Integer> chiList = new ArrayList<Integer>();
		Map<Integer, Long> map = pCards.stream().collect(
				Collectors.groupingBy(p -> p, Collectors.counting()));
		List<Integer> sZi = CommMath.shunZi(
				new ArrayList<Integer>(map.keySet()), cardType, 0, chiList);
		if (sZi.size() == 3) {
			List<Integer> tmp = new ArrayList<Integer>();
			for (Integer ii : sZi) {
				Iterator<Integer> it = pCards.iterator(); // 创建迭代器
				while (it.hasNext()) { // 循环遍历迭代器
					if (it.next() == ii) {
						tmp.add(cardType);
						it.remove();
						break;
					}
				}
			}
			goodList.add(sZi);
			return true;
		}
		return false;

	}

	// 随机筛子
	public int RandomSaizi() {
		int totalPoint = 0;
		for (int i = 0; i < SaiziCnt; i++) {
			int tmp = CommMath.randomInt(1, 6);
			totalPoint += tmp;
		}
		return (totalPoint - 1) % this.playerNum;
	}

	
	
	/**
	 * 默认概率
	 * @param pos
	 * @param odds
	 */
	private void defaultOdds (int pos,int odds) {
		for (int i = 0;i<this.playerNum;i++) {
			if (pos == i) {
				this.PlayerMap.put(i,odds);	
			} else {
				this.PlayerMap.put(i,POS_ODDS);	
			}
				
		}
	}
	
//	private void randomGoodCardPos() {
//		if (sizeGoodList() <= 0)
//			return;
//		int pos = ChanceSelect.chanceSelect(this.PlayerMap);
//		if (null == posGoodtype.get(pos))
//			posGoodtype.put(pos, new ArrayList<Integer>());
//		List<Integer> posGoodCardList = posGoodtype.get(pos);
//		if (posGoodCardList.size() >= 6) {
//			this.PlayerMap.put(pos, 1);
//			randomGoodCardPos();
//		}
//
//		List<Integer> removeGoodList = removeGoodList();
//		if (null == removeGoodList)
//			return;
//		posGoodCardList.addAll(removeGoodList);
//		this.PlayerMap.put(pos, 20);
//		randomGoodCardPos();
//	}


	
	public List<MJCard> forcePopList(List<Integer> forcePop) {
		if (null == forcePop) {
			return null;
		}
		List<MJCard> ret = new ArrayList<>();
		for (int type : forcePop) {
			MJCard mCard = this.removeLeftCardType(type);
			if (null != mCard) {
				ret.add(mCard);
				this.setNormalMoCnt(this.getNormalMoCnt() + 1);
			}
		}

		return ret;
	}
	

//	private void posGoodCard() {
//		for (int i = 0;i < this.playerNum;i++) {
//			List<Integer> popList = this.posGoodtype.get(i);
//			if (null == popList) {
//				continue;
//			}	
//			List<MJCard> mjCards = forcePopList(popList);
//			List<MJCard> posCards = this.posGoodCard.get(i);
//			if (null == posCards)
//				this.posGoodCard.put(i, mjCards);
//		}
//	}
	
	
	
	
	public Hashtable<Integer, List<MJCard>> getPosGoodCard() {
		return posGoodCard;
	}

	public static void main(String ars[]) {
		List<MJCardCfg> mCfgs = new ArrayList<MJCardCfg>();
		mCfgs.add(MJCardCfg.WANG);
		mCfgs.add(MJCardCfg.TIAO);
		mCfgs.add(MJCardCfg.TONG);

		mCfgs.add(MJCardCfg.FA);
		mCfgs.add(MJCardCfg.BAI);
		mCfgs.add(MJCardCfg.ZHONG);

		RandomCard randomCard = new RandomCard(mCfgs, 4,1);
		randomCard.popList(13,true);
		randomCard.popList(13,true);
		randomCard.popList(13,true);
		randomCard.popList(13,true);
		for (int i = 0;i<1000;i++) {
			System.out.println(randomCard.randomCard().toString());

		}
//		randomCard.randomGoodCardPos();

	}

}
