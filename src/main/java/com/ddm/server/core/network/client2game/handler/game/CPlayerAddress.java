package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.SPlayer_Address;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/**
 * 用户IP 地址
 * @author 
 *
 */
public class CPlayerAddress extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		
		if (player != null ) {
			if (player.getClientSession() != null) {
				if (player.getClientSession().getRemoteAddress() != null) {
					player.pushProto(SPlayer_Address.make(player.getPid(), player.getClientSession().getRemoteAddress()));
				}
			}
		}
		request.response();
	}

}
