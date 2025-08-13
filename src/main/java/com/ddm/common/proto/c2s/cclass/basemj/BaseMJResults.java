package com.ddm.common.proto.c2s.cclass.basemj;



import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;

import java.util.ArrayList;
import java.util.List;

public class BaseMJResults {
	private int posId = 0;
	private long pid = 0;
	private int point = 0; // 总积分
	private int lianZhuangPoint = 0;
	private int dianPaoPoint = 0;// 点炮
	private int huCnt = 0;// 胡次数
	private List<HuType> huTypes = new ArrayList<>();
	private List<OpType> gangTypes = new ArrayList<>();
	private int feiBaoNum = 0;
	private int sbflNum = 0;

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

	public void addHuTypes(HuType hType) {
		this.huTypes.add(hType);
	}

	public void addLianZhuangPoint(int lianZhuangNum) {
		this.lianZhuangPoint += lianZhuangNum;
	}

	public void addDianPaoPoint(HuType hType) {
		if (HuType.DianPao.equals(hType)) {
			this.dianPaoPoint += 1;
		}
	}

	public List<OpType> getGangTypes() {
		return gangTypes;
	}

	public void addGangTypes(List<OpType> gangTypes) {
		this.gangTypes.addAll(gangTypes);
	}

	public int getFeiBaoNum() {
		return feiBaoNum;
	}

	public void setFeiBaoNum(int feiBaoNum) {
		this.feiBaoNum += feiBaoNum;
	}

	public int getSbflNum() {
		return sbflNum;
	}

	public void setSbflNum(int sbflNum) {
		this.sbflNum += sbflNum;
	}

	@Override
	public String toString() {
		return "BaseMJResults [posId=" + posId + ", pid=" + pid + ", point=" + point + ", lianZhuangPoint=" + lianZhuangPoint + ", dianPaoPoint=" + dianPaoPoint + ", huCnt=" + huCnt + ", huTypes=" + huTypes + "]";
	}

}
