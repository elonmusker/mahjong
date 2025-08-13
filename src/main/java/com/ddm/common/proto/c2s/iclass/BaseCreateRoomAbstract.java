package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.cenum.PaymentRoomCardType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;

/**
 * 房间创建时初始配置
 * @author zaf
 *
 */
public class BaseCreateRoomAbstract extends BaseSendMsg{
	public int setCount = 1;				//局数
	public int playerNum = 4;//玩家人数
	public int paymentRoomCardType = PaymentRoomCardType.PaymentRoomCardType_HomeOwerPay.value();//是否平分房卡
	public int wanfa = 0;//玩法
	public ArrayList<Integer> kexuanwanfa = new ArrayList<Integer>();
	public boolean isContinue = false;
	public long clubID = 0;//俱乐部ID
	public long gameIndex = 0;//俱乐部一键创建房间设置 0 创建俱乐部房间  1：设置一键卡房设置 2：改变房间设置 Club_SetStatus
	public int createType = 1;//创建房间类型
}
