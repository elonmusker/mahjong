package com.ddm.server.business.global.luckdraw;

import BaseThread.BaseMutexManager;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.server.core.database.zle.bo.LuckDrawBO;

import java.util.List;

/**
 * 抽奖管理
 * @author Huaxing
 *
 */
public class LuckDrawMgr {

	private static LuckDrawMgr instance = new LuckDrawMgr();
	private final BaseMutexManager _lock = new BaseMutexManager();
	private List<LuckDrawBO> luckDrawBOs = null;
	public static LuckDrawMgr getInstance() {
		return instance;
	}

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}
	
	/**
	 * 初始化
	 */
	public void init () {
		try {
			lock();
			this.luckDrawBOs = ZleBM.getBM(LuckDrawBO.class).findAll();
		} finally {
			unlock();
		}
	}
	
	/**
	 * 获取所有抽奖奖品
	 * @return
	 */
	public List<LuckDrawBO> getAllLuckDraw () {
		return this.luckDrawBOs;
	}
	
}
