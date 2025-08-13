package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.cenum.CEnum.RechargeType;
import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_MINISTER;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.iclass.club.CClub_ChangeRoomCard;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.Club;
import com.ddm.server.business.global.club.ClubMember;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 改变俱乐部玩家状态
 * @author zaf
 *
 */
public class CClubChangeRoomCard extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CClub_ChangeRoomCard req = new Gson().fromJson(message, CClub_ChangeRoomCard.class);
    	
    	ClubMember myClubMember = ClubMgr.getInstance().getClubMemberMgr().find(player.getPid(), req.clubID, Club_Player_Status.PLAYER_JIARU);
    	if (null == myClubMember) {
    		request.error(ErrorCode.NotAllow, "CClubChangeRoomCard not find myClubMember");
			return;
		}
    	
    	Club club = ClubMgr.getInstance().getClubListMgr().findClub(req.clubID);
    	if (null == club) {
    		request.error(ErrorCode.NotAllow, "CClubChangeRoomCard not find club  clubID = " + req.clubID);
			return;
		}
    	
    	if (myClubMember.getClubMemberBO().getIsminister() != Club_MINISTER.Club_MINISTER_CREATER.value()) {
    		request.error(ErrorCode.NotAllow, "CClubChangeRoomCard you is not creater minister " + myClubMember.getClubMemberBO().getIsminister());
			return;
		}
    	
    	if (req.cardCount > 0 && !player.getFeature(PlayerCurrency.class).checkConsumeConsume(req.cardCount, ItemFlow.CreateClub, 0,ResOpType.ClubLoseBack)) {
			request.error(ErrorCode.NotEnough_RoomCard, "CClubChangeRoomCard  need roomCard:" + req.cardCount);
			return;
		}else if(req.cardCount < 0){
			player.getFeature(PlayerCurrency.class).gain(PrizeType.RoomCard, Math.abs(req.cardCount), ItemFlow.CreateClub, 0, RechargeType.DirectCharge.value(), ResOpType.ClubLoseBack); 
		}
    	
    	request.response();
    	club.onChangeRoomCard(req.cardCount);
    	club.notifyRoomCardChange();
	}

}
