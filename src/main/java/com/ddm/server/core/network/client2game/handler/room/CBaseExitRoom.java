package com.ddm.server.core.network.client2game.handler.room;

import com.ddm.common.proto.c2s.iclass.C2112_ExitRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 退出房间
 * @author Huaxing
 *
 */
public class CBaseExitRoom extends PlayerHandler {


	
    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final C2112_ExitRoom req = new Gson().fromJson(message, C2112_ExitRoom.class);
    	long roomID = req.roomID;
    	int posIndex = req.posIndex;

    	if (posIndex < 0 ){
    		request.error(ErrorCode.NotAllow, "posIndex:"+posIndex);
    		return;
    	}
    	
    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.ExitROOM_ERROR_NOTFINDROOM, "CBaseExitRoom not find room:"+roomID);
    		return;
    	}
    	room.exitRoom(request, player.getPid(), posIndex);
    }
}
