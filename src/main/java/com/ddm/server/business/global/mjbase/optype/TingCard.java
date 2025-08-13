package com.ddm.server.business.global.mjbase.optype;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;

import java.util.List;

public interface TingCard {
	/**
	 * 检查听牌
	 * @param mInit
	 * @param Jins
	 * @return
	 */
	public List<Integer> checkTingCard(MJSetPos mSetPos,List<MJCard> allCardList);
	
	/**
	 * 检查是否只听金牌
	 * @param mInit
	 * @param Jins
	 * @return
	 */
	public List<Integer> tingJinCard (MJSetPos mSetPos,List<MJCard> allCardList);
	
	/**
	 * 检查听列表
	 * @param mSetPos
	 * @return
	 */
	public boolean checkTingList(MJSetPos mSetPos);
}
