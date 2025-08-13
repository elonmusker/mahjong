package com.ddm.common.proto.c2s.iclass.helproom;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.helproom.HelpRoomItem;

public class SHelpRoom_Item extends BaseSendMsg {
	public HelpRoomItem helpRoomItem = null;
	public static SHelpRoom_Item make(HelpRoomItem helpRoomItem) {
		SHelpRoom_Item ret = new SHelpRoom_Item();
		ret.helpRoomItem = helpRoomItem;
		return ret;

	}
}
