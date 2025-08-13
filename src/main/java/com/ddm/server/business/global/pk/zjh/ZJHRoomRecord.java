package com.ddm.server.business.global.pk.zjh;

import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_Record;
import com.ddm.common.server.common.db.BM;
import com.ddm.server.business.global.room.base.RoomRecord;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.database.game.bo.GameRoomPlayerBO;

import java.util.List;

/**
 * 房间记录
 * @author Huaxing
 *
 */
public class ZJHRoomRecord extends RoomRecord{
    private ZJHRoom_Record record = new ZJHRoom_Record();
    
    public ZJHRoomRecord(RoomDelegateAbstract<?> room) {
		super(room);
		initRecord();
	}
    
	/**
	 * 初始房间记录
	 */
   public void initRecord(){
    	record.roomID = bo.getId();
    	record.endSec = bo.getEndTime();
    	record.setCnt = bo.getSetCount();
    	List<GameRoomPlayerBO> gameRoomPlayerList = BM.getBM(GameRoomPlayerBO.class).findAll("roomID", bo.getId());

    	for (GameRoomPlayerBO gameRoomPlayerBO : gameRoomPlayerList) {
			long playerID = gameRoomPlayerBO.getPid();
			Player player = PlayerMgr.getInstance().getPlayer(playerID);
			if(player != null){
				//获取一些用户信息，
				record.players.add(player.getShortPlayer());
				//record.point.add(gameRoomPlayerBO.getPointChg());
			}else{
//				CommLogD.error("initRecord getPos2pid({}):{} not find player", gameRoomPlayerBO.getId(), playerID);
			}
		}
		//record.point = bo.getFinalPointAll();
    }
   
    @SuppressWarnings({ "unchecked" })
	public <T> T getShortInfo(){
    	return (T) record;
    }
}
