package com.ddm.common.proto.c2s.iclass.zypk;

import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Set;
import com.ddm.common.proto.c2s.iclass.SBase_GetRoomInfo;

import java.util.List;

/*
 * 用户信息
 * @author huaxing
 * */
public class SZYPK_GetRoomInfo extends SBase_GetRoomInfo {

    public ZYPKRoom_Cfg cfg;
    public ZYPKRoom_Set set;


    public static SZYPK_GetRoomInfo make(long roomID, String key, int createSec,PrizeType prizeType, RoomState state, int setID, long ownerID, ZYPKRoom_Cfg cfg, ZYPKRoom_Set set, List<BaseRoom_Pos> posList, Room_Dissolve dissolve) {
        SZYPK_GetRoomInfo ret = new SZYPK_GetRoomInfo();
        ret.roomID = roomID;
        ret.key = key;
        ret.createSec = createSec;
        ret.prizeType = prizeType;
        ret.state = state;
        ret.setID = setID;
        ret.ownerID = ownerID;
        ret.cfg = cfg;
        ret.set = set;
        ret.posList = posList;
        ret.dissolve = dissolve;
        //ret.gameType = gameType;
        //ret.playerResult = playerResult;
        return ret;
    }
}