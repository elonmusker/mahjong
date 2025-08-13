package com.ddm.server.business.global.mjbase.hutype;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;

import java.util.List;

public interface HuCard {
	public boolean checkHuCard(MJSetPos mSetPos,List<MJCard> allCardList,int cardType);

	public ReturnHuEnum checkHuCard(MJSetPos mSetPos,List<MJCard> allCardList,int cardType,OpHuEnum opHuEnum);
}
