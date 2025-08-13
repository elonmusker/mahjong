package com.ddm.server.business.global.room;

import BaseThread.BaseMutexManager;
import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.server.business.global.arena.ArenaMgr;
import com.ddm.server.business.global.arena.abs.BaseArenaGame;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerRoom;

import java.util.Enumeration;
import java.util.Hashtable;

/**
 * 房间管理
 * 
 * @author Huaxing
 *
 */
public class RoomMgr {
	private static RoomMgr instance = new RoomMgr();
	public static RoomMgr getInstance() {
		return instance;
	}
	private final BaseMutexManager _lock = new BaseMutexManager();

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	@SuppressWarnings("rawtypes")
	private Hashtable<Long, RoomDelegateAbstract> rooms = new Hashtable<>();
	
	public RoomDelegateAbstract<?> getRoom(long id) {
		return rooms.get(id);
	}

	public void roomPut (long roomId,RoomDelegateAbstract<?> roomDelegateAbstract) {
		this.rooms.put(roomId, roomDelegateAbstract);
	}
	
	
	@SuppressWarnings("rawtypes")
	public void removeRoom(long id, PrizeType prizeType,CreateType createType) {
		String key = "";
		RoomDelegateAbstract room = this.rooms.get(id);
		if (null != room) {
			key = room.getRoomKey();
			room.removeHelpRoom();
			room.cleanEndRoom();
		}
		lock();
		this.rooms.remove(id);
		this.remove(key,prizeType,createType);
		unlock();
		RoomRecordMgr.getInstance().remove(id);
		giveBackKey(key,prizeType,createType);
		
	}

	private void remove (String key,PrizeType prizeType,CreateType createType) {
		if (PrizeType.Gold.equals(prizeType)) {
			if (CreateType.ARENA.equals(createType)) {
				//如果是金币消耗类型，并且是比赛场
				ArenaRoomMgr.getInstance().remove(key);
			} else {
				//普通的金币消耗类型
				GoldRoomMgr.getInstance().remove(key);		
			}
		} else {
			CardRoomMgr.getInstance().remove(key);
		}
	}
	
	private void giveBackKey (String key,PrizeType prizeType,CreateType createType) {
		if (PrizeType.Gold.equals(prizeType)) {
			if (CreateType.ARENA.equals(createType)) {
				//如果是金币消耗类型，并且是比赛场
				ArenaKeyMgr.getInstance().giveBackKey(key);
			} else {
				//普通的金币消耗类型
				GoldKeyMgr.getInstance().giveBackKey(key);
			}
		} else {
			RoomKeyMgr.getInstance().giveBackKey(key);
		}
	}
	
	
	@SuppressWarnings({ "rawtypes" })
	public void lostConnect(long pid, boolean isLostConnect) {
		Player player = PlayerMgr.getInstance().getPlayer(pid);
		RoomDelegateAbstract room = this.getRoom(player.getFeature(PlayerRoom.class).getCurRoomID());
		if (room != null) {
			room.lostConnect(pid, isLostConnect);
		}
	}
	
	/**
	 * 获取比赛场房间分数
	 * @param room
	 */
	public void getArenaRoomPoint (RoomDelegateAbstract<?> room) {
		// 金币场消耗类型 - 比赛场。
		if (!(PrizeType.Gold.equals(room.getPrizeType()) && CreateType.ARENA.value() == room.getCreateType().value()))
			return;
		RoomPosMgrDelegateAbstract<?> roomPosMgr = room.getPosMgr();
		if (null == roomPosMgr) {
			// 数据为空
			return;
		}
		RoomPosDelegateAbstract<?> pos =null;
		BaseArenaGame aGameMgr = ArenaMgr.getInstance().getArenaGameInfoMgr(room.getArenaID());
		if (null == aGameMgr)
			return;
		// 遍历所有玩家的数据
		for (int i = 0; i < roomPosMgr.playerNum; i++) {
			pos = roomPosMgr.posList.get(i);
			// 检查玩家数据是否存在
			if (null != pos) {
				aGameMgr.addAPlayerItem(pos.pid, pos.point);
			}
		}
		aGameMgr.removeRoomId(room.getRoomID());
	}
	
	/**
	 * 清除所有房间
	 */
	@SuppressWarnings("rawtypes")
	public void cleanAllRoom () {
		if (this.rooms.size() <= 0) {
			return;
		}
		Enumeration<RoomDelegateAbstract> e = rooms.elements();
		while( e. hasMoreElements() ){
			e.nextElement().doDissolveRoom();
		}
	}
}
