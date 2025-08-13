package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.JinLongHu;

import java.util.List;

/**
 * 金龙
 * @author Huaxing
 *
 */
public class JinLongImpl implements JinLongHu {

	@Override
	public boolean checkLongQue(MJSetPos mSetPos,List<MJCard> allCardList,int cardType) {
		if (mSetPos.isJinCard() == 3) {
			return HuUtil.getInstance().checkZiMoHu(mSetPos,allCardList, false,cardType);
		}
		return false;
	}
	
	
}
