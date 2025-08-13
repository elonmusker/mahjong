package com.ddm.common.proto.c2s.cclass.basemj;


import com.ddm.common.cenum.mj.MJCEnum;

import java.util.List;

/**
 * 红中麻将 配置
 * 
 * @author Clark
 *
 */

public class BaseMJRoom_RoundPos {
	// 本次等待
	private int waitOpPos = -1; // 当前等待操作的人 暗操作，填-1
	private List<MJCEnum.OpType> opList = null;// 可执行者独享，可操作列表
	private List<List<Integer>> chiList = null;
	private List<Integer> tingYouList = null;
	private List<Integer> tingList = null;
	private int LastOpCard = 0;
	private MJCEnum.OpType opType = MJCEnum.OpType.Pass;
	private int opCard = 0;

	public int getWaitOpPos() {
		return waitOpPos;
	}

	public void setWaitOpPos(int waitOpPos) {
		this.waitOpPos = waitOpPos;
	}

	public List<MJCEnum.OpType> getOpList() {
		return opList;
	}

	public void setOpList(List<MJCEnum.OpType> opList) {
		if (null == opList || opList.size() <= 0) {
			return;
		}
		this.opList = opList;
	}

	public List<List<Integer>> getChiList() {
		return chiList;
	}

	public void setChiList(List<List<Integer>> chiList) {
		if (null == chiList || chiList.size() <= 0) {
			return;
		}
		this.chiList = chiList;
	}

	public List<Integer> getTingYouList() {
		return tingYouList;
	}

	public void setTingYouList(List<Integer> tingYouList) {
		if (null == tingYouList || tingYouList.size() <= 0) {
			return;
		}
		this.tingYouList = tingYouList;
	}

	public int getLastOpCard() {
		return LastOpCard;
	}

	public void setLastOpCard(int lastOpCard) {
		LastOpCard = lastOpCard;
	}

	public MJCEnum.OpType getOpType() {
		return opType;
	}

	public void setOpType(MJCEnum.OpType opType) {
		this.opType = opType;
	}

	public int getOpCard() {
		return opCard;
	}

	public void setOpCard(int opCard) {
		this.opCard = opCard;
	}
	
	

	public List<Integer> getTingList() {
		return tingList;
	}

	public void setTingList(List<Integer> tingList) {
		if (null == tingList || tingList.size() <= 0) {
			return;
		}
		this.tingList = tingList;
	}

	@Override
	public String toString() {
		return "BaseMJRoom_RoundPos [waitOpPos=" + waitOpPos + ", opList="
				+ opList + ", chiList=" + chiList + ", tingYouList="
				+ tingYouList + ", LastOpCard=" + LastOpCard + ", opType="
				+ opType + ", opCard=" + opCard + "]";
	}

	
	
}
