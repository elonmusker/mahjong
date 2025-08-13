/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.core.network.client2game.handler;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.ClientSession;

import java.io.IOException;

public abstract class PlayerHandler extends BaseHandler {

	@Override
	public void handle(final WebSocketRequest request, final String message) throws IOException {

		ClientSession session = (ClientSession) request.getSession();
		if (!session.isValid()) {
			return;
		}
		Player player = session.getPlayer();
		if (null == player) {
			request.error(ErrorCode.NotAllow, "玩家未登陆");
			session.close();
			return;
		}

		long curTime = CommTime.nowMS();
		try {
			player.lockIns();
			handle(player, request, message);
		} catch (WSException e) {
			CommLogD.warn("[PlayerHandler]:[{}] cid:{} error:{}", request.getHeader().event, player.getPid(),
					e.getMessage());
			request.error(ErrorCode.NotAllow, e.getMessage());
		} catch (Exception e) {
			CommLogD.error("[PlayerHandler]:[{}] cid:{} error:{}", request.getHeader().event, player.getPid(),
					e.getMessage(), e);
			request.error(ErrorCode.NotAllow, "服务端发生异常，异常信息：" + e.getMessage());
		} finally {
			player.unlockIns();
			long costSec = CommTime.nowMS() - curTime;
			if (costSec >= 1000) {
				CommLogD.error("[PlayerHandler]:[{}] cid:{} overtime cost:{}", request.getHeader().event,
						player.getPid(), costSec);
			}
		}
	}

	public abstract void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException;
}
