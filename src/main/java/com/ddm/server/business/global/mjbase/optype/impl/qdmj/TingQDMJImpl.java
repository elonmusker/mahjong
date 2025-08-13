package com.ddm.server.business.global.mjbase.optype.impl.qdmj;

import com.ddm.common.cenum.mj.MJOpEnum.MJ_DaDuiPeng;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.impl.AbsTing;

import java.util.List;

/**
 * 麻将。
 * @author Huaxing
 *
 */
public class TingQDMJImpl extends AbsTing {


	public boolean tingHu(MJSetPos mSetPos,List<MJCard> allCardList, int cardType) {
		if (MJActHuMrg.getDDHu(MJActHuMrg.NORMAL).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos, allCardList, true, cardType)) {
			return true;
		}else if (MJActHuMrg.getDaPengDui(MJ_DaDuiPeng.DDH_QD.value()).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		}
		return false;
	}
	
}
