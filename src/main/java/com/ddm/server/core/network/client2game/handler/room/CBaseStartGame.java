package com.ddm.server.core.network.client2game.handler.room;

import com.ddm.common.proto.c2s.iclass.C2108_StartGame;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 开始游戏
 * @author Huaxing
 *
 */
public class CBaseStartGame extends PlayerHandler {
	

    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final C2108_StartGame req = new Gson().fromJson(message, C2108_StartGame.class);
    	long roomID = req.roomID;
    	
    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CBaseStartGame not find room:"+roomID);
    		return;
    	}

    	room.startGame(request, player.getPid());
    }
}
