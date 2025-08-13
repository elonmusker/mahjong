package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CPlayer_ExchangePrizes;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerExchangePrizes;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CPlayerExchangePrizes extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CPlayer_ExchangePrizes req = new Gson().fromJson(message, CPlayer_ExchangePrizes.class);
		if (null == req) {
			request.error(ErrorCode.NotAllow,"null == req");
			return;
		}
		player.getFeature(PlayerExchangePrizes.class).exchangePrizes(request, req.prizeId, req.name,req.address, req.phone);
	}

}
