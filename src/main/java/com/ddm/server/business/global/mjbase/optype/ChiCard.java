package com.ddm.server.business.global.mjbase.optype;

import com.ddm.server.business.global.mjbase.MJSetPos;

/**
 * 吃牌
 * 
 * @author Huaxing
 *
 */
public interface ChiCard {

	public boolean checkChiCard(MJSetPos mSetPos, int cardId);

	public boolean doChi(MJSetPos mSetPos, int cardID);

}
