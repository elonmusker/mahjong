package com.ddm.common.proto.c2s.cclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseRoomCfgAbstract;

/**
 * 十三水开房 配置
 *
 * @author Clark
 *
 */
public class SSSRoom_Cfg extends BaseRoomCfgAbstract{
	public int sign = 1;
	public int zhuangjiaguize = -1;
	public int difen = 0;
	public int daqiang = 0;
    public boolean 	isKeptOutAfterStartGame = false;//游戏开始后禁止进入

}
