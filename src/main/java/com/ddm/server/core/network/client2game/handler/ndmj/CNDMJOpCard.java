package com.ddm.server.core.network.client2game.handler.ndmj;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.iclass.C2111_OpCard;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mj.ndmj.NDMJRoom;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 宁德打牌
 * @author Huaxing
 *
 */
public class CNDMJOpCard extends PlayerHandler {
	

    @SuppressWarnings("rawtypes")
	@Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final C2111_OpCard req = new Gson().fromJson(message, C2111_OpCard.class);
    	long roomID = req.roomID;
    	OpType opType = OpType.valueOf(req.opType);

    	
    	NDMJRoom room = (NDMJRoom) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CNDMJOpCard not find room:"+roomID);
    		return;
    	}

    	room.opCard(request, player.getId(), req.setID, req.roundID, opType, req.cardID);
    }
}
