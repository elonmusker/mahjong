package com.ddm.common.proto.c2s.cclass;


public class LuckDraw {
	private long id = 0L;
	private String prizeName;
	private int prizeType;
	private int rewardNum;
	private int luckDrawTime;
	private String pName;
	private int state = 1;
	public LuckDraw() {
		super();
	}



	

	public LuckDraw(String prizeName, int luckDrawTime, String pName) {
		super();
		this.prizeName = prizeName;
		this.luckDrawTime = luckDrawTime;
		this.pName = pName;
	}





	public LuckDraw(long id,String prizeName, int prizeType, int rewardNum) {
		super();
		this.id = id;
		this.prizeName = prizeName;
		this.prizeType = prizeType;
		this.rewardNum = rewardNum;
	}





	public LuckDraw(long id,String prizeName, int luckDrawTime) {
		super();
		this.id = id;
		this.prizeName = prizeName;
		this.luckDrawTime = luckDrawTime;
	}





	public LuckDraw(String prizeName, int prizeType, int rewardNum,
			int luckDrawTime) {
		super();
		this.prizeName = prizeName;
		this.prizeType = prizeType;
		this.rewardNum = rewardNum;
		this.luckDrawTime = luckDrawTime;
	}




	public long getId() {
		return id;
	}





	public void setId(long id) {
		this.id = id;
	}





	public int getPrizeType() {
		return prizeType;
	}
	public void setPrizeType(int prizeType) {
		this.prizeType = prizeType;
	}
	public int getRewardNum() {
		return rewardNum;
	}
	public void setRewardNum(int rewardNum) {
		this.rewardNum = rewardNum;
	}


	public int getLuckDrawTime() {
		return luckDrawTime;
	}


	public void setLuckDrawTime(int luckDrawTime) {
		this.luckDrawTime = luckDrawTime;
	}


	public String getPrizeName() {
		return prizeName;
	}


	public void setPrizeName(String prizeName) {
		this.prizeName = prizeName;
	}





	public String getpName() {
		return pName;
	}





	public void setpName(String pName) {
		this.pName = pName;
	}





	public int getState() {
		return state;
	}





	public void setState(int state) {
		this.state = state;
	}


	

	
}
