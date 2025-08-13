package com.ddm.server.business.global.lymj;


import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.SSYSeeState;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJResults;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJSet_Pos;
import com.ddm.common.proto.c2s.iclass.lymj.SLYMJ_PosOpCard;
import com.ddm.common.server.common.Config;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.room.base.RoomPos;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.*;
import com.ddm.server.business.player.Robot.TileRank.NumberRank;
import com.ddm.server.business.player.Robot.TileRank.ZiRank;
import com.ddm.server.business.player.feature.PlayerCurrency;

import java.util.*;

/**
 * 龙岩麻将 每一局每个位置信息
 * 
 * @author Huaxing
 *
 */
public class LYMJSetPos {

	public int posID = 0; // 1-4号位置
	@SuppressWarnings("rawtypes")
	public RoomPos roomPos = null;
	public LYMJRoomSet set = null; // 父节点
	public int gangPoint = 0; // 杠积分
	public int jieGangPoint = 0;
	public int huPoint = 0; // 胡积分
	public int huaPoint = 0;// 花积分
	public int bingPoint = 0;// 分饼积分
	public int flashPoint = 0; // 闪电出牌数量
	public int qiangGangPos = -1; // 抢杠胡的目标
	public int dianGangPoint = 0;
	public MJCard handCard = null; // 当前抓到的牌
//	private int huaCount = 0;
	public int huaSize = 0;
	public int outCardIDInt = 0;
	public int outCardIDtem = 0;
	private int endPoint = 0;// 结算积分
	public List<Integer> huaList = new ArrayList<Integer>();
	public HuType huType = HuType.NotHu; // 最终胡的类型
	public OpType opType = OpType.Not;

	public int huCard = 0; // 最终胡的牌
	public List<Integer> maCardList = new ArrayList<>(); // 扎码的牌

	public List<MJCard> privateCards = new ArrayList<>(); // 手牌
	public List<Integer> outCardIDs = new ArrayList<>(); // 打出的牌

	public List<MJCard> qiangJinCards = new ArrayList<MJCard>(); // 抢金牌

	public boolean isDanYou = false; // 单游状态
	public boolean isShuangYou = false; // 双游状态
	public boolean isSanYou = false; // 三游状态
	// 可执行者独享，可操作列表
	private List<OpType> opList = new ArrayList<>();
	// 已经亮出的牌
	public List<List<Integer>> publicCardList = new ArrayList<>(); // <type,
																	// fromPos,
																	// recieveCard,
																	// cardID1,card2,..>玩家亮出来的
																	// 吃1、碰2、暗杠3
																	// 明杠4 如果是暗杠
																	// 填0
	public List<Integer> tingYous = new ArrayList<Integer>();

	// 游金 --双游三游
	private boolean isYouJin = false;

	private int pengCard;

	public MJCard buGangCard = null;
	public int ssyHuType = 0;// 1、明查，2、暗查，3、自摸胡.
	// 倍数
	public int multiple = 4;
	// 可胡牌番薯
	public List<Integer> huCardTypes = new ArrayList<>(); // <{cardType, ma}>
	private SSYSeeState ssySeeState = SSYSeeState.No;// 检查 查牌 十三幺.
														// 0：不能查牌，1：提示查牌，2：玩家选择查牌，3：玩家取消查牌
	public boolean isQZM = true;// T 全自摸，F半自摸
	
	private List<Integer> tingList = new ArrayList<Integer>();
	
//	private boolean isHandSee = false;
//	private boolean isPrivateSee = false;
	
	private LYMJCalcPosEnd lCalcPosEnd;
	public LYMJPosPoint lymjPosPoint = new LYMJPosPoint();
	@SuppressWarnings("rawtypes")
	public LYMJSetPos(int posID, RoomPos roomPos, LYMJRoomSet set) {
		this.posID = posID;
		this.roomPos = roomPos;
		this.set = set;
		this.isQZM = set.isQZM;
		this.multiple = set.room.getMultiple();
		// set.room.getBaseMark();

	}

	// 手牌排序
	public void sortCards() {
		Collections.sort(this.privateCards, new Comparator<MJCard>() {
			@Override
			public int compare(MJCard o1, MJCard o2) {
				// 金最前
				if (o2.type == set.setCard.LYMJ && o1.type != set.setCard.LYMJ)
					return 1;

				if (o1.type == set.setCard.LYMJ && o2.type != set.setCard.LYMJ)
					return -1;
				if (isQZM) {
					if (o2.type == set.setCard.LYMJ2 && o1.type != set.setCard.LYMJ2)
						return 1;

					if (o1.type == set.setCard.LYMJ2 && o2.type != set.setCard.LYMJ2)
						return -1;

				}
				// 从小到大
				return o1.cardID - o2.cardID;
			}
		});
		if (isQZM) {
			if (set.setCard.LYMJ > 0 && set.setCard.LYMJ2 > 0) {
				int jin = set.setCard.LYMJ2;
				if (set.setCard.LYMJ >= set.setCard.LYMJ2)
					jin = set.setCard.LYMJ;
				baiBan(this.privateCards, jin);
			}
		} else {
			if (set.setCard.LYMJ > 0)
				baiBan(this.privateCards, set.setCard.LYMJ);
		}
	}

	public void baiBan(List<MJCard> baiBanList, int lymjJin) {
		if (lymjJin == LYMJSetCard.BAIBAN)
			return;

		List<MJCard> baiBans = new ArrayList<MJCard>();
		for (MJCard mjCard : baiBanList) {
			if (mjCard.type == LYMJSetCard.BAIBAN)
				baiBans.add(mjCard);
		}
		if (baiBans.size() <= 0)
			return;
		this.privateCards.removeAll(baiBans);

		boolean isBaiBan = true;
		int max = 0;
		for (int i = 0, size = this.privateCards.size(); i < size; i++) {
			// 找比金大的牌，然后插入到他前面。
			if (privateCards.get(i).type > lymjJin && privateCards.get(i).type < LYMJSetCard.HUA) {
				isBaiBan = false;
				this.privateCards.addAll(i, baiBans);
				break;
			}
			if (privateCards.get(i).type > max) {
				max = privateCards.get(i).type;
			}
		}

		if (isBaiBan) {
			this.privateCards.addAll(baiBans);
		}
	}

	public boolean isPeng(int pengCard) {
		if (this.pengCard == pengCard) {
			return true;
		}
		return false;
	}

	public void setPeng(int pengCard) {
		this.pengCard = pengCard;
	}

	public void clearPeng() {
		this.pengCard = 0;
	}

	public int getEndPoint() {
		return endPoint;
	}

	public void setEndPoint(int endPoint) {
		this.endPoint = endPoint;
	}

	/**
	 * 获取opList 列表
	 * 
	 * @return
	 */
	public List<OpType> getOpList() {
		return opList;
	}

	/**
	 * 设置opList 列表
	 * 
	 * @param opList
	 */
	public void setOpList(List<OpType> opList) {
		this.opList = opList;
	}

	/**
	 * 清空opList 列表
	 */
	public void cleanOpList() {
		this.opList.clear();
	}

	/**
	 * 获取 十三幺，查牌状态
	 * 
	 * @return
	 */
	public SSYSeeState getSsySeeState() {
		return ssySeeState;
	}

	/**
	 * 设置 十三幺，查牌状态
	 * 
	 * @param ssySeeState
	 */
	public void setSsySeeState(SSYSeeState ssySeeState) {
		this.ssySeeState = ssySeeState;
	}


	
	
	// 初始化手牌
	public void init(List<MJCard> cards) {
		this.privateCards = new ArrayList<>(cards);
		for (MJCard card : this.privateCards) {
			card.ownnerPos = posID;
		}
		this.sortCards();
		this.calcHuFan();
	}

	// 作弊初始化
	public void init(List<Integer> privateCards, List<List<Integer>> publicCards, int handCard) {
		this.privateCards.clear();
		for (int cardID : privateCards) {
			MJCard card = set.setCard.getCardByID(cardID);
//			set.setCard.leftCards.remove(card);
			set.setCard.getRandomCard().removeLeftCardId(card.cardID);
			card.ownnerPos = posID;
			this.privateCards.add(card);
		}
		if (null == publicCards) {
			publicCards = new LinkedList<List<Integer>>();
		}
		this.publicCardList = publicCards;
		if (0 != handCard) {
			this.handCard = set.setCard.getCardByID(handCard);
//			set.setCard.leftCards.remove(this.handCard);
			set.setCard.getRandomCard().removeLeftCardId(this.handCard.cardID);

			this.handCard.ownnerPos = posID;
		}

		this.sortCards();
		this.calcHuFan();
	}

	// 根据手牌，遍历其他牌，判断等待的胡牌类型，和码数
	public void calcHuFan() {
		// 如果是全自摸，就调用全自摸的听牌算法
		if (set.isQZM) {
			LYMJQZMHuUtil huUtilQZM = new LYMJQZMHuUtil(this, set.setCard.LYMJ, set.setCard.LYMJ2, set.room.getQidui());
			List<Integer> tingList = huUtilQZM.checkTing();
			this.huCardTypes = tingList;
			tingSSY(huUtilQZM.isCheckSSYTing());
		} else { // 否则调用半自摸的听牌算法
			LYMJHuUtil huUtil = new LYMJHuUtil(this, set.setCard.LYMJ, set.room.getQidui());
			List<Integer> tingList = huUtil.checkTing();
			this.huCardTypes = tingList;
			tingSSY(huUtil.isCheckSSYTing());
		}
	}


	/**
	 * 获取全部的牌
	 * 
	 * @return
	 */
	private List<MJCard> allCards() {
		List<MJCard> allCards = new ArrayList<MJCard>();
		allCards.addAll(this.privateCards);
		if (null != this.handCard)
			allCards.add(this.handCard);
		return allCards;
	}
	
	/**
	 * 获取金牌
	 * 
	 * @return
	 */
//	private List<Integer> Jins() {
//		List<Integer> Jins = new ArrayList<Integer>();
//		if (isQZM) {
//			Jins.add(set.setCard.LYMJ);
//			Jins.add(set.setCard.LYMJ2);
//		} else {
//			Jins.add(set.setCard.LYMJ);
//		}
//		return Jins;
//	}

	// 根据手牌，遍历其他牌，判断等待的胡牌类型，和码数
	public void calcHuFanTTT() {
		// 如果是全自摸，就调用全自摸的听牌算法
		if (set.isQZM) {
			LYMJQZMHuUtil huUtilQZM = new LYMJQZMHuUtil(this, set.setCard.LYMJ, set.setCard.LYMJ2, set.room.getQidui());
			huUtilQZM.checkTing();
			tingSSY(huUtilQZM.isCheckSSYTing());
		} else { // 否则调用半自摸的听牌算法
			LYMJHuUtil huUtil = new LYMJHuUtil(this, set.setCard.LYMJ, set.room.getQidui());
			huUtil.checkTing();
			tingSSY(huUtil.isCheckSSYTing());
		}

	}

	private void tingSSY(boolean checkSSYTing) {
		if (checkSSYTing) {
			if (this.ssySeeState == SSYSeeState.No)
				this.ssySeeState = SSYSeeState.Allow;
		} else {
			set.removeSeePos(posID);
			this.ssySeeState = SSYSeeState.No;
		}
	}

	// 查找某张牌已经漏出多少张
	public int calcPublicCard(int type) {
		int ret = 0;
		for (Integer card : outCardIDs) {
			if (card / 100 == type)
				ret += 1;
		}
		for (List<Integer> publicCard : publicCardList) {
			for (int index = 3; index < publicCard.size(); index++) {
				if (publicCard.get(index) == type) {
					ret += 1;
				}
			}
		}
		return ret;
	}

	public int calcLookCard(int type) {
		int ret = 0;
		for (MJCard card : this.privateCards) {
			if (card.type == type)
				ret += 1;
		}
		if (handCard != null && handCard.type == type)
			ret += 1;

		for (LYMJSetPos pos : this.set.posDict.values()) {
			ret += pos.calcPublicCard(type);
		}
		return ret;
	}

	// 私牌中移除一张放到手牌， TODO，推荐筛选
	public void getCardFromSelf() {
		this.handCard = this.privateCards.remove(privateCards.size() - 1);
	}

	// 抓牌
	public void getCard(MJCard card) {
		this.handCard = card;
		card.ownnerPos = posID;
	}

	/**
	 * 抢金胡的操作
	 */
	public void qiangJinHu() {
		this.privateCards = this.qiangJinCards;
		this.clearHandCard();
		this.getCard(new MJCard(this.set.setCard.LYMJ_Card));
	}

	// 清空
	public void clearHandCard() {
		if (null != this.handCard)
			this.handCard = null;
	}

	// 出牌
	public boolean outCard(MJCard card) {

		boolean ret = false;
		if (this.handCard == card) {
			this.handCard = null;
			ret = true;
		} else if (this.privateCards.contains(card)) {
			this.privateCards.remove(card);

			if (this.handCard != null) {
				this.privateCards.add(this.handCard);
				this.sortCards();
			}
			ret = true;
		}
		if (ret) {
			this.handCard = null;
			this.outCardIDInt++;
			this.outCardIDs.add(card.cardID);
			this.set.setLastOutCard(card.cardID);
			calcHuFan();
			if (!isQZM) {
				if (card.type == set.setCard.LYMJ) {
					outCardIDtem = outCardIDInt;
				}
			}

		}
		return ret;
	}

	/**
	 * 设置花的归属
	 */
	public void setHua(MJCard card) {
		this.outCardIDs.add(card.cardID);
	}

	/**
	 * 打出手牌的花牌
	 * 
	 * @param card
	 * @return
	 */
	public boolean outShouCardBuhua(MJCard card) {
//		if (this.privateCards.contains(card)) {
			this.privateCards.remove(card);
			if (!this.outCardIDs.contains(card.cardID)) {
				this.outCardIDs.add(card.cardID);
//				huaCount++;
			}
			return true;
//		}
//		return false;
	}

	/**
	 * 存入手牌的花牌
	 * 
	 * @param card
	 * @return
	 */
	public boolean toShouCardBuhua(MJCard card) {
		card.ownnerPos = posID;
		this.privateCards.add(card);
		this.sortCards();
		return true;
	}

	/**
	 * handCard 中打出花牌
	 * 
	 * @param card
	 * @return
	 */
	public boolean outHandCardBuhua(MJCard card) {
		if (this.handCard.type == card.type) {
			this.outCardIDs.add(handCard.cardID);
//			huaCount++;
			return true;
		}
		return false;
	}

	/**
	 * 存入handCard的普通牌
	 * 
	 * @param card
	 * @return
	 */
	public boolean toHandCardBuhua(MJCard card) {
		this.handCard = card;
		card.ownnerPos = posID;
		return true;
	}

	/**
	 * 获取打出的最后一张牌
	 * 
	 * @return
	 */
	public int outCardId() {
		int size = outCardIDs.size() - 1;
		if (size < 0)
			return 0;
		return outCardIDs.get(size);
	}

	/**
	 * 设置神牌
	 */
	public void setGodCard(List<MJCard> cards) {
		this.privateCards = cards;
	}

	// 删除公牌
	public void removePubCard(Integer card) {
		if (null != card) {
			this.outCardIDs.remove(card);
		}
	}

	// 碰牌
	public boolean doPeng(int cardID) {
		boolean ret = false;
		List<Integer> publicCard = new ArrayList<>();
		int fromPos = this.set.setCard.getCardByID(cardID).ownnerPos;
		publicCard.add(OpType.Peng.value());
		publicCard.add(fromPos);
		publicCard.add(cardID);

		// 搜集牌
		int type = cardID / 100;
		List<MJCard> tmp = new ArrayList<>();
		for (int i = 0; i < this.privateCards.size(); i++) {
			if (type == this.privateCards.get(i).type) {
				tmp.add(this.privateCards.get(i));
				if (tmp.size() >= 2) {
					ret = true;
					break;
				}
			}
		}

		if (ret) {
			publicCard.add(tmp.get(0).cardID);
			publicCard.add(cardID);
			publicCard.add(tmp.get(1).cardID);
			this.publicCardList.add(publicCard);

			this.privateCards.removeAll(tmp);
			// handCard = this.privateCards.remove(privateCards.size() - 1);

			pengHand();
		}
		return ret;
	}

	public boolean doAnGang(int cardID) {
		int type = cardID / 100;
		boolean ret = false;
		List<Integer> publicCard = new ArrayList<>();
		int fromPos = posID;
		publicCard.add(OpType.AnGang.value());
		publicCard.add(fromPos);
		publicCard.add(cardID);

		// 搜集牌
		List<MJCard> tmp = new ArrayList<>();
		if (this.handCard.type == type) {
			tmp.add(this.handCard);
		}
		for (int i = 0; i < this.privateCards.size(); i++) {
			if (type == this.privateCards.get(i).type) {
				tmp.add(this.privateCards.get(i));
				if (tmp.size() >= 4) {
					ret = true;
					break;
				}
			}
		}

		if (ret) {
			// 增加亮牌
			publicCard.add(tmp.get(0).cardID);
			publicCard.add(tmp.get(1).cardID);
			publicCard.add(tmp.get(2).cardID);
			publicCard.add(tmp.get(3).cardID);
			this.publicCardList.add(publicCard);

			// 清理手牌
			this.privateCards.removeAll(tmp);

			if (this.handCard.type != type) {
				this.privateCards.add(this.handCard);
				this.sortCards();
			}
			this.handCard = null;
		}

		return ret;
	}

	public boolean doJieGang(int cardID) {
		boolean ret = false;
		List<Integer> publicCard = new ArrayList<>();
		int fromPos = this.set.setCard.getCardByID(cardID).ownnerPos;
		publicCard.add(OpType.JieGang.value());
		publicCard.add(fromPos);
		publicCard.add(cardID);

		// 搜集牌
		int type = cardID / 100;
		List<MJCard> tmp = new ArrayList<>();
		for (int i = 0; i < this.privateCards.size(); i++) {
			if (type == this.privateCards.get(i).type) {
				tmp.add(this.privateCards.get(i));
				if (tmp.size() >= 3) {
					ret = true;
					break;
				}
			}
		}

		if (ret) {
			publicCard.add(tmp.get(0).cardID);
			publicCard.add(cardID);
			publicCard.add(tmp.get(1).cardID);
			publicCard.add(tmp.get(2).cardID);
			this.publicCardList.add(publicCard);

			this.privateCards.removeAll(tmp);
		}
		return ret;
	}

	public boolean doBuGang() {
		if (doBuGang(this.handCard.type, this.handCard.cardID)) {
			return true;
		}
		for (int i = 0, size = privateCards.size(); i < size; i++) {
			if (doBuGang(privateCards.get(i).type, privateCards.get(i).cardID)) {
				return true;
			}
		}
		return false;
	}

	public boolean doBuGang(int type, int cardID) {
		// 搜集碰
		int gangCard = 0;
		List<Integer> prePublicCard = null;
		for (int i = 0; i < this.publicCardList.size(); i++) {
			prePublicCard = publicCardList.get(i);
			if (prePublicCard.get(0) == OpType.Peng.value()) {
				if (prePublicCard.get(2) / 100 == type) {
					gangCard = cardID;
					break;
				}
			}
		}
		if (null == prePublicCard)
			return false;

		// peng -》gang
		if (null != prePublicCard) {
			if (gangCard == cardID) {
				prePublicCard.set(0, OpType.Gang.value());
				prePublicCard.add(cardID);
			} else {
				return false;
			}
		}

		if (this.handCard.cardID == cardID) {
			// 清理手牌
			this.handCard = null;
		} else {
			for (int i = 0, size = privateCards.size(); i < size; i++) {
				if (privateCards.get(i).cardID == cardID) {
					privateCards.remove(i);
					break;
				}
			}
			privateCards.add(handCard);
			this.handCard = null;
		}

		buGangCard = null;
		return true;
	}

	public void recvQiangGang(int Pos, Integer cardID) {
		int type = cardID / 100;
		List<Integer> prePublicCard = null;
		for (int i = 0; i < this.publicCardList.size(); i++) {
			prePublicCard = publicCardList.get(i);
			if (prePublicCard.get(0) == OpType.Gang.value()) {
				if (prePublicCard.get(2) / 100 == type) {
					break;
				}
			}
		}

		// peng <- gang
		if (null != prePublicCard) {
			prePublicCard.set(0, OpType.Peng.value());
			prePublicCard.remove(cardID);
		}

		posOpCard(Pos, OpType.Not, cardID);
	}

	public boolean doHu(HuType type) {
		// 不需要检测了
		this.huType = type;
		this.huCard = handCard.cardID;
		// if (this.LYMJCnt() == 3){
		// this.huType = HuType.SanJinDao;
		// }
		set.huPos = posID;
		return true;
	}

	public boolean doQGHu(int qiangPos, int huCard) {
		// 不需要检测了
		this.huType = HuType.QGH;
		this.qiangGangPos = qiangPos;
		set.beQghPos = qiangPos;
		this.huCard = huCard;
		this.handCard = new MJCard(huCard);
		this.opType = OpType.Not;
		return true;
	}

	/**
	 * 十三幺
	 * @return
	 */
	public void doSSY(int cardId) {
		if (ssyHuType == 1) {
			this.handCard = set.getlSetPosMgr().getHandCard();
			if (null == this.handCard)
				return;
			if (this.handCard.ownnerPos != posID) {
				LYMJSetPos setPos = set.getSetPos(handCard.ownnerPos);
				if (setPos != null) {
					setPos.clearHandCard();
					setPos.posOpCard(setPos.posID, OpType.Not, 0);
				}
			}
		} else if (ssyHuType == 2) {
			int fromPos = this.set.setCard.getCardByID(cardId).ownnerPos;
			getCard(new MJCard(cardId));
			this.set.clearLastOutCard();
			LYMJSetPos setPos = set.getSetPos(fromPos);
			if (null != setPos)
				setPos.posOpCard(fromPos, OpType.Not, 0);

		}
	}

	public void posOpCard(int pos, OpType opType, int cardID) {
		LYMJSet_Pos posInfoOther = getNotify(false);
		LYMJSet_Pos posInfoSelf = getNotify(true);

		set.room.notify2Pos(pos, SLYMJ_PosOpCard.make(set.room.getRoomID(), pos, posInfoSelf, opType, cardID, false));
		for (int i = 0; i < set.room.getPlayerNum(); i++) {
			if (i == pos)
				continue;
			set.room.notify2Pos(i,
					SLYMJ_PosOpCard.make(set.room.getRoomID(), pos, posInfoOther, opType, cardID, false));
		}
	}

	public LYMJSet_Pos getNotify(int pos) {
		boolean isSelf = pos == this.posID;
		return getNotify(isSelf);
	}

	public LYMJSet_Pos getNotify(long pid) {
		boolean isSelf = pid == this.roomPos.pid;
		return getNotify(isSelf);
	}

	public LYMJSet_Pos getNotify(boolean isSelf) {
		if (set.room.isPublic) {
			isSelf = true;
		} 

		LYMJSet_Pos ret = new LYMJSet_Pos();
		ret.posID = this.posID;
		// 是自己
		int length = privateCards.size();
		if (!isSelf) {
			isSelf = this.set.getlSetPosMgr().setAllSSYSee().contains(this.posID) ? true : false;
		}
		for (int i = 0; i < length; i++) {
			if (this.set.room.jinBiYou()) {
				int jinCardID =  privateCards.get(i).cardID;
				int jinCardType = jinCardID / 100;
				if (jinCardType == this.set.setCard.LYMJ) {
					ret.shouCard.add(jinCardID);
					continue;
				}
			}

			ret.shouCard.add(isSelf ? privateCards.get(i).cardID : 0);
		}
		ret.huCard = isSelf ? this.huCardTypes : null; // 可胡牌的 type 和 番数；私人独享
		if (this.handCard != null) {
			if (!isSelf) {
				isSelf = this.set.getlSetPosMgr().setAllSSYSee().size() > 0 ? true : false;
			}
			ret.handCard = isSelf ? this.handCard.cardID : 5000;
		}

		ret.outCard = new ArrayList<>(this.outCardIDs); // 打出的牌，这里不过虑被人接收的
		ret.publicCardList = new ArrayList<>(this.publicCardList); // <type,
																	// fromPos,
																	// recieveCard,
																	// cardID1,card2,..>玩家亮出来的
																	// 吃1、碰2、暗杠3
																	// 明杠4 如果是暗杠
																	// 填0
		return ret;
	}

	public LYMJSet_Pos getNotifyP() {
		LYMJSet_Pos ret = new LYMJSet_Pos();
		ret.posID = this.posID;
		// 是自己
		int length = privateCards.size();
		for (int i = 0; i < length; i++) {
			ret.shouCard.add(privateCards.get(i).cardID);
		}
		ret.huCard = this.huCardTypes; // 可胡牌的 type 和 番数；私人独享
		if (this.handCard != null) {
			ret.handCard = this.handCard.cardID;
		}

		ret.outCard = new ArrayList<>(this.outCardIDs); // 打出的牌，这里不过虑被人接收的
		// ret.publicCardList = new ArrayList<>(this.publicCardList); // <type,
		// fromPos, recieveCard, cardID1,card2,..>玩家亮出来的 吃1、碰2、暗杠3 明杠4 如果是暗杠 填0
		ret.publicCardStrs = this.publicCardList.toString();

		return ret;
	}

	/// ===================================================
	// 检测半自摸的胡牌.
	public boolean checkHu(int cardID) {
		if (getJinNum() > 0)
			return false;
		LYMJHuUtil huUtil = new LYMJHuUtil(this, set.setCard.LYMJ, set.room.getQidui());
		return huUtil.checkHu(cardID / 100, set.room.getQidui());
	}

	// 检测半自摸的抢杠胡。
	public boolean checkQGHu(int cardID) {
		if (getJinNum() > 0)
			return false;
		LYMJHuUtil huUtil = new LYMJHuUtil(this, set.setCard.LYMJ, set.room.getQidui());
		return huUtil.checkHu(cardID / 100, set.room.getQidui());
	}

	// 检查对对胡
	public boolean checkDDHu() {
		if (!isQZM) {
			if (getJinNum() > 0)
				return false;
			LYMJHuUtil huUtil = new LYMJHuUtil(this, set.setCard.LYMJ, true);
			return huUtil.check7Dui(false);
		} else {
			LYMJQZMHuUtil huUtil = new LYMJQZMHuUtil(this, set.setCard.LYMJ, set.setCard.LYMJ2, true);
			return huUtil.check7Dui(false);
		}
	}

	// 检测十三幺。
	public boolean checkSSY(int cardID, int ssyHuType) {
		if (isQZM) {
			LYMJQZMHuUtil huUtilQZM = new LYMJQZMHuUtil(this, set.setCard.LYMJ, set.setCard.LYMJ2, set.room.getQidui());
			if (huUtilQZM.checkShiSanYao(cardID / 100)) {
				this.ssyHuType = ssyHuType;
				return true;
			}
			return false;
		} else {
			LYMJHuUtil huUtil = new LYMJHuUtil(this, set.setCard.LYMJ, set.room.getQidui());
			if (huUtil.checkShiSanYao(cardID / 100)) {
				this.ssyHuType = ssyHuType;
				return true;
			}
			return false;
		}
	}



	/**
	 * 三金倒 半自摸
	 * 
	 * @param cardID
	 * @return
	 */
	public boolean checkSanJinDao() {
		if (this.set.room.jinBiYou())
			return false;
		LYMJHuUtil huUtil = new LYMJHuUtil(this, set.setCard.LYMJ, set.room.getQidui());
		return huUtil.checkSanJinDao(0 / 100);
	}

	/**
	 * 检查几金倒 全自摸
	 * 
	 * @param jin
	 * @return
	 */
	public boolean checkJinDao(int jin) {
		LYMJQZMHuUtil huUtil = new LYMJQZMHuUtil(this, set.setCard.LYMJ, set.setCard.LYMJ2, set.room.getQidui());
		return huUtil.checkJinDao(0, jin);
	}

	/**
	 * 检查全自摸的胡
	 * 
	 * @param jin
	 * @return
	 */
	public boolean checkQZMHu() {
		LYMJQZMHuUtil huUtil = new LYMJQZMHuUtil(this, set.setCard.LYMJ, set.setCard.LYMJ2, set.room.getQidui());
		return huUtil.checkHu(0, set.room.getQidui());
	}

	


	public boolean checkTingList() {
		//如果是有金必有的话,检查手上是否有金。
		//如果有金就检查听牌
		if (huCardTypes.size() > 0) {
			this.tingList.clear();
			return false;
		}
		
		int jinNum = getJinNum();
		if (jinNum > 0) {
			this.tingList.clear();
			return false;
		}
		
		List<Integer> lists = new ArrayList<Integer>();
		lists = tingList(lists, 0);
		if (lists.size() > 0) {
			this.tingList.clear();
			this.tingList.addAll(lists);
			return true;
		}
		this.tingList.clear();
		return false;	
	}
	

	
	
	/**
	 * 听列表
	 * 
	 * @param lists
	 *            列表
	 * @param idx
	 *            下标
	 * @return
	 */
	public List<Integer> tingList(List<Integer> lists, int idx) {
		// 获取所有牌
		List<MJCard> allCards = allCards();
		// 如果牌的下标 == 所有牌 -1
		if (allCards.size() == idx)
			return lists;
		// 获取牌ID
		int cardId = allCards.get(idx).cardID;
		// 移除一张牌
		allCards.remove(idx);
		// 听牌		
		List<Integer> tingList = new ArrayList<Integer>();
		if (set.isQZM) {
			LYMJQZMHuUtil huUtilQZM = new LYMJQZMHuUtil(allCards,null, set.setCard.LYMJ, set.setCard.LYMJ2, set.room.getQidui());
			tingList = huUtilQZM.checkTing();
		} else { // 否则调用半自摸的听牌算法
			LYMJHuUtil huUtil = new LYMJHuUtil(allCards,null, set.setCard.LYMJ, set.room.getQidui());
			tingList = huUtil.checkTing();
		}
		idx++;
		// 判断听牌数
		if (tingList.size() > 0) {
			lists.add(cardId);
			return tingList(lists, idx);
		}
		return tingList(lists, idx);
	}

	
	
	
	/**
	 * 听游金
	 * 
	 * @return
	 */
	public boolean tingYouJin() {

		List<Integer> lists = new ArrayList<Integer>();

		lists = tingYouList(lists, 0);
		List<Integer> jinList = getJinList(lists);
		if (jinList.size() > 0) {
			this.tingYous = jinList;
			return true;
		} else if (lists.size() > 0) {
			if (this.isYouJin) {
				this.tingYous.clear();
				return false;
			}
			
			if (this.set.room.jinBiYou()) {
				int jinNum = getJinNum();
				if (jinNum == 3) {
					this.tingYous.clear();
					return false;
				}
			}
			
			this.tingYous = lists;
			return true;
		}
		return false;
	}

	/**
	 * 获取金列表
	 * 
	 * @param lists
	 * @return
	 */
	public List<Integer> getJinList(List<Integer> lists) {
		List<Integer> jinList = new ArrayList<Integer>();
		for (int i = 0, size = lists.size(); i < size; i++) {
			int cardType = lists.get(i) / 100;
			if (set.setCard.LYMJ == cardType)
				jinList.add(lists.get(i));
		}
		return jinList;
	}

	/**
	 * 听游金列表
	 * 
	 * @param lists
	 *            列表
	 * @param idx
	 *            下标
	 * @return
	 */
	public List<Integer> tingYouList(List<Integer> lists, int idx) {
		// 获取所有牌
		List<MJCard> allCards = allCards();
		// 如果牌的下标 == 所有牌 -1
		if (allCards.size() == idx)
			return lists;
		// 获取牌ID
		int cardId = allCards.get(idx).cardID;
		// 移除一张牌
		allCards.remove(idx);
		// 听牌		
		LYMJHuUtil huUtil = new LYMJHuUtil(allCards,null, set.setCard.LYMJ, set.room.getQidui());
		List<Integer> tingList = huUtil.checkTing();
		idx++;
		// 判断听牌数
		if (tingList.size() >= 34) {
			lists.add(cardId);
			return tingYouList(lists, idx);
		}
		return tingYouList(lists, idx);
	}

	
	/**
	 * 检测单游 半自摸
	 * 
	 * @return
	 */
	public boolean checkYoujin1() {
		LYMJHuUtil huUtil = new LYMJHuUtil(this, set.setCard.LYMJ, set.room.getQidui());

		if (huCardTypes.size() >= 34 || checkTwoCard()) {
			if (!huUtil.checkHu(0))
				return false;
			if (Config.DE_DEBUG())
				System.out.println("检测单游,成功");
			


			if (this.set.room.jinBiYou()) {
				int jinNum = getJinNum();
				if (jinNum == 3) {
					return false;
				} else if (jinNum > 0) {
					return true;
				}
			} else {
				return isJinCard();
			}
		}
		return false;
	}

	/**
	 * 检查两张牌游金 半自摸
	 * 
	 * @return
	 */
	public boolean checkTwoCard() {
		if (privateCards.size() > 2)
			return false;
		for (int i = 0, size = privateCards.size(); i < size; i++) {
			if (privateCards.get(i).type == set.setCard.LYMJ) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 检测双游 半自摸
	 * 
	 * @param cardID
	 * @return
	 */
	public boolean checkYouJin2() {
		
		List<Integer> youjin2List = outCardIDs;
		if ( huCardTypes.size() >= 34 || checkTwoCard()) {
			LYMJHuUtil huUtil = new LYMJHuUtil(this.privateCards,this.handCard,set.setCard.LYMJ, set.room.getQidui());
			if (!huUtil.checkHu(0)) {
				return false;
			}
			if (youjin2List.size() > 0) {
				if (isYouJin2(youjin2List)) {
					if (this.set.room.jinBiYou()) {
						int jinNum = getJinNum();
						if (jinNum > 0) {
							this.isYouJin = true;
							return this.isYouJin;
						}
					} else {
						this.isYouJin = isJinCard();
						return this.isYouJin;
					}					
				}
			}

		}
		return false;
	}

	/**
	 * 判断双游 半自摸
	 * 
	 * @param i
	 * @return
	 */
	public boolean isYouJin2(List<Integer> youjin2List) {
		if (outCardIDInt != outCardIDtem)
			return false;
		List<Integer> outCardList = new ArrayList<Integer>(youjin2List);
		List<Integer> integers = new ArrayList<Integer>();
		for (int j = 0; j < outCardList.size(); j++) {
			if ((outCardList.get(j) / 100) >= LYMJSetCard.HUA) {
				integers.add(outCardList.get(j));
			}
		}
		outCardList.removeAll(integers);

		if (outCardList.size() <= 0)
			return false;

		int index = outCardList.size() - 1;
		if ((outCardList.get(index) / 100) == set.setCard.LYMJ) {
			if (Config.DE_DEBUG())
				System.out.println("检查双游,成功");
			return true;
		}
		return false;
	}

	/**
	 * 检测三游 半自摸
	 * 
	 * @param cardID
	 * @return
	 */
	public boolean checkYouJin3() {
		List<Integer> youjin3List = outCardIDs;
		if (huCardTypes.size() >= 34 || checkTwoCard()) {
			LYMJHuUtil huUtil = new LYMJHuUtil(this.privateCards,this.handCard,set.setCard.LYMJ, set.room.getQidui());
			if (!huUtil.checkHu(0)) {
				return false;
			}

			if (youjin3List.size() < 2)
				return false;
			int isYouJin3 = isYouJin3(youjin3List);
			if (isYouJin3 == 2) {
				if (Config.DE_DEBUG())
					System.out.println("检测三游,成功");
				this.isYouJin = isJinCard();
				return this.isYouJin;
			}
		}
		return false;

	}

	/**
	 * 判断三游 半自摸
	 * 
	 * @param i
	 * @return
	 */
	public int isYouJin3(List<Integer> youjin3List) {
		int count = 0;
		List<Integer> outCardList = new ArrayList<Integer>(youjin3List);
		List<Integer> integers = new ArrayList<Integer>();
		for (int j = 0; j < outCardList.size(); j++) {
			if ((outCardList.get(j) / 100) >= LYMJSetCard.HUA) {
				integers.add(outCardList.get(j));
			}
		}
		outCardList.removeAll(integers);
		
		if (outCardList.size() < 2)
			return 0;
		
		if (outCardList.size() == 2) {
			for (Integer ints: outCardList) {
				if ((ints / 100) == set.setCard.LYMJ) {
					count++;
				}
			}
			return count;
		}
		
		
		
		int index = outCardList.size() - 1;
		int to = index - 2;
		if (to < 0) {
			return 0;
		}
		for (int i = index; i > to; i--) {
			if ((outCardList.get(i) / 100) == set.setCard.LYMJ) {
				count++;
			}
		}
		return count;
	}


	/**
	 * 检查手上的牌是否有金
	 * @return
	 */
	public boolean isJinCard() {
		List<MJCard> allMJCard = new ArrayList<MJCard>(this.privateCards);
		if (null != this.handCard)
			allMJCard.add(this.handCard);
		
		for (MJCard mCard : allMJCard) {
			if (mCard.type == set.setCard.LYMJ)
				return true;
		}
		return false;
	}
	
	
	/**
	 * 检查手上金的数量
	 * @return
	 */
	public int getJinNum() {
		int jinNum = 0;
		if (!this.set.room.jinBiYou())
			return jinNum;
		List<MJCard> allMJCard = new ArrayList<MJCard>(this.privateCards);
		if (null != this.handCard)
			allMJCard.add(this.handCard);
		
		for (MJCard mCard : allMJCard) {
			if (mCard.type == set.setCard.LYMJ)
				jinNum++;
		}
		return jinNum;
	}
	
	
	
	/**
	 * 抢金
	 * 
	 * @return
	 */
	public boolean qiangJin() {
		// 如果是全自摸，使用全自摸的抢金算法
		if (isQZM) {
			return qiangJinQZM();
		} else {// 否就使用半自摸的抢金算法
			if (this.getJinNum() > 0)
				return false;
			return qiangJinBZM();
		}
	}

	/**
	 * 全自摸抢金
	 * 
	 * @return
	 */
	public boolean qiangJinQZM() {
		LYMJQZMHuUtil huUtil = null;
		if (set.dPos == posID) {
			List<MJCard> mjCards = new ArrayList<MJCard>();
			for (int i = 0; i < 14; i++) {
				mjCards.addAll(privateCards);
				mjCards.add(handCard);
				if (mjCards.size() == 14)
					mjCards.remove(i);
				huUtil = new LYMJQZMHuUtil(mjCards, null, set.setCard.LYMJ, set.setCard.LYMJ2, set.room.getQidui());
				if (huUtil.checkTing().size() > 0 && huUtil.check2Jin()) {
					qiangJinCards = mjCards;
					return true;
				} else {
					mjCards.clear();
				}
			}

		} else {
			huUtil = new LYMJQZMHuUtil(privateCards, handCard, set.setCard.LYMJ, set.setCard.LYMJ2, set.room.getQidui());
			if (huUtil.checkTing().size() > 0 && huUtil.check2Jin()) {
				qiangJinCards = this.privateCards;
				return true;
			}
		}

		return false;
	}

	/**
	 * 半自摸抢金
	 * 
	 * @return
	 */
	public boolean qiangJinBZM() {
		LYMJHuUtil huUtil = null;
		if (set.dPos == posID) {
			if (this.handCard == null)
				return false;
			List<MJCard> mjCards = new ArrayList<MJCard>();
			for (int i = 0; i < 14; i++) {
				mjCards.addAll(this.privateCards);
				mjCards.add(this.handCard);
				if (mjCards.size() == 14)
					mjCards.remove(i);
				huUtil = new LYMJHuUtil(mjCards, null, set.setCard.LYMJ, set.room.getQidui());
				if (huUtil.checkTing().size() > 0 && huUtil.check2Jin()) {
					qiangJinCards = mjCards;
					return true;
				} else {
					mjCards.clear();
				}
			}

		} else {
			huUtil = new LYMJHuUtil(this.privateCards, null, set.setCard.LYMJ, set.room.getQidui());
			List<Integer> checkTing = huUtil.checkTing();
			if (checkTing.size() > 0 && huUtil.check2Jin()) {
				qiangJinCards = this.privateCards;
				return true;
			}
		}

		return false;
	}

	/**
	 * 检查听十三幺
	 * @return
	 */
	public boolean checkTingSSY () {
		calcHuFanTTT();
		if (getSsySeeState() == SSYSeeState.Allow)
			return true;
		return false;
	}
	
	// 暗杠 可能没有手牌
	public boolean checkAnGang() {
		int type = handCard != null ? handCard.type : 0;
		Hashtable<Integer, Integer> typeCnt = new Hashtable<>();
		typeCnt.put(type, 1);
		boolean ret = false;
		for (int i = 0; i < this.privateCards.size(); i++) {
			int curType = this.privateCards.get(i).type;
			int curCnt = typeCnt.getOrDefault(curType, 0) + 1;
			typeCnt.put(curType, curCnt);
			if (curCnt >= 4 && curCnt < LYMJSetCard.HUA) {
				ret = true;
				break;
			}
		}
		return ret;
	}

	public boolean checkBuGang() {
		if (checkBuGang(this.handCard.type, this.handCard.cardID))
			return true;
		for (int i = 0, size = privateCards.size(); i < size; i++) {
			if (checkBuGang(privateCards.get(i).type, privateCards.get(i).cardID)) {
				return true;
			}
		}
		return false;
	}

	// 补杠
	public boolean checkBuGang(int type, int cardID) {
		// int type = this.handCard.type;
		List<Integer> prePublicCard = null;
		for (int i = 0; i < this.publicCardList.size(); i++) {
			prePublicCard = publicCardList.get(i);
			if (prePublicCard.get(0) == OpType.Peng.value()) {
				if (prePublicCard.get(2) / 100 == type) {
					buGangCard = new MJCard(cardID);
					return true;
				}
			}
		}
		return false;
	}

	// 接杠 没有手牌
	public boolean checkJieGang(int cardID) {
		int type = cardID / 100;
		if (type == set.setCard.LYMJ)
			return false;
		int sameCnt = 0;
		for (int i = 0; i < this.privateCards.size(); i++) {
			if (type == this.privateCards.get(i).type) {
				sameCnt += 1;
			}
		}
		return sameCnt >= 3;
	}

	// 接牌
	public boolean checkPeng(int cardID) {
		int type = cardID / 100;
		if (type == set.setCard.LYMJ)
			return false;
		int sameCnt = 0;
		for (int i = 0; i < this.privateCards.size(); i++) {
			if (type == this.privateCards.get(i).type) {
				sameCnt += 1;
			}
		}
		return sameCnt >= 2;
	}

	// 接牌
	public boolean checkQiangGangHu(int cardID) {
		return checkQGHu(cardID);
	}

	// 结算杠牌积分
	public void calcGangPoint() {
		// <type, fromPos, recieveCard, cardID1,card2,..>玩家亮出来的 吃1、碰2、暗杠3 明杠4
		// 如果是暗杠 填0
		// T 庄家，F 闲家
		boolean isZhuangjia = false;
		// 先判断该玩家是庄家还是闲家
		if (set.dPos == posID)
			isZhuangjia = true;

		for (List<Integer> publicCards : this.publicCardList) {
			int type = publicCards.get(0);
			int fromPos = publicCards.get(1);
			// B类明杠，放杠出3分，接杠的3分
			if (type == OpType.JieGang.value()) {
				int point = 0;
				if (set.dPos == posID) {
					this.jieGangPoint += 6;
					set.posDict.get(fromPos).jieGangPoint -= 6;
					set.posDict.get(fromPos).dianGangPoint -=6;
					point = 6;
				} else {
					if (set.dPos == fromPos) {
						this.jieGangPoint += 6;
						set.posDict.get(fromPos).jieGangPoint -= 6;
						set.posDict.get(fromPos).dianGangPoint -=6;
						point = 6;
					} else {
						this.jieGangPoint += 4;
						set.posDict.get(fromPos).jieGangPoint -= 4;
						set.posDict.get(fromPos).dianGangPoint -=4;
						point = 4;
					}
				}
				lymjPosPoint.setJieGangPoint(point);

			}
			// 暗杠，其他3人1人出2分，A玩家的6分。
			else if (type == OpType.AnGang.value()) {
				if (isQZM) {
					gangPai(isZhuangjia, 8, 4);
				} else {
					gangPai(isZhuangjia, 4, 2);
				}

			}
			// A类明杠 ，其他3人1人出1分，A玩家得3分。
			else if (type == OpType.Gang.value()) {
				gangPai(isZhuangjia, 2, 1);
			}
		}
	}

	/**
	 * 杠牌
	 * 
	 * @param isZhuangjia
	 * @param zPoint
	 *            庄
	 * @param xPoint
	 *            闲
	 * @param xzPoint
	 *            闲赢中庄输的分
	 */
	public void gangPai(boolean isZhuangjia, int zPoint, int xPoint) {
		int playerNum = set.room.getPlayerNum();
		LYMJSetPos lPos = null;
		
		if (set.dPos == this.posID) {
			for (int i = 0; i < playerNum;i++) {
				lPos = set.posDict.get(i);
				if (null == lPos)
					continue;
				if (lPos.posID == this.posID) {
				int zjPoint = zPoint * (playerNum - 1);
				this.gangPoint += zjPoint;
				lymjPosPoint.setGangPoint(zjPoint);
				} else {
					set.posDict.get(i).gangPoint -= zPoint;
				}
			}
		} else {
			for (int index = 1; index < playerNum; index++) {
				int posD = (posID + index) % playerNum;
				lPos = set.posDict.get(posD);
				if (set.dPos == lPos.posID) {
					this.gangPoint += zPoint;
					lymjPosPoint.setGangPoint(zPoint);
					set.posDict.get(posD).gangPoint -= zPoint;
				} else {
					this.gangPoint += xPoint;
					lymjPosPoint.setGangPoint(xPoint);
					set.posDict.get(posD).gangPoint -= xPoint;
				}
			}
		}
		
	}

	/**
	 * 补花的积分结算
	 */
	public void buHuaPoint() {
		boolean isZhuangjia = false;
		// 先判断该玩家是庄家还是闲家
		if (set.dPos == posID)
			isZhuangjia = true;

		int count = 0;
		for (int i = 0; i < outCardIDs.size(); i++) {
			int isHua = outCardIDs.get(i) / 100;
			if (isHua >= 51) {
				this.huaList.add(outCardIDs.get(i));
				count++;
			}
		}
		huaSize = count;
		int huaCount = count - 4;
		if (huaCount == 0) {
			huaPaiPoint(isZhuangjia, 2, 1);
		} else if (huaCount > 0) {
			for (int i = 0; i <= huaCount; i++) {
				huaPaiPoint(isZhuangjia, 2,1);
			}
		}
	}

	/**
	 * 花牌的积分计算
	 * 
	 * @param isZhuangjia
	 * @param zPoint
	 *            庄
	 * @param xPoint
	 *            闲
	 * @param xzPoint
	 *            闲赢中庄输的分
	 */
	public void huaPaiPoint(boolean isZhuangjia, int zPoint, int xPoint) {
		int playerNum = set.room.getPlayerNum();
		LYMJSetPos lPos = null;
		if (set.dPos == this.posID) {
			for (int i = 0; i < playerNum;i++) {
				lPos = set.posDict.get(i);
				if (null == lPos)
					continue;
				if (lPos.posID == this.posID) {
				int zjPoint = zPoint * (playerNum - 1);
				this.huaPoint += zjPoint;
				lymjPosPoint.setHuaGangPoint(zjPoint);
				} else {
					set.posDict.get(i).huaPoint -= zPoint;
				}
			}
		} else {
			for (int index = 1; index < playerNum; index++) {
				int posD = (posID + index) % playerNum;
				lPos = set.posDict.get(posD);
				if (set.dPos == lPos.posID) {
					this.huaPoint += zPoint;
					lymjPosPoint.setHuaGangPoint(zPoint);
					set.posDict.get(posD).huaPoint -= zPoint;
				} else {
					this.huaPoint += xPoint;
					lymjPosPoint.setHuaGangPoint(xPoint);
					set.posDict.get(posD).huaPoint -= xPoint;
				}
			}
		}
		
		
	}

	/**
	 * 胡牌的积分计算
	 * 
	 * @param isZhuangjia
	 * @param zPoint
	 *            庄
	 * @param xPoint
	 *            闲
	 * @param xzPoint
	 *            闲赢中庄输的分
	 */
	public void huPai(boolean isZhuangjia, int zPoint, int xPoint) {	
		int playerNum = set.room.getPlayerNum();
		LYMJSetPos lPos = null;	
		if (set.dPos == this.posID) {
			for (int i = 0; i < playerNum;i++) {
				lPos = set.posDict.get(i);
				if (null == lPos)
					continue;
				if (lPos.posID == this.posID) {
					int zjPoint = zPoint * (playerNum - 1);
					this.huPoint += zjPoint;
				} else {
					set.posDict.get(i).huPoint -= zPoint;
				}
			}
		} else {
			for (int index = 1; index < playerNum; index++) {
				int posD = (posID + index) % playerNum;
				lPos = set.posDict.get(posD);
				if (set.dPos == lPos.posID) {
					this.huPoint += zPoint;
					set.posDict.get(posD).huPoint -= zPoint;
				} else {
					this.huPoint += xPoint;
					set.posDict.get(posD).huPoint -= xPoint;
				}
			}
		}
		

	}

	// 结算胡牌得分
	public void calcHuPoint() {
		if (huType == HuType.NotHu) {
			return;
		}
		// T 庄家，F 闲家
		boolean isZhuangjia = false;
		// 先判断该玩家是庄家还是闲家
		if (set.dPos == posID)
			isZhuangjia = true;

		if (huType == HuType.ZiMo) {// 自摸
			huPai(isZhuangjia, 4, 2);
		} else if (huType == HuType.QGH) { // 抢杠胡
			if (isZhuangjia) {
				huPoint += 12;
				set.posDict.get(qiangGangPos).huPoint -= 12;
			} else {
				if (qiangGangPos == set.dPos) {
					huPoint += 12;
					set.posDict.get(qiangGangPos).huPoint -= 12;
				} else {
					huPoint += 6;
					set.posDict.get(qiangGangPos).huPoint -= 6;
				}
			}
		} else if (huType == HuType.SanJinDao) {// 三金倒
			int zPoint = 2 * multiple;
			int xPoint = 1 * multiple;
			huPai(isZhuangjia, zPoint, xPoint);
		} else if (huType == HuType.DanYou) {// 单游
			int zPoint = 2 * multiple;
			int xPoint = 1 * multiple;
			huPai(isZhuangjia, zPoint, xPoint);
		} else if (huType == HuType.ShuangYou) {// 双游
			int zPoint = 4 * multiple;
			int xPoint = 2 * multiple;
			huPai(isZhuangjia, zPoint, xPoint);
		} else if (huType == HuType.SanYou) {// 三游
			int zPoint = 8 * multiple;
			int xPoint = 4 * multiple;
			huPai(isZhuangjia, zPoint, xPoint);
		} else if (huType == HuType.QiangJin) {// 抢金
			int zPoint = 2 * multiple;
			int xPoint = 1 * multiple;
			huPai(isZhuangjia, zPoint, xPoint);
		} else if (huType == HuType.SiJinDao) {// 四金倒
			int zPoint = 2 * multiple;
			int xPoint = 1 * multiple;
			huPai(isZhuangjia, zPoint, xPoint);
		} else if (huType == HuType.WuJinDao) {// 五金倒
			int zPoint = 4 * multiple;
			int xPoint = 2 * multiple;
			huPai(isZhuangjia, zPoint, xPoint);
		} else if (huType == HuType.LiuJinDao) {// 六金倒
			int zPoint = 8 * multiple;
			int xPoint = 4 * multiple;
			huPai(isZhuangjia, zPoint, xPoint);
		} else if (huType == HuType.ShiSanYao) {
			if (ssyHuType == 1) {			
				int zPoint = 2 * multiple;
				int xPoint = 1 * multiple;
				huPai(isZhuangjia, zPoint, xPoint);
				
			} else if (ssyHuType == 2) {				
				int zPoint = 4 * multiple;
				int xPoint = 2 * multiple;
				huPai(isZhuangjia, zPoint, xPoint);
				
			} else if (ssyHuType == 3) {				
				int zPoint = 8 * multiple;
				int xPoint = 4 * multiple;
				huPai(isZhuangjia, zPoint, xPoint);
			}
		} else if (huType == HuType.DDHu) {
			huPai(isZhuangjia, 4, 2);
		}
	}
	
	
	public void calcPoint () {
		if (this.set.room.isFanBei()) {	
			// 每个位置计算杠的分
			calcGangPoint();
			// 计算胡积分 = 胡牌基础分+中码分
			calcHuPoint();
			//每个位置补花的计算分
			buHuaPoint();
		} else {
			if (null == this.lCalcPosEnd) {
				this.lCalcPosEnd = new LYMJCalcPosEnd(this);
			}
			this.lCalcPosEnd.calcPoint();
		}

	}
	

	public LYMJRoom_PosEnd calcPosEnd() {
		LYMJRoom_PosEnd ret = new LYMJRoom_PosEnd();

		ret.pos = posID; // 位置
		ret.huType = this.huType; // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡

		setEndPoint(this.jieGangPoint+ this.gangPoint + this.huPoint + this.huaPoint + this.bingPoint);
		goldEnd(true);
		ret.point = getEndPoint(); // 本局积分变更
		ret.gangPoint = lymjPosPoint.getGangPoint();
		ret.jieGangPoint = lymjPosPoint.getJieGangPoint();
		ret.huaGangPoint = lymjPosPoint.getHuaGangPoint();
		ret.huPoint = this.huPoint;
		ret.fenBingPoint = this.bingPoint;
		ret.dianGangPoint = this.dianGangPoint;
		for (MJCard card : this.privateCards)
			ret.shouCard.add(card.cardID); // 手牌，公开， 如果个数是3n+2,则独立显示手牌
		ret.handCard = this.handCard == null ? 0 : this.handCard.cardID;
		ret.publicCardList = this.publicCardList;
		ret.flashCnt = this.flashPoint;
		ret.huaList = this.huaList;
		roomPos.point += ret.point; // 更新本场积分
//		roomPos.flashCnt += flashPoint;
		if (this.huType != HuType.NotHu)
			roomPos.huCnt += 1;

		calcResults();
		return ret;
	}

//	@SuppressWarnings("unchecked")
//	public void Results() {
//		LYMJResults lResults = (LYMJResults) roomPos.getResults();
//		if (null == lResults)
//			lResults = new LYMJResults();
//		if (this.huType != HuType.NotHu) {
//			lResults.setHuCnt(roomPos.huCnt);
//			lResults.getHuTypes().add(this.huType);
//		}
//		lResults.setPoint(roomPos.point);
//		lResults.setFenBing(lResults.getFenBing() + this.bingPoint);
//		lResults.setGang(lResults.getGang() + lymjPosPoint.getGangPoint());
//		lResults.setJieGangPoint(lResults.getJieGangPoint() + lymjPosPoint.getJieGangPoint());
//		lResults.setHu(lResults.getHu() + this.huPoint);
//		lResults.setHua(lResults.getHua() + this.huaSize);
//		lResults.setHuaGang(lResults.getHuaGang() + lymjPosPoint.getHuaGangPoint());
//		lResults.setDianGangPoint(this.dianGangPoint);
//		lResults.setPid(roomPos.pid);
//		lResults.setPosId(posID);
//		roomPos.setResults(lResults);
//	}
//
	
	
	@SuppressWarnings("unchecked")
	public void calcResults() {
		BaseMJResults lResults = (BaseMJResults) this.roomPos.getResults();
		if (null == lResults)
			lResults = new BaseMJResults();
		
		if (!(HuType.NotHu.equals(this.huType) || HuType.DianPao.equals(this.huType))) {
			lResults.setHuCnt(roomPos.huCnt);
			lResults.addHuTypes(this.huType);
		}
		lResults.setPoint(roomPos.point);
		lResults.addDianPaoPoint(this.huType);
		lResults.setPid(roomPos.pid);
		lResults.setPosId(posID);
		roomPos.setResults(lResults);
	}

	
	

	/**
	 * 练习场结算
	 */
	private void goldEnd(boolean isGold) {
		if (set.room.getPrizeType() == PrizeType.Gold) {
			setEndPoint(set.room.getBaseMark() * getEndPoint());
			if (isGold) {
				RoomPosDelegateAbstract<?> pos = set.room.getPosMgr().getPos(posID);
				if (null == pos)
					return;
				if (pos.pid < RobotMgr.getInstance().limitID) {
					// TODO 机器人结算
					RobotMgr.getInstance().freeRobot((int) pos.pid);
				} else {
					Player player = PlayerMgr.getInstance().getPlayer(pos.pid);
					player.getFeature(PlayerCurrency.class).goldRoomEnd(getEndPoint(), set.room.getBaseMark(),
							ItemFlow.CreateRoom_LYMJ, GameType.LYMJ.value());
				}

			}
		}
	}

	/**
	 * 碰后-将手牌中的最后一张放进handCard中
	 */
	public void pengHand() {
		List<MJCard> shouCards = privateCards;
		if (shouCards.size() > 0) {
			int index = shouCards.size() - 1;
			handCard = privateCards.get(index);
			privateCards.remove(index);
		}
	}

	//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	////////////////////////////////////////////////////// 机器AI处理////////////////////////////////////////////////////
	/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	private NormalWinType winType = NormalWinType.get();
	private PlayerTiles selfInfo = new PlayerTiles();
	private Collection<Tile> candidates = Tile.all();
	
	public int getAnGangCid()
	{
		int cid =0 ;
		for(int i = 0;i < this.privateCards.size();i ++)
		{
			int cnt = 0;
//			int cardid = this.privateCards.get(i).cardID;
			for(int j = 0;j<this.privateCards.size();j++)
			{
				if(this.privateCards.get(i).cardID/100 == this.privateCards.get(j).cardID/100)
				{
					cnt++;
					if(cnt==4)
					{
						return this.privateCards.get(i).cardID;
					}
				}
			}
		}
		
		if(0==cid)
		{
			int cnt = 0 ;
			int type = this.handCard.cardID/100;
			for(int i = 0;i < this.privateCards.size();i ++)
			{
				if(this.privateCards.get(i).cardID/100 == type)
				{
					cnt++;
					if(cnt==3)
					{
						return this.privateCards.get(i).cardID;
					}
				}
			}
		}
		return cid;
	}

	public int getAutoCard() {
		selfInfo.getAliveTiles().clear();
		this.privateCards.forEach(mj -> {
			if (mj.type != set.setCard.LYMJ) {// 屏蔽金牌
				addcard(mj);
			}
		});
		// TODO handcard
		if (this.handCard !=null && this.handCard.type != set.setCard.LYMJ) {
			addcard(this.handCard);
		}
		List<Tile> lst = winType.getDiscardCandidates(selfInfo.getAliveTiles(), candidates);
		int tmp = 0;
		if (lst.size() <= 0) {
			if (this.privateCards.size() > 0) {
				MJCard mjCard = this.privateCards.get(this.privateCards.size() - 1);
				if (null != mjCard) {
					tmp = mjCard.cardID;
				}
			}
		}else {
			tmp = lst.get(0).cardId();
		}

		//白板处理
		if(tmp/100 == set.setCard.LYMJ)
		{
			int index = tmp% 10;
			tmp = 4700 + index;
		}

		return tmp;
	}

	private void addcard(MJCard mj) {
		int type = mj.cardID / 1000;
		int no = mj.type % 10;
		int index = mj.cardID % 10;
		// 白板处理
		if (47 == mj.type) {
			type = set.setCard.LYMJ_Card / 1000;
			no = set.setCard.LYMJ % 10;
		}

		if (type <= 3) {
			selfInfo.getAliveTiles()
					.add(Tile.of(TileType.of(TileSuit.ofNumber2(type), NumberRank.ofNumber(no)), index - 1));
		} else if (type > 3) {
			selfInfo.getAliveTiles()
					.add(Tile.of(TileType.of(TileSuit.ofNumber2(type), ZiRank.ofNumber(no)), index - 1));
		}
	}

	public List<Integer> getTingList() {
		return tingList;
	}
	
	
	public static void main (String args[]) {
		
		int huaCount = 7 - 4;
		if (huaCount == 0) {
//			huaPaiPoint(isZhuangjia, 6, 4, 2);
		} else if (huaCount > 0) {
			for (int i = 0; i <= huaCount; i++) {
//				huaPaiPoint(isZhuangjia, 6, 4, 2);
				System.out.println("11");
			}
		}
	}
	
}
