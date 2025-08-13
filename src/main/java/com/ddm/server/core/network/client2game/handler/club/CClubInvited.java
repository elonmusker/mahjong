package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.proto.c2s.iclass.club.SClub_InvitedList;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/**
 * 请求是否有邀请加入俱乐部
 * @author zaf
 *
 */
public class CClubInvited extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		request.response();
    	player.pushProto(SClub_InvitedList.make(ClubMgr.getInstance().onClubInvited(player.getPid())));
	}

}
