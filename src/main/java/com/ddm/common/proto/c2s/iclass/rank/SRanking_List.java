package com.ddm.common.proto.c2s.iclass.rank;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.rank.RankItem;

import java.util.ArrayList;
import java.util.List;

public class SRanking_List extends BaseSendMsg {
	public List<RankItem> rankItems = new ArrayList<RankItem>();
	
    public static SRanking_List make(List<RankItem> rankItems) {
    	SRanking_List ret = new SRanking_List();
    	ret.rankItems = rankItems;
        return ret;


    }
}
