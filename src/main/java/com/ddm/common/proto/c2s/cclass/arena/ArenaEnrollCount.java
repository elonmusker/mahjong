package com.ddm.common.proto.c2s.cclass.arena;

public class ArenaEnrollCount {
	private int count = 0;
	private int enrollTime = 0;

	public ArenaEnrollCount() {
		super();
	}

	public ArenaEnrollCount(int count, int enrollTime) {
		super();
		this.count = count;
		this.enrollTime = enrollTime;
	}

	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}

	public int getEnrollTime() {
		return enrollTime;
	}

	public void setEnrollTime(int enrollTime) {
		this.enrollTime = enrollTime;
	}

}
