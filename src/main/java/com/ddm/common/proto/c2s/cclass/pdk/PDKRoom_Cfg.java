package com.ddm.common.proto.c2s.cclass.pdk;

import com.ddm.common.proto.c2s.cclass.BaseRoomCfgAbstract;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_GameType;

/*
 * 创建房间配置
 * */
public class PDKRoom_Cfg extends BaseRoomCfgAbstract{
    public int 		cardNum = 2;				//手牌
    public int 		resultCalc = 0;				//分数结算
    public int  	sign = PDK_GameType.PDK_PDK.value();			//跑得快类型
    public int 		score = 0;					//上庄分数
    public int		maxAddDouble = 0;			//最大倍数上限

    public PDKRoom_Cfg(){
    	this.playerNum = 3;
    	this.kexuanwanfa.add(0);
//    	this.kexuanwanfa.add(9);
    	this.kexuanwanfa.add(11);
    	this.kexuanwanfa.add(15);
    	this.kexuanwanfa.add(18);
    }
}
