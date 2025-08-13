package com.ddm.server.core.network.client2game.handler.yglfl;

import com.ddm.common.proto.c2s.iclass.yglfl.CYGLFL_OpCard;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.pk.yglfl.YGLFLRoom;
import com.ddm.server.business.global.pk.yglfl.YGLFLRoomSet;
import com.ddm.server.business.global.pk.yglfl.YGLFLRoomSetSound;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 操作牌
 * */

public class CYGLFLOpCard extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CYGLFL_OpCard clientPack = new Gson().fromJson(message, CYGLFL_OpCard.class);
    	
		YGLFLRoom<?> room = (YGLFLRoom<?>) RoomMgr.getInstance().getRoom(clientPack.roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CYGLFLOpCard not find room:"+clientPack.roomID);
    		return;
    	}
    	YGLFLRoomSet set =  (YGLFLRoomSet) room.getCurSet();
    	if(null == set){
    		request.error(ErrorCode.NotAllow, "CYGLFLOpCard not set room:"+clientPack.roomID);
    		return;
    	}
    	YGLFLRoomSetSound sound = set.getCurRound();
    	if(null == sound){
    		request.error(ErrorCode.NotAllow, "CYGLFLOpCard not sound room:"+clientPack.roomID);
    		return;
    	}
    	sound.onOpCard(request,  clientPack);		
	}
}
