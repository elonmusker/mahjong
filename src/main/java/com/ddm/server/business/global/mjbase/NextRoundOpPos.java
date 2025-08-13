package com.ddm.server.business.global.mjbase;

import com.ddm.common.cenum.mj.MJCEnum.OpType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 下回合玩家位置
 * @author Huaxing
 *
 * @param <T>
 */
public class NextRoundOpPos<T>{
	public T fromRound; // 来源于round的后续
	public List<Integer> opPos;
	// 可接受的操作
	public List<OpType> recieveOpTypes = new ArrayList<>();
	public boolean isUsed = false;
	public HashMap<Integer, OpType> posOpTypeMap = new HashMap<Integer, OpType>();

	public NextRoundOpPos(List<Integer> opPos, List<OpType> recieveOpTypes, T fromRound){
		this.opPos = opPos;
		this.recieveOpTypes = recieveOpTypes;
		this.fromRound = fromRound;
	}
	
	public NextRoundOpPos(List<Integer> opPos, HashMap<Integer, OpType> posOpTypeMap, T fromRound){
		this.opPos = opPos;
		this.posOpTypeMap = posOpTypeMap;
		this.fromRound = fromRound;
	}
	
}
