package com.ddm.server.business.global.room;

import BaseThread.BaseMutexManager;
import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.proto.c2s.cclass.helproom.HelpRoomRecordItem;
import com.ddm.server.core.database.game.bo.GameRoomBO;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

/**
 * 帮助开房 (代开房)
 * 
 * @author Huaxing
 *
 */
public class HelpRoomMgr {
	private static HelpRoomMgr instance = new HelpRoomMgr();
	private final BaseMutexManager _lock = new BaseMutexManager();

	// key : 房主ID,value : 代开房记录
	private Hashtable<Long, List<HelpRoomRecordItem>> helpRoomRecordItems = new Hashtable<>();
	public static HelpRoomMgr getInstance() {
		return instance;
	}

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	/**
	 * 增加代开房记录
	 * @param roomBO
	 */
	public void addHelpRoomRecord(GameRoomBO roomBO) {
		// 检查创建类型是否代开房
		if (roomBO.getCreateType() != CreateType.HELP.value())
			return;
		//增加代开房记录
		this.addHelpRoomRecordMap(roomBO);
	}

	/**
	 * 添加代开房记录
	 * 
	 * @param roomBO
	 */
	private void addHelpRoomRecordMap(GameRoomBO roomBO) {
		if (roomBO.getEndTime() <= 0)
			return;
		// 获取代开房记录
		List<HelpRoomRecordItem> gBos = this.helpRoomRecordItems.get(roomBO.getOwnner());
		if (null == gBos) {
			// 没有代开房记录新建一条
			gBos = new ArrayList<HelpRoomRecordItem>();
			gBos.add(this.newHelpRoomRecordItem(roomBO));
			this.helpRoomRecordItems.put(roomBO.getOwnner(), gBos);
		} else {
			// 新增一条代开房记录
			gBos.add(this.newHelpRoomRecordItem(roomBO));
			this.helpRoomRecordItems.put(roomBO.getOwnner(), gBos);
		}
	}
	
	/**
	 * 新建一条代开房记录
	 * @param roomBO
	 * @return
	 */
	private HelpRoomRecordItem newHelpRoomRecordItem(GameRoomBO roomBO) { 
		HelpRoomRecordItem hRecordItem = new HelpRoomRecordItem();
		hRecordItem.setRoomId(roomBO.getId());
		hRecordItem.setRoomKey(roomBO.getRoomKey());
		hRecordItem.setSetCount(roomBO.getSetCount());
		hRecordItem.setGameType(roomBO.getGameType());
		hRecordItem.setEndTime(roomBO.getEndTime());
		hRecordItem.setDataJsonRes(roomBO.getDataJsonRes());
		hRecordItem.setDataJsonCfg(roomBO.getDataJsonCfg());
		hRecordItem.setPlayerList(roomBO.getPlayerList());
		return hRecordItem;
	}
	
	/**
	 * 清除开房记录
	 */
	public void cleanHelpRoomRecord () {
		this.helpRoomRecordItems.clear();
	}
	
	/**
	 * 获取代开房记录
	 * @param ownnerId
	 * @return
	 */
	public List<HelpRoomRecordItem> getHelpRoomRecordList(long ownnerId) {
		return this.helpRoomRecordItems.get(ownnerId);	
	}
	
	
	

	

}
