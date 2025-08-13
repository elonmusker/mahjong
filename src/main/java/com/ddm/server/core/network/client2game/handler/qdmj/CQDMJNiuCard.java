package com.ddm.server.core.network.client2game.handler.qdmj;

import com.ddm.common.proto.c2s.iclass.qdmj.CQDMJ_OpCard;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mj.qdmj.QDMJRoom;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 青岛打牌
 * @author Huaxing
 *
 */
public class CQDMJNiuCard extends PlayerHandler {
	

    @SuppressWarnings("rawtypes")
	@Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final CQDMJ_OpCard req = new Gson().fromJson(message, CQDMJ_OpCard.class);
    	long roomID = req.roomID;
    	
    	QDMJRoom<?> room = (QDMJRoom) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CQDMJOpCard not find room:"+roomID);
    		return;
    	}

    	room.opNiuCard(request, player.getId(), req.setID, req.roundID,  req.cardList);
    }
}
