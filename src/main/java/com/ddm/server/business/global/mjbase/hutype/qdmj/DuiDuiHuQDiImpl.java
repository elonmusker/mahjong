package com.ddm.server.business.global.mjbase.hutype.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.HuKeUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 碰碰对 不能吃，手上也不能有顺子，可以通过碰和杠。
 * 
 * @author Huaxing
 *
 */
public class DuiDuiHuQDiImpl extends AbsHuCard implements HuCard {

	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		// 检查是否吃
		if (!checkChi(mSetPos))
			return false;
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return false;
		return HuKeUtil.getInstance().checkKeHu(mCardInit.getAllCardInts(),
				mCardInit.getTotalJin());

	}

	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private boolean checkChi(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			if (type == OpType.Chi.value() || type == OpType.NiuPai.value()) {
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
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, true);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		if (mCardInit.sizeJins() == 0) {
			// 如果无财
			if (HuKeUtil.getInstance().checkKeHu(mCardInit.getAllCardInts(),
					mCardInit.getTotalJin())) {
				return ReturnHuEnum.Not_Jin;
			}
		} else {
			if (HuKeUtil.getInstance().checkKeHu(mCardInit.getAllCardInts(),
					mCardInit.getTotalJin())) {
				// 如果有财检查是否财归
				for (int i = mCardInit.getTotalJin() - 1; i >= 0; i--) {
					MJCardInit mInit = mCaiGui(mCardInit.getAllCardInts(),
							mCardInit.getJins(), i + 1);
					if (mInit != null) {
						if (HuKeUtil.getInstance().checkKeHu(
								mInit.getAllCardInts(), mInit.sizeJins())) {
							return ReturnHuEnum.valueOf(3 + i);
						}
					}
				}
				return ReturnHuEnum.Normal;
			}
		}
		return ReturnHuEnum.Not;
	}
}
