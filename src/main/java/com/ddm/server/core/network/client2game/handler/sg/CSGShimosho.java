package com.ddm.server.core.network.client2game.handler.sg;

import com.ddm.common.proto.c2s.iclass.sg.CSG_Shimosho;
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
 * 下庄
 * @author zaf
 *
 */
public class CSGShimosho extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CSG_Shimosho req = new Gson().fromJson(message, CSG_Shimosho.class);
    	long roomID = req.roomID;

    	SGRoom<?> room = (SGRoom<?>) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CSGAddBet not find room:"+roomID);
    		return;
    	}
    	SGRoomSet<?> set =  (SGRoomSet<?>) room.getCurSet();
    	if(null == set){
    		request.error(ErrorCode.NotAllow, "CSGAddBet not set room:"+roomID);
    		return;
    	}
    	set.onShimosho(request,  req);	
	}

}
