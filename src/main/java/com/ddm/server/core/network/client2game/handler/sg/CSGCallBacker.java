package com.ddm.server.core.network.client2game.handler.sg;

import com.ddm.common.proto.c2s.iclass.sg.CSG_CallBacker;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.pk.sg.SGRoom;
import com.ddm.server.business.global.pk.sg.SGRoomSet;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 确认牌的顺序
 * @author Huaxing
 *
 */
public class CSGCallBacker extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CSG_CallBacker req = new Gson().fromJson(message, CSG_CallBacker.class);
    	long roomID = req.roomID;

    	SGRoom<?> room = (SGRoom<?>) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CSGCallBacker not find room:"+roomID);
    		return;
    	}
    	SGRoomSet<?> set =  (SGRoomSet<?>) room.getCurSet();
    	if(null == set){
    		request.error(ErrorCode.NotAllow, "CSGCallBacker not set room:"+roomID);
    		return;
    	}
    	set.onCallBacker(request,  req);	
    	
	}

}
