package com.ddm.server.business.global.mjbase.hutype.kpmj;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 边坎吊
 * 平胡：普通平胡
 * 
 * @author Administrator
 *
 */
public class QYSLong_KPImpl extends AbsQYS_KPMJ  implements HuCard {
	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		MJCardInit mCardInit = this.mCardInit(mSetPos, allCardList, cardType, false);
		if (null == mCardInit)
			return false;
		return HuUtil.getInstance().checkHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin());
	}

	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {	
		// 检查听牌是否 > 1
		if (mSetPos.getTingList().size() > 1)
			return ReturnHuEnum.Not;
		MJCardInit mCardInit = this.mCardInit(mSetPos, allCardList, cardType, false);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		// 检查胡
		if (HuUtil.getInstance().checkHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin())) {
//			// 检查清一色
//			if (this.checkQYS(mSetPos,mCardInit,false)) {
//				// 检查边坎吊
//				ReturnHuEnum rHuEnum = this.checkBKT(mCardInit.getAllCardInts(),cardType);
//				if (ReturnHuEnum.Bian_Hu.equals(rHuEnum)) {
//					// 清一色，边胡
//					return ReturnHuEnum.QYS_Bian_Hu;
//				} else if (ReturnHuEnum.Kan_Hu.equals(rHuEnum)) {
//					//清一色，坎胡
//					return ReturnHuEnum.QYS_Kan_Hu;
//				} else {
//					//清一色，吊胡
//					return ReturnHuEnum.QYS_Diao_Hu;
//				}
//			} else {
//				// 检查边坎吊
//				return this.checkBKT(mCardInit.getAllCardInts(),cardType);
//			}
		}
		return ReturnHuEnum.Not;
	}
	
	public static void main(String[] args) {
		QYSLong_KPImpl qysLong_KPImpl = new QYSLong_KPImpl();
		List<Integer> allCards = new ArrayList<>();
		allCards.add(12);
		allCards.add(12);
		allCards.add(13);
		allCards.add(14);
		allCards.add(15);

		allCards.add(16);

		allCards.add(17);
		allCards.add(18);
		allCards.add(19);
		allCards.add(11);

		allCards.add(22);
		qysLong_KPImpl.checkQysKPMJ(allCards);
	}
	
}
