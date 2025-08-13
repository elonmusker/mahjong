package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 *加入俱乐部
 * @author zaf
 *
 */
public class CClub_PlayerStatusChange extends BaseSendMsg {

	public long clubID;//俱乐部编号
	public long pid;//踢出
	public int  status;//状态

    public static CClub_PlayerStatusChange make(long clubID, long pid, int  status) {
        CClub_PlayerStatusChange ret = new CClub_PlayerStatusChange();
        ret.clubID = clubID;
        ret.pid = pid;
        ret.status = status;
        return ret;
    }
}