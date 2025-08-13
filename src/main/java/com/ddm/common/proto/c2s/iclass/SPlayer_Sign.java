package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 玩家在线时间
 * @author Huaxing
 *
 */
public class SPlayer_Sign extends BaseSendMsg {
	public String msg;//
	public int signCount = 0;

    public static SPlayer_Sign make(String msg,int signCount) {
    	SPlayer_Sign ret = new SPlayer_Sign();
        ret.msg = msg;
        ret.signCount = signCount;
        return ret;
    }

}
