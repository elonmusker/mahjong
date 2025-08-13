package com.ddm.server.business.global.mjbase.hutype.impl;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.hutype.QiangGangHuCard;

import java.util.List;

/**
 * 抢杠胡
 * @author Huaxing
 *
 */
public class QiangGangHuCardImpl implements QiangGangHuCard{

	@Override
	public boolean qiangGangHu(AbsMJSetPos aSetPos) {
		MJSetPos mSetPos = aSetPos.getmSetPos();
		recvQiangGang(aSetPos);		
		mSetPos.setHandCard(new MJCard(mSetPos.getMJSetRoom().getLastOpCard()));
		return true;
	}

	
	public void recvQiangGang(AbsMJSetPos aSetPos) {
		int pos = aSetPos.getSet().getLastOpPos();
		if (pos <= -1)
			return ;
		MJSetPos mSetPos = aSetPos.getSet().getMJSetPos(pos).getmSetPos();
		if (null == mSetPos)
			return;
		int type = mSetPos.getMJSetRoom().getLastOpCard() / 100;
		Integer cardID = mSetPos.getMJSetRoom().getLastOpCard();
		List<Integer> prePublicCard = null;
		for (int i = 0; i < mSetPos.sizePublicCardList(); i++) {
			prePublicCard = mSetPos.getPublicCardList().get(i);
			if (prePublicCard.get(0) == OpType.Gang.value()) {
				if (prePublicCard.get(2) / 100 == type) {
					break;
				}
			}
		}
		// peng <- gang
		if (null != prePublicCard) {
			prePublicCard.set(0, OpType.Peng.value());
			prePublicCard.remove(cardID);
		}
	}

}
