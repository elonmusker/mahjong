package com.ddm.server.core.network.client2game.handler.arena;

import com.ddm.common.proto.c2s.iclass.arena.CArena_Id;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerArena;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 比赛场-报名
 * 通过大众列表或专属场列表，点击报名。
 * @author Administrator
 */
public class CArenaEnroll  extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CArena_Id req = new Gson().fromJson(message, CArena_Id.class);
		player.getFeature(PlayerArena.class).addEnrollRequest(request, req.aid);
		
	}

}
