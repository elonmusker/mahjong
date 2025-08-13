package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJOpEnum.MJ_Normal;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.QiangJinHuCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 抢金白板不替金
 * @author Huaxing
 *
 */
public class QiangJinNormalImpl implements QiangJinHuCard {

	public List<MJCard> qiangJinHuCard (MJSetPos setPos,int cardNum) {
		if (setPos.getMJSetRoom().getDPos() == setPos.getPosId()) {
			
			
			List<MJCard> mjCards = new ArrayList<MJCard>();
			for (int i =0;i<cardNum;i++) {
				mjCards.addAll(setPos.getPrivateCard());
				mjCards.add(setPos.getHandCard());
				if (mjCards.size() == cardNum) {
					if (setPos.jinTypes().contains(mjCards.get(i).type)) {
						mjCards.clear();
						continue;
					}
					mjCards.remove(i);
				}
				
				List<Integer> tingList = MJActMrg.getTing(MJ_Normal.NORMAL.value()).checkTingCard(setPos,mjCards);
				if (tingList.size()>0) {
					return mjCards;
				} else {
					mjCards.clear();
				}
			}

		} else {
			List<Integer> tingList = MJActMrg.getTing(MJ_Normal.NORMAL.value()).checkTingCard(setPos,setPos.allCards());
			if (tingList.size()>0 ) {
				return setPos.getPrivateCard();
			}
		}
		
		return null;
	}

	@Override
	public boolean doQiangJin(MJSetPos mSetPos, List<MJCard> qiangJinList) {
		mSetPos.setPrivateCard(qiangJinList);
		mSetPos.cleanHandCard();
		mSetPos.getCard(mSetPos.getMJSetCard().getJin());
		return true;
	}
}