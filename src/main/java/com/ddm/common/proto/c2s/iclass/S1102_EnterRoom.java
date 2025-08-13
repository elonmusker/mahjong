package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class S1102_EnterRoom extends BaseSendMsg {
    
    public long roomID;
    public long familyID;
    public GameType gameType;
    public int custom;  //自定义数据    


    public static S1102_EnterRoom make(long roomID, long familyID, GameType gameType, int custom) {
        S1102_EnterRoom ret = new S1102_EnterRoom();
        ret.roomID = roomID;
        ret.familyID = familyID;
        ret.gameType = gameType;
        ret.custom = custom;

        return ret;
    

    }
}