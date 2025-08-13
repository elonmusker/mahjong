package com.ddm.server.core.network.client2game.handler.family;

import com.ddm.common.proto.c2s.iclass.C2116_JoinFamily;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.family.FamilyManager;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class C2116JoinFamily extends PlayerHandler {
	
	
    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final C2116_JoinFamily req = new Gson().fromJson(message, C2116_JoinFamily.class);
    	handle(player, request, req);
    }
    
    public static void handle(Player player, WebSocketRequest request, C2116_JoinFamily req){
    	long familyID = req.familyID;
    	
    	FamilyManager familyManager = FamilyManager.getInstance();
    	
    	if(!familyManager.joinFamily(player.getPid(), familyID)){
    		request.error(ErrorCode.ErrorSysMsg, "Family_JoinFail");
    		return;
    	}
    	request.response();
    	
    }
}