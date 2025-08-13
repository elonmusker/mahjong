package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.YouJinHuCard;

/**
 * 金华麻将 游金
 * @author Huaxing
 *
 */
public class YouJinJHImpl implements YouJinHuCard {
	
	/**
	 * 听游金
	 * 
	 * @return
	 */
	public boolean tingYouJin(MJSetPos setPos) {
		return false;
	}
	
	public boolean checkDanYou (MJSetPos setPos) {
		if (setPos.getHuCardTypes().size() >= 34)
			if (setPos.isJinCard() > 0) {
				return true;
			} else {
				return false;
			}
		return false;
	}
	
	public boolean checkDDHu (MJSetPos setPos) {
		if (setPos.getHuCardTypes().size() >= 34)
			if (setPos.isJinCard() > 0 && MJActHuMrg.getDDHu(MJActHuMrg.NORMAL).checkHuCard(setPos, setPos.allCards(), 0)) {
				return true;
			} else {
				return false;
			}
		return false;
	}
	
	
	
	
	public boolean checkYouJin (MJSetPos setPos,int youJin) {
		if (youJin == 1) {
			return checkDanYou(setPos);
		} else if (youJin == 2) {
			return checkDDHu(setPos);
		}
		return false; 
	}
	


}