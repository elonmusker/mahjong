package com.ddm.common.proto.c2s.iclass.pdk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;

/**
 * 接收客户端数据
 * 操作牌
 * @author zaf
 *
 */

public class SPDK_OpCard extends BaseSendMsg {

	public long roomID;
    public int pos;  //位置
    public int opCardType;  //PDK_CARD_TYPE 操作类型及牌的类型
    public ArrayList<Byte> cardList;
    public int nextPos ;//下一个操作位
    public boolean turnEnd ;//是否一轮结束
    public int daiNum;//带几张牌
    public boolean isSetEnd = false;

    public static SPDK_OpCard make(long roomID,int pos,int opCardType, int nextPos,  ArrayList<Byte> cardList, boolean turnEnd, int daiNum, boolean isSetEnd) {
    	SPDK_OpCard ret = new SPDK_OpCard();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.opCardType = opCardType;
        ret.cardList = cardList;
        ret.nextPos = nextPos;
        ret.turnEnd = turnEnd;
        ret.daiNum = daiNum;
        ret.isSetEnd =isSetEnd;
        return ret;
    }
}
