package com.ddm.server.business.global.mj.fzmj;

import com.ddm.common.cenum.mj.MJCEnum.FZMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 福州麻将
 * 每一局麻将底牌信息
 * 抓牌人是逆时针出手
 * 牌是顺时针被抓
 * @author Huaxing
 *
 */
public class FZMJSetCard extends AbsMJSetCard {
	public FZMJRoomSet set;

	public FZMJSetCard(FZMJRoomSet set){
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
		if (this.room.getPlayerNum() > 3)
			mCfgs.add(MJCardCfg.TONG);
		mCfgs.add(MJCardCfg.FENG);
		mCfgs.add(MJCardCfg.JIAN);
		mCfgs.add(MJCardCfg.BAI);
		if (this.room.RoomCfg(FZMJCfg.HuaPai))
			mCfgs.add(MJCardCfg.HUA);
		this.setHuaType(MJCardCfg.FENG.ordinal() * 10);
		this.setBaiJin(false);
		baseRandomCard(this.set,mCfgs);
	}

	@Override
	public MJCard pop(boolean isNormalMo) {
		// 无牌
		// this.leftMa 改为 0
		if (this.randomCard.getSize() <= 16)
			return null;

		MJCard ret = this.randomCard.removeLeftCards(0);
		if (isNormalMo)
			this.randomCard.setNormalMoCnt(this.randomCard.getNormalMoCnt() + 1);
		else
			this.randomCard.setGangMoCnt(this.randomCard.getGangMoCnt() + 1);
		return ret;
	}
	
}

