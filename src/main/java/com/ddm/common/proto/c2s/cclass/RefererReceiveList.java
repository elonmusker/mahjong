package com.ddm.common.proto.c2s.cclass;

/**
 * 推广领取列表
 * @author Huaxing
 *
 */
public class RefererReceiveList {
	private long pid;		//用户ID
    private String name;	//名称
    private int icon;		//头像
    private int sumCount;	//总数
    private int completeCount;//已完成数量
    private int receive;	//领取状态
    
    
	public RefererReceiveList() {
		super();
	}
	
	
	public RefererReceiveList(long pid, String name, int icon, int sumCount,
			int completeCount, int receive) {
		super();
		this.pid = pid;
		this.name = name;
		this.icon = icon;
		this.sumCount = sumCount;
		this.completeCount = completeCount;
		this.receive = receive;
	}


	public long getPid() {
		return pid;
	}
	public void setPid(long pid) {
		this.pid = pid;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getIcon() {
		return icon;
	}
	public void setIcon(int icon) {
		this.icon = icon;
	}
	public int getSumCount() {
		return sumCount;
	}
	public void setSumCount(int sumCount) {
		this.sumCount = sumCount;
	}
	public int getCompleteCount() {
		return completeCount;
	}
	public void setCompleteCount(int completeCount) {
		this.completeCount = completeCount;
	}
	public int getReceive() {
		return receive;
	}
	public void setReceive(int receive) {
		this.receive = receive;
	}
    
    
    
}
