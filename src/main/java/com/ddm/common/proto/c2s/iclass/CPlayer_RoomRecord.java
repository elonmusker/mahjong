package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 客户端请求，房间战绩
 * @author Huaxing
 *
 */
public class CPlayer_RoomRecord  extends BaseSendMsg  {
	public int type;//类型(1、麻将，2)
	
    public static CPlayer_RoomRecord make(int type) {
    	CPlayer_RoomRecord ret = new CPlayer_RoomRecord();
    	ret.type = type;
        return ret;
    }
}
