/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.business.player.feature;

import BaseThread.BaseMutexObject;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.player.Player;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public abstract class Feature {

	protected final Player player;
	private Boolean _loaded = false;
	private int lastActiveTime = 0; // 上次激活时间

	final protected BaseMutexObject m_mutex = new BaseMutexObject();

	public Player getPlayer() {
		return player;
	}

	public String getPlayerName() {
		return player.getName();
	}

	public long getPid() {
		return player.getPid();
	}

	protected void lock() {
		m_mutex.lock();
	}

	protected void unlock() {
		m_mutex.unlock();
	}

	public Feature(Player player) {
		this.player = player;
	}

	public int getLastActiveTime() {
		return lastActiveTime;
	}

	public void updateLastActiveTime() {
		lastActiveTime = CommTime.RecentSec;
	}

	/**
	 * 加载数据，初始化逻辑
	 */
	public Feature tryLoadDBData() {
		lastActiveTime = CommTime.nowSecond();

		if (_loaded == true) {
			return this;
		}

		synchronized (_loaded) {
			if (_loaded == true) {
				return this;
			}

			try {
				loadDB();
			} catch (Exception e) {
				CommLogD.error("Feature.tryLoadDBData", e);
			}
			_loaded = true;
		}
		return this;
	}

	/**
	 * 异步载入数据
	 */
	public abstract void loadDB();
}
