package com.ddm.common.proto.c2s.cclass.arena;

public class ArenaRoomCfg {
	// 赛场ID
	private long aid = 0L;
	// 赛场名称
	private String arenaName;
	// 赛制状态 1.定局积分赛(默认)2.打立出局赛.3.瑞士移位赛
	private int formatType;
	// 共几轮
	private int countRount;
	// 当前第几轮
	private int curRount;

	public ArenaRoomCfg() {
		super();
	}

	public ArenaRoomCfg(long aid, String arenaName, int formatType, int countRount, int curRount) {
		super();
		this.aid = aid;
		this.arenaName = arenaName;
		this.formatType = formatType;
		this.countRount = countRount;
		this.curRount = curRount;
	}

	public ArenaRoomCfg(long aid, String arenaName, int formatType) {
		super();
		this.aid = aid;
		this.arenaName = arenaName;
		this.formatType = formatType;
	}

	public long getAid() {
		return aid;
	}

	public void setAid(long aid) {
		this.aid = aid;
	}

	public String getArenaName() {
		return arenaName;
	}

	public void setArenaName(String arenaName) {
		this.arenaName = arenaName;
	}

	public int getFormatType() {
		return formatType;
	}

	public void setFormatType(int formatType) {
		this.formatType = formatType;
	}

	public int getCountRount() {
		return countRount;
	}

	public void setCountRount(int countRount) {
		this.countRount = countRount;
	}

	public int getCurRount() {
		return curRount;
	}

	public void setCurRount(int curRount) {
		this.curRount = curRount;
	}

}
