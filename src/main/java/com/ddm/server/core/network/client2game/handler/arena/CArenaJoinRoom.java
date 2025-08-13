package com.ddm.server.core.network.client2game.handler.arena;

import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.arena.ArenaMgr;
import com.ddm.server.business.global.arena.abs.BaseArenaGame;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerArena;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/**
 * 比赛场-赛场加入房间
 * @author Administrator
 */
public class CArenaJoinRoom  extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		long aid = player.getFeature(PlayerArena.class).getAid();
		// 玩家未报名参赛
		if (aid <= 0) {
			request.error(ErrorCode.NotAllow, "not arenaID");
			return;
		}
		BaseArenaGame aGameMgr = ArenaMgr.getInstance().getArenaGameInfoMgr(aid);
		// 找不到赛事
		if (null == aGameMgr) {
			request.error(ErrorCode.ARENA_NOT_START, "not arenaID");
			return;
		}
		// 检查是否加入成功
		if (aGameMgr.manualJoinRoom(player)) {
			request.response();
		} else {
			request.error(ErrorCode.ARENA_NOT_START, "not arenaID");
		}
		
		
	}

}
