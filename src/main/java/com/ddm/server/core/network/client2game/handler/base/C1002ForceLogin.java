package com.ddm.server.core.network.client2game.handler.base;

import com.ddm.common.proto.c2s.iclass.C1002_ForceLogin;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.network.client2game.ClientSession;
import com.ddm.server.core.network.client2game.handler.BaseHandler;
import com.ddm.server.core.server.ServerConfig;
import com.google.gson.Gson;

import java.io.IOException;

public class C1002ForceLogin extends BaseHandler {



    @Override
    public void handle(WebSocketRequest request, String message) throws IOException {
        final C1002_ForceLogin req = new Gson().fromJson(message, C1002_ForceLogin.class);
        int loginkey = ServerConfig.getLoginKey();
        if (loginkey == 0 || req.loginkey != loginkey) {
            request.error(ErrorCode.NotAllow, "loginkey 错误");
            return;
        }
        Player player = PlayerMgr.getInstance().getPlayer(req.pid);
        if (player == null) {
            request.error(ErrorCode.NotAllow, "指定玩家" + req.pid + "不存在");
            return;
        }

        ClientSession session = (ClientSession) request.getSession();
        session.setValid(true);

        PlayerMgr.getInstance().connectPlayer(session, player);
        session.setAccountID(player.getAccountID());
        session.setPlayerSid(player.getPlayerBO().getSid());
        request.response();
    }
}
