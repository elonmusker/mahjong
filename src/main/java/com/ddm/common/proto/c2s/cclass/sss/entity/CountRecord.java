package com.ddm.common.proto.c2s.cclass.sss.entity;

/**
 * 统计战绩，计算战绩
 * @author Huaxing
 *
 */
public class CountRecord {
	public int pos; //位置
	public long pid;
	public int point; // 积分
	public int winCount = 0;// 赢场数
	public int loseCount = 0;// 输场数
	public int flatCount = 0;// 平场数
	

	public int getSumPoint() {
		return point;
	}
	public void setSumPoint(int point) {
		this.point = point;
	}
	public int getPos() {
		return pos;
	}
	public void setPos(int pos) {
		this.pos = pos;
	}
	public long getPid() {
		return pid;
	}
	public void setPid(long pid) {
		this.pid = pid;
	}
	public int getWin() {
		return winCount;
	}
	public void setWin(int winCount) {
		this.winCount = winCount;
	}
	public int getTransport() {
		return loseCount;
	}
	public void setTransport(int loseCount) {
		this.loseCount = loseCount;
	}
	public int getFlat() {
		return flatCount;
	}
	public void setFlat(int flatCount) {
		this.flatCount = flatCount;
	}
	
	
}
