package com.ddm.server.core.network.client2game.handler.room;

import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.proto.c2s.iclass.C2104_UnReadyRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 没有准备的房间
 * @author Huaxing
 *
 */
public class CBaseUnReadyRoom extends PlayerHandler {


    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final C2104_UnReadyRoom req = new Gson().fromJson(message, C2104_UnReadyRoom.class);
    	long roomID = req.roomID;
    	int posIndex = req.posIndex;

    	if (posIndex < 0 ){
    		request.error(ErrorCode.NotAllow, "posIndex:"+posIndex);
    		return;
    	}
    	
    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CBaseUnReadyRoom not find room:"+roomID);
    		return;
    	}
    	if (room.getRoomConfigure().getCreateType() == CreateType.NORMAL.value()) {
	    	if (0 == posIndex){
	    		request.error(ErrorCode.NotAllow, "CBaseUnReadyRoom you are ownner:");
	    		return;
	    	}
    	}
    	room.playerReady(request, false, player.getPid(), posIndex);
    }
}
