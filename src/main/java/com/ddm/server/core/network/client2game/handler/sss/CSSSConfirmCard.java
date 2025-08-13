package com.ddm.server.core.network.client2game.handler.sss;

import com.ddm.common.proto.c2s.iclass.sss.CSSS_Ranked;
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
 * 玩家准备
 * @author Huaxing
 *
 */
public class CSSSConfirmCard extends PlayerHandler {

	@SuppressWarnings("rawtypes")
	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CSSS_Ranked req = new Gson().fromJson(message, CSSS_Ranked.class);
    	long roomID = req.roomID;

    	if (req.pid != player.getPid()) {
    		request.error(ErrorCode.NotAllow, "CSSSConfirmCard not find pid error "+ req.pid);
    		return;
    	}
    	
    	int posIndex = req.posIdx;
    	if (posIndex < 0 || posIndex > 7){
    		request.error(ErrorCode.NotAllow, "posIndex:"+posIndex);
    		return;
    	}

    	RoomDelegateAbstract room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "SSSSReadyRoom not find room:"+roomID);
    		return;
    	}

    	room.playerReady(request, true, player.getPid(), posIndex);

		
	}

}
