package com.ddm.server.core.network.client2game.handler.sss;

import com.ddm.common.proto.c2s.iclass.sss.CSSS_ReadyRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;
/**
 * 准备房间
 * @author Huaxing
 *
 */
public class CSSSReadyRoom extends PlayerHandler {


    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final CSSS_ReadyRoom req = new Gson().fromJson(message, CSSS_ReadyRoom.class);
    	long roomID = req.roomID;
    	int posIndex = req.posIndex;
    	if (posIndex < 0 || posIndex > 7){
    		request.error(ErrorCode.NotAllow, "posIndex:"+posIndex);
    		return;
    	}
    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "SSSSReadyRoom not find room:"+roomID);
    		return;
    	}
    	if (0 == posIndex){
    		request.error(ErrorCode.NotAllow, "SSSSReadyRoom you are ownner:");
    		return;
    	}
    	
    	room.playerReady(request, true, player.getPid(), posIndex);
    }
}
