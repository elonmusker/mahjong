package com.ddm.server.business.global.mj.xmmj;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 厦门麻将 每一局麻将底牌信息 抓牌人是逆时针出手 牌是顺时针被抓
 * 
 * @author Huaxing
 *
 */
public class XMMJSetCard extends AbsMJSetCard{

	

	public XMMJRoomSet set;
	private boolean isDaiDaPai = false;
	private XMMJRoom<?> xRoom = null;
	public XMMJSetCard(XMMJRoomSet set){
		this.set = set;
		this.room = set.getRoom();
		this.xRoom = (XMMJRoom<?>) set.getRoom();
		this.isDaiDaPai = xRoom.isDaPai();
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
		if (this.isDaiDaPai) {
			mCfgs.add(MJCardCfg.FENG);
			mCfgs.add(MJCardCfg.JIAN);
		}
		mCfgs.add(MJCardCfg.BAI);
		mCfgs.add(MJCardCfg.HUA);
		this.setHuaType(5 * 10);
		baseRandomCard(this.set,mCfgs);
	}

	
	// 发牌
	public MJCard pop(boolean isNormalMo) {
		// 无牌
		// this.leftMa 改为 0
		if (this.isDaiDaPai) {
			if (this.randomCard.getSize() <= 16)
				return null;
		} else {
			if (this.randomCard.getSize() <= 0)
				return null;
		}

		MJCard ret = this.randomCard.removeLeftCards(0);
		if (isNormalMo)
			this.randomCard.setNormalMoCnt(this.randomCard.getNormalMoCnt() + 1);
		else
			this.randomCard.setGangMoCnt(this.randomCard.getGangMoCnt() + 1);
		return ret;
	}
}
