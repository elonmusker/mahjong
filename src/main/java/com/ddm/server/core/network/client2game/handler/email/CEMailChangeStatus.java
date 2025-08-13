package com.ddm.server.core.network.client2game.handler.email;

import com.ddm.common.proto.c2s.iclass.email.CEMail_ChangeStatus;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.eMail.EMailMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 阅读邮件
 * @author zaf
 *
 */
public class CEMailChangeStatus extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {

		final CEMail_ChangeStatus req = new Gson().fromJson(message, CEMail_ChangeStatus.class);
		EMailMgr.getInstance().onChangeEMailStatus(player , req);
		request.response();
	}

}
