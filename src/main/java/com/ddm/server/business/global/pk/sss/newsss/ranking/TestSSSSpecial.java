package com.ddm.server.business.global.pk.sss.newsss.ranking;

import BaseCommon.CommLog;
import com.ddm.common.proto.c2s.cclass.sss.newsss.Constants;
import com.ddm.common.proto.c2s.cclass.sss.newsss.PockerCard;
import com.ddm.server.business.global.pk.sss.newsss.PlayerDun;
import com.ddm.server.business.global.pk.sss.newsss.Poker;
import com.ddm.server.business.global.pk.sss.utlis.SSSConfigMgr;

import java.util.ArrayList;
import java.util.List;

/**
 * 测试 十三水 特殊牌
 * @author Huaxing
 *
 */
public class TestSSSSpecial {
	
	public void SSSpecial () {
		SSSConfigMgr sssMgr = new SSSConfigMgr();
		
		for (Integer intr : sssMgr.getSpecialList()) {
			int count = 0;
			for (;;) {
				Poker poker = new Poker(sssMgr.getSetCount(), sssMgr.getHuase(), sssMgr.getGui(), false,0);
				for (int p = 0;p<sssMgr.getSetCount();p++) {
					List<PockerCard> ret = new ArrayList<PockerCard>();
					for (int j = 0; j < Constants.HAND_CARD_NUMBER; j++) {
						ret.add(poker.dispatch());
					}
					PlayerDun player = new PlayerDun();
					player.addData(ret);
					RankingResult pResult = TestRankingFacade.getInstance().resolve(player,intr);
					if (pResult != null) {
						count++;
						CommLog.info("Special：{},PockerCard：{},Count：{}",pResult.getRankingEnum(),pResult.getPockerCards().toString(),count);
					}
				}
				if (count >= 1000)
					break;
			}
		}
		
		

	}
	
	
	public static void main (String args[]) {
		TestSSSSpecial dd = new TestSSSSpecial();
		dd.SSSpecial();
	}
	
}
