package com.ddm.common.proto.c2s.iclass.sss;

/**
 * 十三水
 * 接收客户端数据
 * 解散房间，同意
 * @author Huaxing
 *
 */
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class CSSS_DissolveRoomAgree extends BaseSendMsg {
    
    public long roomID;


    public static CSSS_DissolveRoomAgree make(long roomID) {
        CSSS_DissolveRoomAgree ret = new CSSS_DissolveRoomAgree();
        ret.roomID = roomID;

        return ret;
    

    }
}