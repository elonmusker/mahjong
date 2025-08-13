package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.YiZhangHuaHu;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 一张花
 * @author Huaxing
 *
 */
public class YiZhangHuaImpl implements YiZhangHuaHu {

	public boolean checkYiZhangHua(MJSetPos mSetPos,List<MJCard> allCardList,MJCardCfg mCfg,int cardType) {
		Map<Boolean, List<Integer>> partitioned = mSetPos.getOutCardIDs().stream().collect(
				Collectors.partitioningBy(e -> e / 1000 >= mCfg.ordinal()));
		if (null == partitioned)
			return false;
		if (partitioned.get(true).size() == 1)
			return HuUtil.getInstance().checkZiMoHu(mSetPos,allCardList, true,cardType);
		return false;
	}
}
