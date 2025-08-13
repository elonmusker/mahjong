package com.ddm.server.business.global.pk.sss.newsss.ranking;

import com.ddm.common.proto.c2s.cclass.sss.newsss.RankingEnum;
import com.ddm.server.business.global.pk.sss.newsss.PlayerDun;

/**
 * Class {@code DefaultRankingImpl}
 * 默认实现, 返回HIGH_CARD类型
 */
public class DefaultRankingImpl extends AbstractRanking {

    @Override
	protected RankingResult doResolve(PlayerDun player) {

        RankingResult result = new RankingResult();
        result.setRankingEnum(RankingEnum.HIGH_CARD);

        return result;
    }

}
