package com.ddm.server.core.network.client2game.handler.arena;

import com.ddm.common.proto.c2s.iclass.arena.CArena_QueryCourtType;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerArena;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 比赛场-查询赛场列表
 * courtType ： 大众，专属
 * gameType ： 游戏类型
 * @author Administrator
 */
public class CArenaQueryCourtType  extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CArena_QueryCourtType req = new Gson().fromJson(message, CArena_QueryCourtType.class);
		player.getFeature(PlayerArena.class).queryGameTypeGroupingBy(request, req.courtType, req.gameType);
	}

}
