package com.ddm.common.proto.c2s.cclass.zypk;

import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.Op_KanPai;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.ZYPK_AnNiu;

import java.util.ArrayList;

public class ZYPK_Backups {
	private int posID = 0; // 0-3->1-4号位置
	private long pid = 0;// 玩家ID
	private ArrayList<Byte> privateCards = new ArrayList<>(); // 私有牌
	private ArrayList<Byte> outCards = new ArrayList<Byte>(); // 打出牌
	private ArrayList<Byte> mingBuCards = new ArrayList<Byte>(); //明牌补牌
	private int beiShu = 0;	 //加倍
	private int yaZhu = 0;	 //加注
	private Op_KanPai oPpai = Op_KanPai.Kan;
	private boolean isQiPai = false;//是否弃牌
	private ArrayList<Integer> kanPaiList = new ArrayList<Integer>();
	private ZYPK_AnNiu anNiu = ZYPK_AnNiu.Not;
	private Byte cardByte;
	private int addBet = 0;
	private int comporePos = -1;
    private ArrayList<ArrayList<Byte>> liPais = new ArrayList<ArrayList<Byte>>(); //理牌列表

	
	public int getPosID() {
		return posID;
	}
	public void setPosID(int posID) {
		this.posID = posID;
	}
	public long getPid() {
		return pid;
	}
	public void setPid(long pid) {
		this.pid = pid;
	}
	public ArrayList<Byte> getPrivateCards() {
		return privateCards;
	}
	public void setPrivateCards(ArrayList<Byte> privateCards) {
		if (null == privateCards)
			return;
		this.privateCards = (ArrayList<Byte>) privateCards.clone();
	}
	public ArrayList<Byte> getOutCards() {
		return outCards;
	}
	public void setOutCards(ArrayList<Byte> outCards) {
		if (null == outCards)
			return;
		this.outCards = (ArrayList<Byte>) outCards.clone();
	}
	public ArrayList<Byte> getMingBuCards() {
		return mingBuCards;
	}
	public void setMingBuCards(ArrayList<Byte> mingBuCards) {
		if (null == mingBuCards)
			return;
		this.mingBuCards = (ArrayList<Byte>) mingBuCards.clone();
	}
	public int getBeiShu() {
		return beiShu;
	}
	public void setBeiShu(int beiShu) {
		this.beiShu = beiShu;
	}
	public int getYaZhu() {
		return yaZhu;
	}
	public void setYaZhu(int yaZhu) {
		this.yaZhu = yaZhu;
	}
	public Op_KanPai getoPpai() {
		return oPpai;
	}
	public void setoPpai(Op_KanPai oPpai) {
		this.oPpai = oPpai;
	}
	public boolean isQiPai() {
		return isQiPai;
	}
	public void setQiPai(boolean isQiPai) {
		this.isQiPai = isQiPai;
	}
	public ArrayList<Integer> getKanPaiList() {
		return kanPaiList;
	}
	public void setKanPaiList(ArrayList<Integer> kanPaiList) {
		if (null == kanPaiList)
			return;
		this.kanPaiList = (ArrayList<Integer>) kanPaiList.clone();
	}
	public ZYPK_AnNiu getAnNiu() {
		return anNiu;
	}
	public void setAnNiu(ZYPK_AnNiu anNiu) {
		this.anNiu = anNiu;
	}
	
	
	
	public int getComporePos() {
		return comporePos;
	}
	public void setComporePos(int comporePos) {
		this.comporePos = comporePos;
	}

	public int getAddBet() {
		return addBet;
	}
	public void setAddBet(int addBet,int yaChou) {
		switch (this.anNiu) {
		case GenZhu:
			this.addBet = yaChou;
			break;
		case YaZhu:
		case JiaBei:
			this.addBet = addBet;
			break;
		default:
			break;
		}
		
		
	}
	/**
	 * 获取牌
	 * @return
	 */
	public Byte getCardBype() {
		if (ZYPK_AnNiu.BuPai.equals(this.anNiu) || ZYPK_AnNiu.BuMingPai.equals(this.anNiu)) {
			return this.cardByte;
		}
		return null;
	}
	
	/**
	 * 添加牌
	 * @param cardByte
	 */
	public void addCardBype (Byte cardByte) {
		if (ZYPK_AnNiu.BuPai.equals(this.anNiu) || ZYPK_AnNiu.BuMingPai.equals(this.anNiu)) {
			this.cardByte = cardByte;
		}
	}
	public ArrayList<ArrayList<Byte>> getLiPais() {
		return liPais;
	}
	public void setLiPais(ArrayList<ArrayList<Byte>> liPais) {
		if (null == liPais)
			return;
		this.liPais = (ArrayList<ArrayList<Byte>>) liPais.clone();
	}
	
	
}
