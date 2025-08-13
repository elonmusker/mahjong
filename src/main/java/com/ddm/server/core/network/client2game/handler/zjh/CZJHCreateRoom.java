package com.ddm.server.core.network.client2game.handler.zjh;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.ShareDefine;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_Cfg;
import com.ddm.common.proto.c2s.iclass.zjh.CZJH_CreateRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.base.RoomClassMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CZJHCreateRoom extends PlayerHandler{

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {
		// TODO 自动生成的方法存根
		final CZJH_CreateRoom clientPack = new Gson().fromJson(message, CZJH_CreateRoom.class);
    	

		final ZJHRoom_Cfg roomCfg= (ZJHRoom_Cfg) RoomClassMgr.getInstance().RoomCfgAbstract(clientPack,new ZJHRoom_Cfg());
    	roomCfg.difen = clientPack.difen;
    	roomCfg.dingzhu = clientPack.dingzhu;
    	roomCfg.dizhu = clientPack.dizhu;
    	roomCfg.kebilunshu = clientPack.kebilunshu;
    	roomCfg.gaojixuanxiang = clientPack.gaojixuanxiang;
    	roomCfg.xiqian = clientPack.xiqian;
    	roomCfg.lunshushangxian = clientPack.lunshushangxian;
    	roomCfg.playerNum = ShareDefine.MAXPLAYERNUM_ZJH;
    	
    	BaseRoomConfigure bRoomConfigure = new BaseRoomConfigure();
    	bRoomConfigure.setGameType(GameType.ZJH);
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
