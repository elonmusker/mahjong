package com.ddm.server.core.network.client2game.handler.room;

import com.ddm.common.proto.c2s.iclass.C2105_KickRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 踢出房间
 * @author Huaxing
 *
 */
public class CBaseKickRoom extends PlayerHandler {


    @SuppressWarnings("rawtypes")
	@Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final C2105_KickRoom req = new Gson().fromJson(message, C2105_KickRoom.class);
    	long roomID = req.roomID;
    	int posIndex = req.posIndex;

    	if (posIndex < 0 ){
    		request.error(ErrorCode.NotAllow, "posIndex:"+posIndex);
    		return;
    	}
    	
    	RoomDelegateAbstract room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CBaseKickRoom not find room:"+roomID);
    		return;
    	}
    	room.kickOut(request, player.getPid(), posIndex);
    }
}
