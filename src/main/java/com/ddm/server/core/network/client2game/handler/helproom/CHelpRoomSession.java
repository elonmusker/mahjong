package com.ddm.server.core.network.client2game.handler.helproom;

import com.ddm.common.proto.c2s.iclass.helproom.CHelpRoom_GetList;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerHelpRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CHelpRoomSession extends PlayerHandler{
    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final CHelpRoom_GetList clientPack = new Gson().fromJson(message, CHelpRoom_GetList.class);
    	if (null == clientPack) {
    		request.error(ErrorCode.NotAllow, "CHelpRoomSession null == clientPack");
    		return;
    	}
    	
    	if (clientPack.type == 1) {
        	player.getFeature(PlayerHelpRoom.class).setHelpRoomSession(true);
        	request.response();
    	} else if (clientPack.type == 2) {
    		player.getFeature(PlayerHelpRoom.class).setHelpRoomSession(false);
    		request.response();
    	} else {
    		request.error(ErrorCode.NotAllow, "CHelpRoomSession clientPack.type {}",clientPack.type);
    	}
    	
    }
}
