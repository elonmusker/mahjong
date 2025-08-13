package com.ddm.server.business.global.mjbase;

import com.ddm.server.business.player.Robot.*;
import com.ddm.server.business.player.Robot.TileRank.NumberRank;
import com.ddm.server.business.player.Robot.TileRank.ZiRank;

import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class MJSetPosRobot {
	private MJSetPos mSetPos;
	private NormalWinType winType = NormalWinType.get();
	private PlayerTiles selfInfo = new PlayerTiles();
	private Collection<Tile> candidates = Tile.all();

	
	public MJSetPosRobot (MJSetPos mSetPos) {
		this.mSetPos = mSetPos;
	}
	
	
	/**
	 * 检查暗杠
	 * @return
	 */
	public int getAnGangCid () {
		int cardId = 0;
		int cardType = 0;
		//检查所有重复类型的牌，并且分组
		Map<Integer, Long> anGangMap = mSetPos.allCards().stream().collect(
				Collectors.groupingBy(p -> p.getType(), Collectors.counting()));
		if (null == anGangMap)
			return cardType;
		//遍历出所有所有出现重复类型的牌，并且找出重复数量为 4 的。
		Iterator<Entry<Integer, Long>> entries = anGangMap.entrySet().iterator();   
		while (entries.hasNext()) {  
		    Entry<Integer, Long> entry = entries.next();  
		    //找到重复数量为4的牌，获取牌型
		    if (entry.getValue() == 4) {
		    	cardType = entry.getKey();
		    	break;
		    }
		} 
		
		//如果牌型为 == 0 
		if (cardType == 0)
			return cardType;
		//通过牌型来遍历所有的牌，找到相同的牌型，返回牌值。
		for (MJCard mjCard: mSetPos.allCards()) {
			if (mjCard.type == cardType) {
				cardId = mjCard.cardID;
				break;
			}
		}
		return cardId;
	}
	
	/**
	 * 检查吃
	 * @return
	 */
	public int getChiCid () {
		int cardId = 0;
		int idx = 0;
		//检查吃列表中是否有值
		int size = mSetPos.getChiList().size();
		if (size <= 0)
			return cardId;
		Random random = new Random();
		//随机选一组。
		int rint = random.nextInt(size);
		//检查下标值，是否正确
		if (rint >= size || rint <= -1)
			return cardId;
		List<Integer> chiList =  mSetPos.getChiList().get(rint);
		//检查组中是否有值
		if (chiList.size() <= 0)
			return cardId;
		//返回第一张牌
		cardId = chiList.get(idx);		
		return cardId;
	}
	
	
	public int getAutoCard() {
		this.selfInfo.getAliveTiles().clear();
		List<MJCard> allCards = mSetPos.allCards();
		for (MJCard mCard : allCards) {
			if (!mSetPos.jinTypes().contains(mCard.type)) {
				addcard(mCard);
			} 
		}
		int tmp = 0;
		List<Tile> lst = winType.getDiscardCandidates(selfInfo.getAliveTiles(),candidates);		
		if (lst.size() <= 0) {
			if (mSetPos.sizePrivateCard() > 0) {
				MJCard mCard = mSetPos.getPCard(mSetPos.sizePrivateCard() - 1);
				if (null != mCard) {
					tmp = mCard.cardID;
				}
			}
		} else {
			tmp = lst.get(0).cardId();
		}
		// 白板处理
		if (mSetPos.jinTypes().contains(tmp / 100)) {
			int index = tmp % 10;
			tmp = 4700 + index;
		}
		return tmp;
	}
	
	
	private void addcard(MJCard mj) {
		int type = mj.cardID / 1000;
		int no = mj.type % 10;
		int index = mj.cardID % 10;
		// 白板处理
		if (mSetPos.getMJSetCard().getJin().type != 60) {
			if (47 == mj.type) {
				type = mSetPos.getMJSetCard().getJin().cardID / 1000;
				no = mSetPos.getMJSetCard().getJin().type % 10;
			}
		}
		

		if (type <= 3) {	
			selfInfo.getAliveTiles().add(
					Tile.of(TileType.of(TileSuit.ofNumber2(type),
							NumberRank.ofNumber(no)), index - 1));
		} else if (type > 3) {
			selfInfo.getAliveTiles().add(
					Tile.of(TileType.of(TileSuit.ofNumber2(type),
							ZiRank.ofNumber(no)), index - 1));
		}
	}
	
	

	
	

}
