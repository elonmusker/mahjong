package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.iclass.club.CClub_KickRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.ClubMember;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.room.CardRoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 踢出房间
 * @author Huaxing
 *
 */
public class CClubKickRoom extends PlayerHandler {


    @SuppressWarnings("rawtypes")
	@Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final CClub_KickRoom req = new Gson().fromJson(message, CClub_KickRoom.class);
    	
    	ClubMember clubMember = ClubMgr.getInstance().getClubMemberMgr().find(player.getPid(), req.clubID, Club_Player_Status.PLAYER_JIARU);
    	if (null == clubMember) {
    		request.error(ErrorCode.NotAllow, "not find clubMember");
			return;
		}
    	
    	if (!clubMember.isMinister()) {
    		request.error(ErrorCode.CLUB_NOTMINISTER, "you not minister");
			return;
		}
    	
    	int posIndex = req.posIndex;

    	if (posIndex < 0 ){
    		request.error(ErrorCode.NotAllow, "posIndex:"+posIndex);
    		return;
    	}
    	
    	RoomDelegateAbstract room = CardRoomMgr.getInstance().getRoomByKey(req.roomKey);
    	if (null == room){
    		request.error(ErrorCode.NotAllow, "CClubKickRoom not find room:"+req.roomKey);
    		return;
    	}
    	
    	
		RoomPosDelegateAbstract<?> pos = room.getPosMgr().getPos(posIndex);
		if (pos == null) {
			request.error(ErrorCode.NotAllow, "pos == null ");
			return;
		}
    	
		ClubMember otherMember = ClubMgr.getInstance().getClubMemberMgr().find(pos.pid, req.clubID, Club_Player_Status.PLAYER_JIARU);
		if (null == otherMember) {
			request.error(ErrorCode.NotAllow, "CClubKickRoom not find other member pos="+posIndex);
			return;
		}
		
		if (otherMember.isMinister()) {
			request.error(ErrorCode.NotAllow, "CClubKickRoom ERROR Permission denied ");
			return;
		}
		
    	room.kickOut(request, player.getPid(), posIndex);
    }
}
