package com.ddm.common.proto.c2s.iclass.zypk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKSet_Pos;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.Op_Player;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.ZYPK_AnNiu;

import java.util.ArrayList;

public class SZYPK_PosOpCard<T> extends BaseSendMsg {

	public long roomID;
	public int pos;
	public Op_Player opType;
	public ZYPKSet_Pos set_Pos = null;

	public ZYPK_AnNiu onAnNiu = ZYPK_AnNiu.Not;
	public int number = -1;
	public int comporePos = -1;// 比较位置
	public ArrayList<Byte> comporeCardList = new ArrayList<Byte>();
	public ArrayList<ArrayList<Byte>> liPais = null;
	public int cardSize = 0;

	/**
	 * 主体结构
	 * 
	 * @param roomID
	 * @param pos
	 * @param opType
	 * @param onAnNiu
	 * @return
	 */
	public static <T> SZYPK_PosOpCard BaseMake(long roomID, int pos, int cardSize, Op_Player opType, ZYPK_AnNiu onAnNiu) {
		SZYPK_PosOpCard ret = new SZYPK_PosOpCard();
		ret.roomID = roomID;
		ret.pos = pos;
		ret.opType = opType;
		ret.onAnNiu = onAnNiu;
		ret.cardSize = cardSize;
		return ret;
	}

}
