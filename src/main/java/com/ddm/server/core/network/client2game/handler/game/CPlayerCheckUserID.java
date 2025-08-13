package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;
import com.ddm.common.proto.c2s.iclass.CPlayer_CheckUserID;
import com.ddm.common.proto.c2s.iclass.SPlayer_CheckUserID;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 玩家语音
 * @author Huaxing
 *
 */
public class CPlayerCheckUserID extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CPlayer_CheckUserID req = new Gson().fromJson(message, CPlayer_CheckUserID.class);
    	Player checkPlayer = PlayerMgr.getInstance().getPlayer(req.playerID);
    	request.response();
    	if (null == checkPlayer) {
//    		request.error(ErrorCode.NotAllow, "CPlayerCheckUserID not find playerID:"+req.playerID);
    		player.pushProto(SPlayer_CheckUserID.make(false, new ShortPlayer()));
			return;
		}
    	player.pushProto(SPlayer_CheckUserID.make(true, checkPlayer.getShortPlayer()));
	}

}
