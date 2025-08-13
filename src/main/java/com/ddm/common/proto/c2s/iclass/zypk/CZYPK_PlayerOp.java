package com.ddm.common.proto.c2s.iclass.zypk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;

/**
 * 玩家操作
 * @author huaxing
 *
 */

public class CZYPK_PlayerOp extends BaseSendMsg {
    public long roomID;//房间号
    public int pos;  //位置
    public int opType;//操作类型
    public int anNiuType = -1;//操作类型
    public int addBet;  //押注分数
    public int comporePos;//比较位置
    public ArrayList<Byte> cardList;//牌列表
    public ArrayList<ArrayList<Byte>> liPais; //理牌列表

    public static CZYPK_PlayerOp make(long roomID,int pos, int opType,int anNiuType,int addBet,int comporePos,ArrayList<Byte> cardList,ArrayList<ArrayList<Byte>> liPais) {
    	CZYPK_PlayerOp ret = new CZYPK_PlayerOp();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.opType = opType;
        ret.anNiuType = anNiuType;
        ret.addBet = addBet;
        ret.comporePos = comporePos;
        ret.cardList = cardList;
        ret.liPais = liPais;
        return ret;
    }

}
