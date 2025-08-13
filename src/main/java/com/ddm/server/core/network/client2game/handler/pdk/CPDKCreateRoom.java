package com.ddm.server.core.network.client2game.handler.pdk;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_Cfg;
import com.ddm.common.proto.c2s.iclass.pdk.CPDK_CreateRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.base.RoomClassMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CPDKCreateRoom extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CPDK_CreateRoom clientPack = new Gson().fromJson(message, CPDK_CreateRoom.class);
    	
		final PDKRoom_Cfg roomCfg= (PDKRoom_Cfg) RoomClassMgr.getInstance().RoomCfgAbstract(clientPack,new PDKRoom_Cfg());
    	roomCfg.cardNum = clientPack.cardNum;
    	roomCfg.resultCalc = clientPack.resultCalc;
    	roomCfg.score = clientPack.score;
    	roomCfg.sign = clientPack.sign;
    	roomCfg.maxAddDouble = clientPack.maxAddDouble;
		
    	BaseRoomConfigure bRoomConfigure = new BaseRoomConfigure();
    	bRoomConfigure.setGameType(GameType.PDK);
    	bRoomConfigure.setPrizeType(PrizeType.RoomCard);
    	bRoomConfigure.setSign(roomCfg.sign );
    	bRoomConfigure.setContinue(clientPack.isContinue);
		bRoomConfigure.setRoomCfg(roomCfg);	
		

		bRoomConfigure = RoomClassMgr.getInstance().RoomConfigure(bRoomConfigure);
		if (null == bRoomConfigure) {
			request.error(ErrorCode.NotAllow, "bRoomConfigure not null.");
			return;
		}
		player.getFeature(PlayerRoom.class).createRoom(request, bRoomConfigure);

    	
	}

}
