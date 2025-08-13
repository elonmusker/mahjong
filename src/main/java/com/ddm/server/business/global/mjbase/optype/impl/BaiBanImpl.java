package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;
import com.ddm.server.business.global.mjbase.optype.BaiBan;

import java.util.ArrayList;
import java.util.List;

public class BaiBanImpl implements BaiBan {

	@Override
	public List<MJCard> baiBan(MJSetPos mSetPos, int Jin) {
		List<MJCard> privateCards = mSetPos.getPrivateCard();
		if (Jin <= 0)
			return privateCards;
		if (Jin == AbsMJSetCard.BAIBAN)
			return privateCards;

		List<MJCard> baiBans = new ArrayList<MJCard>();
		for (MJCard mjCard : privateCards) {
			if (mjCard.type == AbsMJSetCard.BAIBAN)
				baiBans.add(mjCard);
		}
		if (baiBans.size() <= 0)
			return privateCards;
		privateCards.removeAll(baiBans);

		boolean isBaiBan = true;
		int max = 0;
		for (int i = 0, size = privateCards.size(); i < size; i++) {
			// 找比金大的牌，然后插入到他前面。
			if (privateCards.get(i).type > Jin
					&& privateCards.get(i).type < mSetPos.getMJSetCard().getHuaType()) {
				isBaiBan = false;
				privateCards.addAll(i, baiBans);
				break;
			}
			if (privateCards.get(i).type > max) {
				max = privateCards.get(i).type;
			}
		}

		if (isBaiBan) {
			privateCards.addAll(baiBans);
		}
		return privateCards;
	}

}
