package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CPlayer_SetRoomRecord;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 获取房间每局信息
 * @author Huaxing
 *
 */
public class CPlayerSetRoomRecord extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		final CPlayer_SetRoomRecord req = new Gson().fromJson(message, CPlayer_SetRoomRecord.class);
		long roomID = req.roomID;
		player.getFeature(PlayerRoom.class).playerSetRoomRecord(request, roomID);
	}
}
