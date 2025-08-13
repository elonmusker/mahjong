package com.ddm.server.business.global.mjbase.hutype.ygmj;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.YGMJCfg.YGMJWf;
import com.ddm.server.business.global.mjbase.HuKeUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 单吊碰碰胡：手中只有最后一张牌，其他牌全部杠掉了或者是碰掉了，待自摸或经人打出成对而胡的情况；
 * 德国碰碰胡：没有吃牌，全部都是由碰牌、杠牌、刻子加将牌组成，且没有宝，或者宝当本身在用；
 * 带宝碰碰胡：宝牌当任意牌使用碰碰胡；（属于德国分数牌型）
 * @author Huaxing
 *
 */
public class PPHu_YGImpl extends AbsHuCard implements HuCard {

	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		// 检查是否吃
		if (!checkChi(mSetPos))
			return false;
		boolean isWanfa = mSetPos.getRoom().getWanfa() == YGMJWf.DBH.ordinal() ? true : false;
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
	private boolean checkChi(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(mSetPos.getPublicCardList());
		//检查公共牌里面是否有吃
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			if (type == OpType.Chi.value()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		// 检查是否吃
		if (!checkChi(mSetPos))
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
			
			// 如果无财
			if (HuKeUtil.getInstance().checkKeHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin())) {
				if (mCardInit.getAllCardInts().size() + mCardInit.getTotalJin() == 2) {
					//单吊碰碰胡
					return ReturnHuEnum.PP_DD;
				} else {
					//德国碰碰胡
					return ReturnHuEnum.PP_Not;
				}
			}
		} else {
			if (HuKeUtil.getInstance().checkKeHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin())) {
				if (mCardInit.getAllCardInts().size() + mCardInit.getTotalJin() == 2) {
					//单吊碰碰胡
					return ReturnHuEnum.PP_DD;
				}
				// 如果有财检查是否财归
					MJCardInit mInit = mCaiGui(mCardInit.getAllCardInts(),mCardInit.getJins(), mCardInit.getTotalJin());
					if (mInit != null) {
						if (HuKeUtil.getInstance().checkKeHu(mInit.getAllCardInts(), mInit.sizeJins())) {
							//德国碰碰胡
							return ReturnHuEnum.PP_Not;
						}
					}
				return ReturnHuEnum.PP_Jin;
			}
		}
		return ReturnHuEnum.Not;
	}
}
