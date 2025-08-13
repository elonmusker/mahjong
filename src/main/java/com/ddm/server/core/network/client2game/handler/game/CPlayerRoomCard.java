package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/**
 * 查询玩家房卡
 * @author Huaxing
 *
 */
public class CPlayerRoomCard extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		if (null == player) {
			request.error(ErrorCode.NotAllow, " CPlayerRoomCard null == player");
			return;
		}
		request.response(player.getRoomCard());
	}

}
