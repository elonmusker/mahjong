package com.ddm.server.business.player.feature;

import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PaymentRoomCardType;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.ReturnRoomCard;
import com.ddm.common.proto.c2s.cclass.RoomPlayerPos;
import com.ddm.common.proto.c2s.cclass.helproom.HelpRoomEnum.OwnerDroitEnum;
import com.ddm.common.proto.c2s.cclass.helproom.HelpRoomItem;
import com.ddm.common.proto.c2s.cclass.helproom.HelpRoomRecordItem;
import com.ddm.common.proto.c2s.iclass.helproom.SHelpRoom_Item;
import com.ddm.common.proto.c2s.iclass.helproom.SPlayer_HelpRoom;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.HelpRoomMgr;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.database.game.bo.GameRoomBO;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

/**
 * 玩家 代开房
 * @author Huaxing
 *
 */
public class PlayerHelpRoom extends Feature {
	private boolean isHelpRoomSession = false;
	private Hashtable<Long,HelpRoomItem> helpRoomMap = new Hashtable<>();
	private Hashtable<Long,ReturnRoomCard> returnRoomCardMap = new Hashtable<>();
	public PlayerHelpRoom(Player player) {
		super(player);
	}

	@Override
	public void loadDB() {
		
	}
	
	/**
	 * 玩家代开房数量
	 * @return
	 */
	public int sizeHelpRoom () {
		return this.helpRoomMap.size();
	}
	
	/**
	 * 添加返回房卡项
	 * @param roomId
	 */
	public void addReturnRoomCardMap (RoomDelegateAbstract<?> rDelegateAbstract) {
		if (PaymentRoomCardType.PaymentRoomCardType_HomeOwerPay.equals(PaymentRoomCardType.valueOf(rDelegateAbstract.getPaymentRoomCardType()))) {
			ReturnRoomCard roomCard = new ReturnRoomCard(this.player.getFeature(PlayerRoom.class).getReturnRoomCard());
			this.returnRoomCardMap.put(rDelegateAbstract.getRoomID(), roomCard);
		}
	}
	
	/**
	 * 回退房卡
	 * @param roomID
	 * @param gameType
	 * @param itemFlow
	 * @param clubID
	 */
	public void helpRoomGiveBack ( long roomID,BaseRoomConfigure bRoomConfigure) {
		ReturnRoomCard returnRoomCard = this.returnRoomCardMap.get(roomID);
		if (null == returnRoomCard) {
			return;
		}
		this.player.getFeature(PlayerCurrency.class).returnCradRoom(returnRoomCard, bRoomConfigure);
	}
	
	
	/**
	 * 增加代开房列表项
	 * @param roomBO
	 * @param playerList
	 * @param hState
	 */
	public void addHelpRoomList (RoomDelegateAbstract<?> rDelegateAbstract) {
		// 检查是否为空
		if (null == rDelegateAbstract) {
			CommLogD.warn(" addHelpRoomList null == rDelegateAbstract ");
			return;
		}
		// 获取房间的数据库信息
		GameRoomBO gameRoomBO = rDelegateAbstract.getGameRoomBo();
		if (null == gameRoomBO) {
			CommLogD.warn(" addHelpRoomList null == gameRoomBO ");
			return;
		}
		// 检查创建房间类型 是否 代开房
		if (gameRoomBO.getCreateType() != CreateType.HELP.value()) {
			return;
		}
		// 检查创建房间的房主 是否 本人
		if (rDelegateAbstract.getOwnerID() != this.player.getPid()) {
			return;
		}
		this.helpRoomMap.put(gameRoomBO.getId(), newHelpRoomItem(rDelegateAbstract));
		this.addReturnRoomCardMap(rDelegateAbstract);
	}
	
	/**
	 * 新建代开房项
	 * @return
	 */
	private HelpRoomItem newHelpRoomItem (RoomDelegateAbstract<?> rDelegateAbstract) {
		GameRoomBO roomBO = rDelegateAbstract.getGameRoomBo();
		
		List<RoomPlayerPos> playerPosList = rDelegateAbstract.getPosMgr().getRoomPlayerPosList();		
		HelpRoomItem hRoomItem = new HelpRoomItem();
		hRoomItem.setDataJsonCfg(roomBO.getDataJsonCfg());
		hRoomItem.setGameType(roomBO.getGameType());
		hRoomItem.setRoomKey(roomBO.getRoomKey());
		hRoomItem.setRoomState(rDelegateAbstract.getState());
		hRoomItem.setRoomId(roomBO.getId());
		
		String playerList = new Gson().toJson(playerPosList);
		hRoomItem.setPlayerList(playerList);
		hRoomItem.setPlayerNum(playerPosList.size());
		return hRoomItem;
	}

	/**
	 * 移除一个代开房列表项
	 * @param roomId
	 */
	public void removeHelpRoomItem (GameRoomBO roomBO) {
		if (null == roomBO)
			return;
		this.helpRoomMap.remove(roomBO.getId());
		this.returnRoomCardMap.remove(roomBO.getId());
		HelpRoomMgr.getInstance().addHelpRoomRecord(roomBO);
		
		if (this.isHelpRoomSession) {
			HelpRoomItem hRoomItem = new HelpRoomItem();
			hRoomItem.setRoomId(roomBO.getId());
			hRoomItem.setRoomState(RoomState.End);
			this.player.pushProto(SHelpRoom_Item.make(hRoomItem));
		}
	}
	
	/**
	 * 设置房间状态和玩家人数
	 * @param rDelegateAbstract
	 */
	public void setHelpRoomItemPlayer (RoomDelegateAbstract<?> rDelegateAbstract) {
		HelpRoomItem hRoomItem = this.helpRoomMap.get(rDelegateAbstract.getRoomID());
		if (null == hRoomItem) {
			return;
		}
		List<RoomPlayerPos> playerPosList = rDelegateAbstract.getPosMgr().getRoomPlayerPosList();
		String playerList = new Gson().toJson(playerPosList);
		hRoomItem.setPlayerList(playerList);
		hRoomItem.setPlayerNum(playerPosList.size());
		hRoomItem.setRoomState(rDelegateAbstract.getState());
		
		if (this.isHelpRoomSession) {
			this.player.pushProto(SHelpRoom_Item.make(hRoomItem));
		}
	}
	
	/**
	 * 获取代开房记录列表
	 * @param request
	 */
	public void getHelpRoomRecordList (WebSocketRequest request) {
		List<HelpRoomRecordItem> hRecordItems = HelpRoomMgr.getInstance().getHelpRoomRecordList(this.player.getPid());
		if (null == hRecordItems) {
			request.error(ErrorCode.NotAllow, "getHelpRoomRecordList null == hRecordItems pid : {}",this.player.getPid());
			return;
		}
		request.response(SPlayer_HelpRoom.make(this.getPid(), hRecordItems));
	}
	

	/**
	 * 获取代开房列表
	 * @param request
	 */
	@SuppressWarnings("unused")
	public void getHelpRoomItemList (WebSocketRequest request) {
		// 是否有代开房列表
		if (this.helpRoomMap.size() <= 0) {
			request.error(ErrorCode.NotAllow, "this.helpRoomMap.size() <= 0 pid : {}",this.player.getPid());
			return;
		}
		List<HelpRoomItem> helpRoomItemList = new ArrayList<HelpRoomItem>(this.helpRoomMap.values());
		if (null == helpRoomItemList) {
			request.error(ErrorCode.NotAllow, "getHelpRoomItemList null == helpRoomItemList pid : {}",this.player.getPid());
			return;
		}
		this.isHelpRoomSession = true;
		request.response(SPlayer_HelpRoom.make(this.getPid(), helpRoomItemList));
	}
	
	
	/**
	 * 代开房房主权限
	 * @param request
	 * @param roomId 房间ID 
	 * @param posIdx 玩家
	 * @param ownerDroit 权限动作
	 */
	public void ownerDroit (WebSocketRequest request,long roomId,int posIdx,int ownerDroit) {
		// 检查是否有该列表项
		HelpRoomItem helpItem = this.helpRoomMap.get(roomId);
		if (null == helpItem) {
			request.error(ErrorCode.NotAllow, "null == helpItem");
			return;
		}
		// 检查是否满足条件
		if (!RoomState.Init.equals(helpItem.getRoomState())) {
			request.error(ErrorCode.NotAllow, "!RoomState.Init helpItem.getRoomState() {} ",helpItem.getRoomState());
			return;
		}
		
		// 检查是否有房间
    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomId);
    	if (null == room) {
			request.error(ErrorCode.NotAllow, "null == room");
    		return;
    	}
    	// 检查是否有正确的房主权限
    	OwnerDroitEnum ownerDroitEnum = OwnerDroitEnum.valueOf(ownerDroit);
    	if (OwnerDroitEnum.Not.equals(ownerDroitEnum)) {
    		request.error(ErrorCode.NotAllow, "OwnerDroitEnum.Not.equals(ownerDroitEnum)");
    		return;
    	}
    	
		if (OwnerDroitEnum.Dissolve.equals(ownerDroitEnum)) {
			//房主解散
			room.dissolveRoom(request, this.player.getPid());
		} else if (OwnerDroitEnum.KickOut.equals(ownerDroitEnum)) {
			//房主踢人
			room.kickOut(request, this.player.getPid(), posIdx);
		}
	}

	public boolean isHelpRoomSession() {
		return isHelpRoomSession;
	}

	public void setHelpRoomSession(boolean isHelpRoomSession) {
		this.isHelpRoomSession = isHelpRoomSession;
	}
	
	
	
}
