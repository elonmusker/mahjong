package com.ddm.common.proto.c2s.cclass.email;

/**
 * 邮件奖励
 * 
 * @author zaf
 *
 */
public class EMail_Reward {
	public int prizeType;// 奖励类型
	public int count;// 数量

	public int getPrizeType() {
		return prizeType;
	}

	public void setPrizeType(int prizeType) {
		this.prizeType = prizeType;
	}

	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}

}
