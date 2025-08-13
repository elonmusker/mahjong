package com.ddm.common.proto.c2s.cclass.sss;

import java.util.ArrayList;
import java.util.List;

//收藏的局数据
public class SSSRoom_CollectSet {
	public long roomID;
	public long keyID;
	public int setID;

	public List<SSSRoom_RecordSetPlayer> players = new ArrayList<>(); //set玩家数据 
}
