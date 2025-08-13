package com.ddm.server.core.network.client2game.handler.qdmj;

import com.ddm.common.proto.c2s.iclass.C2113_RoomRecord;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mj.qdmj.QDMJRoom;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;
/**
 *青岛
 * @author Huaxing
 *
 */
public class CQDMJRoomEndResult extends PlayerHandler {
	

    @SuppressWarnings("rawtypes")
	@Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final C2113_RoomRecord req = new Gson().fromJson(message, C2113_RoomRecord.class);
    	long roomID = req.roomID;
    	
    	QDMJRoom room = (QDMJRoom) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CQDMJRoomEndResult not find room:"+roomID);
    		return;
    	}
    	request.response(room.getRoomEndResult());
    }
}