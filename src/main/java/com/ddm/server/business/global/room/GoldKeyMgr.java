package com.ddm.server.business.global.room;

import BaseCommon.CommLog;
import BaseThread.BaseMutexObject;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.server.common.utils.CommMath;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.common.utils.TypeUtils;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefPractice;

import java.util.*;

/**
 * 房间key管理器
 * 
 * @author clark
 *
 */
public class GoldKeyMgr {
	private static GoldKeyMgr instance = new GoldKeyMgr();

	public static GoldKeyMgr getInstance() {
		return instance;
	}

	private BitSet set = null;
	private Hashtable<String, Long> goldUsedKeys = new Hashtable<String, Long>();
	private Hashtable<Long, List<String>> gameScorekeys = new Hashtable<Long, List<String>>();
	private final BaseMutexObject _lock = new BaseMutexObject();
	private Collection<RefPractice> refPracticesList;

	
	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	public GoldKeyMgr() {
		this.init();
	}

	public void init() {
		set = new BitSet(899999);
		for (int i = 100000; i < 999999; i++) {
			set.set(i, true);
		}
		refPracticesList = RefDataMgr.getAll(RefPractice.class).values();
	}

	// 领取key
	public String getNewKey(GameType type, int goldBaseScore) {
		try {
			lock();
			if (set == null)
				return "";
			if (set.cardinality() <= 0)
				return "";
			int index = set
					.nextSetBit(CommMath.randomInt(set.cardinality() - 1));
			set.clear(index);
			String idexStr = index + "";
			long goldL = getGameTypeGold(type, goldBaseScore);
			goldUsedKeys.put(idexStr, goldL);
			addGameScore(goldL, idexStr);
			return idexStr;
		} finally {
			unlock();
		}
	}

	// 归还key
	public void giveBackKey(String playBackCode) {
		try {
			lock();
			if (set == null)
				return;
			if (!StringUtils.isNotStrNull(playBackCode))
				return;
			removeGameScore(playBackCode);
		} finally {
			unlock();
		}
	}

	public long getGameTypeGold(GameType type, int goldBaseScore) {
		int gameType = type.value() + 1;
		String gold = gameType + "00" + goldBaseScore;
		return TypeUtils.StringTypeLong(gold);
	}

	public void addGameScore(Long gameScorekey, String roomkey) {
		if (this.gameScorekeys.containsKey(gameScorekey)) {
			List<String> roomkeys = this.gameScorekeys.get(gameScorekey);
			roomkeys.add(roomkey);
			this.gameScorekeys.put(gameScorekey, roomkeys);

		} else {
			List<String> roomKeys = new ArrayList<String>();
			roomKeys.add(roomkey);
			this.gameScorekeys.put(gameScorekey, roomKeys);
		}
	}

	public void removeGameScore(String roomkey) {
		int playCode = TypeUtils.StringTypeInt(roomkey);
		// 检查 练习场房间号是否存在
		if (goldUsedKeys.containsKey(roomkey)) {
			// 通过练习场房间号,找到对应的游戏类型和底分编码
			Long gameScorekey = this.goldUsedKeys.get(roomkey);
			// 检查 游戏类型和底分的编码是否存在
			if (this.gameScorekeys.containsKey(gameScorekey)) {
				// 获取
				List<String> roomkeys = this.gameScorekeys.get(gameScorekey);
				roomkeys.remove(roomkey);
				if (roomkeys.size() <= 0) {
					this.gameScorekeys.remove(gameScorekey);
				} else {
					this.gameScorekeys.put(gameScorekey, roomkeys);
				}
			}
			if (!this.set.get(playCode)) {
				this.set.set(playCode, true);
			}
			this.goldUsedKeys.remove(roomkey);
		}

	}

	/**
	 * 获取 房间编号
	 * 
	 * @param gameScorekey
	 * @return
	 */
	public List<String> getKey(Long gameScorekey) {
		if (this.gameScorekeys.containsKey(gameScorekey))
			return gameScorekeys.get(gameScorekey);
		return null;
	}

	public List<String> getAllRoomKeyByGameType() {
		ArrayList<String> keylst = new ArrayList<String>();
		// 获取游戏列表
		if (this.refPracticesList == null) {
			CommLog.debug("refPracticesList == null {} ");
			return keylst;
		}
		
		for (RefPractice refPractices : refPracticesList) {
			if (null == refPractices)
				continue;		
			if (GameType.getGameType(refPractices.gameType) == GameType.YGLFL) {
				continue;
			}
			// 获取房间数量。
			List<String> getKey = getKey(getGameTypeGold(
							GameType.getGameType(refPractices.gameType),
							refPractices.baseMark));
			if (null == getKey)
				continue;

			if (isGameType(refPractices.gameType, refPractices.baseMark))
				keylst.addAll(getKey);
		}
		return keylst;
	}

	public boolean isGameType(String gameTypeStr, int baseMark) {
		String gameTypeName = gameTypeStr.toUpperCase();
		if (GameType.SSS.toString().equals(gameTypeName)) {
			return false;
		}
		return true;
	}

}
