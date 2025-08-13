package com.ddm.server.core.network.client2game.handler.family;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.family.Family;
import com.ddm.server.business.global.family.FamilyManager;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerFamily;
import com.ddm.server.core.database.game.bo.PlayerFamilyBO;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

public class C2121InitFamilyContent extends PlayerHandler {
	
    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	handle(player, request);
    }
    
    public static void handle(Player player, WebSocketRequest request){
    	
    	FamilyManager familyManager = FamilyManager.getInstance();
    	
    	PlayerFamilyBO playerFamilyBO = player.getFeature(PlayerFamily.class).getBo();
    	long familyID = playerFamilyBO.getFamilyID();
    	
    	//如果没有工会
    	if(familyID == 0){
    		CommLogD.error("C2121InitFamilyContent player not join family");
    		request.response();
    		return;
    	}
    	Family family = familyManager.getFamily(familyID);
    	if(family == null){
        		request.error(ErrorCode.NotAllow, "C2121InitFamilyContent not find familyID:" + familyID);
        		return;
    	}
    	request.response(family.getFamilyMessageInfo());
    }
}