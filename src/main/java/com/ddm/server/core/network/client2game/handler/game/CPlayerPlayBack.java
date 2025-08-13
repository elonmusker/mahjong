package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CPlayer_PlayBack;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 玩家回放
 * @author Huaxing
 */
public class CPlayerPlayBack extends PlayerHandler {


	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		final CPlayer_PlayBack req = new Gson().fromJson(message, CPlayer_PlayBack.class);
		int playBackCode = req.playBackCode;
		boolean chekcPlayBackCode = req.chekcPlayBackCode;
		
		player.getFeature(PlayerRoom.class).playerPlayBack(request, playBackCode,chekcPlayBackCode);
	}
}