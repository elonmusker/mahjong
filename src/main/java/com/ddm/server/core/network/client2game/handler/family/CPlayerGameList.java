package com.ddm.server.core.network.client2game.handler.family;

import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerFamily;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

public class CPlayerGameList extends PlayerHandler {
	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		player.getFeature(PlayerFamily.class).getHave_youxi(request,player);
	}
}
