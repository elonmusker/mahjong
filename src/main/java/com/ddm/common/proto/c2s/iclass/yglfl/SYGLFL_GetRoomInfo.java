package com.ddm.common.proto.c2s.iclass.yglfl;



import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_Set;
import com.ddm.common.proto.c2s.iclass.SBase_GetRoomInfo;

import java.util.List;

/**
 * 用户信息
 * @author zaf
 * */
public class SYGLFL_GetRoomInfo extends SBase_GetRoomInfo {

    public YGLFLRoom_Cfg cfg;
    public YGLFLRoom_Set set;


    public static SYGLFL_GetRoomInfo make(long roomID, String key, int createSec,PrizeType prizeType, RoomState state, int setID, long ownerID, YGLFLRoom_Cfg cfg, YGLFLRoom_Set set, List<BaseRoom_Pos> posList, Room_Dissolve dissolve) {
        SYGLFL_GetRoomInfo ret = new SYGLFL_GetRoomInfo();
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