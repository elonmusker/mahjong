package com.ddm.server.business.global.mj.pt13mj;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 莆田麻将
 * 每一局麻将底牌信息
 * 抓牌人是逆时针出手
 * 牌是顺时针被抓
 * @author Huaxing
 *
 */
public class PT13MJSetCard extends AbsMJSetCard {
	public PT13MJRoomSet set;

	public PT13MJSetCard(PT13MJRoomSet set){
		this.set = set;
		this.room = set.getRoom();
		this.randomCard();
	}
	
	/**
	 * 洗牌
	 */
	public void randomCard(){
		List<MJCardCfg> mCfgs = new ArrayList<MJCardCfg>();
		mCfgs.add(MJCardCfg.WANG);
		mCfgs.add(MJCardCfg.TIAO);
		mCfgs.add(MJCardCfg.TONG);
		mCfgs.add(MJCardCfg.BAI);
		this.setHuaType(47);
		this.addJinCard(new MJCard(6001));
		this.setBaiJin(false);
		baseRandomCard(this.set,mCfgs);
	}
	
	 
	

	@Override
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

