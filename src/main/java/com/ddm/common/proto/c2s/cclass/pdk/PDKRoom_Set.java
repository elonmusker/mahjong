package com.ddm.common.proto.c2s.cclass.pdk;

import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoomSet_Pos;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_CARD_TYPE;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_GameStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * 跑得快 当前局游戏信息
 * @author zaf
 *
 */
public class PDKRoom_Set {

	public long roomID = 0; // 房间ID
	public int  setID = 0; // 游戏局ID
	public int  state = PDK_GameStatus.PDK_GAME_STATUS_SENDCARD.value(); // 游戏状态
	public long startTime = 0;
	public int  opPos = -1;// 当前操作位
	public byte razz = -1;//赖子
	public byte firstOpCard = -1;//首出的牌
	public int 	firstOpPos = -1;//首出牌的位置
	public int  opType = PDK_CARD_TYPE.PDK_CARD_TYPE_NOMARL.value();//最后出牌的类型
	public int  lastOpPos = -1;//最后出牌的位置
	public List<Byte> cardList = new ArrayList<>();//最后打的牌
	public boolean isFirstOp = true;//是否是首出
	public boolean isSetEnd = false;
	public List<Integer> 	roomDoubleList;//房间倍数
	public Victory  robCloseVic ;		//关门位置
	public Victory  reverseRobCloseVic ;	//反关门位置
	public List<PDKRoomSet_Pos> posInfo = new ArrayList<>(); // 一局玩家列表
}
