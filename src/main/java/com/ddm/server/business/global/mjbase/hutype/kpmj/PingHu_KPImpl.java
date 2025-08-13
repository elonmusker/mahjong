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
public class PingHu_KPImpl extends AbsQYS_KPMJ  implements HuCard {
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
		MJCardInit mCardInit = this.mCardInit(mSetPos, allCardList, cardType, false);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		// 检查胡
		if (HuUtil.getInstance().checkHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin())) {
			// 检查听牌是否 > 1
			if (mSetPos.getTingList().size() == 1) {
				// 检查纯色龙
				if (this.checkQysKPMJ(mCardInit.getAllCardInts())) {
					// 检查边坎吊
					ReturnHuEnum rHuEnum = this.checkBKT(mCardInit.getAllCardInts(),cardType);
					if (ReturnHuEnum.Bian_Hu.equals(rHuEnum)) {
						// 清一色，边胡
						return ReturnHuEnum.QYS_Bian_Hu;
					} else if (ReturnHuEnum.Kan_Hu.equals(rHuEnum)) {
						//清一色，坎胡
						return ReturnHuEnum.QYS_Kan_Hu;
					} else {
						//清一色，吊胡
						return ReturnHuEnum.QYS_Diao_Hu;
					}
				} else {
					// 检查边坎吊
					return this.checkBKT(mCardInit.getAllCardInts(),cardType);
				}
			} else {
				// 检查是否纯色龙
				if (this.checkQysKPMJ(mCardInit.getAllCardInts())) {
					return ReturnHuEnum.QYS_Long;
				} else {
					return ReturnHuEnum.Normal;
				}
			}
		}
		return ReturnHuEnum.Not;
	}

	/**
	 * 首牌
	 * @return
	 */
	public int handCard (MJSetPos mSetPos,int cardType) {
		//检查牌类型
		if (cardType <= 0) {
			return cardType;
		}  else {
			// 获取首牌
			return mSetPos.getHandCard().type;
		}	
	}
	
	/**
	 * 检查边坎吊
	 */
	public ReturnHuEnum checkBKT (List<Integer> srcCards,int type) {
		//检查左顺子
		if (this.matchShunLeft(srcCards,type)) {
			System.out.println("------ : 1");
			return ReturnHuEnum.Bian_Hu;
		}
		//检查中间顺子
		if (this.matchShunMid(srcCards,type)) {
			System.out.println("------ : 2");

			return ReturnHuEnum.Kan_Hu;
		}
		//检查右顺子
		if (this.matchShunRight(srcCards,type)) {
			System.out.println("------ : 3");
			return ReturnHuEnum.Bian_Hu;
		}
		return ReturnHuEnum.Diao_Hu;
	}
	
	/**
	 * 检查左顺子
	 * @param srcCards 牌
	 * @param type 类型
	 * @return
	 */
	public boolean matchShunLeft(List<Integer> srcCards, Integer type) {
		List<Integer> newMatched = new ArrayList<>();
		if (type % 10 + 1 > 9 || type % 10 + 2 > 9)
			return false;
		Integer right1 = type + 1;
		Integer right2 = type + 2;
		newMatched.add(type);
		newMatched.add(right1);
		newMatched.add(right2);
		// 检查顺子，是否牌靠左边
		if (srcCards.containsAll(newMatched)) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 检查中间顺子
	 * @param srcCards 牌
	 * @param type 类型
	 * @return
	 */
	public boolean matchShunMid(List<Integer> srcCards, Integer type) {
		List<Integer> newMatched = new ArrayList<>();
		if (type % 10 + 1 > 9 || type % 10 - 1 < 1)
			return false;
		Integer right1 = type + 1;
		Integer left1 = type - 1;
		newMatched.add(right1);
		newMatched.add(type);
		newMatched.add(left1);
		// 检查顺子，是否牌靠中间
		if (srcCards.containsAll(newMatched)) {
			return true;
		} else {
			return false;
		}
	}
	
	/**
	 * 检查右顺子
	 * @param srcCards 牌
	 * @param type 类型
	 * @return
	 */
	public boolean matchShunRight(List<Integer> srcCards, Integer type) {
		List<Integer> newMatched = new ArrayList<>();
		if (type % 10 - 1 < 1 || type % 10 - 2 < 1)
			return false;
		Integer left1 = type - 1;
		Integer left2 = type - 2;
		newMatched.add(left1);
		newMatched.add(left2);
		newMatched.add(type);
		// 检查顺子，是否牌靠右边
		if (srcCards.containsAll(newMatched)) {
			return true;
		} else {
			return false;
		}
	}	
}
