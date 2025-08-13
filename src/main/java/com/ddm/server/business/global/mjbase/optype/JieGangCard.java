package com.ddm.server.business.global.mjbase.optype;

import com.ddm.server.business.global.mjbase.MJSetPos;

public interface JieGangCard {
	/**
	 * 接杠牌
	 * 
	 * @param privateCards
	 *            私有牌
	 * @param cardID
	 *            牌号
	 * @param Jins
	 *            所有金牌
	 * @return
	 */
	public boolean checkJieGangCard(MJSetPos mSetPos, int cardID);

	public boolean doJieGang(MJSetPos mSetPos);
}
