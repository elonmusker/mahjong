package com.ddm.server.core.network.client2game.handler.ptmj;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.ptmj.PTMJRoomCfg;
import com.ddm.common.proto.c2s.iclass.ptmj.CPTMJ_CreateRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.base.RoomClassMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 莆田创建房间
 * 
 * @author Huaxing
 *
 */
public class CPTMJCreateRoom extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws IOException {

		final CPTMJ_CreateRoom clientPack = new Gson().fromJson(message,
				CPTMJ_CreateRoom.class);

		final PTMJRoomCfg roomCfg= (PTMJRoomCfg) RoomClassMgr.getInstance().RoomCfgAbstract(clientPack,new PTMJRoomCfg());

		
		BaseRoomConfigure bRoomConfigure = new BaseRoomConfigure();
		bRoomConfigure.setGameType(GameType.PTMJ);
		bRoomConfigure.setPrizeType(PrizeType.RoomCard);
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
