package com.ddm.server.core.network.client2game.handler.arena;

import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerArena;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/**
 * 取消报名 如果比赛已经开始,你已经加入比赛，则无法取消比赛。
 * @author Administrator
 *
 */
public class CArenaQuitEnroll extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		player.getFeature(PlayerArena.class).quitEnroll(request);
	}

}
