package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.sss.SSSS_RankingResult;

/**
 * 十三水，对比结算排名
 * @author Huaxing
 *
 */
public class SSSS_Result  extends BaseSendMsg {
	
    public long roomID;
    public SSSS_RankingResult sRankingResult = new SSSS_RankingResult();
    public static SSSS_Result make(long roomID, SSSS_RankingResult sRankingResult) {
    	SSSS_Result ret = new SSSS_Result();
        ret.roomID = roomID;
        ret.sRankingResult = sRankingResult;
        return ret;
    }
}
