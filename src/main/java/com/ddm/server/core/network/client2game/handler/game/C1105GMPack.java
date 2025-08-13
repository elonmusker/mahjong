package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.C1105_GMPack;
import com.ddm.common.proto.c2s.iclass.S1105_GMPack;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.gmcmd.cmd.CommandMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * GM 包
 * @author Huaxing
 *
 */
public class C1105GMPack extends PlayerHandler {


    
    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
        final C1105_GMPack req = new Gson().fromJson(message, C1105_GMPack.class);
        String cmdString = req.cmdString;
        
        String result = CommandMgr.getInstance().run(player, cmdString);
        
        final S1105_GMPack sendPack = new S1105_GMPack();
        sendPack.result = result;
        
        request.response(sendPack);
    }
}
