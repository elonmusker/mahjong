package com.ddm.common.proto.c2s.cclass.sg;

import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.sg.SGRoomSet_Pos;
import com.ddm.common.proto.c2s.cclass.sg.SG_define.SG_GameStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * 牛牛 当前局游戏信息
 * @author zaf
 *
 */
public class SGRoom_Set {

	public long roomID = 0; // 房间ID
	public int  setID = 0; // 游戏局ID
	public int  state = SG_GameStatus.SG_GAME_STATUS_HOG.value(); // 游戏状态
	public long startTime = 0;
	public int  backerPos;// 当前庄家
	public boolean isRandBackerPos;//是否随机庄家
	public int  maxBet;//可以推注时最大分数

	public List<SGRoomSet_Pos> posInfo = new ArrayList<>(); // 一局玩家列表

	public List<Victory> callbackerList = new ArrayList<Victory>();		//是否抢过庄
}
