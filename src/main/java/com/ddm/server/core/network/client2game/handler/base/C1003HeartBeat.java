package com.ddm.server.core.network.client2game.handler.base;

import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.core.network.client2game.handler.BaseHandler;

import java.io.IOException;

public class C1003HeartBeat extends BaseHandler {

    @Override
    public void handle(WebSocketRequest request, String message) throws IOException {
        request.response();
    }
}
