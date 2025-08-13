package com.ddm.common.proto.c2s.cclass.xmmj;

/**
 * 玩家补花
 * @author Huaxing
 *
 */
public class XMMJPlayer_Applique {
	private int posIdx; //位置
	private long pid;   //用户ID
	private int mjCard; //牌
	
	
	
	public XMMJPlayer_Applique() {
		super();
	}
	public XMMJPlayer_Applique(int posIdx, long pid, int mjCard) {
		super();
		this.posIdx = posIdx;
		this.pid = pid;
		this.mjCard = mjCard;
	}
	public int getPosIdx() {
		return posIdx;
	}
	public void setPosIdx(int posIdx) {
		this.posIdx = posIdx;
	}
	public long getPid() {
		return pid;
	}
	public void setPid(long pid) {
		this.pid = pid;
	}
	public int getMjCard() {
		return mjCard;
	}
	public void setMjCard(int mjCard) {
		this.mjCard = mjCard;
	}
	@Override
	public String toString() {
		return "LYMJPlayer_Applique [posIdx=" + posIdx + ", pid=" + pid
				+ ", mjCard=" + mjCard + "]";
	}
	
	
}
