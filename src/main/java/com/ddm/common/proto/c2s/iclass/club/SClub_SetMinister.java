package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 *加入俱乐部
 * @author zaf
 *
 */
public class SClub_SetMinister extends BaseSendMsg {

	public long clubID;//俱乐部编号
	public long pid;//玩家pid
	public int  minister;//管理状态
				/**
				 * Club_MINISTER_GENERAL (0), //普通成员
					Club_MINISTER_MGR(1), //管理者
					Club_MINISTER_CREATER(2), //创建
				 * */

    public static SClub_SetMinister make(long clubID, long pid, int  minister) {
        SClub_SetMinister ret = new SClub_SetMinister();
        ret.clubID = clubID;
        ret.pid = pid;
        ret.minister = minister;
        return ret;
    }
}