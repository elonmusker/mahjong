package com.ddm.common.proto.c2s.cclass.basemj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;

import java.util.ArrayList;
import java.util.List;

public class BaseMJCard_Recoed {
	private HuType huType = HuType.NotHu; // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
	private List<Integer> huCardList = new ArrayList<>(); //最终胡牌的列表
	private List<List<Integer>> publicCardList = new ArrayList<>(); 
	private int huCard = 0;//最终胡的卡

	
	
	
	public HuType getHuType() {
		return huType;
	}
	public void setHuType(HuType huType) {
		this.huType = huType;
	}
	public List<Integer> getHuCardList() {
		return huCardList;
	}
	public void setHuCardList(List<Integer> huCardList) {
		this.huCardList = huCardList;
	}
	public List<List<Integer>> getPublicCardList() {
		return publicCardList;
	}
	public void setPublicCardList(List<List<Integer>> publicCardList) {
		this.publicCardList = publicCardList;
	}
	public int getHuCard() {
		return huCard;
	}
	public void setHuCard(int huCard) {
		this.huCard = huCard;
	}

	
	
	
	
	
	
}
