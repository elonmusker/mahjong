package com.ddm.common.proto.c2s.iclass;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class CBase_EnterRoom extends BaseSendMsg {

    public String roomKey;
    public int	  posID;  //不用设置为位置 值为-1 否侧为设置固定位置


    public static CBase_EnterRoom make(String roomKey, int posID) {
        CBase_EnterRoom ret = new CBase_EnterRoom();
        ret.roomKey = roomKey;
        ret.posID = posID;
        return ret;
    }
}