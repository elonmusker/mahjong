package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.proto.c2s.iclass.club.CClub_GetAllRoom;
import com.ddm.common.proto.c2s.iclass.club.SClub_GetAllRoom;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 获取俱乐部房间
 * @author zaf
 *
 */
public class CClubGetAllRoom extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		final CClub_GetAllRoom req = new Gson().fromJson(message, CClub_GetAllRoom.class);
		request.response();
    	if (req.clubID <= 0) {
    		player.pushProto(SClub_GetAllRoom.make( ClubMgr.getInstance().onClubGetAllRoom(player.getPid())));
		} else {
			player.pushProto(SClub_GetAllRoom.make( ClubMgr.getInstance().onClubGetAllRoom(player.getPid(), req.clubID)));
		}
		
	}

}
