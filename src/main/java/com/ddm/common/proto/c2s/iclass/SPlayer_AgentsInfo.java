package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.AgentsInfo;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SPlayer_AgentsInfo extends BaseSendMsg {
	public AgentsInfo agentsInfo = null;
    public static SPlayer_AgentsInfo make(AgentsInfo agentsInfo) {
    	SPlayer_AgentsInfo ret = new SPlayer_AgentsInfo();
    	ret.agentsInfo = agentsInfo;
        return ret;
    }
}