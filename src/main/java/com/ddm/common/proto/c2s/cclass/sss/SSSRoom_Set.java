package com.ddm.common.proto.c2s.cclass.sss;



import com.ddm.common.cenum.CEnum.SetState;

import java.util.ArrayList;
import java.util.List;

/**
 * 十三水 当前局游戏信息
 * @author Clark
 *
 */
public class SSSRoom_Set {
	
	public long roomID = 0; // 房间ID
	public int setID = 0; // 游戏局ID
	public SetState state = SetState.Init; // 游戏状态
	public long setStartTime = 0;
	public long setCurrentTime = 0;
	public String mapai = "";
	public long backerPos =0;
	public boolean isXiPai = false;
	public boolean isPlaying = false;
	public List<SSSRoomSet_Pos> posInfo = new ArrayList<SSSRoomSet_Pos>(); // 一局玩家列表
	public List<SSSRoomSet_End> posEndInfo = new ArrayList<>(); // 一局玩家列表
	public List<SSSSet_Pos> setPosList = new ArrayList<>();
	public SSSRoomSet_End setEnd = new SSSRoomSet_End();
	

	
}
