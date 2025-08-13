package com.ddm.server.business.global.mjbase.optype.impl.ting;

import com.ddm.common.cenum.mj.MJCEnum.YGMJCfg.YGMJWf;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_DDHu;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_DaDuiPeng;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Hu;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_SSBK;
import com.ddm.server.business.global.mjbase.*;
import com.ddm.server.business.global.mjbase.optype.impl.AbsTing;

import java.util.ArrayList;
import java.util.List;

/**
 * 余干麻将。
 * @author Huaxing
 *
 */
public class TingYGMJImpl extends AbsTing {


	public boolean tingHu(MJSetPos mSetPos,List<MJCard> allCardList, int cardType) {		
		if (MJActHuMrg.getDDHu(MJ_DDHu.DDHu_YG.value()).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getSsbk(MJ_SSBK.SSBK_YG.value()).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getDaPengDui(MJ_DaDuiPeng.PPHu_YG.value()).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		} else if (MJActHuMrg.getHu(MJ_Hu.PiHu_YG.value()).checkHuCard(mSetPos, allCardList, cardType)) {
			return true;
		}
		return false;
	}
	
	


	/**
	 * 检查听到的牌
	 * @param mSetPos
	 * @param allCardList
	 * @return
	 */
	public List<Integer> absCheckTingCard(MJSetPos mSetPos,List<MJCard> allCardList) {
		List<Integer> ret = new ArrayList<>();
		MJCardInit mInit = mSetPos.mjCardInit(true);
		if (null == mInit)
			return ret;
		if (mSetPos.jinTypes().size() <= 0)
			return ret;

		boolean isHu = true;
		boolean isWanfa = mSetPos.getRoom().getWanfa() == YGMJWf.DBH.ordinal() ? true : false;
		if (isWanfa) {
			isHu = tingHu(mSetPos,allCardList,mSetPos.jinTypes().get(0));
			if (!isHu)
				return ret;
			ret.addAll(mSetPos.jinTypes());	
		}

		// 遍历其他牌
		for (int type : HuUtil.CheckTypes) {
			isHu = tingHu(mSetPos,allCardList,type);
			if (isHu) {
				if (mSetPos.jinTypes().contains(type)) {
					continue;
				} else {
					if (!ret.contains(type))
						ret.add(type);
				}

			}

		}
		return ret;
	}

	
	
	

}
