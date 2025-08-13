package com.ddm.common.proto.c2s.iclass.zjh;



import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_Set;
import com.ddm.common.proto.c2s.iclass.SBase_GetRoomInfo;

import java.util.List;

/*
 * 用户信息
 * @author zaf
 * */
public class SZJH_GetRoomInfo extends SBase_GetRoomInfo {

    public ZJHRoom_Cfg cfg;
    public ZJHRoom_Set set;


    public static SZJH_GetRoomInfo make(long roomID, String key, int createSec,PrizeType prizeType, RoomState state, int setID, long ownerID, ZJHRoom_Cfg cfg, ZJHRoom_Set set, List<BaseRoom_Pos> posList, Room_Dissolve dissolve/*,List<ArrayList<PlayerResult>> playerResult*/) {
        SZJH_GetRoomInfo ret = new SZJH_GetRoomInfo();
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