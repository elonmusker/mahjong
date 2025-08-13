package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.cenum.CEnum.RechargeType;
import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.iclass.CPlayer_GiveRoomCard;
import com.ddm.common.proto.c2s.iclass.SPlayer_GiveRoomCard;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.database.game.bo.GiveRoomCardRecordBO;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 玩家语音
 * @author Huaxing
 *
 */
public class CPlayerGiveRoomCard extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CPlayer_GiveRoomCard req = new Gson().fromJson(message, CPlayer_GiveRoomCard.class);
    	Player receiverPlayer = PlayerMgr.getInstance().getPlayer(req.receiverPlayerID);
    	if (req.receiverPlayerID != req.ConfirmReceiverPlayerID) {
    		request.error(ErrorCode.NotAllow, "CPlayerGiveRoomCard givePlayerID not equit ConfirmGivePlayerID givePlayerID:"+req.receiverPlayerID+", ConfirmGivePlayerID"+req.ConfirmReceiverPlayerID);
			return;
		}
    	if (null == receiverPlayer) {
    		request.error(ErrorCode.NotAllow, "CPlayerGiveRoomCard not find playerID:"+req.receiverPlayerID);
			return;
		}
    	
    	if (req.receiverRoomCard > 0 && !player.getFeature(PlayerCurrency.class).checkConsumeConsume(req.receiverRoomCard, ItemFlow.GiveRoomCard, 0,ResOpType.RoomCardLoseBack)) {
			request.error(ErrorCode.NotEnough_RoomCardByGive, "CClubChangeRoomCard  need roomCard:" + req.receiverRoomCard);
			return;
		}
    	receiverPlayer.getFeature(PlayerCurrency.class).gain(PrizeType.RoomCard, req.receiverRoomCard, ItemFlow.GiveRoomCard, 0, RechargeType.DirectCharge.value(), ResOpType.RoomCardLoseBack); 
		
    	
    	request.response();
    	player.pushProto(SPlayer_GiveRoomCard.make(req.receiverPlayerID, req.receiverRoomCard));
    	
    	
    	GiveRoomCardRecordBO giveRoomCardRecordBO = new GiveRoomCardRecordBO();
    	giveRoomCardRecordBO.setCreateTime(CommTime.nowSecond());
    	giveRoomCardRecordBO.setGivePlayerID(player.getPid());
    	giveRoomCardRecordBO.setReceiverPlayerID(receiverPlayer.getPid());
    	giveRoomCardRecordBO.setGiveRoomCard(req.receiverRoomCard);
    	giveRoomCardRecordBO.insert();
	}

}
