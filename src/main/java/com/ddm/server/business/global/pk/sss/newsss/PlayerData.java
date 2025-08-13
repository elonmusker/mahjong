package com.ddm.server.business.global.pk.sss.newsss;

import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.sss.CSSS_PlayerRanked;
import com.ddm.common.proto.c2s.cclass.sss.SSSSet_Pos;
import com.ddm.common.proto.c2s.cclass.sss.entity.PlayerCardType;
import com.ddm.common.proto.c2s.cclass.sss.entity.PlayerResult;
import com.ddm.common.proto.c2s.cclass.sss.newsss.CardRankEnum;
import com.ddm.common.proto.c2s.cclass.sss.newsss.CardSuitEnum;
import com.ddm.common.proto.c2s.cclass.sss.newsss.PockerCard;
import com.ddm.common.proto.c2s.cclass.sss.newsss.RankingEnum;
import com.ddm.common.proto.c2s.iclass.sss.CSSS_Ranked;
import com.ddm.server.business.global.pk.sss.newsss.ranking.RankingFacade;
import com.ddm.server.business.global.pk.sss.newsss.ranking.SShunZiRankingImpl_T;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlayerData {
	public PlayerDun allCards;
	public PlayerDun first;
	public PlayerDun second;
	public PlayerDun third;
	private long roomID;
	public long pid;
	public int posIdx;
	private boolean isSpecial = false;
	private int specialTypt = -1;// 特殊牌型
	private int shuicnt = 0;// 三墩总水
	private boolean isReadyPlayer = false;
	private boolean isXiPai = false;
	public PlayerData(long roomid, long pid, int pos) {
		this.roomID = roomid;
		this.pid = pid;
		this.posIdx = pos;
	}

	public void setSpecial(int type) {
		this.specialTypt = type;
		this.isSpecial = true;
	}

	public boolean getSpecial() {
		return this.isSpecial;
	}

	public int getSpecialType() {
		return this.specialTypt;
	}

	public int getShui() {
		return this.shuicnt;
	}

	
	
	public boolean isXiPai() {
		return isXiPai;
	}

	public void setXiPai(boolean isXiPai) {
		this.isXiPai = isXiPai;
	}

	/**
	 * 
	 * @return F 出现null 错误
	 */
	public boolean checkDun () {
		if (this.isSpecial)
			return true;
		if (null == this.first || null == this.second || null == this.third) {
//			CommLog.error("null == this.first || null == this.second || null == this.third pid：{},roomID：{},specialTypt：{}",this.pid,this.roomID,this.specialTypt);
			return false;
		} else if (this.first.getCardSize() <= 0 || this.second.getCardSize() <= 0 || this.third.getCardSize() <= 0) {
//			CommLog.error("this.first.getCardSize() <= 0 || this.second.getCardSize() <= 0 || this.third.getCardSize() <= 0 pid：{},roomID：{},specialTypt：{}",this.pid,this.roomID,this.specialTypt);
			return false;
		} else if (this.pid <= 0L) {
//			CommLog.error("this.pid <= 0L pid：{},roomID：{},specialTypt：{}",this.pid,this.roomID,this.specialTypt);
			return false;
		} else if (!this.isReadyPlayer) {
//			CommLog.error("!this.isReadyPlayer pid：{},roomID：{},specialTypt：{}",this.pid,this.roomID,this.specialTypt);
			return false;
		}
		return true;
	}
	
	
	// 设置玩家手牌
	public void setPlayerCards(List<PockerCard> cards) {
		this.allCards = new PlayerDun();
		this.allCards.addData(cards);
		RankingFacade.getInstance().resolve(this.allCards);
		if (this.allCards.getRankingResult().getRankingEnum().getPriority() > 80) {
			// 检测到特殊牌 TODO特殊牌型排序 可以删除掉，让客户端自己算，三顺子排序bug 
			int spetype = this.allCards.getRankingResult().getRankingEnum().getPriority();
			setSpecial(spetype);
			if (this.allCards.getRankingResult().getRankingEnum() == RankingEnum.SShunZi || this.allCards.getRankingResult().getRankingEnum() == RankingEnum.STongHuaShun) {
				int guicnt = this.allCards.getGuiCount();
				ArrayList<CardRankEnum> cardsnew = this.allCards.getRanks();
				ArrayList<ArrayList<CardRankEnum>> rets = new ArrayList<ArrayList<CardRankEnum>>();
				SShunZiRankingImpl_T aaa = new SShunZiRankingImpl_T();
				if (this.allCards.getCardSize() == 13) {
					if (guicnt == 0) {
						rets.addAll(aaa.check(cardsnew, 5, 5, 3));
					} else if (guicnt == 1) {
						rets.addAll(aaa.check(cardsnew, 5, 4, 3));
						if (rets.size() == 0) {
							rets.addAll(aaa.check(cardsnew, 5, 5, 2));
						}

					} else if (guicnt == 2) {
						rets.addAll(aaa.check(cardsnew, 5, 5, 1));
						if (rets.size() == 0) {
							rets.addAll(aaa.check(cardsnew, 5, 4, 2));
						}
						if (rets.size() == 0) {
							rets.addAll(aaa.check(cardsnew, 5, 3, 3));
						}
						if (rets.size() == 0) {
							rets.addAll(aaa.check(cardsnew, 4, 4, 3));
						}
					}
				}

				Map<Integer, List<PockerCard>> rankMap = new HashMap<Integer, List<PockerCard>>();
				List<PockerCard> guilist = new ArrayList<PockerCard>();
				for (PockerCard PockerCard : cards) {
					if (PockerCard.getSuit() != CardSuitEnum.GUI) {
						Integer number = new Integer(PockerCard.getRank().getNumber());
						if (!rankMap.containsKey(number)) {
							List<PockerCard> tmp = new ArrayList<PockerCard>();
							tmp.add(PockerCard);
							rankMap.put(number, tmp);
						} else {
							rankMap.get(number).add(PockerCard);
						}
					} else {
						guilist.add(PockerCard);
					}
				}

				if (rets.size() == 3) {
					PlayerDun dun1 = new PlayerDun();
					for (int i = 0; i < rets.get(2).size(); i++) {
						int num = rets.get(2).get(i).getNumber();
						PockerCard card = rankMap.get(num).remove(0);
						dun1.addCard(card);
					}
					this.first = dun1;
					PlayerDun dun2 = new PlayerDun();
					for (int i = 0; i < rets.get(1).size(); i++) {
						int num = rets.get(1).get(i).getNumber();
						PockerCard card = rankMap.get(num).remove(0);
						dun2.addCard(card);
					}
					this.second = dun2;
					PlayerDun dun3 = new PlayerDun();
					for (int i = 0; i < rets.get(0).size(); i++) {
						int num = rets.get(0).get(i).getNumber();
						PockerCard card = rankMap.get(num).remove(0);
						dun3.addCard(card);
					}
					this.third = dun3;
				}

				// 鬼牌处理
				if (this.first.getCardSize() < 3 && guilist.size() > 0) {
					if (this.first.getCardSize() == 1 && guilist.size() == 2) {
						this.first.addCard(guilist.remove(0));
						this.first.addCard(guilist.remove(0));
					} else {
						this.first.addCard(guilist.remove(0));
					}

				}
				if (this.second.getCardSize() < 5 && guilist.size() > 0) {
					if (this.second.getCardSize() == 3 && guilist.size() == 2) {
						this.second.addCard(guilist.remove(0));
						this.second.addCard(guilist.remove(0));
					} else {
						this.second.addCard(guilist.remove(0));
					}

				}
				if (this.third.getCardSize() < 5 && guilist.size() > 0) {
					if (this.second.getCardSize() == 3 && guilist.size() == 2) {
						this.third.addCard(guilist.remove(0));
						this.third.addCard(guilist.remove(0));
					} else {
						this.third.addCard(guilist.remove(0));
					}
				}

				if (this.second.compareTo(this.third) == -1) {
					PlayerDun dun = this.second;
					this.second = this.third;
					this.third = dun;
				}

			}else {
				List<PockerCard> firstCard = this.allCards.getCards().subList(0, 3);
				this.first = new PlayerDun().addData(firstCard);
				List<PockerCard> secondCard = this.allCards.getCards().subList(3, 8);
				this.second = new PlayerDun().addData(secondCard);
				List<PockerCard> thirdCard = this.allCards.getCards().subList(8, 13);
				this.third = new PlayerDun().addData(thirdCard);
			}
		}
	}

	// 设置玩家墩牌
	public boolean setCards(CSSS_PlayerRanked ranked) {
		this.isSpecial = false;
		this.specialTypt = -1;
		this.first = new PlayerDun(ranked.first);
		this.second = new PlayerDun(ranked.second);
		this.third = new PlayerDun(ranked.third);
		if (checkCards()) {
			RankingFacade.getInstance().resolve(this.first);
			RankingFacade.getInstance().resolve(this.second);
			RankingFacade.getInstance().resolve(this.third);
			int firstV = this.first.getRankingResult().getRankingEnum().getPriority();
			int secondV = this.second.getRankingResult().getRankingEnum().getPriority();
			int thirdV = this.third.getRankingResult().getRankingEnum().getPriority();
			if(firstV>secondV || secondV>thirdV)
			{
				return false;
			}
			this.isReadyPlayer = true;
			return true;
		} else {
			return false;
		}
	}

	// 检测牌的合法性
	public boolean checkCards() {
		boolean flag = true;
		if(this.first.getCardSize() !=3 || this.second.getCardSize()!=5 || this.third.getCardSize()!=5)
		{
			flag = false;
		}
			if (!this.allCards.getCards().containsAll(this.first.getCards())) {
				flag = false;
			}
			if (!this.allCards.getCards().containsAll(this.second.getCards())) {
				flag = false;
			}
			if (!this.allCards.getCards().containsAll(this.third.getCards())) {
				flag = false;
			}
			
			List<String> allCardStr = this.allCards.getCardsString();
			List<String> checkAllCards = new ArrayList<String>();
			checkAllCards.addAll(this.first.getCardsString());
			checkAllCards.addAll(this.second.getCardsString());
			checkAllCards.addAll(this.third.getCardsString());
			int count = 0;
			for (int i = 0 ;i<allCardStr.size() ;i++) {
				for (int j = 0;j<checkAllCards.size();j++) {
					if (allCardStr.get(i).equals(checkAllCards.get(j))) {
						count++;
						break;
					}
				}
			}
			
			if (count != 13) {
				flag = false;
			}
				
			
		return flag;
	}

	public List<PockerCard> getCards() {
		return this.allCards.getCards();
	}

	// 获取墩牌牌型
	public PlayerCardType getPlayerCardType(int index) {
		PlayerCardType ret = new PlayerCardType();
		ret.setPid(pid);
		ret.setPosIdx(posIdx);
		switch (index) {
		case 1:
			ret.setCard(this.first.getRankingResult().getRankingEnum().getPriority());
			break;
		case 2:
			ret.setCard(this.second.getRankingResult().getRankingEnum().getPriority());
			break;
		case 3:
			ret.setCard(this.third.getRankingResult().getRankingEnum().getPriority());
			break;
		default:
			break;
		}
		return ret;
	}

	public void addBaseShuiCount(int tmpshui, int index) {
		this.shuicnt += tmpshui;
		if (1 == index) {
			this.first.addShuiCount(tmpshui);
		} else if (2 == index) {
			this.second.addShuiCount(tmpshui);
		} else if (3 == index) {
			this.third.addShuiCount(tmpshui);
		}
	}

	// 特殊牌、打枪使用
	public void addShuiCount(int tmpshui) {
		this.shuicnt += tmpshui;
	}

	public int getFirstTypeShui() {
		int ret = this.first.getRankingResult().getRankingEnum().value();
		if (this.first.getRankingResult().getRankingEnum() == RankingEnum.THREE_OF_THE_KIND) {
			ret = 3 * ret;
		}
		return ret;
	}

	public int getSecondTypeShui() {
		RankingEnum re = this.second.getRankingResult().getRankingEnum();
		int ret = re.value();
		if (re == RankingEnum.FULL_HOUSE || re == RankingEnum.FOUR_OF_THE_KIND || re == RankingEnum.STRAIGHT_FLUSH
				|| re == RankingEnum.FIVE_OF_THE_KIND) {
			ret = 2 * ret;
		}
		return ret;
	}

	public int getThirdTypeShui() {
		return this.third.getRankingResult().getRankingEnum().value();
	}

	// 获取对比结果
	public PlayerResult getPlayerResult(int index) {
		PlayerResult ret = new PlayerResult();
		ret.setPid(pid);
		ret.setPosIdx(posIdx);
		switch (index) {
		case 1:
			ret.setShui(this.first.getShuiCount());
			break;
		case 2:
			ret.setShui(this.second.getShuiCount());
			break;
		case 3:
			ret.setShui(this.third.getShuiCount());
			break;
		default:
			break;
		}
		return ret;
	}

	// 全垒打
	public void quanLeiDa() {
		int total = this.first.getShuiCount() + this.second.getShuiCount() + this.third.getShuiCount();
		this.shuicnt = 4 * total;
	}

	// 获取玩家设置好的牌序
	public CSSS_Ranked getRanked() {
		CSSS_Ranked ret = new CSSS_Ranked();
		ret.roomID = this.roomID;
		ret.pid = this.pid;
		ret.posIdx = this.posIdx;
		ret.isSpecial = this.isSpecial;
		ret.special = this.specialTypt;
		ret.dunPos = this.getPlayerRanked();
		return ret;
	}

	// 获取玩家数据
	public PlayerResult getTotalShuiS() {
		PlayerResult ret = new PlayerResult();
		ret.setPid(pid);
		ret.setPosIdx(posIdx);
		int total = this.shuicnt;
		ret.setShui(total);

		RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(this.roomID);
		if (room.getPrizeType() == PrizeType.Gold) {
			ret.setShui(total * room.getBaseMark());
		}
		return ret;
	}

	private CSSS_PlayerRanked getPlayerRanked() {
		CSSS_PlayerRanked ret = new CSSS_PlayerRanked();
		if (ret.first != null && ret.second != null && this.third != null) {
			ret.first = this.first.get0xStr();
			ret.second = this.second.get0xStr();
			ret.third = this.third.get0xStr();
		}

		return ret;

	}

	public SSSSet_Pos getSetPosInfo() {
		SSSSet_Pos ret = new SSSSet_Pos();
		ret.posID = this.posIdx;
		ret.shouCard = allCards.getCardsString();
		ret.special = this.specialTypt;
		return ret;
	}
}
