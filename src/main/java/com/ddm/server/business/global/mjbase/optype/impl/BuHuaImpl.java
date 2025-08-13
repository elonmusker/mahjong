package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.BuHua;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BuHuaImpl implements BuHua {

	public void privateCardApplique(MJSetPos mSetPos) {
		boolean isBuHua = false;



		Iterator<MJCard> it = mSetPos.getPrivateCard().iterator(); // 创建迭代器
		while (it.hasNext()) { // 循环遍历迭代器
			
			MJCard mCard = it.next();
			if (mCard.type >= mSetPos.getMJSetCard().getHuaType()) {
				addHua(mSetPos, mCard);
				isBuHua = true;
				it.remove();
			}
		}

		if (mSetPos.getHandCard() != null) {
			if (mSetPos.getHandCard().type >= mSetPos.getMJSetCard().getHuaType()) {
				addHua(mSetPos, mSetPos.getHandCard());
				isBuHua = true;
				
				MJCard mCard = mSetPos.getMJSetCard().pop(false);
				if (null == mCard)
					return;
				mSetPos.setHandCard(mCard);
				
			}
		}
		if (!isBuHua)
			return;
		int cnt = mSetPos.getMJSetCard().getCardSize() - mSetPos.getPrivateCard().size();
		if (cnt > 0) {
			List<MJCard> popList = mSetPos.getMJSetCard().popList(cnt);
			for (MJCard mCard : popList) {
				mSetPos.addPrivateCard(mCard);
			}
		}

		mSetPos.getMJSetRoom().MJApplique(mSetPos.getPosId());
	}

	public boolean checkApplique(MJSetPos mSetPos) {
		Map<Boolean, List<MJCard>> mCardMap = mSetPos
				.allCards()
				.stream()
				.collect(
						Collectors.partitioningBy(mCard -> mCard.getType() >= mSetPos
								.getMJSetCard().getHuaType()));

		if (null == mCardMap)
			return false;

		if (mCardMap.get(true).size() > 0)
			return true;

		return false;
	}

	/**
	 * 首牌补花
	 * 
	 * @param mSetPos
	 */
	public void handCardApplique(MJSetPos mSetPos) {
		MJCard mHCard = mSetPos.getHandCard();
		if (null == mHCard)
			return;
		if (mHCard.type < mSetPos.getMJSetCard().getHuaType())
			return;
		MJCard mCard = mSetPos.getMJSetCard().pop(false);
		if (null == mCard) {
			mSetPos.getMJSetRoom().setHuangPos(mSetPos.getPosId());
			mSetPos.getMJSetRoom().endSet();
			return;
		}
		mSetPos.setHandCard(mCard);
		addHua(mSetPos, mHCard);
		mSetPos.getMJSetRoom().MJApplique(mSetPos.getPosId());
		handCardApplique(mSetPos);

	}

	private void addHua(MJSetPos mSetPos, MJCard mCard) {
		if (mCard.type >= mSetPos.getMJSetCard().getHuaType()) {
			mSetPos.addHua(mCard.cardID);
			mSetPos.addOutCardIDs(mCard.cardID);
		}
	}

}
