package com.ddm.common.proto.c2s.iclass.fzmj;


import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_Set;
import com.ddm.common.proto.c2s.cclass.fzmj.FZMJRoomCfg;
import com.ddm.common.proto.c2s.iclass.SBase_GetRoomInfo;

import java.util.List;

;


public class SFZMJ_GetRoomInfo extends SBase_GetRoomInfo {

    public FZMJRoomCfg cfg;
    public BaseMJRoom_Set set;

    public static SFZMJ_GetRoomInfo make(long roomID, String key, int createSec, PrizeType prizeType, RoomState state, int setID, long ownerID, FZMJRoomCfg cfg, BaseMJRoom_Set set, List<BaseRoom_Pos> posList, Room_Dissolve dissolve) {
    	SFZMJ_GetRoomInfo ret = new SFZMJ_GetRoomInfo();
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