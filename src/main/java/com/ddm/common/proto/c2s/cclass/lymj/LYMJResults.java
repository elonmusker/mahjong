package com.ddm.common.proto.c2s.cclass.lymj;



import com.ddm.common.cenum.mj.MJCEnum.HuType;

import java.util.ArrayList;
import java.util.List;

public class LYMJResults {
	
	
	
	
	private int posId = 0;
	private long pid = 0;
	
	private int point = 0; // 总积分
	private int huaGang = 0;//花杠
	private int gang = 0;//杠
	private int jieGangPoint = 0; 
	private int hua = 0;//花
	private int fenBing = 0;//分饼
	private int hu = 0;//胡
	private int huCnt = 0;//胡次数
	private List<HuType> huTypes = new ArrayList<HuType>() ;

	private int dianGangPoint = 0;
	
	
	
	
	public int getJieGangPoint() {
		return jieGangPoint;
	}
	public void setJieGangPoint(int jieGangPoint) {
		this.jieGangPoint = jieGangPoint;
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
	public int getHuaGang() {
		return huaGang;
	}
	public void setHuaGang(int huaGang) {
		this.huaGang = huaGang;
	}
	public int getGang() {
		return gang;
	}
	public void setGang(int gang) {
		this.gang = gang;
	}
	public int getHua() {
		return hua;
	}
	public void setHua(int hua) {
		this.hua = hua;
	}
	public int getFenBing() {
		return fenBing;
	}
	public void setFenBing(int fenBing) {
		this.fenBing = fenBing;
	}
	public int getHu() {
		return hu;
	}
	public void setHu(int hu) {
		this.hu = hu;
	}
	public int getHuCnt() {
		return huCnt;
	}
	public void setHuCnt(int huCnt) {
		this.huCnt = huCnt;
	}
	public int getDianGangPoint() {
		return dianGangPoint;
	}
	public void setDianGangPoint(int dianGangPoint) {
		this.dianGangPoint += dianGangPoint;
	}
	
	
	
}
