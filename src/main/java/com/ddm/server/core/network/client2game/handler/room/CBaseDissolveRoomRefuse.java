package com.ddm.server.core.network.client2game.handler.room;

import com.ddm.common.proto.c2s.iclass.C2107_DissolveRoomRefuse;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 房间拒绝解散
 * @author Huaxing
 *
 */
public class CBaseDissolveRoomRefuse extends PlayerHandler {

    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final C2107_DissolveRoomRefuse req = new Gson().fromJson(message, C2107_DissolveRoomRefuse.class);
    	long roomID = req.roomID;

    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.ExitROOM_ERROR_NOTFINDROOM, "CLYMJDissolveRoomRefuse not find room:"+roomID);
    		return;
    	}
    	room.dissolveRoomRefuse(request, player.getPid());
    }
}
