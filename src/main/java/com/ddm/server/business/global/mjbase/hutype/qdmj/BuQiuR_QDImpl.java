package com.ddm.server.business.global.mjbase.hutype.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.QDMJCfg.QDMJWf;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.*;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 三暗刻
 * @author Huaxing
 *
 */
public class BuQiuR_QDImpl extends AbsHuCard implements HuCard {

	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		// 检查是否吃
		if (!checkType(mSetPos))
			return false;
		boolean isWanfa = mSetPos.getRoom().getWanfa() == QDMJWf.LaiZi.ordinal() ? true : false;
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, isWanfa);
		if (null == mCardInit)
			return false;
		return HuKeUtil.getInstance().checkKeHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin());

	}

	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private boolean checkType(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(mSetPos.getPublicCardList());
		//检查公共牌里面是否有吃
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			if (type == OpType.Chi.value()  || type == OpType.Peng.value() || type == OpType.JieGang.value()|| type == OpType.Gang.value()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		// 检查是否吃
		if (!checkType(mSetPos))
			return ReturnHuEnum.Not;
		boolean isWanfa = mSetPos.getRoom().getWanfa() == QDMJWf.LaiZi.ordinal() ? true : false;
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, isWanfa);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		
		if (HuUtil.getInstance().checkHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin())) {
			
			return ReturnHuEnum.BuQiuR_QD;
		}
		
		return ReturnHuEnum.Not;
	}
}
