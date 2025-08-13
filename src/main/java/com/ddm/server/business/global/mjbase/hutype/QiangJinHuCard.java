package com.ddm.server.business.global.mjbase.hutype;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;

import java.util.List;

public interface QiangJinHuCard {
	public List<MJCard> qiangJinHuCard (MJSetPos setPos,int cardNum);
	
	public boolean doQiangJin (MJSetPos mSetPos,List<MJCard> qiangJinList);
}
