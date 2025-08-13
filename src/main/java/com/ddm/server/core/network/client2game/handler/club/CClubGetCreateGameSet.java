package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.proto.c2s.iclass.club.CClub_GetCreateGameSet;
import com.ddm.common.proto.c2s.iclass.club.SClub_GetCreateGameSet;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.Club;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 获取俱乐部游戏设置
 * @author zaf
 *
 */
public class CClubGetCreateGameSet extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CClub_GetCreateGameSet req = new Gson().fromJson(message, CClub_GetCreateGameSet.class);
    	Club club = ClubMgr.getInstance().getClubListMgr().findClub(req.clubID);
    	if (null == club) {
    		request.error(ErrorCode.NotAllow, "CClubGetCreateGameSet not find club clubID = " + req.clubID);
			return;
		}
    	player.pushProto(SClub_GetCreateGameSet.make(req.clubID, club.getCreateGameSetNormal()));
	}

}
