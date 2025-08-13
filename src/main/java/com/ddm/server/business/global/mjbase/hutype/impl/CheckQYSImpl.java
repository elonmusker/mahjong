package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsQYS;

import java.util.List;

public class CheckQYSImpl extends AbsQYS{

	public boolean checkQingYiSe(MJSetPos mSetPos,List<MJCard> allCardList,int cardType) {
		MJCardInit mCardInit= mSetPos.mjCardInit(allCardList,false);
		if (null == mCardInit)
			return false;
		return checkQYS(mSetPos, mCardInit, false);
	}

	
	
}
