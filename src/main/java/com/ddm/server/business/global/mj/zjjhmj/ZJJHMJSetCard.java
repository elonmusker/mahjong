package com.ddm.server.business.global.mj.zjjhmj;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.common.proto.c2s.iclass.zjjhmj.SZJJHMJ_ChengBao;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 浙江金华麻将
 * 每一局麻将底牌信息
 * 抓牌人是逆时针出手
 * 牌是顺时针被抓
 * @author Huaxing
 *
 */
public class ZJJHMJSetCard extends AbsMJSetCard {
	public ZJJHMJRoomSet set;

	public ZJJHMJSetCard(ZJJHMJRoomSet set){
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
		mCfgs.add(MJCardCfg.FENG);
		mCfgs.add(MJCardCfg.JIAN);
		mCfgs.add(MJCardCfg.BAI);
		this.setHuaType(NOT_HUA);
		baseRandomCard(this.set,mCfgs);
	}

	@Override
	public MJCard pop(boolean isNormalMo) {
		// 无牌
		// this.leftMa 改为 0
		if (this.randomCard.getSize() <= 34)
			return null;
		if (this.randomCard.getSize() == 38) {
			set.setHaiDi(true);
			room.notify2All(SZJJHMJ_ChengBao.make(room.getRoomID()));
		}
		MJCard ret = this.randomCard.removeLeftCards(0);
		if (isNormalMo)
			this.randomCard.setNormalMoCnt(this.randomCard.getNormalMoCnt() + 1);
		else
			this.randomCard.setGangMoCnt(this.randomCard.getGangMoCnt() + 1);
		return ret;
	}
	
}

