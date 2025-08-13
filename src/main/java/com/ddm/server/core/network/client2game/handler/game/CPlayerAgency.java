package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CPlayer_RealAuthen;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.common.utils.TypeUtils;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerAgency;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CPlayerAgency extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {

		final CPlayer_RealAuthen req = new Gson().fromJson(message, CPlayer_RealAuthen.class);
		if (null == req) {
    		request.error(ErrorCode.NotAllow, "CPlayerAgency not null");
			return;
		}
    	String realName = req.realName; 
    	String realNumber = req.realNumber;
    	if (!StringUtils.isNotStrNull(realName) || !StringUtils.isNotStrNull(realNumber)){
    		request.error(ErrorCode.ErrorSysMsg, "CPlayerAgency_NotFindRoom");
    		return;
    	}
    	long agencyPhone = TypeUtils.StringTypeLong(req.realNumber);
    	if (agencyPhone == 0L) {
    		request.error(ErrorCode.ErrorSysMsg, "CPlayerAgency_agencyPhone");
    		return;
    	}
    	player.getFeature(PlayerAgency.class).applyAgency(request, realName, agencyPhone);
		
	}

}