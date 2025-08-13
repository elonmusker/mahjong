package com.ddm.server.business.global.mj.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.common.cenum.mj.MJCEnum.QDMJCfg.QDMJWf;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 青岛麻将
 * 每一局麻将底牌信息
 * 抓牌人是逆时针出手
 * 牌是顺时针被抓
 * @author Huaxing
 *
 */
public class QDMJSetCard extends AbsMJSetCard {
	public QDMJRoomSet set;
	public final static int LEFTMA = 16;//留牌
//	public final static int THELASTFOUR = 20;//最后四张
	public QDMJSetCard(QDMJRoomSet set){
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
		this.setBaiJin(false);
		QDMJRoom<?> room = (QDMJRoom<?>) this.room;
		if (room.isGameWF(QDMJWf.WuLaiZi)) {
			this.addJinCard(new MJCard(6001));
		}
		baseRandomCard(this.set,mCfgs);
	}


	
	@Override
	public MJCard pop(boolean isNormalMo) {
		// 无牌
		// this.leftMa 改为 0
//		int leftMa = 16;
		if (this.randomCard.getSize() <= LEFTMA)
			return null;
//		if (this.randomCard.getSize() <= LEFTMA + this.room.getPlayerNum()) {
//			this.set.setHaiDi(true);
//		}
		MJCard ret = this.randomCard.removeLeftCards(0);
		if (isNormalMo)
			this.randomCard.setNormalMoCnt(this.randomCard.getNormalMoCnt() + 1);
		else
			this.randomCard.setGangMoCnt(this.randomCard.getGangMoCnt() + 1);
		return ret;
	}
	
}

