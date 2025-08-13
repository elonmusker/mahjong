package com.ddm.server.business.global.pk.sss.newsss.ranking;

import com.ddm.common.proto.c2s.cclass.sss.newsss.CardRankEnum;
import com.ddm.common.proto.c2s.cclass.sss.newsss.PockerCard;
import com.ddm.common.proto.c2s.cclass.sss.newsss.RankingEnum;
import com.ddm.server.business.global.pk.sss.newsss.PlayerDun;

import java.util.ArrayList;
import java.util.List;

/**
 * 解析玩家手中的牌是不是同花顺
 */
public class StraightFlushRankingImpl extends AbstractRanking {

	@Override
	protected RankingResult doResolve(PlayerDun player) {
		RankingResult result = null;
		List<PockerCard> cards = player.getCards();

		if (this.isSameSuit(cards)) {
			ArrayList<CardRankEnum> newcards = new ArrayList<CardRankEnum>();
			if (5 == cards.size()) {
				for (int i = 0; i < cards.size(); i++) {
					newcards.add(cards.get(i).getRank());
				}
				int guicnt = player.getGuiCount();

				if (guicnt == 2) {
					for (int i = 0; i < AbstractRanking.threeCarsTwo.size(); i++) {
						if (newcards.containsAll(AbstractRanking.threeCarsTwo.get(i))) {
							result = new RankingResult();
							result.setRankingEnum(RankingEnum.STRAIGHT_FLUSH);
							break;
						}
					}
				} else if (guicnt == 1) {
					for (int i = 0; i < AbstractRanking.fourCars.size(); i++) {
						if (newcards.containsAll(AbstractRanking.fourCars.get(i))) {
							result = new RankingResult();
							result.setRankingEnum(RankingEnum.STRAIGHT_FLUSH);
							break;
						}
					}
				} else if (guicnt == 0) {
					for (int i = 0; i < AbstractRanking.fiveCars.size(); i++) {
						if (newcards.containsAll(AbstractRanking.fiveCars.get(i))) {
							result = new RankingResult();
							result.setRankingEnum(RankingEnum.STRAIGHT_FLUSH);
							break;
						}
					}
				}

			}
		}

		return result;

	}

}
