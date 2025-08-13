package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.iclass.CGold_Room;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.base.RoomClassMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerGold;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefPractice;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 创建练习场
 * @author Huaxing
 *
 */
public class CGoldRoom extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CGold_Room req = new Gson().fromJson(message, CGold_Room.class);
    	int practiceId = req.practiceId;
    	RefPractice data = RefDataMgr.get(RefPractice.class, practiceId);
        if(data == null){
        	request.error(ErrorCode.NotAllow, "do not find practiceId");
        	return;
        }
        BaseRoomConfigure bRoomConfigure = new BaseRoomConfigure();
        bRoomConfigure.setBaseMark(data.baseMark);
        bRoomConfigure.setMax(data.max);
        bRoomConfigure.setMin(data.min);
        bRoomConfigure.setPrizeType(PrizeType.Gold);
        bRoomConfigure.setGameType(GameType.getGameType(data.gameType));
        bRoomConfigure = RoomClassMgr.getInstance().RoomConfigure(bRoomConfigure);
        if (null == bRoomConfigure) {
        	request.error(ErrorCode.NotAllow, "do not find gameType:"+GameType.getGameType(data.gameType)+" game");
        	return;
        }
        player.getFeature(PlayerGold.class).createRoom(request,bRoomConfigure,practiceId);        
	}

}
