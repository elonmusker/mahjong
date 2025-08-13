package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CGet_Location;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/*
 * 请求玩家获取定位
 * */

public class CGetLocation extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		// TODO 自动生成的方法存根
		System.out.println("CGetLocation ");
		
		final CGet_Location req = new Gson().fromJson(message, CGet_Location.class);
		
		long roomID = req.roomID;
		double Latitude = req.Latitude;
		double Longitude = req.Longitude;
    	
    	
		RoomDelegateAbstract<?> baseRoom = RoomMgr.getInstance().getRoom(roomID);
    	if (null == baseRoom){
    		request.error(ErrorCode.NotAllow, "CGetLocation not find room:"+roomID);
    		return;
    	}
    	baseRoom.opRoomGetLoaction(request, player.getPid(), Latitude, Longitude);
	}

}
