package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SBase_PosUpdate extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public BaseRoom_Pos posInfo;
    public GameType  gameType;  //添加游戏类型
    public int custom;  //自定义数据    

    public static SBase_PosUpdate make(long roomID, int pos, BaseRoom_Pos posInfo, GameType  gameType, int custom) {
    	SBase_PosUpdate ret = new SBase_PosUpdate();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.posInfo = posInfo;
        ret.gameType = gameType;
        ret.custom =custom;
        return ret;
    

    }
}