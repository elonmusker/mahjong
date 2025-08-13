package com.ddm.server.business.player.feature;

import BaseThread.BaseMutexObject;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.iclass.SBase_CreateRoom;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.GM.MaintainServerMgr;
import com.ddm.server.business.global.entity.GoldKey;
import com.ddm.server.business.global.room.GoldKeyMgr;
import com.ddm.server.business.global.room.GoldRoomMgr;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class PlayerGold extends Feature {
	private long roomID = 0;
	private int practiceId = -1;
	private final BaseMutexObject _lock = new BaseMutexObject();
	
	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	public PlayerGold(Player data) {
		super(data);
	}

	@Override
	public void loadDB() {

	}
	
	public void cleanGoldRoomID () {
		this.roomID = 0L;
	}

	public void setGoldRoomID (long roomID) {
		this.roomID = roomID;
	}
	
	
	
	public int getPracticeId() {
		return practiceId;
	}
	/**
	 * 创建房间
	 * 
	 * @param request
	 * @param gameType
	 *            游戏类型
	 * @param itemFlow
	 *            创建房间类型
	 * @param prizeType
	 *            房卡、金币场
	 * @param bRoomConfigure
	 *            公共配置
	 * @param cfg
	 */
	public <T> void createRoom(WebSocketRequest request, BaseRoomConfigure bRoomConfigure,int practiceId) {
        // 检查是否维护中
		if (!MaintainServerMgr.getInstance().checkUnderMaintenance(request, this.player)) {
			return;
		}

		// 检查玩家比赛场状态
		String arenaName =this.player.getFeature(PlayerArena.class).checkPlayerArenaState();
		// 检查返回是否为空
		if (StringUtils.isNotStrNull(arenaName)) {
			request.error(ErrorCode.ARENA_NOT_JOIN_ROOMCARD, arenaName);
			return;
		}
		
		RoomDelegateAbstract<?> baseRoom = null;
		baseRoom = createRoomGold(request,  bRoomConfigure);
		this.practiceId = practiceId;
		if (null == baseRoom) {
			return;
		}
	}
	
	/**
	 * 创建金币房间类型
	 * 
	 * @param request
	 * @param gameType
	 * @param itemFlow
	 * @param className
	 * @param bRoomConfigure
	 * @param cfg
	 * @return
	 */
	public <T> RoomDelegateAbstract<?> createRoomGold(WebSocketRequest request,  BaseRoomConfigure bRoomConfigure) {
		// 进入练习场，选择游戏类型，底分。
		// 再次进入重复的练习场
		RoomDelegateAbstract<?> againRoom = goldAgainRoom(request, bRoomConfigure.getGameType());
		if (null != againRoom)
			return againRoom;
		// 检查玩家的金币，是否满足条件。
		ErrorCode errorCode = this.player.getFeature(PlayerCurrency.class).checkGold(bRoomConfigure.getMin(),
				bRoomConfigure.getMax());
		if (errorCode != ErrorCode.Success) {
			request.error(errorCode, "Check player the player's gold coins meet the requirements");
			return null;
		}
		// 寻找是否有合适的练习场
		ArrayList<GoldKey> goldKeys = getGoldKeys(bRoomConfigure.getGameType(), bRoomConfigure.getBaseMark());
		if (goldKeys.size() > 0) {
			// 否则有练习场，判断场内人数。
			for (GoldKey goldKey : goldKeys) {
				RoomDelegateAbstract<?> room = GoldRoomMgr.getInstance().getRoomByKeyGold(goldKey.getKey());
				if (room != null) {
					if (findAndEnterGold(request, goldKey.getKey(), bRoomConfigure.getGameType()))
						break;
				}
			}

		} else {
			// 如果没有，则创建练习场，自动准备并且等待玩家进入。
			RoomDelegateAbstract<?> room = GoldRoomMgr.getInstance().createGoldRoom(this.player.getPid(),  bRoomConfigure);
			if (null == room) {
				request.error(ErrorCode.NotAllow, "createRoomCard unknow");
				return null;
			}

			player.setGameList(bRoomConfigure.getGameType().value());
			SBase_CreateRoom res = new SBase_CreateRoom();
			res.roomID = this.roomID;
			res.roomKey = room.getRoomKey();
			request.response(res);
			return room;
		}
		return null;
	}

	/**
	 * 获取练习场，空位的放假
	 * 
	 * @param gameType
	 *            游戏类型
	 * @param baseScore
	 *            底分
	 * @return
	 */
	private ArrayList<GoldKey> getGoldKeys(GameType gameType, int baseMark) {
		ArrayList<GoldKey> goldKeys = new ArrayList<GoldKey>();
		// 获取 该游戏类型和底分的 房间
		List<String> arrGetKey = GoldKeyMgr.getInstance().getKey(GoldKeyMgr.getInstance().getGameTypeGold(gameType, baseMark));
		if (null == arrGetKey)
			return goldKeys;
		if (arrGetKey.size() > 0) {
			for (String key : arrGetKey) {
				// 通过key 查找房间.
				RoomDelegateAbstract<?> room = GoldRoomMgr.getInstance().getRoomByKeyGold(key);
				if (room != null) {
					// 查看房间里面的空位
					int emptyPosSize = room.getPosMgr().getEmptyPosSize();
					if (emptyPosSize > 0) {
						// 记录有空位的房间
						goldKeys.add(new GoldKey(key, emptyPosSize));
					}
				} else {
					continue;
				}
			}
			// 从小到大排序
			sortGoldKeys(goldKeys);
		}
		return goldKeys;
	}

	/**
	 * 排序 从小到大
	 * 
	 * @param goldKeys
	 */
	private void sortGoldKeys(ArrayList<GoldKey> goldKeys) {
		Collections.sort(goldKeys, new Comparator<GoldKey>() {
			@Override
			public int compare(GoldKey o1, GoldKey o2) {
				return o1.getPlayerNum() - o2.getPlayerNum();
			}
		});
	}

	/**
	 * 进入房间练习场
	 * 
	 * @param request
	 * @param key
	 *            房间号
	 * @param gameType
	 *            游戏类型
	 * @param itemFlow
	 *            创建房间类型
	 */
	public boolean findAndEnterGold(WebSocketRequest request, String key, GameType gameType) {
        // 检查是否维护中
		if (!MaintainServerMgr.getInstance().checkUnderMaintenance(request, this.player)) {
			return false;
		}


		GoldRoomMgr goldRoomMgr = GoldRoomMgr.getInstance();
		RoomDelegateAbstract<?> roomTarget = goldRoomMgr.getRoomByKeyGold(key);

		if (null == roomTarget) {
			request.error(ErrorCode.ErrorSysMsg, "Room_NotFindRoom");
			return false;
		}

		// 重复进入同一个房间
		if (roomTarget.getRoomID() == this.roomID) {
			request.response(roomTarget.getEnterRoomInfo());
			return false;
		}

		// 已经在其他房间
		if (this.roomID != 0) {
			request.error(ErrorCode.Exist_OtherRoom, gameType.value() + "");
			return false;
		}

		RoomDelegateAbstract<?> eneterRoom = goldRoomMgr.findAndEnterGold(this.getPid(), key);
		if (eneterRoom != null) {
//			this.playerContinue.cleanPlayerContinue();
			this.player.setGameList(gameType.value());
			request.response(eneterRoom.getEnterRoomInfo());
			return true;
		} else {
			request.error(ErrorCode.ErrorSysMsg, "MSG_ROOM_FULL_PLAYER");
			return false;
		}

	}

	/**
	 * 玩家中途离开房间后， 又匹配房间，再次进入原本的房间。
	 */
	public RoomDelegateAbstract<?> goldAgainRoom(WebSocketRequest request, GameType gameType) {
		if (this.roomID == 0)
			return null;
		RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(this.roomID);
		if (room != null) {
			if (room.getGameType() == gameType && room.getPrizeType() == PrizeType.Gold) {
				request.response(room.getEnterRoomInfo());
				return room;
			} else {
				request.error(ErrorCode.Exist_OtherRoom, gameType.value() + "");
				return room;
			}
		}
		return null;
	}

}
