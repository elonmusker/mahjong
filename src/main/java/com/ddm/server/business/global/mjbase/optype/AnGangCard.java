package com.ddm.server.business.global.mjbase.optype;

import com.ddm.server.business.global.mjbase.MJSetPos;

/**
 * 暗杠牌
 * 
 * @author Huaxing
 * @param <MJAnGangCallBack>
 *
 */
public interface AnGangCard {

	public boolean checkAnGangCard(MJSetPos mSetPos, int specialCard);

	/**
	 * 点 暗杠
	 * 
	 * @param cardID
	 *            牌ID
	 * @return
	 */
	public boolean doAnGang(MJSetPos mSetPos, int cardID);
}
