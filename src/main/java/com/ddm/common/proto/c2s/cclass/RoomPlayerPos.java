package com.ddm.common.proto.c2s.cclass;

/**
 * 房间 玩家 位置
 * @author Huaxing
 *
 */
public class RoomPlayerPos {
	private long pid;
	private int pos;
    private String name;
    private String iconUrl;
	public long getPid() {
		return pid;
	}
	public void setPid(long pid) {
		this.pid = pid;
	}
	public int getPos() {
		return pos;
	}
	public void setPos(int pos) {
		this.pos = pos;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getIconUrl() {
		return iconUrl;
	}
	public void setIconUrl(String iconUrl) {
		this.iconUrl = iconUrl;
	}

    
    
    
}
