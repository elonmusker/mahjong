package com.ddm.server.core.network.client2game.handler.club;

import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.proto.c2s.iclass.club.CClub_Create;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 加入俱乐部
 * @author zaf
 *
 */
public class CClubCreate extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	
		final CClub_Create req = new Gson().fromJson(message, CClub_Create.class);
    	
    	if (!player.getFeature(PlayerCurrency.class).checkConsumeConsume(50, ItemFlow.CreateClub, 0,ResOpType.Club)) {
			request.error(ErrorCode.NotEnough_RoomCard, "CClubCreate create club need roomCard:" + 50);
			return;
		}
    	
    	request.response();
    	ClubMgr.getInstance().getClubListMgr().onClubCreate(req,Integer.valueOf(StringUtils.Longid2Sortid(player.getPid())) );
	}

}
