package com.ddm.server.business.global.rank;

import BaseThread.BaseMutexManager;
import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;
import com.ddm.common.proto.c2s.cclass.rank.RankEnum.RankQueryEnum;
import com.ddm.common.proto.c2s.cclass.rank.RankItem;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.database.game.bo.RankRecordBO;
import com.ddm.server.core.database.game.bo.RefererReceiveListBO;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;
import java.util.stream.Collectors;

public class RankMgr {
	private static RankMgr instance = new RankMgr();
	private final BaseMutexManager _lock = new BaseMutexManager();
	// 用户局数和胜局排行 key:Pid
	private Hashtable<Long, RankItem> rankingMap = new Hashtable<>();
	private Hashtable<Long, RankRecordBO> rankRecordMap = new Hashtable<Long, RankRecordBO>();

	public static RankMgr getInstance() {
		return instance;
	}

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	public void init() {

		try {
			lock();
			// 获取所有的排行榜记录
			List<RankRecordBO> rankRecordBOs = BM.getBM(RankRecordBO.class).findAll();
			if (null == rankRecordBOs || rankRecordBOs.size() <= 0)
				return;
			// 遍历出所有数据 排行数据
			for (RankRecordBO recordBO : rankRecordBOs) {
				if (null == recordBO)
					continue;
				// 增加数据
				this.rankingMap.put(recordBO.getOwner(), newRankItem(recordBO));
				this.rankRecordMap.put(recordBO.getOwner(), recordBO);
			}
			rankRecordBOs = null;
		} finally {
			unlock();
		}

	}



	/**
	 * 添加排行榜或更新 (局数和胜局)
	 * 
	 * @param rItem
	 */
	public void addSetRank(ShortPlayer shortPlayer,int setCount,int winCount) {
		// 获取排行榜信息
		long pid = shortPlayer.pid;
		RankItem rankItem = this.rankingMap.get(pid);
		// 如果没有信息 新建增一个
		if (null == rankItem) {
			rankItem = new RankItem();
			rankItem.setIconUrl(shortPlayer.iconUrl);
			rankItem.setName(shortPlayer.name);
			rankItem.setPid(pid);
			rankItem.setSetCount(setCount);
			rankItem.setWinCount(winCount);
			this.rankingMap.put(pid, rankItem);
			this.addRankRecordBO(rankItem);
		} else {
			// 修改原有的数据
			rankItem.setSetCount(setCount);
			rankItem.setWinCount(winCount);
			this.rankingMap.put(pid, rankItem);
			this.addRankRecordBO(rankItem);
		}
		shortPlayer = null;
		rankItem = null;
	}

	/**
	 * 将数据库实体数据转出排行榜列表项
	 * 
	 * @param recordBO
	 * @return
	 */
	public RankItem newRankItem(RankRecordBO recordBO) {
		RankItem rankItem = new RankItem();
		rankItem.setIconUrl(recordBO.getIconUrl());
		rankItem.setName(recordBO.getName());
		rankItem.setPid(recordBO.getOwner());
		rankItem.setSetCount(recordBO.getExt1());
		rankItem.setWinCount(recordBO.getExt2());
		rankItem.setRefererCount(recordBO.getExt3());
		recordBO = null;
		return rankItem;
	}

	/**
	 * 添加排行榜或更新 (推广)
	 * 
	 * @param rItem
	 */
	private void addRefererRank(long accountId) {
		if (accountId <= 0L)
			return;
		long refererPid = PlayerMgr.getInstance().accountIDGetPidRank(accountId);
		if (refererPid <= 0L)
			return;
		// 获取排行榜信息
		RankItem rankItem = this.rankingMap.get(refererPid);
		// 如果没有信息 新建增一个
		if (null == rankItem) {
			// 通过 accountID 获取玩家数据
			Player player = PlayerMgr.getInstance().getPlayer(refererPid);
			if (null == player)
				return;
			rankItem = new RankItem();
			rankItem.setIconUrl(player.getHeadImageUrl());
			rankItem.setName(player.getName());
			rankItem.setPid(player.getPid());
			rankItem.setRefererCount(1);
			this.rankingMap.put(refererPid, rankItem);
			this.addRankRecordBO(rankItem);
		} else {
			// 修改原有的数据
			rankItem.setRefererCount(1);
			this.rankingMap.put(refererPid, rankItem);
			this.addRankRecordBO(rankItem);
		}
		rankItem = null;
	}

	/**
	 * 添加推广次数
	 * 
	 * @param rListBO
	 */
	public void addRefererRank(RefererReceiveListBO rListBO) {
		if (rListBO.getCompleteCount() > 0)
			return;
		if (!CommTime.checkTimeThisWeek(rListBO.getCreateTime()))
			return;
		addRefererRank(rListBO.getRefererId());
		rListBO = null;
	}



	/**
	 * 增加或者修改数据库数据
	 * 
	 * @param rankItem
	 */
	public void addRankRecordBO(RankItem rankItem) {
		RankRecordBO rankRecordBO = this.rankRecordMap.get(rankItem.getPid());
		if (null == rankRecordBO) {
			rankRecordBO = new RankRecordBO();
			rankRecordBO.setOwner(rankItem.getPid());
			rankRecordBO.setName(rankItem.getName());
			rankRecordBO.setIconUrl(rankItem.getIconUrl());
			rankRecordBO.setExt1(rankItem.getSetCount());
			rankRecordBO.setExt2(rankItem.getWinCount());
			rankRecordBO.setExt3(rankItem.getRefererCount());
			rankRecordBO.insert();
			this.rankRecordMap.put(rankItem.getPid(), rankRecordBO);
		} else {
			rankRecordBO.setExt1(rankItem.getSetCount());
			rankRecordBO.setExt2(rankItem.getWinCount());
			rankRecordBO.setExt3(rankItem.getRefererCount());
			this.rankRecordMap.put(rankItem.getPid(), rankRecordBO);
		}
		rankItem = null;
		rankRecordBO = null;
	}

	/**
	 * 将所有的数据库数据保存到数据库中
	 */
	public void saveAllRankRecordBO() {
		try {
			lock();
			if (this.rankRecordMap.size() <= 0) {
				return;
			}
			Enumeration<RankRecordBO> e = this.rankRecordMap.elements();
			while (e.hasMoreElements()) {
				e.nextElement().saveAll();
			}
		} finally {
			unlock();
		}
	}

	/**
	 * 将所有的数据库数据保存到数据库中
	 */
	public void saveAllRankRecord_Sync() {
		if (this.rankRecordMap.size() <= 0) {
			return;
		}
		Enumeration<RankRecordBO> e = this.rankRecordMap.elements();
		while (e.hasMoreElements()) {
			e.nextElement().saveAll_sync();
		}
	}

	
	/**
	 * 清空所有map数据 排行榜数据库 排行榜缓存 所有排名 置 0
	 */
	public void cleanAllMap() {
		// 清空排行榜数据
		if (this.rankingMap.size() <= 0)
			return;
		Enumeration<RankItem> eRankItem = this.rankingMap.elements();
		while (eRankItem.hasMoreElements()) {
			eRankItem.nextElement().cleanAll();
		}
		// 清空排行榜数据库
		if (this.rankRecordMap.size() <= 0) {
			eRankItem = null;
			return;
		}
		Enumeration<RankRecordBO> eRankRecordBO = this.rankRecordMap.elements();
		while (eRankRecordBO.hasMoreElements()) {
			eRankRecordBO.nextElement().cleanAll();
		}
		eRankItem = null;
		eRankRecordBO = null;
	}

	/**
	 * 获取 排行榜列表(根据类型筛选)
	 * 
	 * @param rankQueryType
	 * @return
	 */
	public List<RankItem> getRankingList(int rankQueryType) {
		if (null == this.rankingMap || this.rankingMap.size() <= 0)
			return null;
		List<RankItem> rankItems = new ArrayList<RankItem>(this.rankingMap.values());
		RankQueryEnum rankQuery = RankQueryEnum.valueOf(rankQueryType);
		if (RankQueryEnum.Set.equals(rankQuery)) {
			rankItems.sort((RankItem itme1, RankItem itme2) -> itme2.getSetCount() - itme1.getSetCount());
			rankItems = rankItems.stream().filter((e) -> e.getSetCount() > 0).limit(100).collect(Collectors.toList());
		} else if (RankQueryEnum.Win.equals(rankQuery)) {
			rankItems.sort((RankItem itme1, RankItem itme2) -> itme2.getWinCount() - itme1.getWinCount());
			rankItems = rankItems.stream().filter((e) -> e.getWinCount() > 0).limit(100).collect(Collectors.toList());
		} else if (RankQueryEnum.Referer.equals(rankQuery)) {
			rankItems.sort((RankItem itme1, RankItem itme2) -> itme2.getRefererCount() - itme1.getRefererCount());
			rankItems = rankItems.stream().filter((e) -> e.getRefererCount() > 0).limit(100).collect(Collectors.toList());
		} else {
			rankQuery = null;
			return null;
		}
		rankQuery = null;
		return rankItems;
	}
}
