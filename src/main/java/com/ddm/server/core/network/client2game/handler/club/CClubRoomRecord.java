package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.proto.c2s.iclass.club.CClub_RoomRecord;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 俱乐部房间战绩
 * @author Huaxing
 *
 */
public class CClubRoomRecord extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		final CClub_RoomRecord req = new Gson().fromJson(message, CClub_RoomRecord.class);
		long clubID = req.clubID;
		player.getFeature(PlayerRoom.class).playerRoomRecord(request, clubID, req.type);
	}

}
