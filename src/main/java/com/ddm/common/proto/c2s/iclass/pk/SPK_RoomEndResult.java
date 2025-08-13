package com.ddm.common.proto.c2s.iclass.pk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_RecordPosInfo;

import java.util.List;

public class SPK_RoomEndResult extends BaseSendMsg {
	public long roomId;
	public String key;
	public int setId;
	public int endTime;
	public long ownerID;
	public List<PKRoom_RecordPosInfo> countRecords;
    public static SPK_RoomEndResult make(long roomId,long ownerID,String key,int setId,int endTime,List<PKRoom_RecordPosInfo> countRecords) {
    	SPK_RoomEndResult ret = new SPK_RoomEndResult();
    	ret.roomId = roomId;
    	ret.ownerID = ownerID;
    	ret.key = key;
    	ret.setId = setId;
    	ret.endTime = endTime;
    	ret.countRecords = countRecords;
        return ret;


    }
}