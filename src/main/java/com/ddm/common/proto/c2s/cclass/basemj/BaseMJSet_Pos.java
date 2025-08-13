package com.ddm.common.proto.c2s.cclass.basemj;

import java.util.ArrayList;
import java.util.List;

/**
 * 红中麻将 配置
 * @author Clark
 *
 */
// 一局中各位置的信息
public class BaseMJSet_Pos{
	public int posID = -1;
	public int handCard = -1; // 没有手牌
	public List<Integer> shouCard = new ArrayList<>(); //手牌，如果不是自己，填0， 如果个数是3n+2,则独立显示手牌
	public List<Integer> outCard = new ArrayList<>(); //打出的牌，这里不过虑被人接收的
	public List<List<Integer>> publicCardList = new ArrayList<>(); // <type, fromPos, recieveCard, cardID1,card2,..>玩家亮出来的 吃1、碰2、暗杠3 明杠4  如果是暗杠 填0
	public List<Integer> huCard = new ArrayList<>(); // 可胡牌的 type 和 番数；私人独享
	public String publicCardStrs;//回放

}	
