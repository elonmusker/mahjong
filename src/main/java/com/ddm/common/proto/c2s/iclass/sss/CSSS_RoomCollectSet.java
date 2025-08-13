package com.ddm.common.proto.c2s.iclass.sss;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CSSS_RoomCollectSet extends BaseSendMsg {
    
    public long roomID;
    public long keyID;
    public boolean isCollection;


    public static CSSS_RoomCollectSet make(long roomID, long keyID, boolean isCollection) {
    	CSSS_RoomCollectSet ret = new CSSS_RoomCollectSet();
        ret.roomID = roomID;
        ret.keyID = keyID;
        ret.isCollection = isCollection;

        return ret;
    

    }
}