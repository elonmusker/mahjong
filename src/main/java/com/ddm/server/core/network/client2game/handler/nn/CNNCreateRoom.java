package com.ddm.server.core.network.client2game.handler.nn;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.ShareDefine;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.nn.NNRoom_Cfg;
import com.ddm.common.proto.c2s.iclass.nn.CNN_CreateRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.base.RoomClassMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CNNCreateRoom extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		// TODO 自动生成的方法存根
		final CNN_CreateRoom clientPack = new Gson().fromJson(message, CNN_CreateRoom.class);
    	
		final NNRoom_Cfg roomCfg= (NNRoom_Cfg) RoomClassMgr.getInstance().RoomCfgAbstract(clientPack,new NNRoom_Cfg());

    	roomCfg.endPoints = clientPack.endPoints;
    	roomCfg.fanbeiguize = clientPack.fanbeiguize;
    	roomCfg.teshupaixing = clientPack.teshupaixing;
    	roomCfg.isXianJiaTuiZhu = clientPack.isXianJiaTuiZhu;
    	roomCfg.isKeptOutAfterStartGame = clientPack.isKeptOutAfterStartGame;
    	roomCfg.isProhibitToRubCard = clientPack.isProhibitToRubCard;
    	roomCfg.score = clientPack.score;
    	roomCfg.maxNum = clientPack.maxNum;
    	roomCfg.sign = clientPack.sign;
    	roomCfg.playerNum = ShareDefine.MAXPLAYERNUM_NN;
    	
    	BaseRoomConfigure bRoomConfigure = new BaseRoomConfigure();
    	bRoomConfigure.setGameType(GameType.NN);
    	bRoomConfigure.setPrizeType(PrizeType.RoomCard);
    	bRoomConfigure.setSign(roomCfg.sign + 1);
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
