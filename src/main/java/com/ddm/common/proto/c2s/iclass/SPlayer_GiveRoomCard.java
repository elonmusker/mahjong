package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 用户赠送
 * @author Huaxing
 *
 */
public class SPlayer_GiveRoomCard extends BaseSendMsg {
	public long receiverPlayerID;//赠送玩家ID
	public int  receiverRoomCard;//赠送房卡数量
	
    public static SPlayer_GiveRoomCard make(long receiverPlayerID,int  receiverRoomCard ) {
    	SPlayer_GiveRoomCard ret = new SPlayer_GiveRoomCard();
    	ret.receiverPlayerID = receiverPlayerID;
    	ret.receiverRoomCard = receiverRoomCard;
        return ret;
    }
}
