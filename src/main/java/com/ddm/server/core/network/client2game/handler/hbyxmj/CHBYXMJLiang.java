package com.ddm.server.core.network.client2game.handler.hbyxmj;

import com.ddm.common.proto.c2s.iclass.hbyxmj.CHBYXMJ_Liang;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mj.hbyxmj.HBYXMJRoom;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.List;

/**
 * 湖北阳新
 * @author Huaxing
 *
 */
public class CHBYXMJLiang extends PlayerHandler {
	

    @SuppressWarnings("rawtypes")
	@Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
		final CHBYXMJ_Liang req = new Gson().fromJson(message, CHBYXMJ_Liang.class);
		long roomID = req.roomID;
		List<List<Integer>> chiList = req.chiList;
		int pos = req.posIndex;
    	
    	HBYXMJRoom<?> room = (HBYXMJRoom) RoomMgr.getInstance().getRoom(roomID);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CHBYXMJLiang not find room:"+roomID);
    		return;
    	}
    	room.opLiangChi(request, player.getId(), pos, chiList);
    }

}
