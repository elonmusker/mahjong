package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.proto.c2s.iclass.club.CClub_Join;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 加入俱乐部
 * @author zaf
 *
 */
public class CClubJoin extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CClub_Join req = new Gson().fromJson(message, CClub_Join.class);
    	request.response();
    	ClubMgr.getInstance().onJoinClub(player, req);
	}

}
