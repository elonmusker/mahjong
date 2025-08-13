package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.JinHuCard;

/**
 * 金倒
 * @author Huaxing
 *
 */
public class JinHuCardImpl implements JinHuCard {

	/**
	 * 检查几金倒
	 * 
	 * @param totalJin
	 * @return
	 */
	public boolean checkJinDao(MJSetPos mSetPos, int jin) {
		if (mSetPos.jinTypes().size() <= 0)
			return false;
		int totalJin = mSetPos.isJinCard();
		return totalJin == jin;
	}
}
