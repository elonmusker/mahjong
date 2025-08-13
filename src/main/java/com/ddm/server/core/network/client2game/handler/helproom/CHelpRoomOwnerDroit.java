package com.ddm.server.core.network.client2game.handler.helproom;

import com.ddm.common.proto.c2s.iclass.helproom.CHelpRoom_OwnerDroit;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerHelpRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 代开房房主权限
 * @author Huaxing
 *
 */
public class CHelpRoomOwnerDroit extends PlayerHandler {
    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	
    	final CHelpRoom_OwnerDroit clientPack = new Gson().fromJson(message, CHelpRoom_OwnerDroit.class);

    	if (null == clientPack) {
    		request.error(ErrorCode.NotAllow, "null == clientPack");
    		return;
    	}

    	player.getFeature(PlayerHelpRoom.class).ownerDroit(request, clientPack.roomId, clientPack.posIdx, clientPack.ownerDroit);
    }
}
