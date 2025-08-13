package com.ddm.server.business.global.mjbase.hutype.ygmj;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.YGMJCfg.YGMJWf;
import com.ddm.server.business.global.mjbase.HuDuiUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.List;

/**
 * 余干
 * 德国七对：也称七对，14张牌都是成双成对，没有单牌，也没有宝牌（或者宝牌当作原牌使用）
 * 带宝七对：宝牌当任意牌使用的七对。（属于德国分数牌型）
 * @author Huaxing
 *
 */
public class DDHu_YGImpl extends AbsHuCard implements HuCard {

	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		// 检查是否有碰杠吃
		if (mSetPos.sizePublicCardList() > 0)
			return false;
		boolean isWanfa = mSetPos.getRoom().getWanfa() == YGMJWf.DBH.ordinal() ? true : false;
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, isWanfa);
		if (null == mCardInit)
			return false;
		return HuDuiUtil.getInstance().checkDuiHu(mCardInit.getAllCardInts(),
				mCardInit.getTotalJin());
	}

	/**
	 * 1、无宝七对，宝牌当作原牌使用
	 * 2、带宝七对
	 */
	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		// 检查是否有碰杠吃
		if (mSetPos.sizePublicCardList() > 0)
			return ReturnHuEnum.Not;
		boolean isWanfa = mSetPos.getRoom().getWanfa() == YGMJWf.DBH.ordinal() ? true : false;
		// 检查是否平胡，并且胡任意牌。
		if (this.isAllHu(mSetPos) && cardType > 0) {
			isWanfa = false;
		}
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, isWanfa,false);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		
		if (mCardInit.sizeJins() == 0) {
			//如果无财 无宝七对
			if (HuDuiUtil.getInstance().checkDuiHu(mCardInit.getAllCardInts(), mCardInit.getTotalJin())) {
				return ReturnHuEnum.DD_Not;
			}
		} else {
			if (HuDuiUtil.getInstance().checkDuiHu(mCardInit.getAllCardInts(), mCardInit.getTotalJin())) {
				// 宝牌归位
				MJCardInit mInit =mCaiGui(mCardInit.getAllCardInts(),mCardInit.getJins(),mCardInit.getTotalJin());
				if (mInit != null) {	
					//宝牌当作原牌使用
					if (HuDuiUtil.getInstance().checkDuiHu(mInit.getAllCardInts(), mInit.sizeJins())) {
						return ReturnHuEnum.DD_Not;
					}
				}
				//带宝七对
				return ReturnHuEnum.DD_Jin;
			}
		}
		
		return ReturnHuEnum.Not;

	}
}
