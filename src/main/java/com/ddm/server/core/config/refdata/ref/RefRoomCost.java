package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.utils.TypeUtils;
import com.ddm.server.core.config.refdata.RefDataMgr;

/**
 *
 * @author Clark
 */
public class RefRoomCost extends RefBaseGame {
	@RefField(iskey = true)
	public long id; // // ID潜规则
	public GameType GameType; // 游戏类型
	public int SetCount; // 局数
	public int CostCount; // 消耗房卡
	public int PeopleNum;// 消耗房卡
	
	private final static String AVG = "2";	//平分
	private final static String OWNER = "11";
	
	@Override
	public boolean Assert() {
		return true;
	}

	@Override
	public boolean AssertAll(RefContainer<?> all) {
		return true;
	}

	// 请求消耗
	public static int getCost(GameType gameType, int setCount, int playerNum, boolean isAutoCard,int sign) {

		// int id = (10 + gameType.value()) * 100 + setCount; // ID潜规则
		long id = getId(gameType, setCount, 0, isAutoCard,sign);
		// System.out.println("请求消耗 "+ id);
		RefRoomCost data = RefDataMgr.get(RefRoomCost.class, id);
		if (null == data) {
			return -1;

		}
		return data.CostCount;
	}

	/**
	 * 计算ID规则 1001 1 1 1 120
	 * @param gameType 游戏类型 : 
	 * @param setCount 局数
	 * @param playerNum 人数
	 * @param isAutoCard 是否平分房卡
	 * @param sign 标记分支
	 * @return
	 */
	private static long getId(GameType gameType, int setCount, int playerNum, boolean isAutoCard,int sign) {
		int setNum = 100 + setCount;
		int id = (1001 + gameType.value()); // ID潜规则
		String idStr = id + isAutoCard(sign,isAutoCard, playerNum) + setNum;
		return TypeUtils.StringTypeLong(idStr);
	}

	
	/**
	 * 是否平分房卡
	 * @param sign 标记 分支 
	 * @param isAutoCard 是否平分房卡
	 * @param playerNum 人数
	 * @return
	 */
	private static String isAutoCard(int sign,boolean isAutoCard, int playerNum) {
		return isAutoCard ? sign+AVG+playerNum : sign+OWNER;
	}

}
