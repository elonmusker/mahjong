package com.ddm.common.proto.c2s.cclass.sss;

import com.ddm.common.proto.c2s.cclass.sss.entity.PlayerCardType;
import com.ddm.common.proto.c2s.cclass.sss.entity.PlayerResult;
import com.ddm.common.proto.c2s.cclass.sss.entity.Ranking;
import com.ddm.common.proto.c2s.iclass.sss.CSSS_Ranked;

import java.util.ArrayList;
import java.util.List;

/**
 * 比牌结果
 * 
 * @author Huaxing TODO 添加特殊牌结果，
 */

public class SSSS_RankingResult {
	public long zjid = 0;
	public long beishu = 1;
	// 所有玩家设置好的牌序
	public List<CSSS_Ranked> rankeds = new ArrayList<CSSS_Ranked>();// 一个玩家，一条记录

	// 第一轮PockerCard
	public List<PlayerCardType> pCard1 = new ArrayList<PlayerCardType>();// 一个玩家，一条记录
	public List<PlayerResult> pCardResult1 = new ArrayList<PlayerResult>();// 一个玩家，一条记录

	// 第二轮PockerCard
	public List<PlayerCardType> pCard2 = new ArrayList<PlayerCardType>();
	public List<PlayerResult> pCardResult2 = new ArrayList<PlayerResult>();

	// 第三轮PockerCard
	public List<PlayerCardType> pCard3 = new ArrayList<PlayerCardType>();
	public List<PlayerResult> pCardResult3 = new ArrayList<PlayerResult>();

	// 打枪的
	public List<Ranking> killRankins = new ArrayList<Ranking>();
	// 全垒打的
	public PlayerResult fourbagger = null;
	// 特殊牌PockerCard
	public List<PlayerCardType> specialPockerCard = new ArrayList<PlayerCardType>();
	// 记录特殊牌的结果
	public List<PlayerResult> specialResults = new ArrayList<PlayerResult>();// 没用？

	// 没有打枪的结果
	public List<PlayerResult> simPlayerResult = new ArrayList<PlayerResult>();
	// 包括打枪的结果
	public List<PlayerResult> simResults = new ArrayList<PlayerResult>();
	// 总结算
	public List<PlayerResult> playerResults = new ArrayList<PlayerResult>();

}
