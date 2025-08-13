package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.iclass.club.CClub_PlayerStatusChange;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.Club;
import com.ddm.server.business.global.club.ClubMember;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 改变俱乐部玩家状态
 * @author zaf
 *
 */
public class CClubChangePlayerStatus extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CClub_PlayerStatusChange req = new Gson().fromJson(message, CClub_PlayerStatusChange.class);
    	
    	ClubMember myClubMember = ClubMgr.getInstance().getClubMemberMgr().find(player.getPid(), req.clubID);
    	if (null == myClubMember) {
    		request.error(ErrorCode.NotAllow, "CClubChangePlayerStatus not find myClubMember");
			return;
		}
    	
    	Club club = ClubMgr.getInstance().getClubListMgr().findClub(req.clubID);
    	if (null == club) {
    		request.error(ErrorCode.NotAllow, "CClubChangePlayerStatus not find club  clubID = " + req.clubID);
			return;
		}
    	
    	if (player.getPid() == req.pid) {
    		
        	if (Club_Player_Status.PLAYER_JUJIEYAOQING.value() == req.status  || Club_Player_Status.PLAYER_JIARU.value() == req.status 
        			|| Club_Player_Status.PLAYER_TICHU.value() == req.status || Club_Player_Status.PLAYER_TUICHU.value() == req.status) {
        		request.response();
        		myClubMember.setStatus(req.status);
//            	if (req.status != Club_Player_Status.PLAYER_JIARU.value() ) {
//            		player.pushProto(SClub_PlayerInfoChange.make(myClubMember.getClubID(), 
//            				club.getName(),
//        				new ClubPlayerInfo(player.getShortPlayer(), 
//        						myClubMember.getClubMemberBO().getStatus(), 
//        						myClubMember.getClubMemberBO().getIsminister(), myClubMember.getTime())));
//            	}
			}else{
				request.error(ErrorCode.NotAllow, "CClubChangePlayerStatus you have not  permission");
				return;
			}
		} else {
			
			Player tempplayer = PlayerMgr.getInstance().getPlayer(req.pid);
	    	if (null == tempplayer) {
	    		request.error(ErrorCode.NotAllow, "CClubChangePlayerStatus not find player pid="+req.pid);
				return;
			}
	    	
			if (!myClubMember.isMinister()) {
				request.error(ErrorCode.CLUB_NOTMINISTER, "CClubChangePlayerStatus you have not minister");
				return;
			}
			
			ClubMember tempMember = ClubMgr.getInstance().getClubMemberMgr().find(req.pid, req.clubID);
	    	if (null == tempMember) {
	    		request.error(ErrorCode.NotAllow, "CClubChangePlayerStatus not find clubmember pid="+ req.pid +", clubID = " + req.clubID);
				return;
			}
	    	
	    	request.response();
	    	tempMember.setStatus(req.status);
//	    	if (req.status != Club_Player_Status.PLAYER_JIARU.value() ) {
//	    		tempplayer.pushProto(SClub_PlayerInfoChange.make(tempMember.getClubID(), 
//	    				club.getName(),
//					new ClubPlayerInfo(tempplayer.getShortPlayer(), 
//							tempMember.getClubMemberBO().getStatus(), 
//							tempMember.getClubMemberBO().getIsminister(), tempMember.getTime())));
//	    	}
		}
	}

}
