package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJOpEnum.MJ_DDHu;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_QingYiSe;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsQYS;

import java.util.List;

/**
 * 豪华七对清一色
 * 
 * @author Huaxing
 *
 */
public class QingYiSeHDDImpl extends AbsQYS {
	
	public boolean checkHuCard(MJSetPos mSetPos,List<MJCard> allCardList,int cardType) {
		if (MJActHuMrg.getQingYiSe(MJ_QingYiSe.CHECK_QYS.value()).checkHuCard(mSetPos, allCardList, cardType)) {
			return MJActHuMrg.getDDHu(MJ_DDHu.HHDDHu.value()).checkHuCard(mSetPos, allCardList, cardType);
		}
		return false;
	}

	

	
	
}
