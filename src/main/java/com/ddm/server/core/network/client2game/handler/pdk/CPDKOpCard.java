package com.ddm.server.core.network.client2game.handler.pdk;

import com.ddm.common.proto.c2s.iclass.pdk.CPDK_OpCard;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.pk.pdk.PDKRoom;
import com.ddm.server.business.global.pk.pdk.PDKRoomSet;
import com.ddm.server.business.global.pk.pdk.PDKRoomSetSound;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/*
 * 操作牌
 * */

public class CPDKOpCard extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CPDK_OpCard clientPack = new Gson().fromJson(message, CPDK_OpCard.class);
    	
		PDKRoom<?> room = (PDKRoom<?>) RoomMgr.getInstance().getRoom(clientPack.roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CPDKOpenCard not find room:"+clientPack.roomID);
    		return;
    	}
    	PDKRoomSet set =  (PDKRoomSet) room.getCurSet();
    	if(null == set){
    		request.error(ErrorCode.NotAllow, "CPDKOpenCard not set room:"+clientPack.roomID);
    		return;
    	}
    	PDKRoomSetSound sound = set.getCurRound();
    	if(null == sound){
    		request.error(ErrorCode.NotAllow, "CPDKOpenCard not sound room:"+clientPack.roomID);
    		return;
    	}
    	sound.onOpCard(request,  clientPack);		
	}
}
