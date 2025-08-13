package com.ddm.common.proto.c2s.cclass.sss;

import com.ddm.common.proto.c2s.cclass.room.Room_Basic;
import com.ddm.common.proto.c2s.cclass.room.Room_Player;
import com.ddm.common.proto.c2s.cclass.room.Room_Pos;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Set;

import java.util.ArrayList;
import java.util.List;

/**
 * 十三水 房间全部信息
 * @author Clark
 *
 */
public class SSSRoom_AllInfo {
	
	public SSSRoom_Cfg cfg; // 房间配置
	public Room_Basic room; // 房间信息
	public List<Room_Player> allPlayers = new ArrayList<>(); // 房间内所有玩家
	public List<Room_Pos> allPoses = new ArrayList<>(); // 房间内所有位置信息
	public SSSRoom_Set curSet = new SSSRoom_Set(); // 当前牌局信息
}
