package com.ddm.server.core.network.client2game.handler.email;

import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.eMail.EMailMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/**
 * 阅读邮件
 * @author zaf
 *
 */
public class CEMailGetList extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		request.response();
		EMailMgr.getInstance().onGetList( player);
	}

}
