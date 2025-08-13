package com.ddm.server.business.global.room;

import BaseThread.BaseMutexObject;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.utils.CommMath;

import java.util.Hashtable;
import java.util.LinkedList;
import java.util.List;

/**
 * 房间key管理器
 * 不用的key 不用来创建房间的
 * @author clark
 *
 */
public class UselessKeyMgr {
	private static UselessKeyMgr instance = new UselessKeyMgr();

	public static UselessKeyMgr getInstance() {
		return instance;
	}

	private List<String> emptyKeys = new LinkedList<>();
	private Hashtable<String, GameType> usedKeys = new Hashtable<>();

	private final BaseMutexObject _lock = new BaseMutexObject();

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	public UselessKeyMgr() {
		//this.init();
	}

	public void init() {
		// 初始化所有key
		if (Config.DE_DEBUG()) {
			for (int i = 100000; i <= 999999; i++) {
				emptyKeys.add(-i + "");
			}
		} else {
			for (int i = 100000; i <= 999999; i++) {
				emptyKeys.add(-i + "");
			}
		}

	}

	// 领取key
	public String getNewKey(GameType type) {
		try {
			lock();
			if (emptyKeys.size() == 0) {
				CommLogD.error("getNewKey, but emptyKeys.size() == 0");
				return "";
			}

			int index = Config.DE_DEBUG() ? 100000 : CommMath.randomInt(emptyKeys.size() - 1);
			if (emptyKeys.size() <= index) {
				CommLogD.error("getNewKey, but emptyKeys.size():{}, index:{}", emptyKeys.size(), index);
				return "";
			}
			String ret = emptyKeys.get(index);
			emptyKeys.remove(index);
			usedKeys.put(ret, type);
			return ret;
		} finally {
			unlock();
		}
	}


	// 归还key
	public void giveBackKey(String key) {
		lock();
		if (null != usedKeys.remove(key))
			emptyKeys.add(key);
		unlock();
	}

	public GameType getGameTypeByKey(String key) {
		return usedKeys.get(key);
	}


	public String toString() {
		StringBuilder sBuilder = new StringBuilder();

		sBuilder.append("total using:" + this.usedKeys.size() + "\n");
		sBuilder.append(this.usedKeys.keys().toString());
		return sBuilder.toString();
	}
}
