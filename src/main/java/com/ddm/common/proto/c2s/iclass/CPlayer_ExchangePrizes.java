package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CPlayer_ExchangePrizes extends BaseSendMsg {
	public int prizeId;
	public String name;
	public String address;
	public String phone;
	
    public static CPlayer_ExchangePrizes make(int prizeId,String name,String address,String phone) {
    	CPlayer_ExchangePrizes ret = new CPlayer_ExchangePrizes();
    	ret.prizeId = prizeId;
    	ret.name = name;
    	ret.address = address;
    	ret.phone = phone;
        return ret;
    

    }

}
