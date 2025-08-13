package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.club.ClubCreateGameSet;
import com.ddm.common.proto.c2s.iclass.club.CClub_QuickCreateGame;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.Club;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 快速创建俱乐部游戏
 * @author zaf
 *
 */
public class CClubQuickCreateGame extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CClub_QuickCreateGame req = new Gson().fromJson(message, CClub_QuickCreateGame.class);

    	Club club = ClubMgr.getInstance().getClubListMgr().findClub(req.clubID);
		if (null == club) {
			request.error(ErrorCode.NotAllow, "onClubCreatRoom not find club clubID =" + req.clubID);
			return;
		}
		
		ClubCreateGameSet createGameSet = club.getCreateGameSet(req.gameIndex);
		if (null == createGameSet) {
			request.error(ErrorCode.NotAllow, "onClubCreatRoom the club not set quick create game");
			return;
		}
		BaseRoomConfigure cRoomConfigure = createGameSet.bRoomConfigure;
		player.getFeature(PlayerRoom.class).createRoom(request,cRoomConfigure, true);
		
    	
	}
}
