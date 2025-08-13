package com.ddm.server.core.network.client2game.handler.room;

import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.proto.c2s.iclass.CBase_RoomXiPai;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CBaseRoomXiPai extends PlayerHandler {
	

    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final CBase_RoomXiPai req = new Gson().fromJson(message, CBase_RoomXiPai.class);
    	long roomID = req.roomID;
    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room) {
			request.error(ErrorCode.NotAllow, "CBaseRoomXiPai not find room:" + roomID);
			return;
		}
    	
    	int needRoomCard = 1;
    	
    	//判断房卡
    	if(!player.getFeature(PlayerCurrency.class).check(room.getPrizeType(), needRoomCard, 0)){
    		request.error(ErrorCode.NotEnough_RoomCardByXiPai, "CBaseRoomXiPai xipai need roomCard:" + needRoomCard);
    		return;
    	}
    	
    	//
    	if(!room.onXiPai(player.getPid()))
    	{
    		request.error(ErrorCode.NotEnough_RoomCardByXiPai, "CBaseRoomXiPai xipai failse.");
    		return;
    	}
    	
    	
    	if (!player.getFeature(PlayerCurrency.class).checkConsumeConsume(needRoomCard, ItemFlow.XiPai, room.getGameType().value(),ResOpType.Again)) {
			request.error(ErrorCode.NotEnough_RoomCardByXiPai, "CBaseRoomXiPai xipai need roomCard:" + needRoomCard);
			return;
		}
    	request.response();
    	
    }
}

