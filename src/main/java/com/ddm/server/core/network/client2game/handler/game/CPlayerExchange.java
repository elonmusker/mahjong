package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CPlayer_Exchange;
import com.ddm.common.proto.c2s.iclass.SPlayer_Exchange;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 用户兑换
 * @author Huaxing
 *
 */
public class CPlayerExchange extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		// TODO Auto-generated method stub
		
		final CPlayer_Exchange req = new Gson().fromJson(message, CPlayer_Exchange.class);
		int productID = req.productID;
		
		int DiamondNum = player.getFeature(PlayerCurrency.class).roomCardLeDou(productID);
		if(DiamondNum == 0) {
    		request.error(ErrorCode.NotEnough_RoomCard, "CPlayerExchange");
		} else {
			request.response(SPlayer_Exchange.make(player.getPid(),DiamondNum));
		}
	}

}
