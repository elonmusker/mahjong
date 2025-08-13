package com.ddm.common.proto.c2s.cclass.npgzmj;



import com.ddm.common.cenum.mj.MJCEnum.HuType;

import java.util.ArrayList;
import java.util.List;

public class NPGZMJResults {
	private int posId = 0;
	private long pid = 0;
	private int point = 0; // 总积分
	private int huCnt = 0;//胡次数
	private int jinGangPoint = 0;
	private int gangPoint = 0;
	private int anGangPoint = 0;
	private List<HuType> huTypes = new ArrayList<HuType>() ;
	private int zhaMaPoint = 0;
	private int yaPoint = 0;
	
	public int getJinGangPoint() {
		return jinGangPoint;
	}
	public void setJinGangPoint(int jinGangPoint) {
		this.jinGangPoint += jinGangPoint;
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
	public int getGangPoint() {
		return gangPoint;
	}
	public void setGangPoint(int gangPoint) {
		this.gangPoint += gangPoint;
	}
	public List<HuType> getHuTypes() {
		return huTypes;
	}
	public void setHuTypes(List<HuType> huTypes) {
		this.huTypes = huTypes;
	}
	
	public void addHuTypes (HuType hType) {
		this.huTypes.add(hType);
	}
	public int getAnGangPoint() {
		return anGangPoint;
	}
	public void setAnGangPoint(int anGangPoint) {
		this.anGangPoint += anGangPoint;
	}
	public void setZhaMaPoint(int zhaMaPoint) {
		this.zhaMaPoint += zhaMaPoint;
	}
	public void setYaPoint(int yaPoint) {
		this.yaPoint += yaPoint;
	}
	
	
	
	
}
