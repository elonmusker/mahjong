package com.ddm.server.core.network.client2game.handler.room;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.proto.c2s.cclass.BaseEnterRoom;
import com.ddm.common.proto.c2s.iclass.CBase_EnterRoom;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.RoomKeyMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CBaseEnterRoom extends PlayerHandler {
	
    @Override
    public void handle(Player player, WebSocketRequest request, String message) throws IOException {
    	final CBase_EnterRoom req = new Gson().fromJson(message, CBase_EnterRoom.class);
    	handle(player, request, req);
    }
    
    public static void handle(Player player, WebSocketRequest request, CBase_EnterRoom req){
    	String key = req.roomKey;
    	GameType type = RoomKeyMgr.getInstance().getGameTypeByKey(key);
    	if (null == type){
    		request.error(ErrorCode.NotFind_Room, "CBaseEnterRoom Room_NotFindRoom");
    		return;
    	}
    	
    	BaseEnterRoom enterRoom = new BaseEnterRoom();
    	enterRoom.setRoomKey(key);
    	enterRoom.setPosID(req.posID);
    	boolean flag = true;
    	switch (type) {
    	case HZMJ:
    		enterRoom.setGameType(GameType.HZMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_HZ);
    		break;
        case SSS:
        	enterRoom.setGameType(GameType.SSS);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_SSS);
            break;
        case LYMJ:
        	enterRoom.setGameType(GameType.LYMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_LYMJ);
            break;
        case XMMJ:
        	enterRoom.setGameType(GameType.XMMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_XMMJ);
        	break;
        case NN:
        	enterRoom.setGameType(GameType.NN);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_NN);
        	break;
        case FZMJ:
        	enterRoom.setGameType(GameType.FZMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_FZMJ);
        	break;
        case QZMJ:
        	enterRoom.setGameType(GameType.QZMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_QZMJ);
        	break;
        case ZZMJ:
        	enterRoom.setGameType(GameType.ZZMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_ZZMJ);
        	break;
        case PTMJ:
        	enterRoom.setGameType(GameType.PTMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_PTMJ);
        	break;
        case NDMJ:
        	enterRoom.setGameType(GameType.NDMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_NDMJ);
        	break;
        case ZJH:
        	enterRoom.setGameType(GameType.ZJH);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_ZJH);
        	break;
        case PDK:
        	enterRoom.setGameType(GameType.PDK);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_PDK);
        	break;
        case YGLFL:
        	enterRoom.setGameType(GameType.YGLFL);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_YGLFL);
        	break;
        case XYMJ:
        	enterRoom.setGameType(GameType.XYMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_XYMJ);
        	break;
        case NPMJ:
        	enterRoom.setGameType(GameType.NPMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_NPMJ);
        	break;
        case SSMJ:
        	enterRoom.setGameType(GameType.SSMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_SSMJ);
        	break;
        case NAMJ:
        	enterRoom.setGameType(GameType.NAMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_NAMJ);
        	break;
        case SMMJ:
        	enterRoom.setGameType(GameType.SMMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_SMMJ);
        	break;
        case PT13MJ:
        	enterRoom.setGameType(GameType.PT13MJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_PT13MJ);
        	break;
        case SG:
        	enterRoom.setGameType(GameType.SG);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_SG);
        	break;
        case NPGZMJ:
        	enterRoom.setGameType(GameType.NPGZMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_NPGZMJ);
        	break;
        case ZJJHMJ:
        	enterRoom.setGameType(GameType.ZJJHMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_ZJJHMJ);
        	break;
        case HBYXMJ:
        	enterRoom.setGameType(GameType.HBYXMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_HBYXMJ);
        	break;
        case QDMJ:
        	enterRoom.setGameType(GameType.QDMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_QDMJ);
        	break;
        case ZYPK:
        	enterRoom.setGameType(GameType.ZYPK);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_ZYPK);
        	break;
        case YGMJ:
        	enterRoom.setGameType(GameType.YGMJ);
    		enterRoom.setItemFlow(ItemFlow.CreateRoom_YGMJ);
        	break;
		default:
			flag = false;
    		request.error(ErrorCode.NotAllow, "type error:"+type.toString());
			break;
		}
    	if(flag) player.getFeature(PlayerRoom.class).findAndEnter(request, enterRoom);
    }
}
