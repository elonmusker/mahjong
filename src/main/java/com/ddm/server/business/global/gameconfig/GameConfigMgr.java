package com.ddm.server.business.global.gameconfig;

import BaseThread.BaseMutexManager;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.server.common.db.BM;
import com.ddm.server.core.database.game.bo.GameConfigBO;

import java.util.List;


/**
 * 游戏配置管理
 * @author Huaxing
 *
 */
public class GameConfigMgr {
	private static final int MIN_TIME = 5;
	private static final int ROOM_CARD = 2;
	private final BaseMutexManager _lock = new BaseMutexManager();
	private static GameConfigMgr instance = new GameConfigMgr();
	private GameConfigBO gameConfigBO;
	public static GameConfigMgr getInstance() {
		return instance;
	}
	
	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}
	
	public void init () {
		try {
			lock();
			List<GameConfigBO> gameConfigBOs = BM.getBM(GameConfigBO.class).findAll();
			if (null == gameConfigBOs || gameConfigBOs.size() <= 0) {
				this.gameConfigBO = new GameConfigBO();
				this.gameConfigBO.setGameType(GameType.ZYPK.value());
				this.gameConfigBO.setRoomCard(ROOM_CARD);
				this.gameConfigBO.setRoomTime(MIN_TIME);
				this.gameConfigBO.insert();
			} else {
				this.gameConfigBO = gameConfigBOs.get(0);
			}
		} finally {
			unlock();
		}
		
	}
	
	/**
	 * 游戏配置
	 * @return
	 */
	public GameConfigBO getGameConfig () {
		return this.gameConfigBO;
	}

}

