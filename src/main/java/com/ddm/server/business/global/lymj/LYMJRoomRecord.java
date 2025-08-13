package com.ddm.server.business.global.lymj;


import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_Record;
import com.ddm.server.business.global.room.base.RoomRecord;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.RobotMgr;

/**
 * 
 * 房间记录
 * 
 * @author Huaxing
 *
 */
public class LYMJRoomRecord extends RoomRecord {

	private LYMJRoom_Record record = new LYMJRoom_Record();

	public LYMJRoomRecord(RoomDelegateAbstract<?> room) {
		super(room);
		initRecord();
	}

	public void initRecord() {
		record.roomID = bo.getId();
		record.endSec = bo.getEndTime();
		record.setCnt = bo.getSetCount();
		for (int index = 0; index < playerNum; index++) {
			long playerID = bo.getPos2pid(index);

			if (RobotMgr.getInstance().limitID < playerID) {
				Player player = PlayerMgr.getInstance().getPlayer(playerID);
				if (player != null) {
					record.players.add(player.getShortPlayer());
				} else {
//					CommLogD.error("initRecord getPos2pid({}):{} not find player", index, playerID);
				}
			}

		}
		record.point = bo.getFinalPointAll();
		record.huCnt = bo.getHuCntAll();
	}

	@SuppressWarnings("unchecked")
	public <T> T getShortInfo() {
		return (T) record;
	}

}
