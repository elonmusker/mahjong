package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CPlayer_Voice;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 玩家语音
 * @author Huaxing
 *
 */
public class CPlayerVoice extends PlayerHandler {

	@SuppressWarnings("rawtypes")
	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CPlayer_Voice req = new Gson().fromJson(message, CPlayer_Voice.class);
    	long roomID = req.roomID;
    	String url = req.url;
    	

    	RoomDelegateAbstract baseRoom = RoomMgr.getInstance().getRoom(roomID);
    	if (null == baseRoom){
    		request.error(ErrorCode.NotAllow, "CPlayerVoice not find room:"+roomID);
    		return;
    	}
    	baseRoom.opRoomVoice(request, player.getPid(), url);
	}

}
