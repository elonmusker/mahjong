package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.WuShuiHu;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 无水胡
 * @author Huaxing
 *
 */
public class WuShuiHuImpl implements WuShuiHu {

	@Override
	public boolean checkWuShuiHu(MJSetPos mSetPos, List<MJCard> allCardList,
			int mCardType, int cardType) {
		Map<Boolean, List<Integer>> partitioned = mSetPos
				.getOutCardIDs()
				.stream()
				.collect(
						Collectors.partitioningBy(e -> e / 1000 >= mCardType));
		if (null == partitioned)
			return false;

		for (List<Integer> pCardList : mSetPos.getPublicCardList()) {
			if (pCardList.get(0) == OpType.AnGang.value()
					|| pCardList.get(0) == OpType.Gang.value()
					|| pCardList.get(0) == OpType.JieGang.value())
				return false;

		}

		if (partitioned.get(true).size() == 0) {
			int jinNum = mSetPos.isJinCard();
			if (jinNum > 0)
				return false;
			return HuUtil.getInstance().checkZiMoHu(mSetPos,allCardList, false,cardType);
		}
		return false;
	}

}
