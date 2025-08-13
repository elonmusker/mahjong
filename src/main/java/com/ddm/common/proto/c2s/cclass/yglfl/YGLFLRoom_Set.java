package com.ddm.common.proto.c2s.cclass.yglfl;

import com.ddm.common.proto.c2s.cclass.yglfl.YGLFL_define.YGLFL_GameStatus;
import com.ddm.common.proto.c2s.iclass.yglfl.SYGLFL_OpCard;

import java.util.ArrayList;
import java.util.List;

/**
 * 余干六副里当前局游戏信息
 * @author zaf
 *
 */
public class YGLFLRoom_Set {
	public long roomID = 0; // 房间ID
	public int  setID = 0; // 游戏局ID
	public int  state = YGLFL_GameStatus.YGLFL_GAME_STATUS_COMPAER.value(); // 游戏状态
	public long startTime = 0;
	public int  opPos = -1;// 当前操作位
	public boolean isSetEnd = false;
	public List<YGLFLRoomSet_Pos> posInfo = new ArrayList<>(); // 一局玩家列表
	public ArrayList<Integer> opPosList = new ArrayList<>();		//出牌顺序
	public int   turnScore = 0;//当前轮分数
	public ArrayList<SYGLFL_OpCard> turnOpList = new ArrayList<>();
	public ArrayList<Integer> trumpPosList = new ArrayList<>();  //大小王的位置
}
