package com.ddm.common.proto.c2s.cclass.sss;

import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;

import java.util.ArrayList;
import java.util.List;

//每一局的详细信息
public class SSSRoom_RecordSet {
	public long roomID;
	public long keyID;
	public int endSec;
	public int setID;

	public List<ShortPlayer> players = new ArrayList<>(); // 玩家信息
	public List<Integer> point = new ArrayList<>(); // 累计积分 
	public List<Integer> setPoint = new ArrayList<>(); // 局获得积分 
	
}
