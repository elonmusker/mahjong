package com.ddm.common.proto.c2s.iclass.sg;

/**
 * 下庄
 * @author zaf
 *
 */
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class CSG_Shimosho extends BaseSendMsg {
    
    public long roomID;
    public int pos; 

    public static CSG_Shimosho make(long roomID, int pos) {
        CSG_Shimosho ret = new CSG_Shimosho();
        ret.roomID = roomID;
        ret.pos = pos;
        return ret;
    }
}