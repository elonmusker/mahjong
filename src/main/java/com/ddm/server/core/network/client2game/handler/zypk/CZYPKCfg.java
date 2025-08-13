package com.ddm.server.core.network.client2game.handler.zypk;

import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Cfg;
import com.ddm.common.proto.c2s.iclass.zypk.CZYPK_Cfg;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.pk.zypk.ZYPKRoom;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CZYPKCfg extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		final CZYPK_Cfg clientPack = new Gson().fromJson(message, CZYPK_Cfg.class);
    	
		final ZYPKRoom_Cfg roomCfg= new ZYPKRoom_Cfg();
		roomCfg.playerNum = clientPack.playerNum;
		roomCfg.setCount = clientPack.setCount;
		roomCfg.paymentRoomCardType = clientPack.paymentRoomCardType;
		roomCfg.wanfa = clientPack.wanfa;
		roomCfg.kexuanwanfa = clientPack.kexuanwanfa;
		roomCfg.clubID = clientPack.clubID;
		roomCfg.gameIndex = clientPack.gameIndex;
		roomCfg.createType = clientPack.createType;
		roomCfg.chouMa = clientPack.chouMa;
		roomCfg.chuPais = clientPack.chuPais;
		roomCfg.liuPai = clientPack.liuPai;
		roomCfg.liPai = clientPack.liPai;
		roomCfg.anNius = clientPack.anNius;
		roomCfg.zhuangJia = clientPack.zhuangJia;
		roomCfg.xuanZhuang = clientPack.xuanZhuang;
        roomCfg.kongPai = clientPack.kongPai;
        roomCfg.moShi = clientPack.moShi;
        roomCfg.setCount = 100;
        
    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(clientPack.roomId);
    	if (null == room){
    		request.error(ErrorCode.NotFind_Room, "CZYPKCfg not find room:" + clientPack.roomId);
    		return;
    	}	
    	ZYPKRoom<?> zypkRoom = (ZYPKRoom<?>) room;
    	zypkRoom.setCfg(roomCfg);
        request.response();

    	
	}

}
