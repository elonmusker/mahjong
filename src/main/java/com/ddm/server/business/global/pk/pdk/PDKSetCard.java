package com.ddm.server.business.global.pk.pdk;

import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker.PockerListType;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_WANFA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * 跑得快，设置牌
 * @author Huaxing
 *
 */
public class PDKSetCard {

	public ArrayList<Byte> leftCards = new ArrayList<Byte>(); // 扑克牌编号
	public ArrayList<Byte> backUpCards = new ArrayList<Byte>(); // 扑克牌编号
	private Random random;	
	@SuppressWarnings("unchecked")
	public PDKSetCard(PDKRoom<?> room){
		random = new Random();
		
		int cardNum = room.cfg.cardNum > 2 ? 2 : 1;
		
		this.leftCards = BasePockerLogic.getRandomPockerList(cardNum, 0, PockerListType.POCKERLISTTYPE_TWOEND);
		
		if (room.isWanFaByType(PDK_WANFA.PDK_WANFA_QUSANZHANG)) {
			//52变48
			for (int byte1 : room.getConfigMgr().getDeleteCard().get(room.cfg.cardNum + 1)) {
				BasePockerLogic.deleteSameCard(this.leftCards, (byte) byte1, false);
			}
			
			//48变45
			for (int i = 0; i < 3; i++) {
				int index = random.nextInt(this.leftCards.size());
				byte card = this.leftCards.get(index);
				// 不能去掉黑桃3
				if (card != 0x33) {
					this.leftCards.remove(index);
				}
			}
		} else {
			//去掉牌
			for (int byte1 : room.getConfigMgr().getDeleteCard().get(room.cfg.cardNum)) {
				BasePockerLogic.deleteSameCard(this.leftCards, (byte) byte1, false);
			}
		}
		
		
		
		this.backUpCards = (ArrayList<Byte>) this.leftCards.clone();
	}
	
	/*
	 * 洗牌
	 * **/
	@SuppressWarnings("unchecked")
	public void  onXiPai() {
		Collections.shuffle(this.leftCards);
		this.backUpCards = (ArrayList<Byte>) this.leftCards.clone();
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
	
	/**
	 * 发牌
	 * @param cnt
	 * @return
	 */
//	public Byte popCard(){
//		return this.leftCards.remove(random.nextInt(this.leftCards.size()));
//	}
}

