package com.ddm.server.business.global.mjbase;

import com.ddm.server.business.global.lymj.entity.FenBingEntity;

import java.util.ArrayList;
import java.util.List;

public class FenBing {
	private boolean isFenBing = true;
	private int dPosCard = 0;
	private int fenBinNum = 0;
	private int fenBinContinuity = 0; 
	private List<FenBingEntity> fenBins = new ArrayList<FenBingEntity>();
	public boolean isFenBing() {
		return isFenBing;
	}
	public void setFenBing(boolean isFenBing) {
		this.isFenBing = isFenBing;
	}
	public int getdPosCard() {
		return dPosCard;
	}
	public void setdPosCard(int dPosCard) {
		this.dPosCard = dPosCard;
	}
	public int getFenBinNum() {
		return fenBinNum;
	}
	public void setFenBinNum(int fenBinNum) {
		this.fenBinNum = fenBinNum;
	}
	public int getFenBinContinuity() {
		return fenBinContinuity;
	}
	public void setFenBinContinuity(int fenBinContinuity) {
		this.fenBinContinuity = fenBinContinuity;
	}
	public List<FenBingEntity> getFenBins() {
		return fenBins;
	}
	public void setFenBins(List<FenBingEntity> fenBins) {
		this.fenBins = fenBins;
	}
	
	public void addFenBin (FenBingEntity fBingEntity) {
		this.fenBins.add(fBingEntity);
	}
	
	
}
