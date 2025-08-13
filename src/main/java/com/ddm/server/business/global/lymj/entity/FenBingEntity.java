package com.ddm.server.business.global.lymj.entity;

public class FenBingEntity {
	private int cardType;
	private int num;
	
	
	public FenBingEntity(int cardType, int num) {
		super();
		this.cardType = cardType;
		this.num = num;
	}
	public int getCardType() {
		return cardType;
	}
	public void setCardType(int cardType) {
		this.cardType = cardType;
	}
	public int getNum() {
		return num;
	}
	public void setNum(int num) {
		this.num = num;
	}
	
	
}
