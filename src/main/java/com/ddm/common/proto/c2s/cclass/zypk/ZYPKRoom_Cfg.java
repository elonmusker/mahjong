package com.ddm.common.proto.c2s.cclass.zypk;

import com.ddm.common.proto.c2s.cclass.BaseRoomCfgAbstract;

import java.util.ArrayList;
import java.util.List;

/*
 * 创建房间配置
 * */
public class ZYPKRoom_Cfg extends BaseRoomCfgAbstract {
	public int chouMa = 0; // 筹码
	public ArrayList<Byte> chuPais = new ArrayList<Byte>();// 除牌
	public int liuPai = 0;// 留牌
	public int liPai = 0;// 理牌
	public List<Integer> anNius = new ArrayList<Integer>();// 通用按钮
	public int zhuangJia = 0;// 庄家
	public int xuanZhuang = 0;// 选庄
	public int kongPai = 0;// 控牌
	public int moShi = 0;// 模式
	public boolean isKeptOutAfterStartGame = false;
}
