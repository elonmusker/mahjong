package com.ddm.server.business.global.world;

import BaseThread.BaseMutexObject;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.core.database.game.bo.WorldBO;

import java.util.List;

public class WorldInfoManager {

	public WorldBO worldbo = null;
	public static final long DefaultFamilyID = 10001;

	private static WorldInfoManager instance = new WorldInfoManager();

	// 锁标志
	private final BaseMutexObject _lock = new BaseMutexObject();

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	public static WorldInfoManager getInstance() {
		return instance;
	}

	private WorldInfoManager() {
		_lock.reduceMutexLevel(1);
	}

	// 开服初始化
	public void init() {
		List<WorldBO> allWorlds = BM.getBM(WorldBO.class).findAll();
		int count = allWorlds.size();

		if (count > 0) {
			this.worldbo = allWorlds.get(0);
		} else {
			this.createWorldInfo();
		}
	}

	// 开服创建初始化数据
	public void createWorldInfo() {
		this.worldbo = new WorldBO();

		this.worldbo.setDefaultFamilyID(DefaultFamilyID);
		long firstStartTime = CommTime.nowMS();
		this.worldbo.setFirstStartTime(firstStartTime);
	}

	// 获取全局worldBo对象
	public WorldBO getWorldBO() {
		if (this.worldbo != null) {
			return this.worldbo;
		} else {
			CommLogD.error("getWorldBO not create worldbo");
			return null;
		}
	}

	// 设置默认加入的工会ID
	public boolean setDefaultFamilyID(long familyID) {

		if (this.worldbo == null) {
			CommLogD.error("setDefaultFamilyID not find worldbo");
			return false;
		}
		this.worldbo.setDefaultFamilyID(familyID);
		return true;
	}
}
