package com.ddm.server.business.global.mjbase.optype.impl.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.optype.impl.AbsTing;

import java.util.List;

public class KouTingQDImpl extends AbsTing  {
	
	public boolean tingHu(MJSetPos mSetPos,List<MJCard> allCardList, int cardType) {
		return MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos,allCardList,true, cardType);
	}

	/* （非 Javadoc）
	 * @see business.global.mjbase.optype.impl.AbsTing#checkTingList(business.global.mjbase.MJSetPos)
	 */
	@Override
	public boolean checkTingList(MJSetPos mSetPos) {
		
		//扣听是第一首摸牌后打出 算扣听
		if (mSetPos.getOutCardIDs().size() != 1) {
			return false;
		}
		
		
		List<List<Integer>> tempList = mSetPos.getPublicCardList();
		for (List<Integer> list : tempList) {
			if (list.get(0) == OpType.Chi.value() || list.get(0) == OpType.Peng.value() || list.get(0) == OpType.Gang.value()|| list.get(0) == OpType.JieGang.value()) {
				return false;
			}
		}
//		QDMJRoomSet set = (QDMJRoomSet) mSetPos.getMJSetRoom();
//		if (!set.checkTing(mSetPos.getPosId())) {
//			return false;
//		}
		
		// TODO 自动生成的方法存根
		return true;
	}
	
	

	

}
