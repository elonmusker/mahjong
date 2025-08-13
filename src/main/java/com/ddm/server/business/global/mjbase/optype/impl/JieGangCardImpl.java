package com.ddm.server.business.global.mjbase.optype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.JieGangCard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class JieGangCardImpl implements JieGangCard {

	@Override
	public boolean checkJieGangCard(MJSetPos mSetPos, int cardID) {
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
			if (map.get(type) >= 3)
				return true;
		}
		return false;
	}

	@Override
	public boolean doJieGang(MJSetPos mSetPos) {
		int lastOutCard = mSetPos.getMJSetRoom().getLastOutCard();

		int fromPos = mSetPos.getMJSetCard().getCardByID(lastOutCard).ownnerPos;

		boolean ret = false;
		List<Integer> publicCard = new ArrayList<>();
		publicCard.add(OpType.JieGang.value());
		publicCard.add(fromPos);
		publicCard.add(lastOutCard);

		// 搜集牌
		int type = lastOutCard / 100;
		List<MJCard> tmp = new ArrayList<>();
		for (int i = 0; i < mSetPos.sizePrivateCard(); i++) {
			if (type == mSetPos.getPrivateCard().get(i).type) {
				tmp.add(mSetPos.getPrivateCard().get(i));
				if (tmp.size() >= 3) {
					ret = true;
					break;
				}
			}
		}

		if (ret) {
			publicCard.add(tmp.get(0).cardID);
			publicCard.add(lastOutCard);
			publicCard.add(tmp.get(1).cardID);
			publicCard.add(tmp.get(2).cardID);

			mSetPos.addPublicCard(publicCard);
			mSetPos.removeAllPrivateCard(tmp);

		}
		return ret;
	}

}
