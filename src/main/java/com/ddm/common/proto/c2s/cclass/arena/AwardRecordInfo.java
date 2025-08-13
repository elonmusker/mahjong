package com.ddm.common.proto.c2s.cclass.arena;

import com.ddm.common.proto.c2s.cclass.email.EMail_Reward;

import java.util.ArrayList;
import java.util.List;

/**
 * 获奖信息
 * 
 * @author Administrator
 *
 */
public class AwardRecordInfo {
	private long pid;// 用户ID
	private int ranking;// 排名
	private int matchPoint;// 比赛分数
	// 奖励
	private List<EMail_Reward> eMailRewards = new ArrayList<EMail_Reward>();

	public long getPid() {
		return pid;
	}

	public void setPid(long pid) {
		this.pid = pid;
	}

	public int getRanking() {
		return ranking;
	}

	public void setRanking(int ranking) {
		this.ranking = ranking;
	}

	public int getMatchPoint() {
		return matchPoint;
	}

	public void setMatchPoint(int matchPoint) {
		this.matchPoint = matchPoint;
	}

	public List<EMail_Reward> geteMailRewards() {
		return eMailRewards;
	}

	public void seteMailRewards(List<EMail_Reward> eMailRewards) {
		this.eMailRewards = eMailRewards;
	}

}
