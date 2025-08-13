package com.ddm.common.proto.c2s.cclass.arena;

/**
 * 代理、俱乐部等级信息
 * 
 * @author Administrator
 *
 */
public class LeveLInfo {
	private int level;// 等级
	private int levelId;// 等级ID

	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}

	public int getLevelId() {
		return levelId;
	}

	public void setLevelId(int levelId) {
		this.levelId = levelId;
	}

}
