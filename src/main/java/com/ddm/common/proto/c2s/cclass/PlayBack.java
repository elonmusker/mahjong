package com.ddm.common.proto.c2s.cclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class PlayBack {
	private String name;
	private BaseSendMsg res;
	
	
	
	public PlayBack(String name, BaseSendMsg res) {
		super();
		this.name = name;
		this.res = res;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public BaseSendMsg getRes() {
		return res;
	}
	public void setRes(BaseSendMsg res) {
		this.res = res;
	}
	@Override
	public String toString() {
		return "PlayBack [name=" + name + ", res=" + res + "]";
	}

	
	
}
