package com.ddm.server.business.global.mjbase.optype.impl.hbyx;

import com.ddm.common.cenum.mj.MJCEnum.HBYXMJCfg.HBYXMJWf;
import com.ddm.server.business.global.mj.hbyxmj.HBYXMJRoom;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.mjbase.optype.KaiJin;

public class KaiJinHBXYImpl implements KaiJin {
	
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
		set.getMJSetCard().getRandomCard().addLeftCard(card);
		if (isKaiJin(set,card)) {
			if (set.getMJSetCard().addJinCard(card)) {
				return;
			}
			kaiJinCard(set);
		}
		kaiJinCard(set);
	}


	private boolean isKaiJin (AbsMJSetRoom set,MJCard card) {
		HBYXMJRoom<?> hRoom = (HBYXMJRoom<?>) set.getRoom();
		if (hRoom.isGameWF(HBYXMJWf.Hong)) {
			if (card.type == AbsMJSetCard.ZHONG) {
				return false;
			}
		} if (hRoom.isGameWF(HBYXMJWf.Fa)) {
			if (card.type == AbsMJSetCard.ZHONG || card.type == AbsMJSetCard.FA) {
				return false;
			}
		}
		return true;
	}

}
