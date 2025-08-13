package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/**
 * 玩家房间战绩
 * @author Huaxing
 *
 */
public class CPlayerGiveRoomCardRecord extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		player.getFeature(PlayerRoom.class).playerGiveRoomCardRecord(request, player.getPid());
	}

}
