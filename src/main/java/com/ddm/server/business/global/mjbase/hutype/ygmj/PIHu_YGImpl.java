package com.ddm.server.business.global.mjbase.hutype.ygmj;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.YGMJCfg.YGMJWf;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.List;

/**
 * 普通单吊：手中吃牌碰牌或者杠牌剩下只有最后一张牌，待自摸或经人打出成对而胡的情况；
 * 带宝平胡：有宝代替，组成的基本胡牌牌型；
 * 德国平胡：没有宝，或者宝当本身在用的平胡
 * @author Administrator
 *
 */
public class PIHu_YGImpl extends AbsHuCard  implements HuCard {
	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		boolean isWanfa = mSetPos.getRoom().getWanfa() == YGMJWf.DBH.ordinal() ? true : false;

		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, isWanfa);
		if (null == mCardInit)
			return false;
		return Hu_YGUtil.getInstance().checkHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin());
	}

	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {		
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
			if (Hu_YGUtil.getInstance().checkHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin())) {
				if(mCardInit.getAllCardInts().size() + mCardInit.getTotalJin() == 2) {
					if (mCardInit.getTotalJin() == 2) {
						// 如果只有两个宝，宝牌单吊
						// 宝牌单吊
						return ReturnHuEnum.DanDiao_Jin;
					} else if (mCardInit.getAllCardInts().size() == 2) {
						// 如果 牌类型 > 0 ,并且是金牌类型  ,并且 总两张。
						Integer cardTypeTmp = mCardInit.getAllCardInts().get(0);
						if (mSetPos.jinTypes().contains(cardTypeTmp)) {
							return ReturnHuEnum.DanDiao_Jin;
						}
					}
					//普通单吊
					return ReturnHuEnum.DanDiao;
				}
				// 德国平胡
				return ReturnHuEnum.Not_Jin;
			}
		} else {
			if (Hu_YGUtil.getInstance().checkHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin())) {
				if(mCardInit.getAllCardInts().size() + mCardInit.getTotalJin() == 2) {
					if (mCardInit.getTotalJin() == 2) {
						// 如果只有两个宝，宝牌单吊
						// 宝牌单吊
						return ReturnHuEnum.DanDiao_Jin;
					} else if (mCardInit.getAllCardInts().size() == 2) {
						// 如果 牌类型 > 0 ,并且是金牌类型  ,并且 总两张。
						Integer cardTypeTmp = mCardInit.getAllCardInts().get(0);
						if (mSetPos.jinTypes().contains(cardTypeTmp)) {
							return ReturnHuEnum.DanDiao_Jin;
						}
					}
					//普通单吊
					return ReturnHuEnum.DanDiao;
				}
				// 宝牌归位
				MJCardInit mInit = mCaiGui(mCardInit.getAllCardInts(),mCardInit.getJins(), mCardInit.getTotalJin());
				if (mInit != null) {
					if (Hu_YGUtil.getInstance().checkHu(mInit.getAllCardInts(),mInit.getTotalJin())) {
						// 德国平胡
						return ReturnHuEnum.Not_Jin;
					}
				}
				// 带宝平胡
				return ReturnHuEnum.Normal;
			}
		}
		return ReturnHuEnum.Not;
	}

}
