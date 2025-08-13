package com.ddm.server.business.global.pk.yglfl;

import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker.PockerListType;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * 余干六副里，设置牌
 * @author Huaxing
 *
 */
public class YGLFLSetCard {
                                                                                                                                                                                                                                                                                                                                               
	public ArrayList<Byte> leftCards = new ArrayList<Byte>(); // 扑克牌编号
	private Random random;	
	public YGLFLSetCard(YGLFLRoom<?> room){
		random = new Random();
		
		
		this.leftCards = BasePockerLogic.getRandomPockerList(6, 1, PockerListType.POCKERLISTTYPE_TWOEND);
		
		//去掉牌
		for (int byte1 : room.getConfigMgr().getDeleteCard()) {
			int count = BasePockerLogic.deleteSameCard(this.leftCards, (byte) byte1, false);
			if (count > 1) {
				for (int i = 0; i < count - 1; i++) {
					this.leftCards.add((byte) byte1);
				}
			}
		}
		
		this.onXiPai();
	}
	
	/**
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
	public ArrayList<Byte> popList(int cnt){
		ArrayList<Byte> ret = new ArrayList<Byte>();
		if(this.leftCards.size() <= 0) return ret;
		for (int i = 0; i < cnt; i++) {
			if(this.leftCards.size() <= 0) return ret;
			Byte byte1 = this.leftCards.remove(random.nextInt(this.leftCards.size()));
			ret.add(byte1);
		}
		return ret;
	}
}

