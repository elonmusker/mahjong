package com.ddm.server.business.global.mjbase.optype;

import com.ddm.server.business.global.mjbase.MJSetPos;

/**
 * 杠牌，补杠
 * 
 * @author Huaxing
 *
 */
public interface GangCard {

	/**
	 * 杠牌
	 * 
	 * @param publicCardList
	 *            已经亮出的牌
	 * @param handCard
	 *            首牌
	 * @param privateCards
	 *            私有牌
	 * @return
	 */
	public boolean checkGangCard(MJSetPos mSetPos);

	public boolean doBuGang(MJSetPos mSetPos);

}
