package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.GangCard;

import java.util.List;

public class GangCardImpl implements GangCard {

	@Override
	public boolean checkGangCard(MJSetPos mSetPos) {
		int buGang = checkBuGang(mSetPos,mSetPos.getPublicCardList(),
				mSetPos.getHandCard().type, mSetPos.getHandCard().cardID);
		if (buGang != 0)
			return true;
		for (int i = 0, size = mSetPos.sizePrivateCard(); i < size; i++) {
			buGang = checkBuGang(mSetPos,mSetPos.getPublicCardList(), mSetPos
					.getPrivateCard().get(i).type, mSetPos.getPrivateCard()
					.get(i).cardID);
			if (buGang != 0) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 补杠
	 * 
	 * @param publicCardList
	 *            已经亮出的牌
	 * @param type
	 *            牌类型
	 * @param cardID
	 *            牌号
	 * @return
	 */
	private int checkBuGang(MJSetPos mSetPos,List<List<Integer>> publicCardList, int type,
			int cardID) {
		if (mSetPos.jinTypes().contains(type))
			return 0;
		List<Integer> prePublicCard = null;
		for (int i = 0; i < publicCardList.size(); i++) {
			prePublicCard = publicCardList.get(i);
			if (prePublicCard.get(0) == OpType.Peng.value()) {
				if (prePublicCard.get(2) / 100 == type) {
					mSetPos.setOpCardId(cardID);
					return cardID;
				}
			}
		}
		return 0;
	}

	@Override
	public boolean doBuGang(MJSetPos mSetPos) {
		if (doBuGang(mSetPos.getHandCard().type, mSetPos.getHandCard().cardID,
				mSetPos.getPublicCardList(), mSetPos)) {
			return true;
		}
		for (int i = 0, size = mSetPos.sizePrivateCard(); i < size; i++) {
			if (doBuGang(mSetPos.getPrivateCard().get(i).type, mSetPos
					.getPrivateCard().get(i).cardID,
					mSetPos.getPublicCardList(), mSetPos)) {
				return true;
			}
		}
		return false;
	}

	// 点 补杠
	private boolean doBuGang(int type, int cardID,
			List<List<Integer>> publicCardList, MJSetPos mSetPos) {
		// 搜集碰
		int gangCard = 0;
		List<Integer> prePublicCard = null;
		for (int i = 0; i < publicCardList.size(); i++) {
			prePublicCard = publicCardList.get(i);
			if (prePublicCard.get(0) == OpType.Peng.value()) {
				if (prePublicCard.get(2) / 100 == type) {
					gangCard = cardID;
					break;
				}
			}
		}
		if (null == prePublicCard)
			return false;

		// peng -》gang
		if (null != prePublicCard) {
			if (gangCard == cardID) {
				prePublicCard.set(0, OpType.Gang.value());
				prePublicCard.add(cardID);
			} else {
				return false;
			}
		}

		if (mSetPos.getHandCard().cardID == cardID) {
			// 清理手牌
			mSetPos.cleanHandCard();
		} else {
			mSetPos.removePrivateCard(new MJCard(cardID));
			mSetPos.addPrivateCard(mSetPos.getHandCard());
			mSetPos.cleanHandCard();
		}
		mSetPos.setOpCardId(0);
		return true;
	}

}
