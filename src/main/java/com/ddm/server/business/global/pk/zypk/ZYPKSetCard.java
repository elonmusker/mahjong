package com.ddm.server.business.global.pk.zypk;

import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker.PockerListType;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;
import com.ddm.common.server.common.utils.CommMath;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 自由扑克，设置牌
 * @author Huaxing
 *
 */
public class ZYPKSetCard {
	public final int SaiziCnt = 2; // 筛子数量
	public List<Integer> Saizi = new ArrayList<>(); // 筛子点数
	
	public ArrayList<Byte> leftCards = new ArrayList<Byte>(); // 扑克牌编号
	private Random random;	
	private ZYPKRoom<?> room;
	public ZYPKSetCard(ZYPKRoom<?> room){
		this.room = room;
		random = new Random();
	}
	
	/**
	 * 初始化扑克牌
	 */
	public void init() {
		// 获取扑克编号
		this.leftCards = BasePockerLogic.getRandomPockerList(1, 1, PockerListType.POCKERLISTTYPE_AEND);
		//除去不要的扑克
		for (Byte chuPai : room.getChuPais()) {
			BasePockerLogic.deleteSameCard(this.leftCards, chuPai, false);
		}	
		
	}
	
	
	
	
	/**
	 * 是否符合
	 * @return
	 */
	public boolean isSetCard() {
		//总扑克数量
		int leftCardCount = this.leftCards.size();
		//除去扑克数量
		int chuPaiCount = this.room.getChuPais().size();
		//扑克留牌数量
		int liuPaiCount = this.room.getLiuPaiNum();
		if (leftCardCount <= chuPaiCount + liuPaiCount) {
			//推送
			return false ;
		}
		return true;
	}
	
	
	public void addLeftCard(Byte cardByte) {
		if (null == cardByte)
			return;
		this.leftCards.add(cardByte);
	}
	
	/**
	 * 洗牌
	 */
	public void  onXiPai() {
		Collections.shuffle(this.leftCards);
	}
	
	/**
	 * 没有足够的牌
	 * @param privateCard
	 * @param publicCard
	 * @param playerNum
	 * @return
	 */
	public boolean isNotEnough (int privateCard,int publicCard,int playerNum) {
		int sizeCard = (privateCard * playerNum) + publicCard;
		int sizeLeftCard = this.leftCards.size();
		if (sizeLeftCard - sizeCard >= 0) {
			return true;
		}
		
		return true;
	}
	
	/**
	 * 发牌
	 * @param cnt
	 * @return
	 */
	public ArrayList<Byte> popList(int cnt){
		ArrayList<Byte> ret = new ArrayList<Byte>();
		if(this.leftCards.size() <= 0) return ret;
		for (int i = 0; i < cnt; i++) {
			if(this.leftCards.size() <= 0) return ret;
			Byte byte1 = this.leftCards.remove(random.nextInt(this.leftCards.size()));
			ret.add(byte1);
		}
		return ret;
	}
	
	/**
	 * 获取一张牌
	 * @return
	 */
	public Byte pop() {
		if (this.leftCards.size() <= room.getLiuPaiNum()) {
			return null;
		}
		Byte pkByte = this.leftCards.remove(random.nextInt(this.leftCards.size()));
		return pkByte;
	}
	
	
	/**
	 * 随机筛子
	 * @return
	 */
	public int randomSaizi(int playerNum) {
		int totalPoint = 0;
		for (int i = 0; i < this.SaiziCnt; i++) {
			int tmp = CommMath.randomInt(1, 6);
			this.Saizi.add(tmp);
			totalPoint += tmp;
		}
		return (totalPoint - 1) % playerNum;
	}
		
	/**
	 * 通过抢庄列表
	 * 随机获取庄家
	 * @param dPosList
	 * @param playerNum
	 * @return
	 */
	public int randomDPos(List<Integer> dPosList,int playerNum) {
		if (dPosList.size() <= 0) {
			return randomSaizi(playerNum);
		} else if (dPosList.size() == 1) {
			return dPosList.get(0);
		}
		return dPosList.remove(this.random.nextInt(dPosList.size()));
	}
	
	/**
	 * 获取剩余的扑克数量
	 * @return
	 */
	public int getPKCardSize() {
		return this.leftCards.size();
	}
	
}

