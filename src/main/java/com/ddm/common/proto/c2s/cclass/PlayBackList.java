package com.ddm.common.proto.c2s.cclass;

import com.ddm.common.proto.c2s.cclass.PlayBackMsg;

import java.util.List;


public class PlayBackList{
	private List<PlayBackMsg> playbackList;

	public PlayBackList(List<PlayBackMsg> list) {
		super();
		this.playbackList = list;
	}
	public PlayBackList() {
		super();
	}

	public List<PlayBackMsg> getPlaybackList() {
		return playbackList;
	}

	public void setPlaybackList(List<PlayBackMsg> playbackList) {
		this.playbackList = playbackList;
	}
	
}
