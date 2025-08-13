package com.ddm.server.business.global.room.base;

import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommMath;
import com.ddm.server.core.database.game.bo.PlayerPlayBackBO;

import java.util.BitSet;
import java.util.List;


/**
 * 回放码管理器
 * 
 * @author clark
 *
 */
public class PlayBackMgr {
	private static PlayBackMgr instance = new PlayBackMgr();
	public static PlayBackMgr getInstance() {
		return instance;
	}

	private BitSet set = null;

	public void init() {
		// 初始化所有key
		set = new BitSet(899999);
		for (int i = 100000; i < 999999; i++) {
			set.set(i, true);
		}
		clearPlayBackCode();
	}

	/**
	 * 清除数据库中存在的回放码
	 */
	public void clearPlayBackCode () {
    	List<PlayerPlayBackBO> playerPlayBackBOs = BM.getBM(PlayerPlayBackBO.class).findAll();
    	for (PlayerPlayBackBO pBackBO : playerPlayBackBOs) {
    		set.clear(pBackBO.getPlayBackCode());
    	}
	}
	

	
	// 领取key
	public int getNewKey() {
		if (set == null)
			return 0;
		if (set.cardinality() <= 0)
			return 0;
		int index = set.nextSetBit(CommMath.randomInt(set.cardinality()-1));
		if (set.get(index)) {
			set.clear(index);
			return index;
		}
		return getNewKey();
		
	}

	// 归还key
	public void giveBackKey(int playBackCode) {
		if (set == null)
			return;
		if (playBackCode <= 0)
			return;
		if (!set.get(playBackCode))
			set.set(playBackCode, true);
	}	
}
