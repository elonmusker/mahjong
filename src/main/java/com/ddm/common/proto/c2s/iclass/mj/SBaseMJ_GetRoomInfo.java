package com.ddm.common.proto.c2s.iclass.mj;

import com.ddm.common.cenum.CEnum;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_Set;
import com.ddm.common.proto.c2s.iclass.SBase_GetRoomInfo;

import java.util.List;


public class SBaseMJ_GetRoomInfo<T> extends SBase_GetRoomInfo {

    public T cfg;
    public BaseMJRoom_Set set;

    public static <T>SBaseMJ_GetRoomInfo make(long roomID, String key, int createSec, PrizeType prizeType,
                                              CEnum.RoomState state, int setID, long ownerID, T cfg, BaseMJRoom_Set set, List<BaseRoom_Pos> posList,
                                              Room_Dissolve dissolve, long createID) {
    	SBaseMJ_GetRoomInfo ret = new SBaseMJ_GetRoomInfo();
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
        ret.createID = createID;
        return ret;


    }
}