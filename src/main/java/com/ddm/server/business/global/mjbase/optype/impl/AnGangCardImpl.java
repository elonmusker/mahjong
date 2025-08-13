package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.AnGangCard;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

public class AnGangCardImpl implements AnGangCard {

	@Override
	public boolean checkAnGangCard(MJSetPos mSetPos, int specialCard) {
		int type = mSetPos.getHandCard() != null ? mSetPos.getHandCard().type
				: 0;
		Hashtable<Integer, Integer> typeCnt = new Hashtable<>();
		typeCnt.put(type, 1);
		boolean ret = false;
		for (int i = 0; i < mSetPos.sizePrivateCard(); i++) {
			int curType = mSetPos.getPrivateCard().get(i).type;
			int curCnt = typeCnt.getOrDefault(curType, 0) + 1;
			typeCnt.put(curType, curCnt);
			
			if (mSetPos.jinTypes().contains(curType))
				continue;
			if (curCnt >= 4 && curType < specialCard) {
				ret = true;
				break;
			}
		}
		return ret;
	}

	@Override
	public boolean doAnGang(MJSetPos mSetPos, int cardID) {
		int type = cardID / 100;
		boolean ret = false;
		List<Integer> publicCard = new ArrayList<>();
		int fromPos = mSetPos.getPosId();
		publicCard.add(OpType.AnGang.value());
		publicCard.add(fromPos);
		publicCard.add(cardID);

		// 搜集牌
		List<MJCard> tmp = new ArrayList<>();
		if (mSetPos.getHandCard().type == type) {
			tmp.add(mSetPos.getHandCard());
		}
		for (int i = 0; i < mSetPos.sizePrivateCard(); i++) {
			if (type == mSetPos.getPrivateCard().get(i).type) {
				tmp.add(mSetPos.getPrivateCard().get(i));
				if (tmp.size() >= 4) {
					ret = true;
					break;
				}
			}
		}

		if (ret) {
			// 增加亮牌
			publicCard.add(tmp.get(0).cardID);
			publicCard.add(tmp.get(1).cardID);
			publicCard.add(tmp.get(2).cardID);
			publicCard.add(tmp.get(3).cardID);

			mSetPos.addPublicCard(publicCard);
			mSetPos.removeAllPrivateCard(tmp);
			if (mSetPos.getHandCard().type != type) {
				mSetPos.addPrivateCard(mSetPos.getHandCard());
				mSetPos.sortCards();
			}
			mSetPos.cleanHandCard();
		}

		return ret;
	}

}
