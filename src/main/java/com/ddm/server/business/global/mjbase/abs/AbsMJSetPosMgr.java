package com.ddm.server.business.global.mjbase.abs;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.server.business.global.mjbase.NextOpType;

import java.util.HashMap;
import java.util.List;

public abstract class AbsMJSetPosMgr {
	protected AbsMJSetRoom set;
	protected HashMap<OpType, List<Integer>> hMapOpType = new HashMap<OpType, List<Integer>>();
	protected HashMap<Integer, OpType> posListMap = new HashMap<Integer, OpType>();
	protected final static int OP_POS = 0;
	protected final static int OP_SIZE = 1;
		
	protected OpType getPosOpType(int pos) {
		if (this.posListMap.containsKey(pos)) {
			return this.posListMap.get(pos);
		}
		return null;
	}
	
	/**
	 * 打金
	 * @param curCardID
	 * @return
	 */
	protected boolean outJin (AbsMJSetRoom set,int curCardID) {
		int card = curCardID /100;
		if (null == set)
			return false;
		if (null == set.getMJSetCard())
			return false;
		if (null == set.getMJSetCard().jins)
			return false;
		if (set.getMJSetCard().jins.contains(card)) {
			return true;
		}
		return false;
	}

	
	/**
	 * 移除动作
	 * @param opType 动作
	 * @param isRemove 是否移除
	 * @return arr[]  arr[0] : 代表OpPos ，arr[1] : 数量
	 */
	protected int[] removeOpType (OpType opType,boolean isRemove) {
		int[] arr={-1,-1};  
		int isOptype = -1;
		List<Integer> opPosList = hMapOpType.get(opType);
		//检查该动作是否有人能执行
		if (null == opPosList)
			return arr;
		//执行人数 <= 0
		if (opPosList.size() <= 0)
			return arr;		
		//执行人数 ==1
		if (opPosList.size() == 1) {
			//获取第一个参数
			isOptype = opPosList.get(0);
			//是否移除 该动作
			if (isRemove)
				hMapOpType.remove(opType);
			arr[OP_POS] = isOptype;
			arr[OP_SIZE] = 0;
			return arr;
		} else {
			//执行人数 > 0 
			//获取第一个参数
			isOptype = opPosList.get(0);
			if(isRemove) {
				//移除执行列表中的第一个人
				opPosList.remove(0);
				//重新替换列表
				hMapOpType.put(opType, opPosList);
			}
			arr[OP_POS] = isOptype;
			arr[OP_SIZE] = opPosList.size();
			return arr;
		}
	}

	
	/**
	 * 获取设置pos
	 * @param opPos
	 * @return
	 */
	public abstract AbsMJSetPos getSetPos (int opPos);

	
	/**
	 * 检查动作
	 * @param curOpPos
	 * @param curCardID
	 * @param opType
	 */
	public abstract void checkOpType(int curOpPos, int curCardID,OpType opType);
	
	/**
	 * 执行牌的动作
	 * @param opType
	 * @return
	 */
	public abstract NextOpType exeCardAction(OpType opType);
	
	
	public abstract void clearChiList();
	
	/**
	 * 获取所有玩家的牌
	 * @param <T>
	 */
	public abstract List<BaseMJSet_Pos> getAllPlayBackNotify();
	

}
