package com.ddm.server.core.network.client2game.handler.lymj;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.iclass.lymj.CLYMJ_SQOpCard;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.lymj.LYMJRoom;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CLYMJSQOpCard extends PlayerHandler {
	

    @SuppressWarnings("rawtypes")
	@Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final CLYMJ_SQOpCard req = new Gson().fromJson(message, CLYMJ_SQOpCard.class);
    	long roomID = req.roomID;
    	OpType opType = OpType.valueOf(req.opType);
    	
    	LYMJRoom room = (LYMJRoom) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CLYMJSQOpCard not find room:"+roomID);
    		return;
    	}

    	room.opSQCard(request, player.getId(), opType);
    }
}