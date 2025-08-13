package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.mjbase.optype.KaiJin;

/**
 * 开金
 * 进金
 * @author Huaxing
 *
 */
public class KaiJinJJImpl implements KaiJin {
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
			if (set.getMJSetCard().addJinCard(jinJin(card))) {
				return;
			}
			kaiJinCard(set);
		}
		kaiJinApplique(set,card);
		kaiJinCard(set);
	}
	

	
	public MJCard jinJin (MJCard card) {
		if (card.type == AbsMJSetCard.BAIBAN)
			return card;
		//牌类型
		int type = card.type /10;
		//牌大小
		int size = (card.cardID % 1000)/100;
		if (size >= 9) {
			size = 1;
		} else {
			size++;
		}
		int cardId = (type * 10+size)*100 + 1;
		return new MJCard(cardId);
	}	
	
	public MJCard backJinJin (MJCard card) {
		if (card.type == AbsMJSetCard.BAIBAN)
			return card;
		//牌类型
		int type = card.type /10;
		//牌大小
		int size = (card.cardID % 1000)/100;
		
		if (size <= 1) {
			size = 9;
		} else {
			size--;
		}
		int cardId = (type * 10+size)*100 + 1;
		return new MJCard(cardId);
	}
	
	public static void main (String args[]) {
		KaiJinJJImpl kaiJinimpl = new KaiJinJJImpl();
		System.out.println(kaiJinimpl.backJinJin(new MJCard(3101)).type);
		
	}
	
}
