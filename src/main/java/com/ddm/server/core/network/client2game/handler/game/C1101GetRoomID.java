package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.S1101_GetRoomID;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerGold;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

public class C1101GetRoomID extends PlayerHandler {
	

    
    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	S1101_GetRoomID ret = new S1101_GetRoomID();
    	ret.roomID = player.getFeature(PlayerRoom.class).getCurRoomID();
    	RoomDelegateAbstract<?> room =  RoomMgr.getInstance().getRoom(ret.roomID);
    	if(room != null){
    		ret.gameType =  room.getGameType();
    	}
    	ret.practiceId = player.getFeature(PlayerGold.class).getPracticeId();
        request.response(ret);// 无账号情况下返回为空
    }
}
