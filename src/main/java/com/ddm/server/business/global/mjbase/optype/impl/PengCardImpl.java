package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.PengCard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PengCardImpl implements PengCard {

	@Override
	public boolean checkPengCard(MJSetPos mSetPos, int cardID) {
		MJCardInit mInit= mSetPos.mjCardInit(true);
		if (null == mInit)
			return false;
		// 获取牌的类型
		int type = cardID / 100;
		// 检查是否有金
		if (mSetPos.jinTypes() != null && mSetPos.jinTypes().contains(type))
			return false;

		Map<Integer, Long> map = mInit.getAllCardInts().stream()
				.collect(Collectors.groupingBy(p -> p, Collectors.counting()));
		if (null == map)
			return false;
		if (map.containsKey(type)) {
			if (map.get(type) >= 2)
				return true;
		}
		return false;
	}

	@Override
	public boolean doPeng(MJSetPos mSetPos) {
		int cardID = mSetPos.getMJSetRoom().getLastOutCard();
		int fromPos = mSetPos.getMJSetCard().getCardByID(cardID).ownnerPos;

		boolean ret = false;
		List<Integer> publicCard = new ArrayList<>();
		publicCard.add(OpType.Peng.value());
		publicCard.add(fromPos);
		publicCard.add(cardID);

		// 搜集牌
		int type = cardID / 100;
		List<MJCard> tmp = new ArrayList<>();
		for (int i = 0; i < mSetPos.sizePrivateCard(); i++) {
			if (type == mSetPos.getPrivateCard().get(i).type) {
				tmp.add(mSetPos.getPrivateCard().get(i));
				if (tmp.size() >= 2) {
					ret = true;
					break;
				}
			}
		}

		if (ret) {
			publicCard.add(tmp.get(0).cardID);
			publicCard.add(cardID);
			publicCard.add(tmp.get(1).cardID);

			mSetPos.addPublicCard(publicCard);
			mSetPos.removeAllPrivateCard(tmp);
			mSetPos.privateMoveHandCard();

		}
		return ret;
	}

}
