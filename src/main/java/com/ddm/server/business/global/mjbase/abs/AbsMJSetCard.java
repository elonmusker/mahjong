package com.ddm.server.business.global.mjbase.abs;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJRoom;
import com.ddm.server.business.global.mjbase.RandomCard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class AbsMJSetCard {
	protected List<MJCard> mCards = new ArrayList<MJCard>();
	public static final int BAIBAN = 47;// 白板
	public static final int ZHONG = 45;	// 红中
	public static final int FA = 46;	// 发财
	protected MJRoom room;
	protected RandomCard randomCard;
	protected int HuaType = 0;
	private boolean isBaiJin = true; //是否白板替金
	public List<Integer> jins = new ArrayList<Integer>();
	public static final int NOT_JIN = 60;
	public static final int NOT_HUA = 50;
	private int cardSize = 16;
	
	public static final List<Integer> ZhongMaList = new ArrayList<>(Arrays.asList(1,5,9)); // 中码的点数

	
	
	public int getCardSize() {
		return cardSize;
	}

	public void setCardSize(int cardSize) {
		this.cardSize = cardSize;
	}

	public boolean isBaiJin() {
		return isBaiJin;
	}

	public void setBaiJin(boolean isBaiJin) {
		this.isBaiJin = isBaiJin;
	}

	public int getHuaType() {
		return this.HuaType;
	}

	public void setHuaType(int huaType) {
		if (this.HuaType == huaType)
			return;
		this.HuaType = huaType;
	}

	public MJCard getJin() {	
		if (sizeJinCard() <= 0)
			return new MJCard(0);
		return this.mCards.get(0);
	}
	
	public MJCard getJin2() {	
		if (sizeJinCard() <= 1)
			return new MJCard(0);
		return this.mCards.get(1);
	}

	public boolean addJinCard (MJCard jin) {
		if (null == jin)
			return false;
		if (sizeJinCard() == 1) {
			if (this.mCards.get(0).type == jin.type) {
				return false;
			}
		}
		this.addJins(jin.type);
		return this.mCards.add(jin);
	}

	public List<Integer> Jins() {
		return jins;
	}

	public void addJins(int jinType) {
		this.jins.add(jinType);
	}
	
	public int sizeJinCard() {
		return this.mCards.size();
	}
	
	
	public abstract void randomCard();

	public abstract MJCard pop(boolean isNormalMo);

	public RandomCard getRandomCard() {
		return this.randomCard;
	}

	public MJCard getCardByID(int id) {
		return this.randomCard.getCardByID(id);
	}

	// 发牌
	public List<MJCard> popList(int cnt, int i) {
		List<MJCard> popList = randomCard.getPosGoodCard().get(i);
		if (null == popList)
			return this.randomCard.popList(cnt,true);
		int size = cnt - popList.size();
		popList.addAll(randomCard.popList(size,true));
		return popList;
	}

	// 发牌
	public List<MJCard> popList(int cnt) {
		return this.randomCard.popList(cnt,false);
	}

	public List<MJCard> forcePopList(List<Integer> forcePop) {
		return this.randomCard.forcePopList(forcePop);
	}

	public MJCard getGodCard (int cardType) {
		MJCard mCard = this.randomCard.removeLeftCardType(cardType);
		if (mCard != null) {
			this.randomCard.setNormalMoCnt(this.randomCard.getNormalMoCnt() + 1);
			return mCard;
		}
		return mCard;
	}
	
	
	public void baseRandomCard(AbsMJSetRoom set,List<MJCardCfg> mCfgs) {
		this.randomCard = new RandomCard(mCfgs,this.room.getPlayerNum(),this.room.getXiPaiSize());
		if (room.getCurSetID() == 1) {
			set.setDPos(this.randomCard.getStartPaiPos());
		}
		this.room.cleanXiPai();
	}
}
