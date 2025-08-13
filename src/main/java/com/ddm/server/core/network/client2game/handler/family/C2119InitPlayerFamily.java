package com.ddm.server.core.network.client2game.handler.family;

import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerFamily;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;


public class C2119InitPlayerFamily extends PlayerHandler {
	
	
    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	handle(player, request);
    }
    
    public static void handle(Player player, WebSocketRequest request){
    	
    	PlayerFamily playerFamily = player.getFeature(PlayerFamily.class);
    	request.response(playerFamily.getPlayerFamilyInfo(true));
    }
}