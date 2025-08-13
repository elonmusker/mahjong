package com.ddm.common.proto.c2s.cclass;

import com.ddm.common.cenum.CEnum;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PaymentRoomCardType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.arena.ArenaRoomCfg;

/**
 * 公共房间配置
 * 
 * @author Administrator
 *
 */
public class BaseRoomConfigure {
	private int setCount = 0; // 开房局数
	private int paymentRoomCardType = PaymentRoomCardType.PaymentRoomCardType_HomeOwerPay.value(); // 是否平分房卡
	private int playerNum = 0; // 玩家人数
	private int sign = 1; // 标记-游戏分支
	private PrizeType prizeType; // 消耗类型 -房卡 ,金币
	private int baseMark; // 基础分
	private int min; // 最小值
	private int max; // 最大值
	private long ownerID; // 房主ID
	private String roomKey; // 房间key
	private CEnum.GameType gameType; // 类型
	private ItemFlow itemFlow; // 创建房间类型
	private boolean isContinue = false; // 继续游戏
	private CEnum.ClassType classType = CEnum.ClassType.PK;
	private Object roomCfg = null;// 房间配置
	private long clubID = 0;// 俱乐部ID
	private long gameIndex = 0;// 俱乐部配置唯一标识
	private int createType = 1;// 创建房间类型
	private long arenaID = 0L;// 比赛场ID
	private int initPoint = 0;// 初始分数
	private ArenaRoomCfg aRoomCfg;// 比赛场房间配置

	public boolean isContinue() {
		return this.isContinue;
	}

	public void setContinue(boolean isContinue) {
		this.isContinue = isContinue;
	}

	public int getSetCount() {
		return this.setCount;
	}

	public void setSetCount(int setCount) {
		this.setCount = setCount;
	}

	public int getPaymentRoomCardType() {
		return this.paymentRoomCardType;
	}

	public void setPaymentRoomCardType(int paymentRoomCardType) {
		this.paymentRoomCardType = paymentRoomCardType;
	}

	public int getPlayerNum() {
		return this.playerNum;
	}

	public void setPlayerNum(int playerNum) {
		this.playerNum = playerNum;
	}

	public PrizeType getPrizeType() {
		return this.prizeType;
	}

	public void setPrizeType(PrizeType prizeType) {
		this.prizeType = prizeType;
	}

	public int getBaseMark() {
		return this.baseMark;
	}

	public void setBaseMark(int baseMark) {
		this.baseMark = baseMark;
	}

	public int getMin() {
		return this.min;
	}

	public void setMin(int min) {
		this.min = min;
	}

	public int getMax() {
		return this.max;
	}

	public void setMax(int max) {
		this.max = max;
	}

	public long getOwnerID() {
		return this.ownerID;
	}

	public void setOwnerID(long ownerID) {
		this.ownerID = ownerID;
	}

	public String getRoomKey() {
		return this.roomKey;
	}

	public void setRoomKey(String roomKey) {
		this.roomKey = roomKey;
	}

	public CEnum.GameType getGameType() {
		return this.gameType;
	}

	public void setGameType(CEnum.GameType gameType) {
		this.gameType = gameType;
	}

	public ItemFlow getItemFlow() {
		return this.itemFlow;
	}

	public void setItemFlow(ItemFlow itemFlow) {
		this.itemFlow = itemFlow;
	}

	public int getSign() {
		return this.sign;
	}

	public void setSign(int sign) {
		this.sign = sign;
	}

	public CEnum.ClassType getClassType() {
		return this.classType;
	}

	public void setClassType(CEnum.ClassType classType) {
		this.classType = classType;
	}

	public Object getRoomCfg() {
		return this.roomCfg;
	}

	public void setRoomCfg(Object roomCfg) {
		this.roomCfg = roomCfg;
	}

	public long getClubID() {
		return this.clubID;
	}

	public void setClubID(long clubID) {
		this.clubID = clubID;
	}

	public int getCreateType() {
		return this.createType;
	}

	public void setCreateType(int createType) {
		this.createType = createType;
	}

	public long getGameIndex() {
		return this.gameIndex;
	}

	public void setGameIndex(long gameIndex) {
		this.gameIndex = gameIndex;
	}

	public long getArenaID() {
		return arenaID;
	}

	public void setArenaID(long arenaID) {
		this.arenaID = arenaID;
	}

	public int getInitPoint() {
		return initPoint;
	}

	public void setInitPoint(int initPoint) {
		this.initPoint = initPoint;
	}

	public ArenaRoomCfg getaRoomCfg() {
		return aRoomCfg;
	}

	public void setaRoomCfg(ArenaRoomCfg aRoomCfg) {
		this.aRoomCfg = aRoomCfg;
	}
}
