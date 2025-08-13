package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.server.common.utils.CommMath;
import com.ddm.server.business.global.mj.hbyxmj.HBYXMJSetPos;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.ChiCard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LiangChiCardImpl implements ChiCard{
	public final static List<Integer> CHI_LIST = Arrays.asList(45,46,47);	
	@Override
	public boolean checkChiCard(MJSetPos mSetPos, int cardId) {
		MJCardInit mInit =  mSetPos.mjCardInit(false);
		if (null == mInit)
			return false;
		if (mInit.getAllCardInts().containsAll(CHI_LIST))
			return true;		
		return false;
	}

	@Override
	public boolean doChi(MJSetPos mSetPos, int cardID) {
		MJCardInit mInit =  mSetPos.mjCardInit(false);
		if (null == mInit)
			return false;
		//检查玩家是否有 中发白 顺子
		if (!mInit.getAllCardInts().containsAll(CHI_LIST))
			return false;	
		HBYXMJSetPos hSetPos = (HBYXMJSetPos) mSetPos.getMJSetPos();
		
		//检查用户是否有顺子
		if (hSetPos.getChiList().size() <= 0)
			return false;
		
		for (List<Integer> chis:hSetPos.getChiList()) {
			List<Integer> publicCard = new ArrayList<>();
			publicCard.add(OpType.Chi.value());
			publicCard.add(mSetPos.getPosId());
			publicCard.add(4500);
			if (!isChis(mSetPos,chis))
				continue;
			publicCard.addAll(chis);
			mSetPos.addPublicCard(publicCard);
		}
		return false;
	}

	private boolean isChis (MJSetPos mSetPos,List<Integer> chis) {
		List<Integer> cardTypes = new ArrayList<Integer>();
		int cardType = 0;
		for (Integer chi : chis) {
			cardType = chi/100;
			if (cardType < 45)
				break;
			cardTypes.add(cardType);
		}
		if (cardTypes.size() != 3)
			return false;
		if (!CommMath.isContinuous(cardTypes))
			return false;
	
		MJCard mCard = null;
		List<MJCard> mCards = new ArrayList<MJCard>();
		for (Integer chi : chis) {
			mCard = new MJCard(chi);		
			if (mSetPos.getHandCard() != null && mSetPos.getHandCard().cardID == chi) {
				mCards.add(mCard);
				mSetPos.cleanHandCard();
			} else if (mSetPos.removePrivateCard(mCard) == 0) {
				break;
			} else {
				mCards.add(mCard);
			}
		}
		
		if (mCards.size() == 3) {	
			if (mSetPos.getPosId() == mSetPos.getMJSetRoom().getDPos()) {
				if (mSetPos.getHandCard() == null) {
					mSetPos.privateMoveHandCard();
				}
			}
			return true;
		}
		
		for (MJCard mjCard :mCards) {
			mSetPos.addPrivateCard(mjCard);
		}
		
		if (mSetPos.getPosId() == mSetPos.getMJSetRoom().getDPos()) {
			if (mSetPos.getHandCard() == null) {
				mSetPos.privateMoveHandCard();
			}
		}
		return true;
		
	}
	
	
}
