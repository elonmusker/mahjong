package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CPlayerFeedback;
import com.ddm.common.proto.c2s.iclass.SPlayerFeedback;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerGM;
import com.ddm.server.core.database.game.bo.FeedbackBO;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CFeedback  extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CPlayerFeedback req = new Gson().fromJson(message, CPlayerFeedback.class);
		
		player.getFeature(PlayerGM.class).gmFeedBack(request,req);
		
		if(player!=null&&!req.msg.trim().isEmpty()){
				FeedbackBO bo = new FeedbackBO();
				bo.setPid(player.getPid());
				bo.setDescribe(req.msg);
				bo.insert();
		   	    request.response(SPlayerFeedback.make(true));
		}
		else{
	   	    request.response(SPlayerFeedback.make(false));
		}
		
	}

}
