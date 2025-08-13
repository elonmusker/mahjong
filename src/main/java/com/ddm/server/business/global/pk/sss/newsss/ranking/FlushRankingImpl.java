package com.ddm.server.business.global.pk.sss.newsss.ranking;

import com.ddm.common.proto.c2s.cclass.sss.newsss.CardSuitEnum;
import com.ddm.common.proto.c2s.cclass.sss.newsss.PockerCard;
import com.ddm.common.proto.c2s.cclass.sss.newsss.RankingEnum;
import com.ddm.server.business.global.pk.sss.newsss.PlayerDun;

import java.util.ArrayList;
import java.util.List;

/**
 *  解析玩家手中的牌是不是同花(花色一样)
 */
public class FlushRankingImpl extends AbstractRanking {

	@Override
	protected RankingResult doResolve(PlayerDun player) {
		RankingResult result = null;
//		int guicnt = player.getGuiCount();
		if (player.getCardSize() == 5) {
			List<PockerCard> cards = player.getCards();
			List<PockerCard> newcards = new ArrayList<PockerCard>();
			for (int i = 0; i < cards.size(); i++) {
				if (cards.get(i).getSuit() != CardSuitEnum.GUI) {
					newcards.add(cards.get(i));
				}
			}
			if (this.isSameSuit(newcards)) { // 如果是同色
				result = new RankingResult();
				result.setRankingEnum(RankingEnum.FLUSH);
			}
		}

		return result;
	}

}
