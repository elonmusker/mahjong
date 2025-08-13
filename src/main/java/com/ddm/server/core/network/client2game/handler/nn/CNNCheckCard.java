package com.ddm.server.core.network.client2game.handler.nn;

import com.ddm.common.proto.c2s.iclass.nn.CNN_CheckCard;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.pk.nn.NNRoom;
import com.ddm.server.business.global.pk.nn.NNRoomSet;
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
public class CNNCheckCard extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CNN_CheckCard req = new Gson().fromJson(message, CNN_CheckCard.class);
    	long roomID = req.roomID;

    	NNRoom<?> room = (NNRoom<?>) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CNNCheckCard not find room:"+roomID);
    		return;
    	}
    	NNRoomSet<?> set =  (NNRoomSet<?>) room.getCurSet();
    	if(null == set){
    		request.error(ErrorCode.NotAllow, "CNNCheckCard not set room:"+roomID);
    		return;
    	}
    	set.onCheckCard(request,  req);	
	}

}
