package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 客户端请求，俱乐部房间战绩
 * @author zaf
 *
 */
public class CClub_RoomRecord  extends BaseSendMsg  {
	public long clubID;//俱乐部ID
	public int type;//类型(1、麻将，2)

    public static CClub_RoomRecord make(long clubID, int type) {
    	CClub_RoomRecord ret = new CClub_RoomRecord();
    	ret.clubID = clubID;
    	ret.type = type;
        return ret;
    }
}
