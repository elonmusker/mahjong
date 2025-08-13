package com.ddm.server.business.global.mjbase.optype.impl.qdmj;

import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.NiuCard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NiuCardQDImpl implements NiuCard{
	private static ArrayList<List<Integer>> NIU_LIST = new ArrayList<List<Integer>>();
	static {
		NIU_LIST.add(Arrays.asList(41,42,43,44));
		NIU_LIST.add(Arrays.asList(45,46,47));
		NIU_LIST.add( Arrays.asList(41,42,21));
	}
	@Override
	public boolean checkNiuCard(MJSetPos mSetPos) {
		MJCardInit mInit =  mSetPos.mjCardInit(true);
		if (null == mInit)
			return false;
		if (!isFirstOut(mSetPos)) {
			return false;
		}
		if (mInit.getJins().size() >= 3) {
			return true;
		}
		for (List<Integer> list : NIU_LIST) {
			if (mInit.getAllCardInts().containsAll(list))
				return true;
			ArrayList<Integer> tempList = new ArrayList<>(list);
			for (Integer integer : list) {
				if (mInit.getAllCardInts().contains(integer)) {
					tempList.remove(integer);
				}
			}
			if (tempList.size() <= mInit.getJins().size() ) {
				return true;
			}
		}
				
		return false;
	}
	
	/**
	 * 是否首出
	 * */
	public boolean isFirstOut(MJSetPos mSetPos){
		if (mSetPos.getOutCardIDs().size() <= 0) {
			return true;
		}
		return false;
	}


//	public boolean doNiu(MJSetPos mSetPos) {
//		MJCardInit mInit =  mSetPos.mjCardInit(false);
//		if (null == mInit)
//			return false;
//		//检查玩家是否有 中发白 顺子
//		if (!mInit.getAllCardInts().containsAll(NIU_LIST))
//			return false;	
//		HBYXMJSetPos hSetPos = (HBYXMJSetPos) mSetPos.getMJSetPos();
//		
//		//检查用户是否有顺子
//		if (hSetPos.getChiList().size() <= 0)
//			return false;
//		
//		for (List<Integer> chis:hSetPos.getChiList()) {
//			List<Integer> publicCard = new ArrayList<>();
//			publicCard.add(OpType.Chi.value());
//			publicCard.add(mSetPos.getPosId());
//			publicCard.add(4500);
//			if (!isChis(mSetPos,chis))
//				continue;
//			publicCard.addAll(chis);
//			mSetPos.addPublicCard(publicCard);
//		}
//		return false;
//	}

//	private boolean isChis (MJSetPos mSetPos,List<Integer> chis) {
//		List<Integer> cardTypes = new ArrayList<Integer>();
//		int cardType = 0;
//		for (Integer chi : chis) {
//			cardType = chi/100;
//			if (cardType < 45)
//				break;
//			cardTypes.add(cardType);
//		}
//		if (cardTypes.size() != 3)
//			return false;
//		if (!CommMath.isContinuous(cardTypes))
//			return false;
//	
//		MJCard mCard = null;
//		List<MJCard> mCards = new ArrayList<MJCard>();
//		for (Integer chi : chis) {
//			mCard = new MJCard(chi);		
//			if (mSetPos.getHandCard() != null && mSetPos.getHandCard().cardID == chi) {
//				mCards.add(mCard);
//				mSetPos.cleanHandCard();
//			} else if (mSetPos.removePrivateCard(mCard) == 0) {
//				break;
//			} else {
//				mCards.add(mCard);
//			}
//		}
//		
//		if (mCards.size() == 3) {	
//			if (mSetPos.getPosId() == mSetPos.getMJSetRoom().getDPos()) {
//				if (mSetPos.getHandCard() == null) {
//					mSetPos.privateMoveHandCard();
//				}
//			}
//			return true;
//		}
//		
//		for (MJCard mjCard :mCards) {
//			mSetPos.addPrivateCard(mjCard);
//		}
//		
//		if (mSetPos.getPosId() == mSetPos.getMJSetRoom().getDPos()) {
//			if (mSetPos.getHandCard() == null) {
//				mSetPos.privateMoveHandCard();
//			}
//		}
//		return true;
//		
//	}
//	
	
	
	
//	public  boolean check_niu(ArrayList<Integer> cardList) {
//		ArrayList<Integer> laiziList = new ArrayList<>();
//		ArrayList<Integer> tempList = new ArrayList<>();
//		for (Integer integer : cardList) {
//			if (isJinCard(integer) ) {
//				laiziList.add(integer);
//			} else {
//				tempList.add(integer);
//			}
//		}
//
//		for (List<Integer> list: NIU_LIST) {
//			ArrayList<Integer> temp =  new ArrayList<>(list);
//			if (!temp.contains(tempList.get(0))) {
//				continue;
//			}
//			if (cardList.size() != temp.size()) {
//				continue;
//			}
//
//			temp.removeAll(tempList);
//			if (temp.size() == laiziList.size()) {
//				return true;
//			}
//		}
//
//
//		return false;
//	}
//	
//	/**
//	 * 是否是金牌
//	 * */
//	public boolean isJinCard(MJSetPos mSetPos, Integer integer) {
//		MJCard mjCard = new MJCard(integer);
//		if (mjCard == null || mSetPos.jinTypes() == null)
//			return false;
//		if (mSetPos.jinTypes().size() <= 0)
//			return false;
//		if (mSetPos.jinTypes().contains(mjCard.type)) {
//			return true;
//		}
//		return false;
//	}
}
