package com.ddm.common.proto.c2s.iclass.sg;



import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.sg.SGRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.sg.SGRoom_Set;
import com.ddm.common.proto.c2s.iclass.SBase_GetRoomInfo;

import java.util.List;

/*
 * 用户信息
 * @author zaf
 * */
public class SSG_GetRoomInfo extends SBase_GetRoomInfo {

    public SGRoom_Cfg cfg;
    public SGRoom_Set set;


    public static SSG_GetRoomInfo make(long roomID, String key, int createSec,PrizeType prizeType, RoomState state, int setID, long ownerID, SGRoom_Cfg cfg, SGRoom_Set set, List<BaseRoom_Pos> posList, Room_Dissolve dissolve) {
        SSG_GetRoomInfo ret = new SSG_GetRoomInfo();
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
        return ret;
    }
}