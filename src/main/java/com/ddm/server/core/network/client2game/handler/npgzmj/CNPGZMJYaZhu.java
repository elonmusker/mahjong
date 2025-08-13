package com.ddm.server.core.network.client2game.handler.npgzmj;

import com.ddm.common.proto.c2s.iclass.npgzmj.CNPGZMJ_YaMa;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mj.npgzmj.NPGZMJRoom;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CNPGZMJYaZhu extends PlayerHandler {
	

    @SuppressWarnings("rawtypes")
	@Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
		final CNPGZMJ_YaMa req = new Gson().fromJson(message, CNPGZMJ_YaMa.class);
		long roomID = req.roomID;
		int yaMa = req.yaMa;
		int pos = req.posIndex;
    	
    	NPGZMJRoom room = (NPGZMJRoom) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CNPGZMJYaZhu not find room:"+roomID);
    		return;
    	}
    	room.opYaZhu(request,player.getPid(),pos,yaMa);
    }

}
