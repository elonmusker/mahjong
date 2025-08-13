package com.ddm.common.proto.c2s.cclass;

public class SFamilyYesterday {
	private long pid;
	private String pidName;
	private String pidImageUrl;
	private int gameType;
	private String gameJson;
	private int point;
	

	public SFamilyYesterday(long pid, String pidName, String pidImageUrl,
			int gameType, String gameJson, int point) {
		super();
		this.pid = pid;
		this.pidName = pidName;
		this.pidImageUrl = pidImageUrl;
		this.gameType = gameType;
		this.gameJson = gameJson;
		this.point = point;
	}
	public String getPidName() {
		return pidName;
	}
	public void setPidName(String pidName) {
		this.pidName = pidName;
	}
	public String getPidImageUrl() {
		return pidImageUrl;
	}
	public void setPidImageUrl(String pidImageUrl) {
		this.pidImageUrl = pidImageUrl;
	}
	public long getPid() {
		return pid;
	}
	public void setPid(long pid) {
		this.pid = pid;
	}
	public int getGameType() {
		return gameType;
	}
	public void setGameType(int gameType) {
		this.gameType = gameType;
	}
	public String getGameJson() {
		return gameJson;
	}
	public void setGameJson(String gameJson) {
		this.gameJson = gameJson;
	}
	public int getPoint() {
		return point;
	}
	public void setPoint(int point) {
		this.point = point;
	}
	
	
}
