package com.ddm.common.proto.c2s.cclass.nn;

import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.nn.NN_define.NN_GameStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * 牛牛 当前局游戏信息
 * @author zaf
 *
 */
public class NNRoom_Set {

	public long roomID = 0; // 房间ID
	public int  setID = 0; // 游戏局ID
	public int  state = NN_GameStatus.NN_GAME_STATUS_HOG.value(); // 游戏状态
	public long startTime = 0;
	public int  backerPos;// 当前庄家
	public boolean isRandBackerPos;//是否随机庄家
	public int  sendCardNumber;
	public int  maxBet;//可以推注时最大分数

	public List<NNRoomSet_Pos> posInfo = new ArrayList<>(); // 一局玩家列表

	public List<Victory> callbackerList = new ArrayList<Victory>();		//是否抢过庄


//	public List<SSSRoomSet_End> posEndInfo = new ArrayList<>(); // 一局玩家列表
//	public List<NNSet_Pos> setPosList = new ArrayList<>();  //感觉重复
//	public SSSRoomSet_End setEnd = new SSSRoomSet_End();
}
