package com.ddm.server.core.network.client2game.handler.hzmj;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.hzmj.HZRoomCfg;
import com.ddm.common.proto.c2s.iclass.hzmj.CHZMJ_CreateRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.base.RoomClassMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 红中创建房间
 * 
 * @author Huaxing
 *
 */
public class CHZMJCreateRoom extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws IOException {

		final CHZMJ_CreateRoom clientPack = new Gson().fromJson(message,
				CHZMJ_CreateRoom.class);

		final HZRoomCfg roomCfg= (HZRoomCfg) RoomClassMgr.getInstance().RoomCfgAbstract(clientPack,new HZRoomCfg());
		roomCfg.zhuaMas = clientPack.zhuaMas;
		BaseRoomConfigure bRoomConfigure = new BaseRoomConfigure();
		bRoomConfigure.setGameType(GameType.HZMJ);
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
