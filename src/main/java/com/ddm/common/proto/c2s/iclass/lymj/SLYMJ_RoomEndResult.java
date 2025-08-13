package com.ddm.common.proto.c2s.iclass.lymj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJResults;

import java.util.List;

public class SLYMJ_RoomEndResult extends BaseSendMsg {
	public long roomId;
	public String key;
	public int setId;
	public int endTime;
	public List<BaseMJResults> resultsList;
    public static SLYMJ_RoomEndResult make(long roomId,String key,int setId,int endTime,List<BaseMJResults> resultsList) {
    	SLYMJ_RoomEndResult ret = new SLYMJ_RoomEndResult();
    	ret.roomId = roomId;
    	ret.key = key;
    	ret.setId = setId;
    	ret.endTime = endTime;
    	ret.resultsList = resultsList;
    	
        return ret;
    

    }
}
