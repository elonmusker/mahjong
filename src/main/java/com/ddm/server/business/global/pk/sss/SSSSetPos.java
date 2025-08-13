package com.ddm.server.business.global.pk.sss;

import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_RecordPosInfo;
import com.ddm.common.proto.c2s.cclass.sss.entity.PlayerResult;
import com.ddm.common.proto.c2s.cclass.sss.newsss.PockerCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 十三水 每个位置信息
 * 
 * @author Huaxing
 *
 */
public class SSSSetPos {
	public int posID = 0; // 1-4号位置
	@SuppressWarnings("rawtypes")
	public SSSRoomPos roomPos = null;
	public SSSRoomSet set = null; // 父节点
	public List<PockerCard> privateCards = new ArrayList<>(); // 手牌


	@SuppressWarnings("rawtypes")
	public SSSSetPos(int posID, SSSRoomPos roomPos, SSSRoomSet set) {
		this.posID = posID;
		this.roomPos = roomPos;
		this.set = set;
	}

	/**
	 * 手牌排序
	 */
	private void sortCards() {
		Collections.sort(this.privateCards, new Comparator<PockerCard>() {
			@Override
			public int compare(PockerCard o1, PockerCard o2) {
				return o2.cardID - o1.cardID;
			}
		});
	}



	/**
	 * 初始化手牌
	 * 
	 * @param cards
	 */
	public void init(List<PockerCard> cards) {
		this.privateCards = new ArrayList<>(cards);
		for (PockerCard card : this.privateCards) {
			card.ownnerPos = posID;
		}
		this.sortCards();
		getKeyCard();
	}

	private void getKeyCard() {
		if (posID == 0) {
			List<String> keys = new ArrayList<String>();
			for (PockerCard pCard : this.privateCards) {
				keys.add(pCard.toString());
			}
			set.room.setPlayerCard(keys);
		}
	}




	@SuppressWarnings("unchecked")
	public void calcPosEnd() {
		PKRoom_RecordPosInfo cRecord = (PKRoom_RecordPosInfo) roomPos.getResults();
		if (null == cRecord) {
			cRecord = new PKRoom_RecordPosInfo();
		}
		cRecord.pid = (roomPos.pid);
		cRecord.pos = (roomPos.posID);
		for (PlayerResult pResult : set.sRankingResult.playerResults) {
			if (pResult.getPid() == roomPos.pid) {
				roomPos.point += pResult.getShui();// 更新本场积分
				cRecord.point = (roomPos.point);
				if (pResult.getShui() > 0) {
					cRecord.winCount = (cRecord.winCount + 1);
				} else if (pResult.getShui() < 0) {
					cRecord.loseCount = (cRecord.loseCount + 1);
				} else if (pResult.getShui() == 0) {
					cRecord.flatCount = (cRecord.flatCount + 1);
				}
			}
		}
		roomPos.setResults(cRecord);

	}





}
