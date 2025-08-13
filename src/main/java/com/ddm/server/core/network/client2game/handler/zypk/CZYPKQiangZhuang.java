package com.ddm.server.core.network.client2game.handler.zypk;

import com.ddm.common.proto.c2s.iclass.zypk.CZYPK_QiangZhuang;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.pk.zypk.ZYPKRoom;
import com.ddm.server.business.global.pk.zypk.ZYPKRoomSet;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/*
 * 抢庄
 * */

public class CZYPKQiangZhuang extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CZYPK_QiangZhuang clientPack = new Gson().fromJson(message, CZYPK_QiangZhuang.class);
    	
		ZYPKRoom<?> room = (ZYPKRoom<?>) RoomMgr.getInstance().getRoom(clientPack.roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CZYPKQiangZhuang not find room:"+clientPack.roomID);
    		return;
    	}
    	ZYPKRoomSet set =  (ZYPKRoomSet) room.getCurSet();
    	if(null == set){
    		request.error(ErrorCode.NotAllow, "CZYPKQiangZhuang not set room:"+clientPack.roomID);
    		return;
    	}
    	set.onQiangZhuang(request,  clientPack);	
        	
	}
}
