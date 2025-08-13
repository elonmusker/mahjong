package com.ddm.server.business.global.lymj;

public class LYMJPosPoint {
	
	private int huaGangPoint = 0;//花杠
	private int gangPoint = 0;//杠
	private int jieGangPoint = 0;
	private int huaPoint = 0;//花
	private int fenBingPoint = 0;//分饼
	private int huPoint = 0;//胡
	
	public int getHuaGangPoint() {
		return huaGangPoint;
	}
	public void setHuaGangPoint(int huaGangPoint) {
		this.huaGangPoint += huaGangPoint;
	}
	public int getGangPoint() {
		return gangPoint;
	}
	public void setGangPoint(int gangPoint) {
		this.gangPoint += gangPoint;
	}
	public int getJieGangPoint() {
		return jieGangPoint;
	}
	public void setJieGangPoint(int jieGangPoint) {
		this.jieGangPoint += jieGangPoint;
	}
	public int getHuaPoint() {
		return huaPoint;
	}
	public void setHuaPoint(int huaPoint) {
		this.huaPoint += huaPoint;
	}
	public int getFenBingPoint() {
		return fenBingPoint;
	}
	public void setFenBingPoint(int fenBingPoint) {
		this.fenBingPoint += fenBingPoint;
	}
	public int getHuPoint() {
		return huPoint;
	}
	public void setHuPoint(int huPoint) {
		this.huPoint += huPoint;
	}

	
	
}
