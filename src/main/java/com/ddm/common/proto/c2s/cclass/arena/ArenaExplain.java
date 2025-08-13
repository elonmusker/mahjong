package com.ddm.common.proto.c2s.cclass.arena;

public class ArenaExplain {
	private int formatType;// 赛制状态1.定局积分赛(默认)2.打立出局赛.3.瑞士移位赛
	private String formatState;// 赛制设置
	private int gameType;// 游戏类型
	private String gameCfg;// 根据不同的游戏类型获取不同的游戏配置
	private String rewardDistribution = "通过邮箱发放!";

	public int getFormatType() {
		return formatType;
	}

	public void setFormatType(int formatType) {
		this.formatType = formatType;
	}

	public String getFormatState() {
		return formatState;
	}

	public void setFormatState(String formatState) {
		this.formatState = formatState;
	}

	public int getGameType() {
		return gameType;
	}

	public void setGameType(int gameType) {
		this.gameType = gameType;
	}

	public String getGameCfg() {
		return gameCfg;
	}

	public void setGameCfg(String gameCfg) {
		this.gameCfg = gameCfg;
	}

	public String getRewardDistribution() {
		return rewardDistribution;
	}

	public void setRewardDistribution(String rewardDistribution) {
		this.rewardDistribution = rewardDistribution;
	}

}
