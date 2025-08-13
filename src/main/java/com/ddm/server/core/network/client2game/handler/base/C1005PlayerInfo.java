package com.ddm.server.core.network.client2game.handler.base;

import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerBase;
import com.ddm.server.core.network.client2game.ClientSession;
import com.ddm.server.core.network.client2game.handler.BaseHandler;

import java.io.IOException;

public class C1005PlayerInfo extends BaseHandler {

    @Override
    public void handle(WebSocketRequest request, String message) throws IOException {
        ClientSession session = (ClientSession) request.getSession();
        Player player = session.getPlayer();
        if (player != null) {
            request.response(player.getFeature(PlayerBase.class).fullInfo());
            return;
        }
        request.response();// 无账号情况下返回为空
    }
}
