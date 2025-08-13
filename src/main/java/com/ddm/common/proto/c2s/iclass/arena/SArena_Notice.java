package com.ddm.common.proto.c2s.iclass.arena;

import com.ddm.common.cenum.ArenaEnum.EnrollEnum;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 比赛场通知
 * 
 * @author Huaxing
 *
 */
public class SArena_Notice extends BaseSendMsg {
	public EnrollEnum aTypeEnum;
	public long aid = 0;
	
	public static SArena_Notice make(EnrollEnum aTypeEnum,long aid) {
		SArena_Notice ret = new SArena_Notice();
		ret.aTypeEnum = aTypeEnum;
		ret.aid = aid;
		return ret;
	}
}
