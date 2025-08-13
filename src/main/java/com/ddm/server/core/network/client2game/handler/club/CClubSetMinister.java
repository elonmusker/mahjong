package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_MINISTER;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.iclass.club.CClub_SetMinister;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.Club;
import com.ddm.server.business.global.club.ClubMember;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 改变俱乐部玩家状态
 * @author zaf
 *
 */
public class CClubSetMinister extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CClub_SetMinister req = new Gson().fromJson(message, CClub_SetMinister.class);
    	
    	ClubMember myClubMember = ClubMgr.getInstance().getClubMemberMgr().find(player.getPid(), req.clubID, Club_Player_Status.PLAYER_JIARU);
    	if (null == myClubMember) {
    		request.error(ErrorCode.NotAllow, "CClubSetMinister not find myClubMember");
			return;
		}
    	
    	Club club = ClubMgr.getInstance().getClubListMgr().findClub(req.clubID);
    	if (null == club) {
    		request.error(ErrorCode.NotAllow, "CClubSetMinister not find club  clubID = " + req.clubID);
			return;
		}
    	
    	if (myClubMember.getClubMemberBO().getIsminister() != Club_MINISTER.Club_MINISTER_CREATER.value()) {
    		request.error(ErrorCode.NotAllow, "CClubSetMinister you is not creater minister " + myClubMember.getClubMemberBO().getIsminister());
			return;
		}
    	
    	ClubMember otherMember = ClubMgr.getInstance().getClubMemberMgr().find(req.pid, req.clubID, Club_Player_Status.PLAYER_JIARU);
    	if (null == otherMember) {
    		request.error(ErrorCode.NotAllow, "CClubSetMinister not find otherMember other pid ="+req.pid);
			return;
		}
    	request.response();
    	otherMember.setIsminister(req.minister);
	}

}
