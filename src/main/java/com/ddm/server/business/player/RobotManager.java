/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.business.player;

import BaseThread.BaseMutexObject;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommMath;
import com.ddm.common.server.common.utils.Maps;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefRobot;

import java.util.*;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class RobotManager {

	private final Map<Long, Player> pidDatas = Maps.newConcurrentMap();
	// <lv, <cid, player>>
	private final Map<Integer, List<Player>> lvCidDatas = Maps.newConcurrentMap();

	private final BaseMutexObject _lock = new BaseMutexObject();

	private static RobotManager instance = new RobotManager();

	public static RobotManager getInstance() {
		return instance;
	}

	private RobotManager() {
	}

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	public void init() {
		reload();
	}

	public Map<Long, Player> getAll() {
		return pidDatas;
	}

	public Player getRandomPlayer() {
		List<Player> players = new ArrayList<>();
		players.addAll(pidDatas.values());
		Player player = CommMath.randomOne(players);
		return player;
	}

	// 载入假人，不足补全，多余的删除
	public void reload() {
		this.lvCidDatas.clear();
		this.pidDatas.clear();

		// 载入现有的
		for (Player player : PlayerMgr.getInstance().getAllPlayers()) {
			if (!player.isVirtualPlayer())
				continue;
			regVPlayer(player);
		}

		int totalVPlayerCnt = 0;
		List<RefRobot> vPlayerInits = new ArrayList<>(RefDataMgr.getAll(RefRobot.class).values());
		for (RefRobot init : vPlayerInits) {
			totalVPlayerCnt += init.Count;
		}

		// 假人总数充足
		if (this.pidDatas.size() >= totalVPlayerCnt) {
			return;
		}

		CommLogD.info("[RobotManager.init] 机器人数量不足，开始创建机器人... 大概需要1min 请稍等");
		// 人数不匹配
		Collections.sort(vPlayerInits, new Comparator<RefRobot>() {
			@Override
			public int compare(RefRobot o1, RefRobot o2) {
				return o2.Level - o1.Level;
			}
		});

		// 按顺序补充
		for (RefRobot init : vPlayerInits) {
			List<Player> players = this.lvCidDatas.get(init.Level);
			if (null == players) {
				players = new ArrayList<>();
				this.lvCidDatas.put(init.Level, players);
			}
			// 人数超过了
			if (players.size() >= init.Count) {
				continue;
			}
			// 该等级的人数不足 根据配置补充
			createRobot(init);
		}
		CommLogD.info("[RobotManager.init]机器人创建完毕，当前总量: {}", this.pidDatas.size());
		CommLogD.info("[RobotManager.init]机器人创建完后并未入库请入库完毕后再停服重启!!否则会导致数据丢失!!");
	}

	public void createRobot(RefRobot init) {
		CommLogD.info("[RobotManager.init] 创建机器人lv:{},数量:{}, 机器人创建完后并未入库请入库完毕后再停服重启!!!", init.Level, init.Count);
		for (int i = 0; i < init.Count; ++i) {
			Player player = PlayerMgr.getInstance().createRobot(init);
			if (null == player)
				return;
			regVPlayer(player);
		}
	}

	public void regVPlayer(Player player) {
		int lv = player.getPlayerBO().getLv();
		List<Player> lvInfoMap = this.lvCidDatas.get(lv);
		if (null == lvInfoMap) {
			lvInfoMap = new ArrayList<>();
			this.lvCidDatas.put(lv, lvInfoMap);
		}

		lvInfoMap.add(player);
		this.pidDatas.put(player.getPid(), player);
	}

	public List<Player> getLvlPlayers(int teamLevel) {
		return this.lvCidDatas.get(teamLevel);
	}

	public boolean isRobot(long pid) {
		return this.pidDatas.containsKey(pid);
	}
}
