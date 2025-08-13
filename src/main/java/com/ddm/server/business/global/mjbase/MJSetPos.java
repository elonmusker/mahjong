package com.ddm.server.business.global.mjbase;

import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpAType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.mjbase.optype.BaiBan;
import com.ddm.server.business.global.mjbase.optype.impl.BaiBanImpl;
import com.ddm.server.business.global.room.base.RoomPos;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.RobotMgr;
import com.ddm.server.business.player.feature.PlayerCurrency;

import java.util.*;

public class MJSetPos {
	private int posID = 0; // 1-4号位置
	@SuppressWarnings("rawtypes")
	private RoomPos roomPos = null;
	private AbsMJSetRoom set = null; // 父节点
	
	//-------------玩家首牌、手牌、打出的牌、亮出的牌、可胡番、最终胡牌类型------------------------------
	private MJCard handCard = null; // 当前抓到的牌
	private List<MJCard> privateCards = new ArrayList<>(); // 手牌
	private List<Integer> outCardIDs = new ArrayList<>(); // 打出的牌
	private List<List<Integer>> publicCardList = new ArrayList<>();// 已经亮出的牌
	private List<Integer> huCardTypes = new ArrayList<>(); // 可胡牌番薯
	private HuType huType = HuType.NotHu; // 最终胡的类型
	//-----------------------------------------------------------------------------
	//-------------标记玩家是否打出金牌---------------------------------------------
	private int outCardIDInt = -1;
	private int outCardIDtem = -2;
	private int outCardJinCount = 0;
	//-----------------------------------------------------------------------------
	
	private MJHuOpType mHuOpType;
	
	private boolean isRevealCard = false;//标记用户明牌
	private int endPoint = 0;//用户结算分数
	private int deductPoint = 0;
	private List<OpType> opList = new ArrayList<>();//用户可操作的动作
	private BaiBan baiBan;// 白板替金
	private List<Integer> opCardTypeList = new ArrayList<Integer>();//打牌类型
	private int opCardId = 0;//动作的牌
	private Object opType = OpAType.Not;
	private List<List<Integer>> chiList = new ArrayList<List<Integer>>();
	private List<Integer> tingYouList = new ArrayList<Integer>();
	private List<Integer> huaList = new ArrayList<Integer>();
	private int mActMrg = MJActMrg.NORMAL;
	private List<Integer> tingList = new ArrayList<Integer>();
	
	private List<Integer> biChuList = new ArrayList<Integer>();
	@SuppressWarnings("rawtypes")
	public MJSetPos(int posID, RoomPos roomPos, AbsMJSetRoom set, int mActMrg) {
		this.posID = posID;
		this.roomPos = roomPos;
		this.set = set;
		this.mActMrg = mActMrg;

	}
	
	public MJSetPos () {
		
	}
	
	/**
	 * 获取房间信息
	 * @return
	 */
	public MJRoom getRoom () {
		return this.set.getRoom();
	}
	
	/**
	 * 获取麻将牌
	 * 
	 * @return
	 */
	public AbsMJSetCard getMJSetCard() {
		return this.set.getMJSetCard();
	}
	
	/**
	 * 获取房间
	 * 
	 * @return
	 */
	public AbsMJSetRoom getMJSetRoom() {
		return this.set;
	}
	
	/**
	 * 获取位置
	 * @return
	 */
	public AbsMJSetPos getMJSetPos () {
		return this.set.getMJSetPos(this.posID);
	}
	
	/**
	 * 获取用户Pos
	 * 
	 * @return
	 */
	public int getPosId() {
		return this.posID;
	}

	/**
	 * 获取用户Pid
	 * 
	 * @return
	 */
	public long getPid() {
		if (null != roomPos)
			return this.roomPos.pid;
		return 0;
	}

	/**
	 * 获取结果数据
	 * 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public <T> T getResults() {
		return (T) roomPos.getResults();
	}

	/**
	 * 设置结果数据
	 * 
	 * @param results
	 */
	@SuppressWarnings("unchecked")
	public <T> void setResults(T results) {
		if (null != results)
			this.roomPos.setResults(results);
	}

	/**
	 * 玩家总分和胡牌次数
	 */
	public void pidPointEnd() {
		this.roomPos.point += this.endPoint;
		if (this.huType != HuType.NotHu && this.huType != HuType.DianPao )
			roomPos.huCnt += 1;
	}

	
	public int pidHuCntEnd() {
		return this.roomPos.huCnt;
	}
	
	public int pidSumPointEnd() {
		return this.roomPos.point;
	}

	
	/**
	 * 设置本局结束分数
	 * 
	 * @param point
	 */
	public void setEndPoint(int point) {
		if (this.endPoint == point)
			return;
		this.endPoint = point;
	}

	/**
	 * 获取本局结束分数
	 * 
	 * @return
	 */
	public int getEndPoint() {
		return this.endPoint;
	}

	/**
	 * 扣除的分数
	 * @return
	 */
	public int getDeductPoint () {
		return this.deductPoint;
	}
	
	/**
	 * 设置扣除的分数
	 * @param point
	 */
	public void setDeductPoint (int point) {
		if (this.deductPoint == point)
			return;
		this.deductPoint = point;
	}
	
	
	/**
	 * 用户是否明牌
	 * 
	 * @return
	 */
	public boolean isRevealCard() {
		return this.isRevealCard;
	}

	/**
	 * 设置用户明牌状态
	 * 
	 * @param isRevealCard
	 */
	public void setRevealCard(boolean isRevealCard) {
		if (this.isRevealCard == isRevealCard)
			return;
		this.isRevealCard = isRevealCard;
	}

	/**
	 * 打出金牌
	 * 
	 * @param card
	 */
	public void setOutJinCard(MJCard card) {
		if (null == card)
			return;
		
		this.outCardIDInt++;
		if (this.set.getMJSetCard().jins.contains(card.type)) {
			this.outCardIDtem = this.outCardIDInt;
			this.addOutCardJinCount();
		}
	}

	/**
	 * 是否打金牌
	 * 
	 * @return
	 */
	public boolean isOutJinCard() {
		if (this.outCardIDtem == this.outCardIDInt)
			return true;
		return false;
	}

	/**
	 * 设置可胡列表
	 * 
	 * @param huCardTypes
	 */
	public void setHuCardTypes(List<Integer> huCardTypes) {
		this.huCardTypes = huCardTypes;
	}

	/**
	 * 获取可胡大小
	 * 
	 * @return
	 */
	public int sizeHuCardTypes() {
		return this.huCardTypes.size();
	}

	/**
	 * 获取可胡列表
	 * 
	 * @return
	 */
	public List<Integer> getHuCardTypes() {
		return this.huCardTypes;
	}

	/**
	 * 已经亮出的牌
	 * 
	 * @return
	 */
	public List<List<Integer>> getPublicCardList() {
		return this.publicCardList;
	}

	/**
	 * 添加亮出的牌
	 * 
	 * @param publicCards
	 */
	public void addPublicCard(List<Integer> publicCards) {
		if (null == publicCards)
			return;
		this.publicCardList.add(publicCards);
	}

	/**
	 * 获取亮出的牌组数量
	 * 
	 * @return
	 */
	public int sizePublicCardList() {
		return this.publicCardList.size();
	}

	/**
	 * 添加打出的牌
	 * 
	 * @param cardId
	 */
	public void addOutCardIDs(int cardId) {
		if (cardId == 0)
			return;
		this.outCardIDs.add(cardId);
	}

	/**
	 * 移除打出的牌
	 * 
	 * @param cardId
	 * @return
	 */
	public boolean removeOutCardIDs(Integer cardId) {
		if (null == cardId)
			return false;
		
		int idex = this.outCardIDs.indexOf(cardId);
		if (idex == -1)
			return false;
		this.outCardIDs.set(idex, 0);
		return true;
	}

	/**
	 * 获取打出的牌的列表
	 * 
	 * @return
	 */
	public List<Integer> getOutCardIDs() {
		return this.outCardIDs;
	}

	/**
	 * 获取打出的牌数量
	 * 
	 * @return
	 */
	public int sizeOutCardIDs() {
		return this.outCardIDs.size();
	}

	/**
	 * 是否明牌
	 * @return
	 */
	public boolean isPublic() {
		return set.getRoom().isPublic();
	}
	
	/**
	 * 添加花
	 * @param cardId
	 */
	public void addHua (int cardId) {
		int cardType = cardId/100;
		if (cardType >= getMJSetCard().getHuaType())
			this.huaList.add(cardId);
	}
	
	/**
	 * 花数量
	 * @return
	 */
	public int sizeHua () {
		return this.huaList.size();
	}
	
	/**
	 * 花列表
	 * @return
	 */
	public List<Integer> getHuaList () {
		return this.huaList;
	}

	/**
	 * 添加手牌
	 * 
	 * @param tmp
	 */
	public void addPrivateCard(MJCard tmp) {
		if (null == tmp)
			return;
		tmp.ownnerPos = posID;
		this.privateCards.add(tmp);
	}
	

	/**
	 * 获取手牌的数量
	 * 
	 * @return
	 */
	public int sizePrivateCard() {
		return this.privateCards.size();
	}

	/**
	 * 移除手牌
	 * 
	 * @param tmp
	 * @return
	 */
	public int removePrivateCard(MJCard tmp) {
		if (null == tmp)
			return 0;
		Iterator<MJCard> it = this.privateCards.iterator(); // 创建迭代器
		while (it.hasNext()) { // 循环遍历迭代器
			if (it.next().cardID == tmp.cardID) {
				it.remove();
				return tmp.cardID;
			}
		}
		return 0;
	}

	/**
	 * 移除手牌列表
	 * 
	 * @param tmp
	 */
	public void removeAllPrivateCard(List<MJCard> tmp) {
		if (null == tmp)
			return;
		Iterator<MJCard> tmpIt = tmp.iterator();
		while (tmpIt.hasNext()) {
			removePrivateCard(tmpIt.next());
		}
	}

	/**
	 * 获取手牌列表
	 * 
	 * @return
	 */
	public List<MJCard> getPrivateCard() {
//		checkPrivateCard();
		return this.privateCards;
	}

//	/**
//	 * 检查手牌
//	 */
//	public void checkPrivateCard() {
//		int mod = sizePrivateCard() % 3;
//		if (mod == 2) {
//			this.privateCards.get(sizePrivateCard() - 1);
//		} else if (mod == 0) {
//			MJCard mCard = set.getMJSetCard().pop(true);
//			if (null == mCard)
//				return;
//			this.privateCards.add(mCard);
//			sortCards();
//		}
//	}

	/**
	 * 设置手牌列表
	 * 
	 * @param tmp
	 */
	public void setPrivateCard(List<MJCard> tmp) {
		this.privateCards = tmp;
	}

	/**
	 * 获取指定的手牌
	 * 
	 * @param i
	 * @return
	 */
	public MJCard getPCard(int i) {
		if (i >= sizePrivateCard())
			return null;
		if (i <= -1)
			return null;
		return this.privateCards.get(i);
	}

	/**
	 * 设置胡牌
	 */
	public void setHuCardType(HuType huType, int huPos) {
		this.huType = huType;
		this.set.setHuPos(huPos);
	}


	/**
	 * 获取胡牌类型
	 * 
	 * @return
	 */
	public HuType getHuType() {
		return this.huType;
	}
	
	public void setHuType (HuType huType) {
		this.huType = huType;
	}
	
	/**
	 * 获取全部的牌
	 * 
	 * @return
	 */
	public List<MJCard> allCards() {
		List<MJCard> allCards = new ArrayList<MJCard>();
		allCards.addAll(this.privateCards);
		if (null != this.handCard)
			allCards.add(this.handCard);
		return allCards;
	}

	/**
	 * 获取首牌
	 * 
	 * @return
	 */
	public MJCard getHandCard() {
		return this.handCard;
	}

	/**
	 * 设置首牌
	 * 
	 * @param tmp
	 */
	public void setHandCard(MJCard tmp) {
		if (null == tmp)
			return;
		tmp.ownnerPos = posID;
		this.handCard = tmp;
	}

	/**
	 * 清空首牌
	 */
	public void cleanHandCard() {
		this.handCard = null;
	}

	
	/**
	 * 打牌、出牌
	 * 
	 * @param card
	 * @return
	 */
	public boolean outCard(MJCard card) {
		boolean ret = false;
		if (this.handCard == card) {
			this.handCard = null;
			ret = true;
		} else if (0 < this.removePrivateCard(card)) {
			if (this.handCard != null) {
				this.privateCards.add(this.handCard);
				this.sortCards();
			}
			ret = true;
		}
		if (ret) {
			this.handCard = null;
			this.outCardIDs.add(card.cardID);
			this.set.setLastOutCard(card.cardID);
			calcHuFan();
			this.setOutJinCard(card);
		}
		return ret;
	}

	/**
	 * 私有牌移到首牌
	 */
	public void privateMoveHandCard() {
		if (sizePrivateCard() > 0) {
			int index = sizePrivateCard() - 1;
			this.handCard = this.privateCards.get(index);
			this.privateCards.remove(index);

		}
	}
	
	/**
	 * 抓牌
	 * @param card
	 */
	public void getCard(MJCard card) {
		this.handCard = card;
		card.ownnerPos = this.posID;
	}

	
	/**
	 * 获取金牌类型列表
	 * 
	 * @return
	 */
	public List<Integer> jinTypes() {
//		return Arrays.asList(21);
		return set.getMJSetCard().Jins();
	}



	/**
	 * 获取动作列表
	 * 
	 * @return
	 */
	public List<OpType> getOpList() {
		return this.opList;
	}

	/**
	 * 清空动作列表
	 */
	public void cleanOpList() {
		this.opList.clear();
	}

	/**
	 * 设置动作列表
	 * 
	 * @param tmp
	 */
	public void setOpList(List<OpType> tmp) {
		this.opList = tmp;

	}

	/**
	 * 手牌牌序
	 */
	public void sortCards() {
		Collections.sort(this.privateCards, new Comparator<MJCard>() {
			@Override
			public int compare(MJCard o1, MJCard o2) {
				// 金最前
				if (jinTypes().contains(o2.type)
						&& !jinTypes().contains(o1.type))
					return 1;
				if (jinTypes().contains(o1.type)
						&& !jinTypes().contains(o2.type))
					return -1;
				// 从小到大
				return o1.cardID - o2.cardID;
			}
		});

		if (jinTypes().size() <= 0 || !getMJSetRoom().getMJSetCard().isBaiJin())
			return;
		if (null == this.baiBan)
			return;
		
		setPrivateCard(this.baiBan.baiBan(this, getMJSetCard().getJin().type));
	}

	/**
	 * 初始化手牌
	 * 
	 * @param cards
	 *            私有牌
	 */
	public void init(List<MJCard> cards) {
		this.privateCards = new ArrayList<>(cards);
		for (MJCard card : this.privateCards) {
			card.ownnerPos = posID;
		}
		
		if (getMJSetRoom().getMJSetCard().isBaiJin()) {
			baiBan = new BaiBanImpl();
		}
		this.sortCards();
		this.calcHuFan();
	}


	public void calcHuFan() {
		this.huCardTypes = MJActMrg.getTing(this.mActMrg).checkTingCard(this,allCards());
	}

	/**
	 * 练习场底分
	 * 
	 * @return
	 */
	public int getBaseMark() {
		return this.set.getRoom().getBaseMark();
	}

	
	/**
	 * 练习场结算
	 */
	public void goldEnd(boolean isGold,ItemFlow iFlow, GameType gType) {
		if (set.getRoom().getPrizeType() == PrizeType.Gold) {
			if (isGold) {
				if (set.getRoom().getCreateType().value() != CreateType.ARENA.value()){
					this.setEndPoint(this.getEndPoint() * getRoom().getBaseMark());
				}
				RoomPosDelegateAbstract<?> pos = set.getRoom().getPosMgr().getPos(posID);
				if (null == pos)
					return;
				if (pos.pid < RobotMgr.getInstance().limitID) {
					// TODO 机器人结算
					RobotMgr.getInstance().freeRobot((int) pos.pid);
				} else {
					if (set.getRoom().getCreateType().value() == CreateType.ARENA.value())
						return;
					Player player = PlayerMgr.getInstance().getPlayer(pos.pid);
					player.getFeature(PlayerCurrency.class).goldRoomEnd(getEndPoint(), set.getRoom().getBaseMark(),
							iFlow, gType.value());
				}

			}
		}

	}



	/**
	 * 是否重复牌类型
	 * @param opCardType
	 * @return
	 */
	public boolean isOpCardType(int opCardType) {
		if (this.opCardTypeList.contains(opCardType)) {
			return true;
		}
		return false;
	}

	
	public void setOpCardType(int opCardType) {
		this.opCardTypeList.add(opCardType);
	}

	public void cleanOpCardType() {
		this.opCardTypeList.clear();
	}

	
	
	public int getOpCardId() {
		return opCardId;
	}

	public void setOpCardId(int opCardId) {
		this.opCardId = opCardId;
	}

	/**
	 * 吃
	 * @param chis
	 */
	public void setChiList(List<List<Integer>> chis) {
		this.chiList = chis;
	}

	public List<List<Integer>> getChiList() {
		return this.chiList;
	}
	
	public void cleanChiList () {
		this.chiList.clear();
	}

	public List<Integer> getTingYouList () {
		return this.tingYouList;
	}
	
	public void setTingYouList (List<Integer> tmp) {
		this.tingYouList = tmp;
	}
	
	public void cleanTingYouList () {
		this.tingYouList.clear();
	}
	
	

	/**
	 * 初始化
	 * 
	 * @param allCards
	 * @param Jins
	 * @return
	 */
	public MJCardInit mjCardInit(boolean isJin) {
		MJCardInit mInit = new MJCardInit();
		for (MJCard mjCard : allCards()) {
			if (isJin) {
				if (mjCard == null || jinTypes() == null)
					continue;
				if (jinTypes().size() <= 0)
					continue;
				if (jinTypes().contains(mjCard.type)) {
					mInit.addJins(mjCard.type);
					continue;
				}
			} 
			mInit.addCardInts(mjCard.type);
		}
		return mInit;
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
				if (mjCard == null || jinTypes() == null)
					continue;
				if (jinTypes().size() <= 0)
					continue;
				if (jinTypes().contains(mjCard.type)) {
					mInit.addJins(mjCard.type);
					continue;
				}
			} 
			mInit.addCardInts(mjCard.type);
		}
		return mInit;
	}

	
	/**
	 * 检查手上金牌的数量
	 * 
	 * @return
	 */
	public int isJinCard() {
		int ret= 0;
		List<MJCard> allMJCard = new ArrayList<MJCard>(allCards());
		for (MJCard mCard : allMJCard) {
			if (jinTypes().contains(mCard.type))
				ret++;
		}
		return ret;
	}
	
	public int isPrivateJinCard () {
		int ret= 0;
		for (MJCard mCard : this.privateCards) {
			if (jinTypes().contains(mCard.type))
				ret++;
		}
		return ret;
	}
	
	
	/**
	 * 听列表
	 * @return
	 */
	public List<Integer> getTingList () {
		return this.tingList;
	}
	
	/**
	 * 设置听列表
	 * @param tingList
	 */
	public void setTingList (List<Integer> tingList) {
		this.tingList = tingList;
	}
	
	/**
	 * 清空听列表
	 * @param tingList
	 */
	public void cleanTingList () {
		this.tingList.clear();
	}


	public MJHuOpType getmHuOpType() {
		return mHuOpType;
	}

	public void setmHuOpType(MJHuOpType mHuOpType) {
		this.mHuOpType = mHuOpType;
	}

	public Object getOpType() {
		return opType;
	}

	public void setOpType(Object opType) {
		this.opType = opType;
	}
	
	public void cleanOpType () {
		this.opType = OpAType.Not;
	}

	
	public int getOutCardJinCount() {
		return this.outCardJinCount;
	}

	public void addOutCardJinCount() {
		this.outCardJinCount += 1;
	}

	/**
	 * @return biChuList
	 */
	public List<Integer> getBiChuList() {
		return biChuList;
	}

	/**
	 * @param biChuList 要设置的 biChuList
	 */
	public void addBiChuCard(int cardType) {
		if (!this.biChuList.contains(cardType)) {
			this.biChuList.add(cardType);
		}
	}
	
	/**
	 * @return biChuList
	 */
	public void clearBiChuList() {
		biChuList.clear();
	}
	
	
	
	
}