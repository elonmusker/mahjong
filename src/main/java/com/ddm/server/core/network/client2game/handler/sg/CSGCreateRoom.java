package com.ddm.server.core.network.client2game.handler.sg;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.ShareDefine;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.sg.SGRoom_Cfg;
import com.ddm.common.proto.c2s.iclass.sg.CSG_CreateRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.base.RoomClassMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CSGCreateRoom extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		// TODO 自动生成的方法存根
		final CSG_CreateRoom clientPack = new Gson().fromJson(message, CSG_CreateRoom.class);
    	
		final SGRoom_Cfg roomCfg= (SGRoom_Cfg) RoomClassMgr.getInstance().RoomCfgAbstract(clientPack,new SGRoom_Cfg());
    	roomCfg.endPoints = clientPack.endPoints;
    	roomCfg.fanbeiguize = clientPack.fanbeiguize;
    	roomCfg.isXianJiaTuiZhu = clientPack.isXianJiaTuiZhu;
    	roomCfg.isKeptOutAfterStartGame = clientPack.isKeptOutAfterStartGame;
    	roomCfg.score = clientPack.score;
    	roomCfg.maxNum = clientPack.maxNum;
    	roomCfg.sign = clientPack.sign;
    	roomCfg.playerNum = ShareDefine.MAXPLAYERNUM_SG;

    	BaseRoomConfigure bRoomConfigure = new BaseRoomConfigure();
    	bRoomConfigure.setGameType(GameType.SG);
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
