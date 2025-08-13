package com.ddm.common.proto.c2s.cclass.arena;

public class ArenaSurvey {
	private String arenaName;// 比赛场名称
	private int startCondition;// 启动条件(arenaStartType:1、时间，2、人数)
	private int arenaStartType;// 开始类型(1、时间，2、人数)
	private int arenaCost;// 参赛费用
	private int prizeType;// 1、金币，6、房卡
	private int timeType;// 玩家参加次数限制,1:无限次,2:按日,3:按周
	private int timeState;// 与time_typ e匹配,次数

	public String getArenaName() {
		return arenaName;
	}

	public void setArenaName(String arenaName) {
		this.arenaName = arenaName;
	}

	public int getStartCondition() {
		return startCondition;
	}

	public void setStartCondition(int startCondition) {
		this.startCondition = startCondition;
	}

	public int getArenaStartType() {
		return arenaStartType;
	}

	public void setArenaStartType(int arenaStartType) {
		this.arenaStartType = arenaStartType;
	}

	public int getArenaCost() {
		return arenaCost;
	}

	public void setArenaCost(int arenaCost) {
		this.arenaCost = arenaCost;
	}

	public int getPrizeType() {
		return prizeType;
	}

	public void setPrizeType(int prizeType) {
		this.prizeType = prizeType;
	}

	public int getTimeType() {
		return timeType;
	}

	public void setTimeType(int timeType) {
		this.timeType = timeType;
	}

	public int getTimeState() {
		return timeState;
	}

	public void setTimeState(int timeState) {
		this.timeState = timeState;
	}

}
