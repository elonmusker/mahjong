package com.ddm.server.business.global.mj.hbyxmj;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 湖北阳新麻将
 * 每一局麻将底牌信息
 * 抓牌人是逆时针出手
 * 牌是顺时针被抓
 * @author Huaxing
 *
 */
public class HBYXMJSetCard extends AbsMJSetCard {
	public HBYXMJRoomSet set;
	public HBYXMJSetCard(HBYXMJRoomSet set){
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
		mCfgs.add(MJCardCfg.ZHONG);
		mCfgs.add(MJCardCfg.FA);
		mCfgs.add(MJCardCfg.BAI);
		this.setHuaType(NOT_HUA);
		this.setBaiJin(false);
		baseRandomCard(this.set,mCfgs);
	}


	
	@Override
	public MJCard pop(boolean isNormalMo) {
		// 无牌
		// this.leftMa 改为 0
		int leftMa = 10;
		if (this.randomCard.getSize() <= leftMa)
			return null;
		if (this.randomCard.getSize() <= 14) {
			this.set.setHaiDi(true);
		}
		MJCard ret = this.randomCard.removeLeftCards(0);
		if (isNormalMo)
			this.randomCard.setNormalMoCnt(this.randomCard.getNormalMoCnt() + 1);
		else
			this.randomCard.setGangMoCnt(this.randomCard.getGangMoCnt() + 1);
		return ret;
	}
	
}

