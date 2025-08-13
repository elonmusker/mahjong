package com.ddm.server.business.global.room.base;

import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;

/**
 * 房间内每个位置信息
 * 
 * @author Huaxing
 * @param <T>
 *
 */
public class RoomPos<T> extends RoomPosDelegateAbstract<T>{




	public int huCnt = 0; // 胡牌次数



	public RoomPos(int posID, RoomDelegateAbstract<?> room) {
		super(posID, room);
	}

//	public boolean seat(long pid) {
//		if (this.pid != 0)
//			return false;
//		this.pid = pid;
//
//		if (pid < RobotMgr.getInstance().limitID && RobotMgr.getInstance().isRobot((int) pid)) {
//			this.isRobot = true;
//		}
//		int custom = 0;
//		if(this.room.getGameType() == GameType.NN){
//			NNRoom<?> nnRoom = (NNRoom<?>) this.room;
//			custom = nnRoom.cfg.sign;
//		}
//		// notify
//		
//		ClubMgr.getInstance().onClubRoomPlayerChange(this.room, this.posID);
//		
//		this.room.notify2All(SBase_PosUpdate.make(this.room.getRoomID(), posID, getNotify_PosInfo(), this.room.getGameType(), custom));
//		return true;
//	}

}
