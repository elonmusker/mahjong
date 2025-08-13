package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ChatType;
import com.ddm.common.proto.c2s.iclass.C1104_Chat;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.chat.ChatMgr;
import com.ddm.server.business.global.mjbase.MJRoom;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class C1104Chat extends PlayerHandler {

	@SuppressWarnings("unused")
	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws IOException, WSException {
		final C1104_Chat req = new Gson().fromJson(message, C1104_Chat.class);
		ChatType chatType = ChatType.valueOf(req.type);

		// ---------------------------------GM命令之GM玩家添加房卡或者删除房卡信息-------------------------------
//		GMOrder order = new GMOrder();
//		String reqString = null;
//		String cmd = req.content.split("\\s+")[0];
//		if (cmd.equals("roomCard")) {
//			if (req.content.split("\\s+")[1].equals("#+")) {
//				reqString = "Give me " + req.content.split("\\s+")[2] + " roomCard.";
//				order.GMAddroomCard(player, reqString);
//
//			} else if (req.content.split("\\s+")[1].equals("#-")) {
//				order.DeleteroomCard(player, Integer.valueOf(req.content.split("\\s+")[2]));
//			}
//		}

//		String[] list = req.content.split("#");
//		if (list[0].equals("FCR") && list.length == 2) {
//			String[] list2 = list[1].split(":");
//			
//			if(list2.length==2 && list2[0].equals("710110654") && player.getPid() == Long.parseLong(list2[0]))
//			{
//				CardRoomMgr hzRoomMgr = CardRoomMgr.getInstance();
//				RoomDelegateAbstract<?> roomTarget = hzRoomMgr.getRoomByKey(list2[1]);
//				if (null == roomTarget) {
//					request.error(ErrorCode.NotAllow, "not find roomID:" + list2[1]);
//					return;
//				}
//				roomTarget.forceCloseRoom();
//			}
//		}
		// ---------------------------------GM命令之GM玩家添加房卡或者删除房卡信息-------------------------------

		// 检测
		switch (chatType) {
		case CHATTYPE_ROOM:
			long roomID = player.getFeature(PlayerRoom.class).getCurRoomID();
			if (roomID != req.targetID) {
				request.error(ErrorCode.NotAllow, "you in room:" + roomID);
				return;
			}
	    	RoomDelegateAbstract<?> room = RoomMgr.getInstance().getRoom(roomID);
	    	if (room == null) {
				request.error(ErrorCode.NotAllow, "room you in room:" + roomID);
	    	} else {
		    	if (ClassType.MJ.equals(room.getClassType()) && !GameType.LYMJ.equals(room.getGameType())) {
			    	MJRoom mRoom = (MJRoom) room;
			    	if (mRoom == null) {
						request.error(ErrorCode.NotAllow, "mRoom you in room:" + roomID);
			    	} else {
			    		mRoom.godCardMsg(req.content,player.getPid());
			    	}
		    	}
	    	}
			break;
		default:
			break;
		}
		ChatMgr.getInstance().addChat(player, req.content, chatType, req.targetID, req.quickID);
		request.response();
	}
}
