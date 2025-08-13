package com.ddm.common.proto.c2s.cclass.sg;

import com.ddm.common.proto.c2s.cclass.BaseRoomCfgAbstract;
import com.ddm.common.proto.c2s.cclass.sg.SG_define.SG_GameType;

/*
 * 创建房间配置
 * */
public class SGRoom_Cfg extends BaseRoomCfgAbstract{
	public int 		endPoints = 0; 				//底分
    public int 		fanbeiguize = 0;  		//翻倍规则
    public int	 	isXianJiaTuiZhu = 0;		//闲家推注
    public boolean 	isKeptOutAfterStartGame = false;//游戏开始后禁止进入
    public int 		score = 0;					//上庄分数
    public int 		maxNum = 3;					//最大倍数
    public int  	sign = SG_GameType.SG_MPQZ.value();			//牛牛类型
}
