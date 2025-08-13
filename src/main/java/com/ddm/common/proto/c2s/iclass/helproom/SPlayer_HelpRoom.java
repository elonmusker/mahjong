package com.ddm.common.proto.c2s.iclass.helproom;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;

public class SPlayer_HelpRoom<T> extends BaseSendMsg {
	public long pid;
	public List<T> helpRoomList = null;
	public static <T>SPlayer_HelpRoom make(long pid,List<T> helpRoomList) {
		SPlayer_HelpRoom ret = new SPlayer_HelpRoom();
		ret.pid = pid;
		ret.helpRoomList = helpRoomList;
		return ret;

	}
}
