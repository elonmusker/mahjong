package com.ddm.server.business.global.mjbase.hutype;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;

import java.util.List;

public interface QingYiSeHu {
	public boolean checkQingYiSe(MJSetPos mSetPos,List<MJCard> allCardList,int cardType);
}
