package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.proto.c2s.cclass.club.ClubCreateGameSet;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_CreateGameSetStatus;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.iclass.club.CClub_CreateGameSetChange;
import com.ddm.common.proto.c2s.iclass.club.SClub_CreateGameSetChange;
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
public class CClubCreateGameSetChangge extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CClub_CreateGameSetChange req = new Gson().fromJson(message, CClub_CreateGameSetChange.class);
    	
    	Club club = ClubMgr.getInstance().getClubListMgr().findClub(req.clubID);
    	if (null == club) {
    		request.error(ErrorCode.NotAllow, "CClubGetCreateGameSet not find club clubID = " + req.clubID);
			return;
		}
    	ClubCreateGameSet createGameSet = club.getCreateGameSet(req.gameIndex);
    	if (null == createGameSet) {
    		request.error(ErrorCode.NotAllow, "ClubCreateGameSet not find gameIndex = " + req.gameIndex);
			return;
		}
    	if ( req.status == Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_NOMARL.value() && !club.checkCanCreateRoom()) {
			request.error(ErrorCode.CLUB_MAXCRATESET, "your set enough");
			return;
		}
    	
    	createGameSet =  club.createGameSetChange(req.gameIndex, req.status);
    	if (null == createGameSet) {
    		request.error(ErrorCode.NotAllow, "CClubGetCreateGameSet not find clubCreateGameSet roomkey = " + req.gameIndex);
			return;
		}
    	
    	ClubMgr.getInstance().getClubMemberMgr().notify2AllByClub(req.clubID, Club_Player_Status.PLAYER_JIARU, SClub_CreateGameSetChange.make(req.clubID, player.getPid() ,false , createGameSet));
    	
	}

}
