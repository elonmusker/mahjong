package com.ddm.server.core.network.client2game.handler.sss;

import com.ddm.common.proto.c2s.iclass.sss.CSSS_RoomRecordDetail;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomRecordMgr;
import com.ddm.server.business.global.room.base.RoomRecord;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 房间记录详情
 * @author Huaxing
 *
 */
public class CSSSRoomRecordDetail extends PlayerHandler {
	

    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final CSSS_RoomRecordDetail req = new Gson().fromJson(message, CSSS_RoomRecordDetail.class);
    	long roomID = req.roomID;
    	
    	RoomRecord record = RoomRecordMgr.getInstance().getRoom(roomID);
    	if (null == record){
    		request.error(ErrorCode.NotAllow, "not find roomID:" + roomID);
    		return;
    	}
    	
    	request.response();
    }
}
