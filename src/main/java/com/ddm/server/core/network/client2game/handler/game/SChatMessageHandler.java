package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.lymj.CLYMJ_StartGame;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.ddm.server.core.network.proto.ChatMessage;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.List;

/**
 * 房间聊天记录20条
 * @author liyan
 *
 */
public class SChatMessageHandler extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {	
		
		List<ChatMessage> chatList = null;
		final CLYMJ_StartGame req = new Gson().fromJson(message, CLYMJ_StartGame.class);
		RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(req.roomID);
		if(null ==room){
			request.error(ErrorCode.NotAllow, "Game not find room:"+req.roomID);
    		return;
		}
		else{			
			chatList = room.getChatList();
			if (chatList != null) {
				request.response(chatList);
				return;
			}
			request.response();
		}
	}

}
