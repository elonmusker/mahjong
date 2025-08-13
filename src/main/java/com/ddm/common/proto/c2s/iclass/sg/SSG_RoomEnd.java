package com.ddm.common.proto.c2s.iclass.sg;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_Record;

public class SSG_RoomEnd extends BaseSendMsg {

    public PKRoom_Record record;

    public static SSG_RoomEnd make(PKRoom_Record record) {
        SSG_RoomEnd ret = new SSG_RoomEnd();
        ret.record = record;
        return ret;
    }
}