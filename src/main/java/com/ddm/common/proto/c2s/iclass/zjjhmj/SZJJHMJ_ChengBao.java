package com.ddm.common.proto.c2s.iclass.zjjhmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 承包
 * @author Huaxing
 *
 * @param <T>
 */
public class SZJJHMJ_ChengBao extends BaseSendMsg {
	public long roomID;
    public static SZJJHMJ_ChengBao make(long roomID) {
    	SZJJHMJ_ChengBao ret = new SZJJHMJ_ChengBao();
    	ret.roomID = roomID;
        return ret;
    

    }
}