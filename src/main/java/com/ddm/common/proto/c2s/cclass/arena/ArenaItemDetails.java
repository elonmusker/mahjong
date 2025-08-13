package com.ddm.common.proto.c2s.cclass.arena;

public class ArenaItemDetails {
	// 比赛场id
	private long aid = 0;
	// 概况
	private ArenaSurvey arenaSurvey = new ArenaSurvey();
	// 说明、规则
	private ArenaExplain arenaExplain = new ArenaExplain();
	// 奖品信息
	private String arenaPrize = "";
	// 报名状态
	private int state = 0;

	public long getAid() {
		return aid;
	}

	public void setAid(long aid) {
		this.aid = aid;
	}

	public ArenaSurvey getArenaSurvey() {
		return arenaSurvey;
	}

	public void setArenaSurvey(ArenaSurvey arenaSurvey) {
		this.arenaSurvey = arenaSurvey;
	}

	public ArenaExplain getArenaExplain() {
		return arenaExplain;
	}

	public void setArenaExplain(ArenaExplain arenaExplain) {
		this.arenaExplain = arenaExplain;
	}

	public String getArenaPrize() {
		return arenaPrize;
	}

	public void setArenaPrize(String arenaPrize) {
		this.arenaPrize = arenaPrize;
	}

	public int getState() {
		return state;
	}

	public void setState(int state) {
		this.state = state;
	}

}
