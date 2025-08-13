package com.ddm.common.proto.c2s.cclass.lymj;



import com.ddm.common.cenum.mj.MJCEnum.HuType;

import java.util.ArrayList;
import java.util.List;

public class LYMJCard_Recoed {
	private HuType huType = HuType.NotHu; // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
	private List<Integer> huCardList = new ArrayList<>(); //最终胡牌的列表
	private List<List<Integer>> publicCardList = new ArrayList<>(); 
	private int huCard = 0;//最终胡的卡
//	private int gangPoint = 0; //杠积分
//	private int huPoint = 0; // 胡积分
//	private int huaPoint = 0;//花积分
//	private int bingPoint = 0;//分饼积分
	private int flashPoint = 0; // 闪电出牌数量
	
	
	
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
//	public int getGangPoint() {
//		return gangPoint;
//	}
//	public void setGangPoint(int gangPoint) {
//		this.gangPoint = gangPoint;
//	}
//	public int getHuPoint() {
//		return huPoint;
//	}
//	public void setHuPoint(int huPoint) {
//		this.huPoint = huPoint;
//	}
//	public int getHuaPoint() {
//		return huaPoint;
//	}
//	public void setHuaPoint(int huaPoint) {
//		this.huaPoint = huaPoint;
//	}
//	public int getBingPoint() {
//		return bingPoint;
//	}
//	public void setBingPoint(int bingPoint) {
//		this.bingPoint = bingPoint;
//	}
	public int getFlashPoint() {
		return flashPoint;
	}
	public void setFlashPoint(int flashPoint) {
		this.flashPoint = flashPoint;
	}
	
	
	
	
	
	
}
