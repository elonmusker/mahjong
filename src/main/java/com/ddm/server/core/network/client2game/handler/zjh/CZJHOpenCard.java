package com.ddm.server.core.network.client2game.handler.zjh;

import com.ddm.common.proto.c2s.iclass.zjh.CZJH_OpenCard;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.pk.zjh.ZJHRoom;
import com.ddm.server.business.global.pk.zjh.ZJHRoomSet;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 玩家操作
 * @author zaf
 *
 */
public class CZJHOpenCard extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CZJH_OpenCard req = new Gson().fromJson(message, CZJH_OpenCard.class);
    	long roomID = req.roomID;

    	ZJHRoom<?> room = (ZJHRoom<?>) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CZJHOp not find room:"+roomID);
    		return;
    	}
    	ZJHRoomSet set =  (ZJHRoomSet) room.getCurSet();
    	if(null == set){
    		request.error(ErrorCode.NotAllow, "CZJHOp not set room:"+roomID);
    		return;
    	}
    	set.onOpenCard(request,  req);	
	}

}
