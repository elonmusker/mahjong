package com.ddm.common.proto.c2s.iclass.ssmj;



import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_Set;
import com.ddm.common.proto.c2s.cclass.qzmj.QZMJRoomCfg;
import com.ddm.common.proto.c2s.iclass.SBase_GetRoomInfo;

import java.util.List;


public class SSSMJ_GetRoomInfo<T> extends SBase_GetRoomInfo {

    public T cfg;
    public BaseMJRoom_Set set;


    public static SSSMJ_GetRoomInfo make(long roomID, String key, int createSec,PrizeType prizeType, RoomState state, int setID, long ownerID, QZMJRoomCfg cfg, BaseMJRoom_Set set, List<BaseRoom_Pos> posList, Room_Dissolve dissolve) {
    	SSSMJ_GetRoomInfo ret = new SSSMJ_GetRoomInfo();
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