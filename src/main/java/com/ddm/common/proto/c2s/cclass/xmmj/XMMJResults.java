package com.ddm.common.proto.c2s.cclass.xmmj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;

import java.util.ArrayList;
import java.util.List;

public class XMMJResults {
	
	
	
	
	private int posId = 0;
	private long pid = 0;
	
	private int point = 0; // 总积分

	private int huCnt = 0;//胡次数
	private int huaPoint = 0;
	private int jinPoint = 0;
	private int kePoint = 0;
	private int pengPoint = 0;
	private int gangPoint = 0;
	private int anGangPoint = 0;
	private List<HuType> huTypes = new ArrayList<HuType>() ;
	
	 
	public void addHuTypes(HuType hType) {
		this.huTypes.add(hType);
	}
	
	public int getHuaPoint() {
		return huaPoint;
	}
	public void setHuaPoint(int huaPoint) {
		this.huaPoint = huaPoint;
	}
	public int getJinPoint() {
		return jinPoint;
	}
	public void setJinPoint(int jinPoint) {
		this.jinPoint = jinPoint;
	}
	public int getKePoint() {
		return kePoint;
	}
	public void setKePoint(int kePoint) {
		this.kePoint = kePoint;
	}
	public int getPengPoint() {
		return pengPoint;
	}
	public void setPengPoint(int pengPoint) {
		this.pengPoint = pengPoint;
	}
	public int getGangPoint() {
		return gangPoint;
	}
	public void setGangPoint(int gangPoint) {
		this.gangPoint = gangPoint;
	}
	public int getAnGangPoint() {
		return anGangPoint;
	}
	public void setAnGangPoint(int anGangPoint) {
		this.anGangPoint = anGangPoint;
	}
	public List<HuType> getHuTypes() {
		return huTypes;
	}
	public void setHuTypes(List<HuType> huTypes) {
		this.huTypes = huTypes;
	}
	public int getPosId() {
		return posId;
	}
	public void setPosId(int posId) {
		this.posId = posId;
	}
	
	
	public long getPid() {
		return pid;
	}
	public void setPid(long pid) {
		this.pid = pid;
	}
	public int getPoint() {
		return point;
	}
	public void setPoint(int point) {
		this.point = point;
	}

	public int getHuCnt() {
		return huCnt;
	}
	public void setHuCnt(int huCnt) {
		this.huCnt = huCnt;
	}
	
	
	
}
