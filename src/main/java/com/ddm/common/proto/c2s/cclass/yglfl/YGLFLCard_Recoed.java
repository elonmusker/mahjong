package com.ddm.common.proto.c2s.cclass.yglfl;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;
import java.util.List;

/**
 * 记录
 * **/

public class YGLFLCard_Recoed extends BaseSendMsg {
	private List<Byte> cardList = new ArrayList<>(); //最终胡牌的列表
	private int point = 0;//积分
	private int cardType = 0;//牛牛类型

	public List<Byte> getCardList() {
		return this.cardList;
	}
	public void setCardList(List<Byte> cardList) {
		this.cardList = cardList;
	}
	public int getPoint() {
		return this.point;
	}
	public void setPoint(int point) {
		this.point = point;
	}
	public int getCardType() {
		return this.cardType;
	}
	public void setCardType(int cardType) {
		this.cardType = cardType;
	}
}
