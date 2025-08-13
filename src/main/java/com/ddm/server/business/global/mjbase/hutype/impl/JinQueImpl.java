package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.JinQueHu;

import java.util.List;

/**
 * 检查金雀
 * @author Huaxing
 *
 */
public class JinQueImpl implements JinQueHu{

	@Override
	public boolean checkJinQue(MJSetPos mSetPos,List<MJCard> allCardList,int cardType) {
		int jinCard = mSetPos.isJinCard();
		if (jinCard == 2) {
			return HuUtil.getInstance().checkZiMoHu(mSetPos,allCardList, false,cardType);
		} else if (jinCard == 3) {
			MJCardInit mint= mSetPos.mjCardInit(true);
			if (null == mint)
				return false;
			List<Integer> allCards = mint.getAllCardInts();
			allCards.add(mSetPos.jinTypes().get(0));
			allCards.add(mSetPos.jinTypes().get(0));
			return HuUtil.getInstance().checkZiMoHu(allCards, mSetPos.jinTypes(), 1, cardType);
		}
		return false;
	}


}
