package com.ddm.server.core.network.client2game.handler.pdk;

import com.ddm.common.proto.c2s.iclass.pdk.CPDK_AddDouble;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.pk.pdk.PDKRoom;
import com.ddm.server.business.global.pk.pdk.PDKRoomSet;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/*
 * 加倍
 * */

public class CPDKAddDouble extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CPDK_AddDouble clientPack = new Gson().fromJson(message, CPDK_AddDouble.class);
    	
		PDKRoom<?> room = (PDKRoom<?>) RoomMgr.getInstance().getRoom(clientPack.roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CPDKAddDouble not find room:"+clientPack.roomID);
    		return;
    	}
    	PDKRoomSet set =  (PDKRoomSet) room.getCurSet();
    	if(null == set){
    		request.error(ErrorCode.NotAllow, "CPDKAddDouble not set room:"+clientPack.roomID);
    		return;
    	}
    	set.onAddDouble(request,  clientPack);		
	}
}
