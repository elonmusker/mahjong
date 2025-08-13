package com.ddm.common.proto.c2s.cclass.basemj;

import java.util.ArrayList;
import java.util.List;

public class BaseMJRoom_SetRound{
	// 本次等待
	private int waitID = 0; // 当前第几次等待操作
	private int startWaitSec = 0; //开始等待时间
	private final List<BaseMJRoom_RoundPos> opPosList = new ArrayList<>();
	
	
	public int getWaitID() {
		return waitID;
	}
	public void setWaitID(int waitID) {
		this.waitID = waitID;
	}
	public int getStartWaitSec() {
		return startWaitSec;
	}
	public void setStartWaitSec(int startWaitSec) {
		this.startWaitSec = startWaitSec;
	}
	public List<BaseMJRoom_RoundPos> getOpPosList() {
		return opPosList;
	}
	public void addOpPosList(BaseMJRoom_RoundPos bRoundPos) {
		if (null == bRoundPos)
			return;
		this.opPosList.add(bRoundPos);
	}
	@Override
	public String toString() {
		return "BaseMJRoom_SetRound [waitID=" + waitID + ", startWaitSec="
				+ startWaitSec + ", opPosList=" + opPosList + "]";
	}
	
	

}