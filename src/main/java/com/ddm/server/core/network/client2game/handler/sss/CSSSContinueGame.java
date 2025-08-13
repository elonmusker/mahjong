package com.ddm.server.core.network.client2game.handler.sss;

import com.ddm.common.proto.c2s.iclass.C2109_ContinueGame;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 继续游戏
 * @author Huaxing
 *
 */
public class CSSSContinueGame extends PlayerHandler {
	

    @SuppressWarnings("rawtypes")
	@Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final C2109_ContinueGame req = new Gson().fromJson(message, C2109_ContinueGame.class);
    	long roomID = req.roomID;
    	
    	RoomDelegateAbstract room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "SSSSStartGame not find room:"+roomID);
    		return;
    	}

    	room.continueGame(request, player.getPid());
    }
}
