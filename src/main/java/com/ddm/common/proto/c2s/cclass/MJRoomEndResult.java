package com.ddm.common.proto.c2s.cclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJResults;

import java.util.List;

public class MJRoomEndResult extends BaseSendMsg {
	private long roomId;
	private String key;
	private int setId;
	private int endTime;
	private List<BaseMJResults> resultsList;
	public long getRoomId() {
		return roomId;
	}
	public void setRoomId(long roomId) {
		this.roomId = roomId;
	}
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public int getSetId() {
		return setId;
	}
	public void setSetId(int setId) {
		this.setId = setId;
	}
	public int getEndTime() {
		return endTime;
	}
	public void setEndTime(int endTime) {
		this.endTime = endTime;
	}
	public List<BaseMJResults> getResultsList() {
		return resultsList;
	}
	public void setResultsList(List<BaseMJResults> resultsList) {
		this.resultsList = resultsList;
	}

	
}
