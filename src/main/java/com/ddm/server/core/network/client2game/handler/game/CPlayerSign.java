package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CPlayer_Sign;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerSign;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CPlayerSign extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		
		final CPlayer_Sign req = new Gson().fromJson(message, CPlayer_Sign.class);
		if (null == req) {
			request.error(ErrorCode.NotAllow, "CPlayer_Sign not null");
			return;
		}
		if (req.type == PlayerSign.Query_Int) {
			player.getFeature(PlayerSign.class).querySignRecord(request);
		} else if (req.type == PlayerSign.Reward_Int) {
			player.getFeature(PlayerSign.class).getSignReward(request);
		} else {
			request.response();
		}
	}

}
