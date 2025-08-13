package com.ddm.server.core.network.client2game.handler.sss;

import com.ddm.common.proto.c2s.iclass.sss.CSSS_DissolveRoomAgree;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 同意解散的房间
 * @author Huaxing
 *
 */
public class CSSSDissolveRoomAgree extends PlayerHandler {
	

    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final CSSS_DissolveRoomAgree req = new Gson().fromJson(message, CSSS_DissolveRoomAgree.class);
    	long roomID = req.roomID;

    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "S2105KickRoom not find room:"+roomID);
    		return;
    	}
    	room.dissolveRoomAgree(request, player.getPid());
    }
}
