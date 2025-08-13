package com.ddm.common.proto.c2s.cclass.hzmj;



import com.ddm.common.cenum.mj.MJCEnum.HuType;

import java.util.ArrayList;
import java.util.List;

public class HZMJResults {
	private int posId = 0;
	private long pid = 0;
	private int point = 0; // 总积分
	private int huCnt = 0;//胡次数
	private int anGangPoint = 0;
	private int gangPoint = 0;
	private int jieGangPoint = 0;
	private int zhongMa = 0;

	private List<HuType> huTypes = new ArrayList<HuType>() ;
	
	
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

	public List<HuType> getHuTypes() {
		return huTypes;
	}
	public void setHuTypes(List<HuType> huTypes) {
		this.huTypes = huTypes;
	}
	
	public void addHuTypes (HuType hType) {
		this.huTypes.add(hType);
	}

	public void setAnGangPoint(int anGangPoint) {
		this.anGangPoint =+anGangPoint;
	}

	public void setGangPoint(int gangPoint) {
		this.gangPoint += gangPoint;
	}

	public void setJieGangPoint(int jieGangPoint) {
		this.jieGangPoint += jieGangPoint;
	}

	public void setZhongMa(int zhongMa) {
		this.zhongMa += zhongMa;
	}

	
	
	
}
