package com.ddm.server.core.network.client2game.handler.lymj;

import com.ddm.common.proto.c2s.iclass.lymj.CLYMJ_SeeSSY;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.lymj.LYMJRoom;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 龙岩麻将-查牌
 * @author Huaxing
 *
 */
public class CLYMJSeeSSY extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CLYMJ_SeeSSY req = new Gson().fromJson(message, CLYMJ_SeeSSY.class);
		long pid = req.pid;
    	long roomID = req.roomID;
    	boolean seeSSY = req.seeSSY;
    	if (player.getPid() != pid) {
    		request.error(ErrorCode.Player_PidError, "CLYMJSeeSSY not find Client Pid {}: Server Pid {} : "+pid,player.getPid());
    		return;
    	}
    	
    	LYMJRoom<?> room = (LYMJRoom<?>) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CLYMJSeeSSY not find room:"+roomID);
    		return;
    	}

    	room.opSeeSSYCard(request, pid,seeSSY);
    	
	}

}
