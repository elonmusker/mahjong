package com.ddm.common.proto.c2s.cclass.sss.entity;

/**
 * 十三水
 * 记录个人对比结果
 * @author Huaxing
 *
 */
public class PlayerResult {

	private long pid; //玩家id
	private int posIdx; //位置
	private int shui = 0;//积分
	
	public PlayerResult() {
		super();
	}
	public PlayerResult(long pid, int posIdx, int shui) {
		super();
		this.pid = pid;
		this.posIdx = posIdx;
		this.shui = shui;
	}
	@Override
	public String toString() {
		return "PlayerResult [pid=" + pid + ", posIdx=" + posIdx + ", shui="
				+ shui + "]";
	}
	public long getPid() {
		return pid;
	}
	public void setPid(long pid) {
		this.pid = pid;
	}
	public int getPosIdx() {
		return posIdx;
	}
	public void setPosIdx(int posIdx) {
		this.posIdx = posIdx;
	}
	public int getShui() {
		return shui;
	}
	public void setShui(int shui) {
		this.shui = shui;
	}
}
