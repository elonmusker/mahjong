package com.ddm.server.business.global.mjbase;

import com.ddm.common.cenum.mj.MJCEnum.OpType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class NextOpType {
	private List<OpType> recv;
	private List<Integer> posList = new ArrayList<Integer>();
	private HashMap<Integer, OpType> posOpTypeMap = new HashMap<Integer, OpType>();
	
	public NextOpType(List<OpType> recv, int nextPos) {
		super();
		this.recv = recv;
		this.posList.add(nextPos);
	}

	public NextOpType(List<OpType> recv, List<Integer> posList) {
		super();
		this.recv = recv;
		this.posList = posList;
	}

	

	public NextOpType(List<Integer> posList,
			HashMap<Integer, OpType> posOpTypeMap) {
		super();
		this.posList = posList;
		this.posOpTypeMap = posOpTypeMap;
	}

	public HashMap<Integer, OpType> getPosOpTypeMap() {
		return posOpTypeMap;
	}
	
	public List<OpType> getRecv() {
		return recv;
	}
	public void setRecv(List<OpType> recv) {
		this.recv = recv;
	}
	public List<Integer> getPosList() {
		return posList;
	}
	public void setPosList(List<Integer> posList) {
		this.posList = posList;
	}
	public int getNextPos() {
		if (posList.size() <= 0)
			return 0;
		return posList.get(0);
	}

	
	
	
}
