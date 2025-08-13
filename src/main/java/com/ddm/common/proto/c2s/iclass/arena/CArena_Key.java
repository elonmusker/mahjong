package com.ddm.common.proto.c2s.iclass.arena;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 比赛场- 专属场Key
 * 
 * @author Administrator
 *
 */
public class CArena_Key extends BaseSendMsg {
	public long aid;
	public int exclusiveKey;

	public static CArena_Key make(long aid, int exclusiveKey) {
		CArena_Key ret = new CArena_Key();
		ret.aid = aid;
		ret.exclusiveKey = exclusiveKey;
		return ret;
	}
}
