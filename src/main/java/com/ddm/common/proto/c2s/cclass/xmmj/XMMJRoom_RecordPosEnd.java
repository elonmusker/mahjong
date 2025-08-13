package com.ddm.common.proto.c2s.cclass.xmmj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;

import java.util.ArrayList;
import java.util.List;


public class XMMJRoom_RecordPosEnd{
	public long pid = 0; //玩家ID
	public HuType huType = HuType.NotHu; // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
	public int point = 0; // 本局积分变更
	public List<Integer> huCardList = new ArrayList<>(); //最终胡牌的列表
	public List<List<Integer>> publicCardList = new ArrayList<>(); 
	public int huCard = 0;//最终胡的卡
}