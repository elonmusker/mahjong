package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CBase_RoomAllRecord extends BaseSendMsg {
    public int  gameType;


    public static CBase_RoomAllRecord make(int gameType) {
    	CBase_RoomAllRecord ret = new CBase_RoomAllRecord();
    	ret.gameType = gameType;

        return ret;
    

    }
}