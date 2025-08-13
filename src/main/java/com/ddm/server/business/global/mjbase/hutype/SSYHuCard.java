package com.ddm.server.business.global.mjbase.hutype;

import com.ddm.server.business.global.mjbase.MJCard;

import java.util.List;

public interface SSYHuCard {
	public boolean checkShiSanYao (int cardType,List<MJCard> allCards,List<Integer> Jins);
}
