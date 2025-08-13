package com.ddm.common.proto.c2s.iclass.sss;



import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Set;
import com.ddm.common.proto.c2s.cclass.sss.entity.PlayerResult;
import com.ddm.common.proto.c2s.iclass.SBase_GetRoomInfo;

import java.util.ArrayList;
import java.util.List;

public class SSSS_GetRoomInfo extends SBase_GetRoomInfo {

	public long zjid;
	public SSSRoom_Cfg cfg;
	public SSSRoom_Set set;
	public List<List<PlayerResult>> playerResult;
	public List<CSSS_Ranked> rankeds;
	public String mapai;
	public int beishu;
	public List<Integer> huase = new ArrayList<Integer>();


	public static SSSS_GetRoomInfo make(long roomID, String key, int createSec, PrizeType prizeType, RoomState state, int setID, long ownerID, SSSRoom_Cfg cfg, SSSRoom_Set set, List<BaseRoom_Pos> posList, Room_Dissolve dissolve, List<List<PlayerResult>> playerResult, List<CSSS_Ranked> rankeds, String mapai, long zjid, int beishu, List<Integer> huase) {
		SSSS_GetRoomInfo ret = new SSSS_GetRoomInfo();
		ret.roomID = roomID;
		ret.key = key;
		ret.createSec = createSec;
		ret.prizeType = prizeType;
		ret.state = state;
		ret.setID = setID;
		ret.ownerID = ownerID;
		ret.zjid = zjid;
		ret.cfg = cfg;
		ret.set = set;
		ret.posList = posList;
		ret.dissolve = dissolve;
		ret.playerResult = playerResult;
		ret.rankeds = rankeds;
		ret.mapai = mapai;
		ret.beishu = beishu;
		ret.huase = huase;
		return ret;

	}
}