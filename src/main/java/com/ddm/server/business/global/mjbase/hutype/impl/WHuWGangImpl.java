package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.WHuWGangHu;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 无花无杠
 * @author Huaxing
 *
 */
public class WHuWGangImpl implements WHuWGangHu {

	@Override
	public boolean checkWHuWGang(MJSetPos mSetPos,List<MJCard> allCardList, MJCardCfg mCfg,int cardType) {
		Map<Boolean, List<Integer>> partitioned = mSetPos
				.getOutCardIDs()
				.stream()
				.collect(
						Collectors.partitioningBy(e -> e / 1000 >= mCfg
								.ordinal()));
		if (null == partitioned)
			return false;

		for (List<Integer> pCardList : mSetPos.getPublicCardList()) {
			if (pCardList.get(0) == OpType.AnGang.value()
					|| pCardList.get(0) == OpType.Gang.value()
					|| pCardList.get(0) == OpType.JieGang.value())
				return false;

		}

		if (partitioned.get(true).size() == 0)
			return HuUtil.getInstance().checkZiMoHu(mSetPos,allCardList, true,cardType);
		return false;
	}
}
