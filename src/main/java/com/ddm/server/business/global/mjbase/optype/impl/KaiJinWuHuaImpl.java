package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.mjbase.optype.KaiJin;

public class KaiJinWuHuaImpl implements KaiJin {
	
	/**
	 * 开金
	 * 
	 * @param isNormalMo
	 * @return
	 */
	public void getKaiJinCard(AbsMJSetRoom set) {
		if (set.getMJSetCard().sizeJinCard() == set.getJinCardNum()) {
			set.kaiJinNotify(set.getMJSetCard().getJin(),set.getMJSetCard().getJin2());
			return;
		}
		kaiJinCard(set);
		getKaiJinCard(set);
	}
	
	

	
	public void kaiJinCard (AbsMJSetRoom set) {
		MJCard card = set.getMJSetCard().pop(false);
		if(null == card)
			return;
		if (card.type < set.getMJSetCard().getHuaType()) {
			if (set.getMJSetCard().addJinCard(card)) {
				return;
			}
			kaiJinCard(set);
		}
		kaiJinCard(set);
	}


}
