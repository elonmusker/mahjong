package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CPlayer_SendGift extends BaseSendMsg {
	public long roomID;
	public int pos;
	public int  productId;

    public static CPlayer_SendGift make(long roomID,int pos, int productId) {
    	CPlayer_SendGift ret = new CPlayer_SendGift();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.productId = productId;
        return ret;
    }
}