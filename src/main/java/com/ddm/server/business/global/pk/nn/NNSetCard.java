package com.ddm.server.business.global.pk.nn;

import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker.PockerListType;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;

import java.util.*;




/**
 * 十三水，设置牌
 * @author Huaxing
 *
 */
public class NNSetCard {

	public List<Byte> leftCards = new LinkedList<>(); // 扑克牌编号
	private Random random;	
	public NNSetCard(NNRoomSet<?> set){
		random = new Random();
		this.randomCard();
	}
	

	/**
	 * 洗牌
	 */
	public void randomCard(){
		this.leftCards = BasePockerLogic.getRandomPockerList(1, 0, PockerListType.POCKERLISTTYPE_AFIRST);
	}
	
	/*
	 * 洗牌
	 * **/
	public void  onXiPai() {
		Collections.shuffle(this.leftCards);
	}

	/**
	 * 发牌
	 * @param cnt
	 * @return
	 */
	public List<Byte> popList(int cnt){
		List<Byte> ret = new ArrayList<Byte>();
		for (int i = 0; i < cnt; i++) {
			Byte byte1 = this.leftCards.remove(random.nextInt(this.leftCards.size()));
			ret.add(byte1);
		}
		return ret;
	}
}

