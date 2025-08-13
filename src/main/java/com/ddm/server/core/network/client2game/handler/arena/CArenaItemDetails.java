package com.ddm.server.core.network.client2game.handler.arena;

import com.ddm.common.proto.c2s.iclass.arena.CArena_Key;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerArena;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 比赛场-详情
 * @author Administrator
 *
 */
public class CArenaItemDetails extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CArena_Key req = new Gson().fromJson(message, CArena_Key.class);
		if(req.aid > 0L) {
			player.getFeature(PlayerArena.class).arenaItemDetails(request, req.aid);
		} else if (req.exclusiveKey > 0) {
			player.getFeature(PlayerArena.class).arenaItemDetails(request, req.exclusiveKey);
		} else {
			request.error(ErrorCode.NotAllow,"req.aid <= 0L && req.exclusiveKey <= 0");
		}
		
	}

}
