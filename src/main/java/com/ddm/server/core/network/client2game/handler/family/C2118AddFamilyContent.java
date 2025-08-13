package com.ddm.server.core.network.client2game.handler.family;

import com.ddm.common.proto.c2s.iclass.C2118_AddFamilyContent;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.family.Family;
import com.ddm.server.business.global.family.FamilyManager;
import com.ddm.server.business.global.family.FamilyMessage;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerFamily;
import com.ddm.server.core.database.game.bo.PlayerFamilyBO;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class C2118AddFamilyContent extends PlayerHandler {
	
	
    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final C2118_AddFamilyContent req = new Gson().fromJson(message, C2118_AddFamilyContent.class);
    	handle(player, request, req);
    }
    
    public static void handle(Player player, WebSocketRequest request, C2118_AddFamilyContent req){
    	
    	FamilyManager familyManager = FamilyManager.getInstance();
    	
    	PlayerFamilyBO playerFamilyBO = player.getFeature(PlayerFamily.class).getBo();
    	
    	long familyID = playerFamilyBO.getFamilyID();
    	
    	//如果没有工会
    	if(familyID == 0){
    		CommLogD.error("C2118AddFamilyContent player not join family");
    		request.response();
    		return;
    	}
    	Family family = familyManager.getFamily(familyID);
    	if(family == null){
    		request.error(ErrorCode.NotAllow, "C2118AddFamilyContent not find familyID:" + familyID);
    		return;
    	}
    	
    	long bestPid = family.getFamilyBO().getYDayPid();
    	if(bestPid == 0){
    		request.error(ErrorCode.NotAllow, "C2118AddFamilyContent family not bestPid");
    		return;
    	}
    	
    	long pid = player.getId();
    	
    	int likeID = req.likeID;
    	String content = req.content;
    	
    	FamilyMessage familyMessage = family.getFamilyMessage();
    	if(content.length() > 0){
    		//如果文本留言过了
    		if(familyMessage.isPlayerHaveMsg(pid)){
    			request.error(ErrorCode.NotAllow, "已经留言过了");
    			return;
    		}
    	}
    	familyMessage.addNewMessage(pid, likeID, content);
    	
    	request.response(family.getFamilyMessageInfo());
    }
}