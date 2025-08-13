package com.ddm.server.business.global.lymj;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.RandomCard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 龙岩麻将 每一局麻将底牌信息 抓牌人是逆时针出手 牌是顺时针被抓
 * 
 * @author Huaxing
 *
 */
public class LYMJSetCard {
	public int LYMJ = 0; // 金 12
	public int LYMJ_Card = 0; // 1201
	public int LYMJ2 = 0; // 金 13
	public int LYMJ_Card2 = 0;// 1303

	public static final int HUA = 51;// 花
	public static final int BAIBAN = 47;// 白板

	private RandomCard randomCard;

	public LYMJRoomSet set = null; // 父节点
	public LYMJRoom<?> room;

	public final List<Integer> ZhongMaList = new ArrayList<>(Arrays.asList(1,
			5, 9)); // 中码的点数

	public LYMJSetCard(LYMJRoomSet set, int leftMa) {
		this.set = set;
		this.room = set.room;
		this.init();
	}

	public void init() {
		List<MJCardCfg> mCfgs = new ArrayList<MJCardCfg>();
		mCfgs.add(MJCardCfg.WANG);
		mCfgs.add(MJCardCfg.TIAO);
		if (this.room.getPlayerNum() > 3) {
			mCfgs.add(MJCardCfg.TONG);
		}
		mCfgs.add(MJCardCfg.FENG);
		mCfgs.add(MJCardCfg.JIAN);
		mCfgs.add(MJCardCfg.BAI);
		mCfgs.add(MJCardCfg.HUA);
		this.randomCard = new RandomCard(mCfgs, this.set.room.getPlayerNum(),this.room.getXiPaiSize());
		if (room.getCurSetID() == 1) {
			this.set.dPos = this.randomCard.getStartPaiPos();
		}
		this.room.cleanXiPai();
	}

	
	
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

	public List<MJCard> forcePopList(List<Integer> forcePop) {
		return this.randomCard.forcePopList(forcePop);
	}

	// 发牌
	public MJCard pop(boolean isNormalMo) {
		// 无牌
		// this.leftMa 改为 0
		if (this.randomCard.getSize() <= 0)
			return null;

		MJCard ret = this.randomCard.removeLeftCards(0);
		if (isNormalMo)
			this.randomCard.setNormalMoCnt(this.randomCard.getNormalMoCnt() + 1);
		else
			this.randomCard.setGangMoCnt(this.randomCard.getGangMoCnt() + 1);
		return ret;
	}

}
