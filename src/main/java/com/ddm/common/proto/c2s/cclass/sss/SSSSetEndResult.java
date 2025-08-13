package com.ddm.common.proto.c2s.cclass.sss;

import com.ddm.common.proto.c2s.cclass.sss.entity.PlayerResult;
import com.ddm.common.proto.c2s.iclass.sss.CSSS_Ranked;

import java.util.List;

/**
 *
 * @author Huaxing
 *
 */
public class SSSSetEndResult {
	private List<CSSS_Ranked> rankeds;
	private List<PlayerResult> playerResults;
	private long zjid = -1;
	private int beishu = 1;

	public SSSSetEndResult(List<CSSS_Ranked> rankeds, List<PlayerResult> playerResults, long zjid, int beishu) {
		super();
		this.rankeds = rankeds;
		this.playerResults = playerResults;
		this.zjid = zjid;
		this.beishu = beishu;
	}

	public List<CSSS_Ranked> getRankeds() {
		return rankeds;
	}

	public void setRankeds(List<CSSS_Ranked> rankeds) {
		this.rankeds = rankeds;
	}

	public List<PlayerResult> getPlayerResults() {
		return playerResults;
	}

	public void setPlayerResults(List<PlayerResult> playerResults) {
		this.playerResults = playerResults;
	}

}
