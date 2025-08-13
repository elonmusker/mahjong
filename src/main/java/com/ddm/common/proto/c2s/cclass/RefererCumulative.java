package com.ddm.common.proto.c2s.cclass;

/**
 * 推广累计
 * @author Huaxing
 *
 */
public class RefererCumulative {
    private int receiveType;	//领取类型(1,2)
    private int receiveCardNum;	//领取卡数
    
  
	public RefererCumulative() {
		super();
	}
	public RefererCumulative(int receiveType, int receiveCardNum) {
		super();
		this.receiveType = receiveType;
		this.receiveCardNum = receiveCardNum;
	}
	public int getReceiveType() {
		return receiveType;
	}
	public void setReceiveType(int receiveType) {
		this.receiveType = receiveType;
	}
	public int getReceiveCardNum() {
		return receiveCardNum;
	}
	public void setReceiveCardNum(int receiveCardNum) {
		this.receiveCardNum = receiveCardNum;
	}
    
    
}