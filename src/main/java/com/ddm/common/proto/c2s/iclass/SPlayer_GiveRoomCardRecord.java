package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.PlayerGiveRoomCardRecord;

import java.util.List;


/**
 * 返回房间战绩
 * @author Huaxing
 *
 */
public class SPlayer_GiveRoomCardRecord extends BaseSendMsg {
	public List<PlayerGiveRoomCardRecord> pRoomRecords;
	
    public static SPlayer_GiveRoomCardRecord make(List<PlayerGiveRoomCardRecord> pRoomRecords) {
    	SPlayer_GiveRoomCardRecord ret = new SPlayer_GiveRoomCardRecord();
    	ret.pRoomRecords = pRoomRecords;
        return ret;
  
    }

}
