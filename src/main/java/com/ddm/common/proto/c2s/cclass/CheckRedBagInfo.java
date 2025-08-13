package com.ddm.common.proto.c2s.cclass;

import com.ddm.common.proto.c2s.cclass.RedBagResultInfo;

import java.util.ArrayList;

public class CheckRedBagInfo {
	private String wxUnionid;// 微信ID
	private ArrayList<RedBagResultInfo> redBagInfoList;// 红包内容

	public String getWxUnionid() {
		return wxUnionid;
	}

	public void setWxUnionid(String wxUnionid) {
		this.wxUnionid = wxUnionid;
	}

	public ArrayList<RedBagResultInfo> getRedBagInfoList() {
		return redBagInfoList;
	}

	public void setRedBagInfoList(ArrayList<RedBagResultInfo> redBagInfoList) {
		this.redBagInfoList = redBagInfoList;
	}

}
