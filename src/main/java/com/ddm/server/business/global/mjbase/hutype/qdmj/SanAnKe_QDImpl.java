package com.ddm.server.business.global.mjbase.hutype.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.QDMJCfg.QDMJWf;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.HuKeUtil;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.hutype.HuCard;
import com.ddm.server.business.global.mjbase.hutype.abs.AbsHuCard;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 三暗刻
 * @author Huaxing
 *
 */
public class SanAnKe_QDImpl extends AbsHuCard implements HuCard {

	@Override
	public boolean checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType) {
		// 检查是否吃
		if (!checkType(mSetPos))
			return false;
		boolean isWanfa = mSetPos.getRoom().getWanfa() == QDMJWf.LaiZi.ordinal() ? true : false;
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, isWanfa);
		if (null == mCardInit)
			return false;
		return HuKeUtil.getInstance().checkKeHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin());

	}

	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private boolean checkType(MJSetPos mSetPos) {
		
		MJCardInit mCardInit = mSetPos.mjCardInit(mSetPos.allCards(), true);
		if (null == mCardInit)
			return false;
		
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(mSetPos.getPublicCardList());
		//检查公共牌里面是否有吃
		int count = 0;
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			if ( type == OpType.AnGang.value() ) {
				count++;
			}
		}
		
		if (mSetPos.sizePrivateCard() < (3 - count) * 3 ) {
			return false;
		}
		
		Collections.sort(mCardInit.getAllCardInts(), new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
            	// 从小到大
                return o1 - o2;
            }
        });
		
		Map<Integer, Long> map = mCardInit.getAllCardInts().stream().collect(
				Collectors.groupingBy(p -> p, Collectors.counting()));
		if (null == map)
			return false;
		int jinSize = mCardInit.getJins().size();
		for (Integer key : map.keySet()) {
			if (map.get(key) >= 3) {
				count++;
			}else{
				if (jinSize + map.get(key) >= 3) {
					count++;
					jinSize -= 3 -map.get(key);
				}
			}
		}
		
		return count >= 3;
	}

	@Override
	public ReturnHuEnum checkHuCard(MJSetPos mSetPos, List<MJCard> allCardList,
			int cardType, OpHuEnum opHuEnum) {
		// 检查是否吃
		if (!checkType(mSetPos))
			return ReturnHuEnum.Not;
		boolean isWanfa = mSetPos.getRoom().getWanfa() == QDMJWf.LaiZi.ordinal() ? true : false;
		MJCardInit mCardInit = mCardInit(mSetPos, allCardList, cardType, isWanfa);
		if (null == mCardInit)
			return ReturnHuEnum.Not;
		
		if (HuKeUtil.getInstance().checkKeHu(mCardInit.getAllCardInts(),mCardInit.getTotalJin())) {
			
			return ReturnHuEnum.SanAnKe_QD;
		}
		
		return ReturnHuEnum.Not;
	}
}
