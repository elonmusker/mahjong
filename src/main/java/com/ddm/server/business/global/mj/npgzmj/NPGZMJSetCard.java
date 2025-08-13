package com.ddm.server.business.global.mj.npgzmj;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.common.cenum.mj.MJCEnum.NPGZMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.NPGZMJCfg.NPGZZhaMa;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 南平光泽麻将
 * 每一局麻将底牌信息
 * 抓牌人是逆时针出手
 * 牌是顺时针被抓
 * @author Huaxing
 *
 */
public class NPGZMJSetCard extends AbsMJSetCard {
	public NPGZMJRoomSet set;
	private NPGZMJRoom<?> nRoom = null;
	public NPGZMJSetCard(NPGZMJRoomSet set){
		this.set = set;
		this.room = set.getRoom();
		this.nRoom = (NPGZMJRoom<?>) set.getRoom();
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
		this.setHuaType(50);
		this.addJinCard(new MJCard(6001));

		baseRandomCard(this.set,mCfgs);
	}

	// 结算中码情况  
	public int calcZhongMaCnt(){
		int ret = 0;
		if (this.nRoom.getZhaMa(NPGZZhaMa.TwoMa)){
			List<Integer> leftMaList = getZhaMaCards(2);
			ret = calcMaCnt(leftMaList);
		} else if (this.nRoom.getZhaMa(NPGZZhaMa.FourMa)) {
			List<Integer> leftMaList = getZhaMaCards(4);
			ret = calcMaCnt(leftMaList);
		} else if (this.nRoom.getZhaMa(NPGZZhaMa.SixMa)) {
			List<Integer> leftMaList = getZhaMaCards(6);
			ret = calcMaCnt(leftMaList);
		}
		return ret;
	}
	
	
	public List<Integer> calcZhongMaList(){
		List<Integer> ret = new ArrayList<>();
		if (this.nRoom.getZhaMa(NPGZZhaMa.TwoMa)){
			ret = getZhaMaCards(2);
		} else if (this.nRoom.getZhaMa(NPGZZhaMa.FourMa)) {
			ret = getZhaMaCards(4);
		} else if (this.nRoom.getZhaMa(NPGZZhaMa.SixMa)) {
			ret = getZhaMaCards(6);
		} 
		return ret;
	}

	
	/**
	 * 压码
	 * @return
	 */
	public List<Integer> calcYaMaList(){
		List<Integer> ret = new ArrayList<>();
		if (set.getYaZhuList().size() <= 0)
			return ret;
		if (this.randomCard.getSize() <= 0)
			return ret;
		ret.add(this.randomCard.removeLeftCards(0).cardID);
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
	


	
	
	
	// 判断某张牌是否中马
	private boolean isMa(int cardID){
		boolean ret = false;
		int type = cardID / 100;
		// 1/5/9中马
		if (type < 4000){
			int cardPoint = type % 10;
			if (ZhongMaList.contains(cardPoint)){
				return true;
			}
		}
		
		return ret;
	}

	
	@Override
	public MJCard pop(boolean isNormalMo) {
		// 无牌
		// this.leftMa 改为 0
		int leftMa = 0;
		if (this.nRoom.getWanfa() == NPGZMJCfg.ZhaMa159.ordinal()) {
			if (this.nRoom.getZhaMa(NPGZZhaMa.TwoMa)) {
				leftMa = 2;
			} else if (this.nRoom.getZhaMa(NPGZZhaMa.FourMa)) {
				leftMa = 4;
			} else if (this.nRoom.getZhaMa(NPGZZhaMa.SixMa)) {
				leftMa = 6;
			}
		} else {
			leftMa = this.set.getYaZhuList().size();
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
	
}

