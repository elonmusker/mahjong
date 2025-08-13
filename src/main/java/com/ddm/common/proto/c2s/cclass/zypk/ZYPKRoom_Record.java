package com.ddm.common.proto.c2s.cclass.zypk;

import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;

import java.util.ArrayList;
import java.util.List;

//房间战绩
public class ZYPKRoom_Record {
	
	public long roomID;//房间ID
	public int endSec;//房间结束的秒
	public int setCnt;//局数

	public List<ShortPlayer> players = new ArrayList<>(); // 玩家信息
	
	
	public List<ZYPKRoom_RecordPosInfo> recordPosInfosList = new ArrayList<>();//胜利次数
}
