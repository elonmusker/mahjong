package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 俱乐部加入
 * @author zaf
 *
 */
public class SClub_Join extends BaseSendMsg {

	public int clubSign;//俱乐部编号
	public int joinStatus;// 0x01 俱乐部未找到 0x02 俱乐部人数已满  0x04 自己加入的俱乐部数达到上限 0x08  已经在待批状态  0x10  成功进入待批

    public static SClub_Join make(int clubSign, int joinStatus) {
        SClub_Join ret = new SClub_Join();
        ret.clubSign = clubSign;
        ret.joinStatus = joinStatus;
        return ret;
    }
}