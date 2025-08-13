package com.ddm.common.proto.c2s.cclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class RedBagInfo extends BaseSendMsg {
	private int totalAmount;// 付款现金(单位分)
	private String wishing;// 红包祝福语
	private String actName;// 活动名称
	private String remark = "";// 备注
	private String wxUnionid;// 用户unionid
	private String sendName;// 商户名称
	private String signId;// 标识ID
	private String mchBillno;// 生成订单号

	public int getTotalAmount() {
		return totalAmount;
	}

	public RedBagInfo() {
		super();
	}

	public RedBagInfo(int totalAmount, String wishing, String actName, String remark, String wxUnionid, String sendName, String signId) {
		super();
		this.totalAmount = totalAmount;
		this.wishing = wishing;
		this.actName = actName;
		this.remark = remark;
		this.wxUnionid = wxUnionid;
		this.sendName = sendName;
		this.signId = signId;
	}

	public void setTotalAmount(int totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getWishing() {
		return wishing;
	}

	public void setWishing(String wishing) {
		this.wishing = wishing;
	}

	public String getActName() {
		return actName;
	}

	public void setActName(String actName) {
		this.actName = actName;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getWxUnionid() {
		return wxUnionid;
	}

	public void setWxUnionid(String wxUnionid) {
		this.wxUnionid = wxUnionid;
	}

	public String getSendName() {
		return sendName;
	}

	public void setSendName(String sendName) {
		this.sendName = sendName;
	}

	public String getSignId() {
		return signId;
	}

	public void setSignId(String signId) {
		this.signId = signId;
	}

	public String getMchBillno() {
		return mchBillno;
	}

	public void setMchBillno(String mchBillno) {
		this.mchBillno = mchBillno;
	}

}
