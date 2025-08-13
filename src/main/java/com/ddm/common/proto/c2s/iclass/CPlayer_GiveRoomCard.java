package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 用户赠送
 * @author Huaxing
 *
 */
public class CPlayer_GiveRoomCard extends BaseSendMsg {
	public long receiverPlayerID;//赠送玩家ID
	public long ConfirmReceiverPlayerID;//确认赠送玩家ID
	public int  receiverRoomCard;//赠送房卡数量
    public static CPlayer_GiveRoomCard make(long receiverPlayerID, long ConfirmReceiverPlayerID,int  receiverRoomCard ) {
    	CPlayer_GiveRoomCard ret = new CPlayer_GiveRoomCard();
    	ret.receiverPlayerID = receiverPlayerID;
    	ret.ConfirmReceiverPlayerID = ConfirmReceiverPlayerID;
    	ret.receiverRoomCard = receiverRoomCard;
        return ret;
    }
}
