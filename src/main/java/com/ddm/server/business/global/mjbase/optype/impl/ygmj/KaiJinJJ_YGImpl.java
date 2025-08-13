package com.ddm.server.business.global.mjbase.optype.impl.ygmj;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.mjbase.optype.KaiJin;

/**
 * 开金
 * 进金
 * @author Huaxing
 *
 */
public class KaiJinJJ_YGImpl implements KaiJin {
	/**
	 * 开金
	 * 
	 * @param isNormalMo
	 * @return
	 */
	public void getKaiJinCard(AbsMJSetRoom set) {
		if (set.getMJSetCard().sizeJinCard() == set.getJinCardNum()) {
			set.kaiJinNotify(set.getMJSetCard().getJin(),backJinJin(set.getMJSetCard().getJin()));
			return;
		}
		kaiJinCard(set);
		getKaiJinCard(set);
	}
	
	
	private void kaiJinApplique (AbsMJSetRoom set,MJCard mCard) {
		if (null == mCard)
			return;
		if (mCard.type < set.getMJSetCard().getHuaType())
			return;
		AbsMJSetPos setPos = set.getMJSetPos(set.getDPos());
		setPos.getmSetPos().addOutCardIDs(mCard.cardID);
		setPos.getmSetPos().addHua(mCard.cardID);
		set.MJApplique(set.getDPos());
	}

	
	public void kaiJinCard (AbsMJSetRoom set) {
		MJCard card = set.getMJSetCard().pop(false);
		if(null == card)
			return;
		if (card.type < set.getMJSetCard().getHuaType()) {
			if (set.getMJSetCard().addJinCard(jinJin(card))) {
				return;
			}
			kaiJinCard(set);
		}
		kaiJinApplique(set,card);
		kaiJinCard(set);
	}
	

	/**
	 * 进金
	 * @param card
	 * @return
	 */
	public MJCard jinJin (MJCard card) {
		//牌类型
		int type = card.type /10;
		//牌大小
		int size = (card.cardID % 1000)/100;
		int tem = size;
		//如果是箭牌类型
		if (card.type >=45) {
			//牌 >= 7 就是白板
			if (size >= 7) {
				// 进金为 红中
				size = 5;	
			}
		} else if (card.type > 40) {
			//如果是风牌
			//牌 >= 4 就是 北风
			if (size >= 4) {
				//进金为 东风
				size = 1;	
			}
		} else {
			//如果是 万条筒
			//牌 >= 9 就是 九 万条筒
			if (size >= 9) {
				// 进金为 一 万条筒
				size = 1;
			}
		}
		if (tem == size) {
			size++;
		}
		int cardId = (type * 10+size)*100 + 1;
		return new MJCard(cardId);
	}	
	
	/**
	 * 退金
	 * @param card
	 * @return
	 */
	public MJCard backJinJin (MJCard card) {
		//牌类型
		int type = card.type /10;
		//牌大小
		int size = (card.cardID % 1000)/100;
		int tem = size;
		//如果是箭牌类型
		if (card.type >=45) {
			//牌 >= 5 就是 红中
			if (size <= 5) {
				// 退金为 白板
				size = 7;	
			} 
		} else if (card.type > 40) {
			//如果是风牌
			//牌 >= 1 就是 东风
			if (size <= 1) {
				//退金为 北风
				size = 4;	
			}
		} else {
			//如果是 万条筒
			//牌 >= 1 就是 一 万条筒
			if (size <= 1) {
				// 退金为 九 万条筒
				size = 9;
			} 
		}
		if (tem == size) {
			size --;
		}
		
		
		int cardId = (type * 10+size)*100 + 1;
		return new MJCard(cardId);
	}
	
	
}
