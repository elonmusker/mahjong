package com.ddm.server.business.global.mjbase.optype;

import com.ddm.server.business.global.mjbase.MJSetPos;



/**
 * 碰牌
 * @author Huaxing
 *
 */
public interface PengCard {

	
	public boolean checkPengCard(MJSetPos mSetPos,int cardID);
	
	/**
	 * 点 碰牌
	 * @param cardID 牌ID
	 * @param fromPos 玩家位置
	 * @param privateCards 私有牌
	 * @param mPengCallBack 回调
	 * @return
	 */
	public boolean doPeng(MJSetPos mSetPos);

}
