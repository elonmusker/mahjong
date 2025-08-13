package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CGet_GameStatus extends BaseSendMsg{
	public static CGet_GameStatus make() {
		CGet_GameStatus ret = new CGet_GameStatus();
        return ret;
    }
}
