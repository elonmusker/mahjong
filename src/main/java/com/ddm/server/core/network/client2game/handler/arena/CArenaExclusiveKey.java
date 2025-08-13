package com.ddm.server.core.network.client2game.handler.arena;

import com.ddm.common.proto.c2s.iclass.arena.CArena_Key;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerArena;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 比赛场-专属。
 * 比赛场通过专属Key 参加报名
 * @author Administrator
 */
public class CArenaExclusiveKey  extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CArena_Key req = new Gson().fromJson(message, CArena_Key.class);
		player.getFeature(PlayerArena.class).addEnrollExclusiveKey(request, req.aid,req.exclusiveKey);
		
	}

}
