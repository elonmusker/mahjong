package com.ddm.server.business.global.room;

import BaseThread.BaseMutexManager;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.server.business.global.room.base.ConcreteCreator;
import com.ddm.server.business.global.room.base.RoomClass;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;

import java.util.Hashtable;

public class ArenaRoomMgr {
	private static ArenaRoomMgr instance = new ArenaRoomMgr();

	public static ArenaRoomMgr getInstance() {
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
	private Hashtable<String, RoomDelegateAbstract> key2roomArenas = new Hashtable<>();
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public <T> RoomDelegateAbstract createArenaRoom(long ownerID,  
			BaseRoomConfigure bRoomConfigure) {
		// 创建房间
		String key = ArenaKeyMgr.getInstance().getNewKey(bRoomConfigure.getGameType(), bRoomConfigure.getBaseMark());
		if (key.equals("")) {
			return null;
		}
		ConcreteCreator factory = new ConcreteCreator();
		Class className = RoomClass.getClassName(bRoomConfigure.getGameType());
		RoomDelegateAbstract room = factory.createProduct( className );
		room.initRoomInfo(ownerID, key, bRoomConfigure, -1);
		lock();
		RoomMgr.getInstance().roomPut(room.getRoomID(), room);
		this.key2roomArenas.put(key, room);
		unlock();

		return room;
	}
	

	
	@SuppressWarnings("rawtypes")
	public RoomDelegateAbstract getRoomByKeyArena(String key) {
		return key2roomArenas.get(key);
	}
	
	@SuppressWarnings("rawtypes")
	public RoomDelegateAbstract findAndEnterArena(long pid, String key,int initPoint) {
		RoomDelegateAbstract room = null;
		lock();
		do {
			room = key2roomArenas.get(key);
			if (null == room)
				break;
		} while (false);

		unlock();

		if (!room.enterRoom(pid, -1,initPoint)) {
			room = null;
		}
		return room;
	}
	
	public void remove (String roomKey) {
		this.key2roomArenas.remove(roomKey);
	}
	
}
