package com.ddm.server.business.global.mjbase.hutype;

import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;

import java.util.List;

public interface WHuWGangHu {
	public boolean checkWHuWGang(MJSetPos mSetPos,List<MJCard> allCardList,MJCardCfg mCfg,int cardType);

}
