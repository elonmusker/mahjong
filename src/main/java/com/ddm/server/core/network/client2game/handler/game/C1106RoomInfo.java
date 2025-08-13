package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

public class C1106RoomInfo extends PlayerHandler {

    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
        request.response(player.getFeature(PlayerRoom.class).fullInfo());
    }
}
