package com.ddm.server.core.network.client2game.handler.base;

import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.notice.NoticeMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

public class C2226InitNotice extends PlayerHandler {

    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	
    	request.response(NoticeMgr.getInstance().getNoticeInfoList());
    }
}