package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.mjbase.optype.KaiJin;

/**
 * 开金
 * 
 * @author Huaxing
 *
 */
public class KaiJinImpl implements KaiJin {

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
	
	
	private void kaiJinApplique (AbsMJSetRoom set,MJCard mCard) {
		if (null == mCard)
			return;
		if (mCard.type < set.getMJSetCard().getHuaType())
			return;
		AbsMJSetPos setPos = set.getMJSetPos(set.getDPos());
		setPos.getmSetPos().addOutCardIDs(mCard.cardID);
		setPos.getmSetPos().addHua(mCard.cardID);
		set.MJApplique(set.getDPos());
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
		kaiJinApplique(set,card);
		kaiJinCard(set);
	}
}
