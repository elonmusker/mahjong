package com.ddm.common.proto.c2s.iclass.zypk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.ZYPK_Notice;

/**
 * 自由扑克 公共通知
 * @author huaxing
 *
 */

public class SZYPK_RoomStart extends BaseSendMsg {
	public long roomID;
    public ZYPK_Notice notice;  //位置
    public static SZYPK_RoomStart make(long roomID,ZYPK_Notice notice) {
    	SZYPK_RoomStart ret = new SZYPK_RoomStart();
        ret.roomID = roomID;
        ret.notice = notice;
        return ret;
    }



}
