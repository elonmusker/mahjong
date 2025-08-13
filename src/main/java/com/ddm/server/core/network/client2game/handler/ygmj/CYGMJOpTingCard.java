package com.ddm.server.core.network.client2game.handler.ygmj;

import com.ddm.common.proto.c2s.iclass.ygmj.CYGMJ_TingCard;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mj.ygmj.YGMJRoom;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 听牌看牌，自动打牌
 * @author Huaxing
 *
 */
public class CYGMJOpTingCard extends PlayerHandler {
    @SuppressWarnings("rawtypes")
	@Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final CYGMJ_TingCard req = new Gson().fromJson(message, CYGMJ_TingCard.class);
    	long roomID = req.roomID;

    	
    	YGMJRoom room = (YGMJRoom) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CYGMJOpCard not find room:"+roomID);
    		return;
    	}
    	room.opTingCard(request, req.posID, req.jinCardNum);
    }
}
