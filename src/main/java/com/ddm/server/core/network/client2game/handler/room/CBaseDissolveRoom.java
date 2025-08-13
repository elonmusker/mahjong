package com.ddm.server.core.network.client2game.handler.room;

import com.ddm.common.proto.c2s.iclass.C2102_DissolveRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 解散房间
 * @author Huaxing
 *
 */
public class CBaseDissolveRoom extends PlayerHandler {


    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	
    	final C2102_DissolveRoom req = new Gson().fromJson(message, C2102_DissolveRoom.class);
    	long roomID = req.roomID;
    	
    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.ExitROOM_ERROR_NOTFINDROOM, "CBaseDissolveRoom not find room:"+roomID);
    		return;
    	}

    	room.dissolveRoom(request, player.getPid());
    }
}
