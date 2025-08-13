package com.ddm.common.proto.c2s.cclass;

public class RedBagResultInfo {
	private String id;// 订单ID
	private boolean issucees;// 是否成功
	private String totalAmount;// 金钱


	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public boolean isIssucees() {
		return issucees;
	}

	public void setIssucees(boolean issucees) {
		this.issucees = issucees;
	}

	public String getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(String totalAmount) {
		this.totalAmount = totalAmount;
	}



}
