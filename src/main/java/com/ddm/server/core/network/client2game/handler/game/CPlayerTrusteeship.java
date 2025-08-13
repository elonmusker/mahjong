/**
 * 
 */
package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CPlayer_Trusteeship;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 
 * 玩家是否托管
 * @author Huaxing
 *
 */
public class CPlayerTrusteeship extends PlayerHandler{

	@SuppressWarnings("rawtypes")
	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		final CPlayer_Trusteeship req = new Gson().fromJson(message, CPlayer_Trusteeship.class);
    	long roomID = req.roomID;
    	long pid = req.pid;
    	boolean trusteeship = req.trusteeship;
    	
    	if (player.getPid() != pid) {
    		request.error(ErrorCode.Player_PidError, "CPlayerTrusteeship not find Client Pid {}: Server Pid {} : "+pid,player.getPid());
    		return;
    	}
    	
    	RoomDelegateAbstract room = RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CPlayerTrusteeship not find room:"+roomID);
    		return;
    	}
    	room.opRoomTrusteeship(request, player.getPid(),trusteeship);
	}

}
