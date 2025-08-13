package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.cclass.RoomHXSDKChatInfo;
import com.ddm.common.proto.c2s.iclass.CRoom_HXSDKChat;
import com.ddm.common.proto.c2s.iclass.SRoom_HXSDKChat;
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
public class CRoomHXSDKChat extends PlayerHandler {

	@SuppressWarnings("rawtypes")
	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CRoom_HXSDKChat req = new Gson().fromJson(message, CRoom_HXSDKChat.class);
    	long roomID = req.roomID;
    	

    	RoomDelegateAbstract baseRoom = RoomMgr.getInstance().getRoom(roomID);
    	if (null == baseRoom){
    		request.error(ErrorCode.NotAllow, "CPlayerVoice not find room:"+roomID);
    		return;
    	}
    	
    	RoomHXSDKChatInfo chatInfo = new RoomHXSDKChatInfo();
    	chatInfo.roomID = roomID;
    	chatInfo.conferenceID = req.conferenceID;
    	chatInfo.psd = req.psd;
    	baseRoom.setHXSDKChatInfo(chatInfo);
    	request.response();
    	baseRoom.notify2All(SRoom_HXSDKChat.make(req.roomID, req.conferenceID, req.psd));
	}

}
