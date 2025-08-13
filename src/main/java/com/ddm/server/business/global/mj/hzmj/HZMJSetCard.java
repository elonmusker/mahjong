package com.ddm.server.business.global.mj.hzmj;

import com.ddm.common.cenum.mj.MJCEnum.HZMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.HZMJCfg.HZZhuaMa;
import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 红中麻将
 * 每一局麻将底牌信息
 * 抓牌人是逆时针出手
 * 牌是顺时针被抓
 * @author Huaxing
 *
 */
public class HZMJSetCard extends AbsMJSetCard {
	public HZMJRoomSet set;
	private HZMJRoom<?> hRoom;
	public HZMJSetCard(HZMJRoomSet set){
		this.set = set;
		this.room = set.getRoom();
		this.hRoom = (HZMJRoom<?>) this.room;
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
		
		this.setHuaType(0);
		this.addJinCard(new MJCard(4501));
		baseRandomCard(this.set,mCfgs);
	}

	@Override
	public MJCard pop(boolean isNormalMo) {
		// 无牌
		// this.leftMa 改为 0
		int leftMa = 0;
		if (this.hRoom.isZhuaMa(HZZhuaMa.TwoMa)){
			leftMa = 2;
		} else if (this.hRoom.isZhuaMa(HZZhuaMa.FourMa)) {
			leftMa = 4;
		} else if (this.hRoom.isZhuaMa(HZZhuaMa.SixMa)) {
			leftMa = 6;
		}
		if (this.randomCard.getSize() <= leftMa)
			return null;

		MJCard ret = this.randomCard.removeLeftCards(0);
		if (isNormalMo)
			this.randomCard.setNormalMoCnt(this.randomCard.getNormalMoCnt() + 1);
		else
			this.randomCard.setGangMoCnt(this.randomCard.getGangMoCnt() + 1);
		return ret;
	}
	
	
	// 结算中码情况  
	public int calcZhongMaCnt(int addMa, boolean is4Hz){
		int ret = 0;
		// 4红中
		if (is4Hz && this.room.RoomCfg(HZMJCfg.SiHzQm))
			return calcMaCntByCard(this.randomCard.getLeftCards());
		
		if (this.hRoom.isZhuaMa(HZZhuaMa.TwoMa)){
			List<Integer> leftMaList = getZhaMaCards(addMa + 2);
			// 普通
			ret = calcMaCnt(leftMaList);
		} else if (this.hRoom.isZhuaMa(HZZhuaMa.FourMa)) {
			List<Integer> leftMaList = getZhaMaCards(addMa + 4);
			// 普通
			ret = calcMaCnt(leftMaList);
		} else if (this.hRoom.isZhuaMa(HZZhuaMa.SixMa)) {
			List<Integer> leftMaList = getZhaMaCards(addMa + 6);
			// 普通
			ret = calcMaCnt(leftMaList);
		} else if (this.hRoom.isZhuaMa(HZZhuaMa.Ymqz)){
			if (this.randomCard.getSize() > 1){
				MJCard ma = this.randomCard.getLeftCards().get(0);
				if (ma.type == 45)
					ret = 10;
				else 
					ret = ma.type % 10;
			}
		} else if (this.hRoom.isZhuaMa(HZZhuaMa.Yzdm)) {
			if (this.randomCard.getSize() > 1){
				MJCard ma = this.randomCard.getLeftCards().get(0);
				if (ma.type == 45)
					ret = 12;
				else 
					ret = ma.type % 10;
			}
		}
		return ret;
	}
	
	
	public List<Integer> calcZhongMaList(int addMa, boolean is4Hz){
		List<Integer> ret = new ArrayList<>();

		if (is4Hz && this.room.RoomCfg(HZMJCfg.SiHzQm))
			return ret;
		
		if (this.hRoom.isZhuaMa(HZZhuaMa.TwoMa)){
			ret = getZhaMaCards(addMa + 2);
		} else if (this.hRoom.isZhuaMa(HZZhuaMa.FourMa)) {
			ret = getZhaMaCards(addMa + 4);
		} else if (this.hRoom.isZhuaMa(HZZhuaMa.SixMa)) {
			ret = getZhaMaCards(addMa + 6);
		} else if (this.hRoom.isZhuaMa(HZZhuaMa.Ymqz)){
			if (this.randomCard.getSize() > 1){
				MJCard ma = this.randomCard.getLeftCards().get(0);
				ret.add(ma.cardID);
			}
		} else if (this.hRoom.isZhuaMa(HZZhuaMa.Yzdm)) {
			if (this.randomCard.getSize() > 1){
				MJCard ma = this.randomCard.getLeftCards().get(0);
				ret.add(ma.cardID);
			}
		}
		return ret;
	}
	
	
	// 获取总中马数量
	private List<Integer> getZhaMaCards(int leftMa){
		List<Integer> ret = new ArrayList<>();
		int cnt = 0;
		for (MJCard card: getRandomCard().getLeftCards()){
			cnt += 1;
			if (cnt > leftMa)
				break;
			
			ret.add(card.cardID);
		}
		return ret;
	}
	
	private int calcMaCnt(List<Integer> toCheck){
		int ret = 0;
		for (Integer card: toCheck){
			if (this.isMa(card)){
				ret += 1;
			}
		}
		return ret;
	}
	
	private int calcMaCntByCard(List<MJCard> toCheck){
		int ret = 0;
		for (MJCard card: toCheck){
			if (this.isMa(card.cardID)){
				ret += 1;
			}
		}
		return ret;
	}
	
	// 判断某张牌是否中马
	private boolean isMa(int cardID){
		boolean ret = false;
		int type = cardID / 100;
		// 红中
		if (type == 45) {
			return true;
		}
		
		// 1/5/9中马
		if (type < 4000){
			int cardPoint = type % 10;
			if (ZhongMaList.contains(cardPoint)){
				return true;
			}
		}
		
		return ret;
	}
	
}

