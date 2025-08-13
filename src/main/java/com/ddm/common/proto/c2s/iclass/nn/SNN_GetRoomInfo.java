package com.ddm.common.proto.c2s.iclass.nn;


import com.ddm.common.cenum.CEnum;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.nn.NNRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.nn.NNRoom_Set;
import com.ddm.common.proto.c2s.iclass.SBase_GetRoomInfo;

import java.util.List;

/*
 * 用户信息
 * @author zaf
 * */
public class SNN_GetRoomInfo extends SBase_GetRoomInfo {

    public NNRoom_Cfg cfg;
    public NNRoom_Set set;


    public static SNN_GetRoomInfo make(long roomID, String key, int createSec, PrizeType prizeType,
                                       CEnum.RoomState state, int setID, long ownerID, NNRoom_Cfg cfg, NNRoom_Set set,
                                       List<BaseRoom_Pos> posList, Room_Dissolve dissolve, long createID/*,List<ArrayList<PlayerResult>> playerResult*/) {
        SNN_GetRoomInfo ret = new SNN_GetRoomInfo();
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
        //ret.gameType = gameType;
        //ret.playerResult = playerResult;
        return ret;
    }
}