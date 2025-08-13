package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.server.business.global.mjbase.HuUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsQYS;

import java.util.List;

/**
 * 清一色
 * 
 * @author Huaxing
 *
 */
public class QingYiSeImpl extends AbsQYS {
	
	public boolean checkHuCard(MJSetPos mSetPos,List<MJCard> allCardList,int cardType) {
		MJCardInit mCardInit= mSetPos.mjCardInit(allCardList,false);
		if (null == mCardInit)
			return false;		
		
		if (checkQYS(mSetPos, mCardInit, false)) {
			return HuUtil.getInstance().checkZiMoHu(mSetPos, allCardList, false, cardType);
		}
		return false;
	}

	

	
}
