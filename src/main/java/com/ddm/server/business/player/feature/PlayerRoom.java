package com.ddm.server.business.player.feature;

import BaseThread.BaseMutexObject;
import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.PaymentRoomCardType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.ReturnTypeEnum;
import com.ddm.common.proto.c2s.cclass.*;
import com.ddm.common.proto.c2s.iclass.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.GM.MaintainServerMgr;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.room.CardRoomMgr;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.base.ContinueGameRoom;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.config.refdata.ref.RefRoomCost;
import com.ddm.server.core.database.game.bo.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月21日
 */
public class PlayerRoom extends Feature {

	private long roomID = 0;
	public PlayerroomBO bo = null;
	private ReturnRoomCard returnRoomCard = new ReturnRoomCard();
	private final BaseMutexObject _lock = new BaseMutexObject();
	private PlayerContinue playerContinue = new PlayerContinue();
	
	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	public PlayerRoom(Player data) {
		super(data);
	}
	
	public PlayerRoom(){
		super(null);
	}

	@Override
	public void loadDB() {
		this.bo = BM.getBM(PlayerroomBO.class).findOne("pid", player.getPid());
		if (null == this.bo) {
			this.bo = new PlayerroomBO();
			this.bo.setPid(player.getPid());
			this.bo.insert_sync();
		}
	}

	
	
	public PlayerContinue getPlayerContinue() {
		return playerContinue;
	}

	
	public void setPlayerContinue(PlayerContinue playerContinue) {
		this.playerContinue = playerContinue;
	}

	public void setPlayerIds(List<Long> playerIds) {
		this.playerContinue.setPlayerIds(playerIds);
	}

	public long getCurRoomID() {
		return this.roomID;
	}

	/**
	 * 获取扣除直充房卡数量
	 * 
	 * @return
	 */
	public int getRoomCard() {
		return returnRoomCard.getRoomCard();
	}

	/**
	 * 获取扣除平台房卡数量
	 * 
	 * @return
	 */
	public int getZleRoomCard() {
		return returnRoomCard.getZleRoomCard();
	}

	/**
	 * 设置扣除直充房卡和平台房卡数量
	 * 
	 * @param roomCard
	 * @param zleRoomCard
	 */
	public void setRoomCard(int roomCard, int zleRoomCard, int clubRoomCard, ReturnTypeEnum returnType) {
		returnRoomCard.setReturnRoomCard(roomCard, zleRoomCard, clubRoomCard, returnType);
	}

	/**
	 * 清除扣除直充房卡和平台房卡数量
	 */
	public void cleanRoomCard() {
		returnRoomCard.cleanReturnRoomCard();
	}
	
	/**
	 * 更新返回房卡
	 * @return
	 */
	public ReturnRoomCard getReturnRoomCard () {
		return this.returnRoomCard;
	}

	public boolean onEnterRoom(long roomID) {
		lock();
		try {

			if (0 != this.roomID) {
				return false;
			}
			this.player.getFeature(PlayerGold.class).setGoldRoomID(roomID);
			this.roomID = roomID;
			return true;

		} finally {
			unlock();
		}
	}

	public synchronized void onExitRoom(long roomID, Player player) {
		lock();
		try {
			if (this.roomID == roomID) {
				this.roomID = 0;
				this.player.getFeature(PlayerGold.class).cleanGoldRoomID();
				player.cleanCurrentGameType();
				cleanRoomCard();
				this.playerContinue.setRoomID(roomID);
			}
			return;
		} finally {
			unlock();
		}
	}
	
	/**
	 * 强制清空用户的游戏状态
	 * @param player
	 */
	public void onGMExitRoom() {
		if (null == this.player)
			return;
		long rId = this.roomID;
		
		RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(this.roomID);
		if (null != room) {
			room.doDissolveRoom();
		}
		this.roomID = 0;
		this.player.getFeature(PlayerGold.class).cleanGoldRoomID();
		this.player.cleanCurrentGameType();
		cleanRoomCard();
		CommLogD.error("OK clean player room , roomID : {},playerId : {}",rId,this.player.getId());
		
	}
	
	/**
	 * 强制清空用户的游戏状态
	 * @param player
	 */
	public void onArenaExitRoom() {
		if (null == this.player)
			return;
		this.roomID = 0;
		this.player.getFeature(PlayerGold.class).cleanGoldRoomID();
		cleanRoomCard();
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
	public void createRoom(WebSocketRequest request, BaseRoomConfigure bRoomConfigure) {
		this.createRoom(request, bRoomConfigure, false);
	}

	public void createRoom(WebSocketRequest request, BaseRoomConfigure bRoomConfigure, boolean isClubCreateGame) {
        // 检查是否维护中
		if (!MaintainServerMgr.getInstance().checkUnderMaintenance(request, this.player)) {
			return;
		}
		
		//俱乐部设置一键开放
		if (!isClubCreateGame && bRoomConfigure.getClubID()>0 ) {
			ClubMgr.getInstance().clubCreateGameSet(request, this.player, bRoomConfigure);
			return;
		}
		
		if (bRoomConfigure.getCreateType() == CreateType.HELP.value()) {
			//如果代开房创建时 >= 10 
			if (this.player.getFeature(PlayerHelpRoom.class).sizeHelpRoom() >= 10) {
				request.error(ErrorCode.NotEnough_CreateRoom, "sizeHelpRoom >= 10");
				return;
			}
		}
		
		// 检查玩家比赛场状态
		String arenaName = this.checkPlayerArenaState(bRoomConfigure.getCreateType());
		if (StringUtils.isNotStrNull(arenaName)) {
			request.error(ErrorCode.ARENA_NOT_JOIN_ROOMCARD, arenaName);
			return;
		}
		RoomDelegateAbstract<?> baseRoom = null;
		baseRoom = createRoomCard(request, bRoomConfigure);
		
		if (null == baseRoom)
			return;
	}
	
	/**
	 * 检查玩家比赛场状态
	 * @param createType
	 * @return
	 */
	private String checkPlayerArenaState (int createType) {
		if (createType == CreateType.NORMAL.value()) {
			return this.player.getFeature(PlayerArena.class).checkPlayerArenaState();
		}
		return "";
	}
	
	
	
	
	/**
	 * 创建房卡类型房间
	 * @param request
	 * @param gameType 游戏类型
	 * @param className  类名称
	 * @param itemFlow 创建房间类型
	 * @param bRoomConfigure  房间配置
	 * @param cfg 游戏配置
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public <T> RoomDelegateAbstract createRoomCard(WebSocketRequest request,  BaseRoomConfigure bRoomConfigure) {
		return createRoomCard(request, bRoomConfigure,  "", -1);
	}	
	
	@SuppressWarnings("rawtypes")
	public <T> RoomDelegateAbstract createRoomCard(WebSocketRequest request,  BaseRoomConfigure bRoomConfigure, String roomKey, int posID) {
		if (this.roomID != 0) {
			if(null != request) request.error(ErrorCode.Exist_OtherRoom, bRoomConfigure.getGameType().value() + "");
			return null;
		}
		ContinueGameRoom cGameRoom = new ContinueGameRoom();
		if (bRoomConfigure.isContinue()) {
			if (!cGameRoom.isContinue(this, this.playerContinue,bRoomConfigure.getPaymentRoomCardType())) {
				if(null != request) request.error(ErrorCode.NotAllow, "isContinue");
				return null;
			}
		}
		this.cleanRoomCard();
		int roomCard = roomCardCost(bRoomConfigure);
		
		if (roomCard <= -1) {
			CommLogD.error("客户端与服务端房卡配置不符合 , roomCard:{}", roomCard);
			if(null != request) request.error(ErrorCode.NotAllow, "Update the latest version" + roomCard);
			return null;
		}
		
		//-------------------------------------------------------------------------
		//-------------------------------------------------------------------------
		if(!roomConfigure(request, bRoomConfigure, roomCard)) {
			return null;
		}
		//-------------------------------------------------------------------------
		RoomDelegateAbstract<?> room = CardRoomMgr.getInstance().createRoom(this.player.getPid(),   bRoomConfigure,  roomKey, posID);
		if (null == room) {
			this.giveBack(bRoomConfigure);
			if(null != request) request.error(ErrorCode.NotAllow, "createRoomCard unknow");
			return null;
		}
		player.setGameList(bRoomConfigure.getGameType().value());
		SBase_CreateRoom res = new SBase_CreateRoom();
		res.roomID = this.roomID;
		res.roomKey = room.getRoomKey();
		res.createType = bRoomConfigure.getCreateType();
		if(null != request) request.response(res);
		
		if (bRoomConfigure.isContinue()) {
			cGameRoom.playerContinue(this, this.playerContinue, room.getRoomKey(),bRoomConfigure.getPaymentRoomCardType());
		}
		
		return room;
	}
	
	
	private boolean roomConfigure (WebSocketRequest request,BaseRoomConfigure bRoomConfigure,int roomCard) {
		//检查是否代开房
		if (CreateType.HELP.value() == bRoomConfigure.getCreateType()) {
			//代开房 创建房间 房卡
			if (bRoomConfigure.getPaymentRoomCardType() == PaymentRoomCardType.PaymentRoomCardType_AutoPay.value()) {
				// 平分支付不扣
				return true;
			} else if (bRoomConfigure.getPaymentRoomCardType() == PaymentRoomCardType.PaymentRoomCardType_WinnerPay.value()) {
				// 大赢家支付不扣
				return true;
			} else {
				// 代开房者付款
				if (!this.player.getFeature(PlayerCurrency.class).checkAndConsume(roomCard, bRoomConfigure,ResOpType.Lose)) {
					request.error(ErrorCode.NotEnough_RoomCard, "createRoomCard need roomCard:" + roomCard);
					return false;
				}
			}
		} else {
			// 平分房卡
			if (bRoomConfigure.getPaymentRoomCardType() == PaymentRoomCardType.PaymentRoomCardType_AutoPay.value()) {
				if (!this.player.getFeature(PlayerCurrency.class).checkAndConsume(roomCard, bRoomConfigure,ResOpType.Lose)) {
					request.error(ErrorCode.NotEnough_RoomCard, "createRoomCard need auto roomCard:" + roomCard);
					return false;
				}
			} else {
				if (!this.player.getFeature(PlayerCurrency.class).checkAndConsume(roomCard, bRoomConfigure,ResOpType.Lose)) {
					request.error(ErrorCode.NotEnough_RoomCard, "createRoomCard need roomCard:" + roomCard);
					return false;
				}
			}
		}
		return true;
	}
	
	
	/**
	 * 计算房卡ID,获取扣除房卡数量
	 * @param bRoomConfigure
	 * @return
	 */
	public int roomCardCost(BaseRoomConfigure bRoomConfigure) {
		int roomCard = -1;
		if (bRoomConfigure.getPaymentRoomCardType() == PaymentRoomCardType.PaymentRoomCardType_HomeOwerPay.value()) {
			if (GameType.YGMJ.equals(bRoomConfigure.getGameType())) {
				if (bRoomConfigure.getSetCount() == 16) {
					return 2;
				} else {
					return 1;
				}
			} else if (GameType.YGLFL.equals(bRoomConfigure.getGameType())) {
				if (bRoomConfigure.getSetCount() == 8) {
					return 2;
				} else {
					return 1;
				}
			}
		}
		
		if (bRoomConfigure.getPaymentRoomCardType() != PaymentRoomCardType.PaymentRoomCardType_AutoPay.value()) {
			roomCard = RefRoomCost.getCost(bRoomConfigure.getGameType(), bRoomConfigure.getSetCount(), bRoomConfigure.getPlayerNum(),true,bRoomConfigure.getSign()) * bRoomConfigure.getPlayerNum();
		} else {
			roomCard = RefRoomCost.getCost(bRoomConfigure.getGameType(), bRoomConfigure.getSetCount(), bRoomConfigure.getPlayerNum(),
					bRoomConfigure.getPaymentRoomCardType() == PaymentRoomCardType.PaymentRoomCardType_AutoPay.value(),bRoomConfigure.getSign());
		}
		// 校验金钱并扣钱
		return roomCard;
	}

	/**
	 * 回退房卡
	 * 
	 * @param gameType
	 *            游戏类型
	 * @param itemFlow
	 *            创建房间类型
	 * @param several 分成几份
	 */
	public void giveBack(BaseRoomConfigure bRoomConfigure) {
		this.player.getFeature(PlayerCurrency.class).returnCradRoom(returnRoomCard, bRoomConfigure);
	}
	
	public void giveBack(BaseRoomConfigure bRoomConfigure, int several) {
		this.player.getFeature(PlayerCurrency.class).returnCradRoom(returnRoomCard,bRoomConfigure, several);
	}

	/**
	 * 进入房间
	 * 
	 * @param request
	 * @param key
	 *            房间号
	 * @param gameType
	 *            游戏类型
	 * @param itemFlow
	 *            创建房间类型
	 */
	public void findAndEnter(WebSocketRequest request, BaseEnterRoom enterRoom) {
        // 检查是否维护中
		if (!MaintainServerMgr.getInstance().checkUnderMaintenance(request, this.player)) {
			return;
		}
		
		// 已经在其他房间
		if (this.roomID != 0) {
			request.error(ErrorCode.Exist_OtherRoom, enterRoom.getGameType().value() + "");
			return;
		}
		
		// 检查玩家比赛场状态
		String arenaName =this.player.getFeature(PlayerArena.class).checkPlayerArenaState();
		// 检查返回是否为空
		if (StringUtils.isNotStrNull(arenaName)) {
			request.error(ErrorCode.ARENA_NOT_JOIN_ROOMCARD, arenaName);
			return;
		}
		
		
		CardRoomMgr hzRoomMgr = CardRoomMgr.getInstance();
		RoomDelegateAbstract<?> roomTarget = hzRoomMgr.getRoomByKey(enterRoom.getRoomKey());
		if (null == roomTarget) {
			roomTarget = ClubMgr.getInstance().onEnterClubRoom(request, player, enterRoom.getRoomKey(), enterRoom.getPosID());
			if (null == roomTarget) {
				request.error(ErrorCode.ErrorSysMsg, "findAndEnter Room_NotFindRoom");
				return;
			}
		}

		if (!ClubMgr.getInstance().getClubMemberMgr().checkJoinClub(roomTarget.getRoomConfigure().getClubID(), this.player.getPid())) {
			request.error(ErrorCode.CLUB_NOTCLUBMEMBER, "you not a clubMember clubID = " + roomTarget.getRoomConfigure().getClubID());
			return;
		}
		
		// 重复进入同一个房间
		if (roomTarget.getRoomID() == this.roomID) {
			request.response(roomTarget.getEnterRoomInfo());
			return;
		}

		
		this.cleanRoomCard();
		
		// 平方房卡
		if (!this.avgRoomCard(request, roomTarget.getRoomConfigure()))
			return;
		RoomDelegateAbstract<?> eneterRoom = hzRoomMgr.findAndEnter(this.getPid(), enterRoom.getRoomKey(), enterRoom.getPosID());
		if (eneterRoom != null) {
			this.player.setGameList(enterRoom.getGameType().value());
			request.response(eneterRoom.getEnterRoomInfo());
		} else {
			giveBack(roomTarget.getRoomConfigure());
			request.error(ErrorCode.ErrorSysMsg, "MSG_ROOM_FULL_PLAYER");
		}
	}



	/**
	 * 平分房卡
	 * 
	 * @param request
	 * @param isAutoRoomCard
	 *            是否平分
	 * @param type
	 *            游戏类型
	 * @param createRoom
	 *            创建房间类型
	 * @param playerNum
	 *            参与人数
	 * @param setCount
	 *            设置局数
	 *            (WebSocketRequest request, int paymentRoomCardType, GameType type, ItemFlow createRoom,
			int playerNum, int setCount,int sign)
	 */
	public boolean avgRoomCard(WebSocketRequest request, BaseRoomConfigure baseRoomConfigure) {
		if(PaymentRoomCardType.PaymentRoomCardType_HomeOwerPay.value() == baseRoomConfigure.getPaymentRoomCardType()) return true;
		
		int roomCard = RefRoomCost.getCost(baseRoomConfigure.getGameType(), baseRoomConfigure.getSetCount(), baseRoomConfigure.getPlayerNum(), true,baseRoomConfigure.getSign());
		if (PaymentRoomCardType.PaymentRoomCardType_WinnerPay.value() == baseRoomConfigure.getPaymentRoomCardType()) {
			roomCard *= baseRoomConfigure.getPlayerNum();
		}
		if (roomCard <= -1) {
			CommLogD.error("客户端与服务端房卡配置不符合 , roomCard:{}", roomCard);
			request.error(ErrorCode.NotAllow, "Update the latest version" + roomCard);
			return false;
		}
		if (!this.player.getFeature(PlayerCurrency.class).checkAndConsume(roomCard, baseRoomConfigure, ResOpType.Lose)) {
			request.error(ErrorCode.NotEnough_RoomCard, "createLYMJ need auto roomCard:" + roomCard);
			return false;
		}
		
		return true;

	}

	/**
	 * 玩家房间战绩
	 * @param request
	 * @param classType
	 */
	public void playerRoomRecord (WebSocketRequest request,int classType) {
		List<PlayerRoomRecord> pRoomRecords = new ArrayList<PlayerRoomRecord>();
		
		List<GameRoomPlayerBO> gRoomPlayerBOs = BM.getBM(GameRoomPlayerBO.class).findAllBySort("type", classType,"roomID",player.getId(),PrizeType.RoomCard.value(),false,10);
		if (null == gRoomPlayerBOs) {
			request.error(ErrorCode.NotAllow, "玩家房间战绩不存在!");
			return;
		}
		if (gRoomPlayerBOs.size() <= 0){
			request.error(ErrorCode.NotAllow, "玩家房间战绩不存在!");
			return;
		}
		for (GameRoomPlayerBO gRoomPlayerBO : gRoomPlayerBOs) {
			
			GameRoomBO gBo = BM.getBM(GameRoomBO.class).findOne("id", gRoomPlayerBO.getRoomID());
			if (null == gBo)
				continue;
			PlayerRoomRecord pRecord = null;
			// 结束时间 == 0
			if (gBo.getEndTime() == 0){
				CommLogD.info("playerRoomRecord have not endTime  id:{}", gBo.getId());
				continue;
			}

			if (!StringUtils.isNotStrNull(gBo.getPlayerList())){
				CommLogD.info("playerRoomRecord have not getPlayerList  id:{}", gBo.getId());
				continue;
			}
			if (!StringUtils.isNotStrNull(gBo.getRoomKey())){
				CommLogD.info("playerRoomRecord have not getRoomKey  id:{}", gBo.getId());
				continue;
			}
				
			pRecord = new PlayerRoomRecord();
			pRecord.setRoomId(gBo.getId());
			pRecord.setDataJsonRes(gBo.getDataJsonRes());
			pRecord.setEndTime(gBo.getEndTime());
			pRecord.setGameType(gBo.getGameType());
			pRecord.setPlayerNum(gBo.getPlayerNum());
			pRecord.setRoomKey(gBo.getRoomKey());
			pRecord.setSetCount(gBo.getSetCount());
			pRecord.setType(gBo.getType());
			pRecord.setPlayerList(gBo.getPlayerList());
			pRecord.setClubID(gBo.getClubID());
			pRoomRecords.add(pRecord);
		}
		request.response(SPlayer_RoomRecord.make(pRoomRecords));
	}
	
	/**
	 * 玩家房间战绩
	 * @param request
	 * @param classType
	 */
	public void playerRoomRecord (WebSocketRequest request,long clubID, int type) {
		List<PlayerRoomRecord> pRoomRecords = new ArrayList<PlayerRoomRecord>();
		
		HashMap<String, Object> conditions = new HashMap<String, Object>();
		conditions.put("clubID",clubID);
		conditions.put("roomType", PrizeType.RoomCard.value());
		conditions.put("type", type);
		List<GameRoomBO> roomBOs = BM.getBM(GameRoomBO.class).findAllBySort(conditions, "createTime", false, 10);
		if (null == roomBOs || roomBOs.size() <= 0 ) {
			CommLogD.error("playerRoomRecord get GameRoomBO  null clubID : {}",clubID);
			request.error(ErrorCode.NotAllow, "玩家房间战绩不存在!");
			return;
		}
		
		for (GameRoomBO gBo : roomBOs) {
			
			if (null == gBo)
				continue;
			
			PlayerRoomRecord pRecord = null;
			// 结束时间 == 0
			if (gBo.getEndTime() == 0){
				CommLogD.info("playerRoomRecord have not endTime  id:{}", gBo.getId());
				continue;
			}

			if (!StringUtils.isNotStrNull(gBo.getPlayerList())){
				CommLogD.info("playerRoomRecord have not getPlayerList  id:{}", gBo.getId());
				continue;
			}
			if (!StringUtils.isNotStrNull(gBo.getRoomKey())){
				CommLogD.info("playerRoomRecord have not getRoomKey  id:{}", gBo.getId());
				continue;
			}
				
			pRecord = new PlayerRoomRecord();
			pRecord.setRoomId(gBo.getId());
			pRecord.setDataJsonRes(gBo.getDataJsonRes());
			pRecord.setEndTime(gBo.getEndTime());
			pRecord.setGameType(gBo.getGameType());
			pRecord.setPlayerNum(gBo.getPlayerNum());
			pRecord.setRoomKey(gBo.getRoomKey());
			pRecord.setSetCount(gBo.getSetCount());
			pRecord.setType(gBo.getType());
			pRecord.setPlayerList(gBo.getPlayerList());
			pRecord.setClubID(gBo.getClubID());
			pRoomRecords.add(pRecord);
		}
		request.response(SPlayer_RoomRecord.make(pRoomRecords));
	}
	
	
	/**
	 * 玩家转送记录
	 * @param request
	 * @param classType
	 */
	public void playerGiveRoomCardRecord (WebSocketRequest request,long playerID) {
		List<PlayerGiveRoomCardRecord> pRoomRecords = new ArrayList<PlayerGiveRoomCardRecord>();
		
		HashMap<String, Object> conditions = new HashMap<String, Object>();
		conditions.put("givePlayerID",playerID);
		List<GiveRoomCardRecordBO> roomBOs = BM.getBM(GiveRoomCardRecordBO.class).findAllBySort(conditions, "createTime", false, 30);
		if (null == roomBOs || roomBOs.size() <= 0 ) {
			CommLogD.error("playerGiveRoomCardRecord get GiveRoomCardRecordBO  null playerID : {}",playerID);
			request.error(ErrorCode.NotAllow, "玩家房间战绩不存在!");
			return;
		}
		
		for (GiveRoomCardRecordBO gBo : roomBOs) {
			
			if (null == gBo)
				continue;
			
			PlayerGiveRoomCardRecord pRecord = null;
			
				
			pRecord = new PlayerGiveRoomCardRecord();
			pRecord.setCreateTime(gBo.getCreateTime());
			pRecord.setGivePlayerID(gBo.getGivePlayerID());
			pRecord.setGiveRoomCard(gBo.getGiveRoomCard());
//			pRecord.setMsgInfo(gBo.getMsgInfo());
			pRecord.setReceiverPlayerID(gBo.getReceiverPlayerID());
			pRoomRecords.add(pRecord);
		}
		request.response(SPlayer_GiveRoomCardRecord.make(pRoomRecords));
	}
	
	/**
	 * 玩家每局的战绩
	 * @param request
	 * @param roomId
	 */
	public void playerSetRoomRecord (WebSocketRequest request,long roomId) {
		List<GameSetBO> gSetBOs = BM.getBM(GameSetBO.class).findAll("roomID", roomId);
		if (null == gSetBOs) {
			request.error(ErrorCode.NotAllow, "玩家每局的战绩不存在!");
			return;
		}
		List<PlayerSetRoomRecord> pSetRoomRecords = new ArrayList<PlayerSetRoomRecord>();
		PlayerSetRoomRecord pRoomRecord = null;
		
		for (GameSetBO gSetBO : gSetBOs){

			if (gSetBO.getEndTime() == 0)
				continue;
			if (!StringUtils.isNotStrNull(gSetBO.getDataJsonRes()))
				continue;
			
			int playBackCode = gSetBO.getPlayBackCode();
			if (CommTime.minTimeDifference(gSetBO.getEndTime()) > 1440) {
				playBackCode = 0;
			}
			
			
			pRoomRecord = new PlayerSetRoomRecord();
			pRoomRecord.setDataJsonRes(gSetBO.getDataJsonRes());
			pRoomRecord.setEndTime(gSetBO.getEndTime());
			pRoomRecord.setPlaybackCode(playBackCode);
			pRoomRecord.setRoomID(gSetBO.getRoomID());
			pRoomRecord.setSetID(gSetBO.getSetID());
			pSetRoomRecords.add(pRoomRecord);
		}
		request.response(SPlayer_SetRoomRecord.make(pSetRoomRecords));
	}
	

	/**
	 * 玩家回放记录
	 */
	public void playerPlayBack (WebSocketRequest request,int playBackCode,boolean chekcPlayBackCode) {
		if (chekcPlayBackCode){
			if (playBackCode <= 0) {
				request.error(ErrorCode.PlayBack_Error, "回放码不正确!");
				return;
			}
			PlayerPlayBackBO playBackBO = BM.getBM(PlayerPlayBackBO.class).findOne("playBackCode", playBackCode);
			if (null == playBackBO) {
				request.error(ErrorCode.PlayBack_NotExist, "回放记录不存在!");
				return;
			}
			request.response(GameType.valueOf(playBackBO.getGameType()));
			return;
		}
		
		if (playBackCode <= 0) {
			request.error(ErrorCode.PlayBack_Error, "回放码不正确!");
			return;
		}
		//获取玩家回放
		int count = BM.getBM(PlayerPlayBackBO.class).Count(playBackCode);
		if (count <= 0) {
			request.error(ErrorCode.PlayBack_NotExist, "回放记录不存在!");
			return;
		}
		PlayerPlayBackBO pBackBO = BM.getBM(PlayerPlayBackBO.class).findOne("playBackCode",playBackCode);
		if (null == pBackBO) {
			request.error(ErrorCode.PlayBack_NotExist, "回放记录不存在!");
			return;
		}
		if (null == pBackBO.getPlayBackRes()) {
			request.error(ErrorCode.PlayBack_NotExist, "找不到回放记录，请检查回放记录是否存在!");
			return;
		}
		
		StringBuilder playBack = new StringBuilder(pBackBO.getPlayBackRes().toString());
		if (playBack != null) {
			int maxLength = playBack.length();	
			int playBackNum = (maxLength/ 10000) + 1;
			subPlayBack(0,0,maxLength,playBack,playBackNum);		
		}
		BaseSendMsg bSendMsg = SPlayer_PlayBack.make(pBackBO.getRoomID(), pBackBO.getSetID(), pBackBO.getEndTime(),pBackBO.getdPos(),pBackBO.getPlayerList(),pBackBO.getSetCount(),pBackBO.getRoomKey(),pBackBO.getGameType());
		request.response(bSendMsg);		
	}

	
	/**
	 * 截取 回放数据分段
	 * @param idx
	 * @param start
	 * @param maxLength
	 * @param playBack
	 */
	public void subPlayBack (int idx,int start,int maxLength,StringBuilder playBack,int playBackNum) {		
		int end = 0;
		end = start + 10000;
		if (end < maxLength) { 
			String msg = playBack.substring(start, end);
			player.pushProto(SPlayer_PlayBackData.make(idx, msg,playBackNum));
		} else {
			String msg = playBack.substring(start, maxLength);
			player.pushProto(SPlayer_PlayBackData.make(idx, msg,playBackNum));
			return;
		}
		idx++;
		subPlayBack(idx,end,maxLength,playBack,playBackNum);
	}
		
	
	public void addMidLeave() {
		this.bo.saveMidLeave(1 + this.bo.getMidLeave());
		pushInfo();
	}

	public void pushInfo() {
		S1106_RoomInfo fullInfo = fullInfo();
		this.player.pushProto("S1106_RoomInfo", fullInfo); // TODO 切换成协议头
	}

	// 改这里了，记得改下面的worldProto
	public S1106_RoomInfo fullInfo() {
		S1106_RoomInfo info = new S1106_RoomInfo();

		info.midLeave = this.bo.getMidLeave();

		return info;
	}
}