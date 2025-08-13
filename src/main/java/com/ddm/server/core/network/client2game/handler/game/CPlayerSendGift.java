package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.iclass.CPlayer_SendGift;
import com.ddm.common.proto.c2s.iclass.SPlayer_SendGift;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefGift;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 玩家语音
 * @author Huaxing
 *
 */
public class CPlayerSendGift extends PlayerHandler {

	@SuppressWarnings("rawtypes")
	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CPlayer_SendGift req = new Gson().fromJson(message, CPlayer_SendGift.class);
    	long roomID = req.roomID;
    	

    	RoomDelegateAbstract baseRoom = RoomMgr.getInstance().getRoom(roomID);
    	if (null == baseRoom){
    		request.error(ErrorCode.NotAllow, "CPlayerSendGift not find room:"+roomID);
    		return;
    	}
    	
    	RoomPosDelegateAbstract<?> roomPos = baseRoom.getPosMgr().getPos(req.pos);
    	if (null == roomPos) {
    		request.error(ErrorCode.NotAllow, "CPlayerSendGift not find pos player in this room pos:"+req.pos);
    		return;
		}
    	
    	RefGift data = RefDataMgr.get(RefGift.class, req.productId);
    	if (null == data){
    		request.error(ErrorCode.NotAllow, "CPlayerSendGift not find productId:"+req.productId);
    		return;
    	}
    	
    	RoomPosDelegateAbstract<?> sendRoomPos = (RoomPosDelegateAbstract<?>) baseRoom.getPosMgr().getPosByPid(player.getPid());
    	if(null == sendRoomPos){
    		request.error(ErrorCode.NotAllow, "CPlayerSendGift not find pid player in this room pid:"+player.getPid());
    		return;
    	}
    	
    	if(!player.getFeature(PlayerCurrency.class).checkAndConsume(PrizeType.valueOf(data.Type), data.Num, ItemFlow.SendGift, baseRoom.getGameType().value(), 0, ResOpType.SendGift)){
    		request.error(ErrorCode.NotAllow, "CPlayerSendGift your money not enought  type:"+ PrizeType.valueOf(data.Type) +",num "+data.Num);
    		return;
    	}
    	
    	baseRoom.notify2All(SPlayer_SendGift.make(req.roomID, sendRoomPos.posID, req.pos, req.productId));
	}

}
