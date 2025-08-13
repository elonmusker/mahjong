package com.ddm.server.core.network.client2game.handler.family;

import com.ddm.common.cenum.FamilyEnum.BindingFamilyEnum;
import com.ddm.common.proto.c2s.iclass.CPlayer_BindingFamily;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerFamily;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 玩家绑定工会
 * @author Huaxing
 *
 */
public class PlayerBindingFamily extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		//pid ，副会长
		final CPlayer_BindingFamily req = new Gson().fromJson(message, CPlayer_BindingFamily.class);
		player.getFeature(PlayerFamily.class).bindingFamily(request, req.pidStr, BindingFamilyEnum.valueOf(req.familyEnum));
		request.response();
	}
}
