package com.ddm.server.core.network.client2game.handler.heartBeat;

import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/**
 * 监听CHeartBeatDetailHandler 接收CPlayerHeartBeat，判断心跳是否正常
 * 
 * @author ly
 *
 */
public class CHeartBeatHandler extends PlayerHandler {

	// 正常心跳速率
//	private final static long HEART_BEAT_NARMAL = 10 * 1000;

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws IOException {
		
//		final SPlayerHeartBeat req = new Gson().fromJson(message, SPlayerHeartBeat.class);
//		final long LAST_TIME = player.getLastTime();
		
//		if(!GameServer.NOTLOG)
//			CommLogD.info("CHeartBeatHandler player.getLastTime():{} CommTime.nowMS():{} , CommTime.nowMS() - LAST_TIME:{}\n", player.getLastTime(), CommTime.nowMS(), CommTime.nowMS() - LAST_TIME);
		
		player.setLastTime(0L);
		
		//去掉延时判断
//		if (CommTime.nowMS() - LAST_TIME > HEART_BEAT_NARMAL  ) {
//			player.loseSession();
//		}else{
//			player.setLastTime(0);
//		}
		
		request.response();
	}

}
