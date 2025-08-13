package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.proto.c2s.iclass.SGet_GameStatus;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/*
 * 请求玩家状态
 * */

public class CGetGameStatus extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {

		RoomDelegateAbstract<?> baseRoom = RoomMgr.getInstance().getRoom(player.getFeature(PlayerRoom.class).getCurRoomID());
    	boolean isPlayingGame = false;
    	int gameType = -1;
    	long roomID = 0;
		if (null != baseRoom  && baseRoom.getState() != RoomState.End){
			isPlayingGame = true;
			gameType = baseRoom.getGameType().value();
			roomID = baseRoom.getRoomID();
    	}
		request.response(SGet_GameStatus.make(isPlayingGame, gameType, roomID));
	}

}
