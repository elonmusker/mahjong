package com.ddm.server.core.network.client2game.handler.sss;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.ShareDefine;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Cfg;
import com.ddm.common.proto.c2s.iclass.sss.CSSS_CreateRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.base.RoomClassMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 创建房间
 * @author Huaxing
 *
 */
public class CSSSCreateRoom extends PlayerHandler {
	

    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	
    	final CSSS_CreateRoom clientPack = new Gson().fromJson(message, CSSS_CreateRoom.class);
    	
 
		final SSSRoom_Cfg roomCfg = (SSSRoom_Cfg) RoomClassMgr.getInstance().RoomCfgAbstract(clientPack,new SSSRoom_Cfg());
    	roomCfg.zhuangjiaguize = clientPack.zhuangjiaguize;
    	roomCfg.sign = clientPack.sign;
    	roomCfg.daqiang = clientPack.daqiang;
    	roomCfg.difen = clientPack.difen;
    	roomCfg.isKeptOutAfterStartGame = clientPack.isKeptOutAfterStartGame;
    	roomCfg.playerNum = ShareDefine.MAXPLAYERNUM_SSS;
    	
    	BaseRoomConfigure bRoomConfigure = new BaseRoomConfigure();
    	bRoomConfigure.setSign(roomCfg.sign);
    	bRoomConfigure.setPrizeType(PrizeType.RoomCard);
		bRoomConfigure.setGameType(GameType.SSS);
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
