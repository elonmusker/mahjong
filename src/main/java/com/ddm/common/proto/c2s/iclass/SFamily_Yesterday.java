package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.SFamilyYesterday;

import java.util.ArrayList;
import java.util.List;

/**
 * 公会昨日排行
 * @author Huaxing
 *
 */
public class SFamily_Yesterday extends BaseSendMsg {
	public long familyID;
	public List<SFamilyYesterday> familyYesterdays = new ArrayList<SFamilyYesterday>();
	
    public static SFamily_Yesterday make(long familyID,List<SFamilyYesterday> familyYesterdayse) {
    	SFamily_Yesterday ret = new SFamily_Yesterday();
    	ret.familyID = familyID;
    	ret.familyYesterdays = familyYesterdayse;
        return ret;
    }
}
