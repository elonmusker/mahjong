package com.ddm.server.core.network.client2game.handler.family;

import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/**
 * 改变玩家工会
 * @author Huaxing
 *
 */
public class CChangePlayerFamily extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		//验证要更换的工会是否存在，
		//检查用户是否已在该工会。
		//
		
//		player.getFeature(PlayerFamily.class).onChangePlayerFamily(familyID);
		
		
	}

}
