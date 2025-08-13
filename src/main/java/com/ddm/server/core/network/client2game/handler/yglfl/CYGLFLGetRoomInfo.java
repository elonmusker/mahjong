package com.ddm.server.core.network.client2game.handler.yglfl;

import com.ddm.common.proto.c2s.iclass.CBase_GetRoomInfo;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 获取房间信息
 * @author Huaxing
 *
 */
public class CYGLFLGetRoomInfo extends PlayerHandler {


    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	
    	final CBase_GetRoomInfo req = new Gson().fromJson(message, CBase_GetRoomInfo.class);
    	long roomID = req.roomID;
    	
    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotFind_Room, "CPDKGetRoomInfo not find room:" + roomID);
    		return;
    	}
    	
        RoomPosDelegateAbstract<?> roomPos=room.getPosMgr().getPosByPid(player.getPid());
        if (null == roomPos) {
        	request.error(ErrorCode.NotFind_Player, "CPDKGetRoomInfo not find room:" + roomID);
        	return;
        }
        request.response(room.getAllDisplayInfo(player.getPid()));// 无账号情况下返回为空
    }
}
