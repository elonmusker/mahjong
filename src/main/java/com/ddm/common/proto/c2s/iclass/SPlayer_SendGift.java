package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SPlayer_SendGift extends BaseSendMsg {
	public long roomID;
	public int  sendPos; //发送者
	public int 	recivePos; //接受者
	public int  productId;

    public static SPlayer_SendGift make(long roomID,int sendPos,int recivePos, int productId) {
    	SPlayer_SendGift ret = new SPlayer_SendGift();
        ret.roomID = roomID;
        ret.sendPos = sendPos;
        ret.recivePos = recivePos;
        ret.productId = productId;
        return ret;
    }
}