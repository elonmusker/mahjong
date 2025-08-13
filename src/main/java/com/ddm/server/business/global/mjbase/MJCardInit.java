package com.ddm.server.business.global.mjbase;

import java.util.ArrayList;
import java.util.List;

public class MJCardInit {
	private List<Integer> allCardInts = new ArrayList<Integer>();
	private int totalJin = 0;
	private List<Integer> jins = new ArrayList<Integer>();
	public MJCardInit(List<Integer> allCardInts, int totalJin) {
		super();
		this.allCardInts = allCardInts;
		this.totalJin = totalJin;
	}
	
	
	
	
	public MJCardInit(List<Integer> allCardInts, List<Integer> jins) {
		super();
		this.allCardInts = allCardInts;
		this.jins = jins;
	}




	public MJCardInit() {
		
	}
	
	public List<Integer> getAllCardInts() {
		return allCardInts;
	}

	public void setAllCardInts(List<Integer> allCardInts) {
		this.allCardInts = allCardInts;
	}
		
	public int getTotalJin() {
		return totalJin;
	}
	public void setTotalJin(int totalJin) {
		this.totalJin = totalJin;
	}
	
	
	
	public List<Integer> getJins() {
		return jins;
	}

	public void addCardInts (int type) {
		if (type <= 0)
			return;
		this.allCardInts.add(type);
	}

	
	public void addJins(int type) {
		if (type <= 0)
			return;
		if (this.jins.add(type)) {
			this.totalJin++;
		}
	}
	
	public int sizeCardInts() {
		return this.allCardInts.size();
	}
	
	public int sizeJins () {
		return this.jins.size();
	}
	
}
