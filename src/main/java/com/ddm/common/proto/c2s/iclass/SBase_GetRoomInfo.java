package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.cenum.CEnum;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.RoomHXSDKChatInfo;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.arena.ArenaRoomCfg;

import java.util.List;

public class SBase_GetRoomInfo extends BaseSendMsg {
	public long roomID;
	public String key;
	public int createSec;
	public PrizeType prizeType;
	public CEnum.RoomState state;
	public int setID;
	public long ownerID;
	public List<BaseRoom_Pos> posList;
	public Room_Dissolve dissolve;
	public RoomHXSDKChatInfo chatInfo;
	public long createID;
	public int createType = 0;
	public ArenaRoomCfg aRoomCfg;
}