package com.ddm.common.proto.c2s.cclass.club;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;

import java.util.List;

/*
 * 俱乐部房间信息
 * */
public class ClubRoomInfo {
	public long 		clubID;				//俱乐部ID
	public String 		clubName;			//俱乐部名称
	public long 		roomID;				//房间ID
	public long 		ownerID; 			//房主ID
	public String 		roomKey;			//房间key
	public GameType 	gameType;			//类型
	public Object 		roomCfg ;			//房间配置
	public boolean 		isClose;			//房间是否关闭
	public List<BaseRoom_Pos> posList;		//玩家信息
	public List<Long>	ministerPidList;	//管理玩家pid链表
	public int 			createTime;			//房间创建时间
	public int 			setID;				//局数
}
