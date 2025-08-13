package com.ddm.server.business.global.room;

import BaseThread.BaseMutexManager;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.room.base.ConcreteCreator;
import com.ddm.server.business.global.room.base.RoomClass;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;

import java.util.ArrayList;
import java.util.Hashtable;

public class CardRoomMgr {
	private static CardRoomMgr instance = new CardRoomMgr();

	public static CardRoomMgr getInstance() {
		return instance;
	}
	
	private final BaseMutexManager _lock = new BaseMutexManager();
	@SuppressWarnings("rawtypes")
	private Hashtable<String, RoomDelegateAbstract> key2rooms = new Hashtable<>();
	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}
	@SuppressWarnings("rawtypes")
	public RoomDelegateAbstract findAndEnter(long pid, String key ,int posID) {
		RoomDelegateAbstract room = null;
		lock();
		do {
			room = key2rooms.get(key);
			if (null == room)
				break;
		} while (false);

		unlock();

		if (!room.enterRoom(pid, posID)) {
			room = null;
		}
		
		return room;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public <T> RoomDelegateAbstract createRoom(long ownerID,  
			BaseRoomConfigure bRoomConfigure, String roomkey, int posID) {
		// 创建房间
		String key = "";
		if (roomkey.equals("")) {
			key = RoomKeyMgr.getInstance().getNewKey(bRoomConfigure.getGameType());
		}else{
			key = roomkey;
		}
		if (key.equals("")) {
			return null;
		}
		ConcreteCreator factory = new ConcreteCreator();
		Class className = RoomClass.getClassName(bRoomConfigure.getGameType());
		RoomDelegateAbstract room = factory.createProduct(className);
		room.initRoomInfo(ownerID, key, bRoomConfigure, posID);
		lock();
		RoomMgr.getInstance().roomPut(room.getRoomID(), room);
		this.key2rooms.put(key, room);
		unlock();

//		ClubMgr.getInstance().onClubRoomStatusChange(room, false);
		return room;
	}
	
	@SuppressWarnings("rawtypes")
	public ArrayList<RoomDelegateAbstract> getAllRoom(long clubID){
		ArrayList<RoomDelegateAbstract> roomList = new ArrayList<RoomDelegateAbstract>();
		for (RoomDelegateAbstract roomDelegateAbstract : this.key2rooms.values()) {
			if (roomDelegateAbstract.getRoomConfigure().getClubID() == clubID) {
				roomList.add(roomDelegateAbstract);
			}
		}
		return roomList;
	}

	
	@SuppressWarnings("rawtypes")
	public RoomDelegateAbstract getRoomByKey(String key) {
		return key2rooms.get(key);
	}
	
	
	public void remove (String roomKey) {
		RoomDelegateAbstract<?> roomDelegateAbstract = this.getRoomByKey(roomKey);
		if (null != roomDelegateAbstract) {
			BaseRoomConfigure bRoomConfigure = roomDelegateAbstract.getRoomConfigure();
			ClubMgr.getInstance().onClubRoomRemove(bRoomConfigure.getClubID(), roomKey, true, true);
		}
		
		this.key2rooms.remove(roomKey);
	}

	@SuppressWarnings("rawtypes")
	public Hashtable<String, RoomDelegateAbstract> getKey2rooms() {
		return key2rooms;
	}

}
