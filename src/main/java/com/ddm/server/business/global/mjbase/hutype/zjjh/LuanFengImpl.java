package com.ddm.server.business.global.mjbase.hutype.zjjh;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 乱风
 * 只要全部是风牌，不需要城基本和牌牌型，可以“金”。
 * @author Huaxing
 *
 */
public class LuanFengImpl extends AbsHuCard implements HuCard {

	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		MJCardInit mCardInit= mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return false;
		if (!checkPublic(mSetPos)) {
			return false;
		}
			
		return checkLuanFeng(mSetPos,mCardInit);
	}

	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		MJCardInit mCardInit= mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		if (!checkPublic(mSetPos)) {
			return ReturnHuEnum.Not;
		}

		
		if (mCardInit.sizeJins() == 0) {
			//如果无财
			if (checkLuanFeng(mSetPos,mCardInit)) {
				return ReturnHuEnum.Normal;
			}
		} else {
			if (checkLuanFeng(mSetPos,mCardInit)) {
				//如果有财检查是否财归
				for (int i = mCardInit.getTotalJin()-1 ;i>=0;i--) {
					MJCardInit mInit =mCaiGui(mCardInit.getAllCardInts(),mCardInit.getJins(),i+1);
					if (mInit != null) {
						if (checkLuanFeng(mSetPos,mInit)) {
							return ReturnHuEnum.valueOf(3+i);
						}
					}
				}
				return ReturnHuEnum.Normal;
			}
		}
		return ReturnHuEnum.Not;
	}


	
	
	private boolean checkLuanFeng (MJSetPos mSetPos,MJCardInit mCardInit) {
		Map<Boolean, List<Integer>> partitioned = mCardInit.getAllCardInts()
				.stream()
				.collect(
						Collectors.partitioningBy(e -> e>= 40 && e<=49));
		if (null == partitioned)
			return false;

		int notFengSize = partitioned.get(false).size();
		if (notFengSize == 0) {
			return true;
		}
		return false;
	}

	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private boolean checkPublic(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			int cardType = publicCards.get(2);
			if (type == OpType.Chi.value()) {
				return false;
			} else {
				if (!(cardType>= 40 && cardType<=49)) {
					return false;
				}
			}
		}
		return true;
	}

}
