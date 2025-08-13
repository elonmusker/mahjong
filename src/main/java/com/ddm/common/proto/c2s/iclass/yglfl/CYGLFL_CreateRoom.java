package com.ddm.common.proto.c2s.iclass.yglfl;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 接收客户端数据
 * 创建房间
 * @author zaf
 *
 */

public class CYGLFL_CreateRoom extends BaseCreateRoomAbstract {

    public static CYGLFL_CreateRoom make(int setCount,int paymentRoomCardType, int playerNum,
    		ArrayList<Integer> kexuanwanfa, boolean isContinue,
    		long clubID, long gameIndex, int createType) {
    	CYGLFL_CreateRoom ret = new CYGLFL_CreateRoom();
        ret.setCount = setCount;
        ret.playerNum = playerNum;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.kexuanwanfa = kexuanwanfa;
        ret.isContinue = isContinue;
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.createType = createType;
        return ret;
    }
}
