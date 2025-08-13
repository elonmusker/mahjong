package com.ddm.common.proto.c2s.cclass.zypk;

import java.util.ArrayList;

/**
 * 自由扑克 配置
 * @author Clark
 *
 */
// 一局中各位置的信息
public class ZYPKSet_Pos{
	public int posID = -1;
	public ArrayList<Byte> privateCards = new ArrayList<>(); // 私有牌
	public ArrayList<Byte> outCards = new ArrayList<Byte>(); // 打出牌

}	
