package com.ddm.server.business.global.room.base;

import com.ddm.common.proto.c2s.cclass.PlayerContinue;
import com.ddm.common.proto.c2s.iclass.SPlayer_Continue;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerRoom;

/**
 * 继续房间
 * @author Huaxing
 *
 */
public class ContinueGameRoom {
	
	public boolean isContinue (PlayerRoom pRoom,PlayerContinue playerContinue,int paymentRoomCardType) {
		if (null == playerContinue.getPlayerIds() || playerContinue.getPlayerIds().size() <= 0)
			return false;
		PlayerContinue pContinue_ = pRoom.getPlayerContinue();
		for (long pid : playerContinue.getPlayerIds()){
			Player playerdId = PlayerMgr.getInstance().getPlayer(pid);
			if (null == playerdId)
				continue;
			if (pRoom.getPid() == playerdId.getPid())
				continue;
			
			PlayerContinue pContinue = playerdId.getFeature(PlayerRoom.class).getPlayerContinue();
			if (pContinue.getRoomID() == 0L)
				continue;
			if (pContinue.isContinue() && pContinue_.getRoomID() == pContinue.getRoomID()) {	
				SPlayer_Continue sPlayerContinue = SPlayer_Continue.make(pRoom.getPid(),playerdId.getShortPlayer(), pContinue.getRoomKey(), paymentRoomCardType);
				pRoom.getPlayer().pushProto(sPlayerContinue);
				return false;
			}
			
		}
		return true;
	}
	
	public void playerContinue (PlayerRoom pRoom,PlayerContinue playerContinue,String roomKey,int paymentRoomCardType) {
		pRoom.getPlayerContinue().setContinue(true);
		pRoom.getPlayerContinue().setRoomKey(roomKey);
		if (null == playerContinue.getPlayerIds() || playerContinue.getPlayerIds().size() <= 0)
			return ;
		
		for (long pid : playerContinue.getPlayerIds()){
			Player playerdId = PlayerMgr.getInstance().getPlayer(pid);
			if (null == playerdId)
				continue;
			if (pRoom.getPid() == playerdId.getPid())
				continue;
			if (playerdId.getFeature(PlayerRoom.class).getCurRoomID() != 0) {
				continue;
			}	
			SPlayer_Continue sPlayerContinue = SPlayer_Continue.make(pid,pRoom.getPlayer().getShortPlayer(), roomKey,paymentRoomCardType);
			playerdId.pushProto(sPlayerContinue);
			
		}	
	}
	
	
}
