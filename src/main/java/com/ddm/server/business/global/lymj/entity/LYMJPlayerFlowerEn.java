package com.ddm.server.business.global.lymj.entity;

import com.ddm.server.business.global.mjbase.MJCard;

/**
 * 龙岩麻将玩家花牌实体
 * @author Huaxing
 *
 */
public class LYMJPlayerFlowerEn {
	private int posIdx;		//玩家位置
	private MJCard mjCard;	//麻将
	private int flowerNum;	//花牌数量
	
	public LYMJPlayerFlowerEn() {
		super();
	}
	public LYMJPlayerFlowerEn(int posIdx, int flowerNum) {
		super();
		this.posIdx = posIdx;
		this.flowerNum = flowerNum;
	}
	public LYMJPlayerFlowerEn(int posIdx, MJCard mjCard) {
		super();
		this.posIdx = posIdx;
		this.mjCard = mjCard;
	}
	public LYMJPlayerFlowerEn(int posIdx, MJCard mjCard, int flowerNum) {
		super();
		this.posIdx = posIdx;
		this.mjCard = mjCard;
		this.flowerNum = flowerNum;
	}
	public int getPosIdx() {
		return posIdx;
	}
	public void setPosIdx(int posIdx) {
		this.posIdx = posIdx;
	}
	public MJCard getMjCard() {
		return mjCard;
	}
	public void setMjCard(MJCard mjCard) {
		this.mjCard = mjCard;
	}
	public int getFlowerNum() {
		return flowerNum;
	}
	public void setFlowerNum(int flowerNum) {
		this.flowerNum = flowerNum;
	}
	@Override
	public String toString() {
		return "LYMJPlayerFlowerEn [posIdx=" + posIdx + ", mjCard=" + mjCard
				+ ", flowerNum=" + flowerNum + "]";
	}
	
	

	
	
}
