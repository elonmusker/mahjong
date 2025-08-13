package com.ddm.common.proto.c2s.iclass.zypk;

import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Cfg;
import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;
import java.util.List;

/**
 * 自由扑克
 * 接收客户端数据
 * 创建房间
 * @author huaxing
 *
 */

public class SZYPK_Cfg extends BaseCreateRoomAbstract {
	public long roomId = 0;
	public int chouMa = 0; //筹码
	public ArrayList<Byte> chuPais = new ArrayList<Byte>();//除牌
	public int liuPai = 0;//留牌
	public int liPai = 0;//理牌
	public List<Integer> anNius = new ArrayList<Integer>();//通用按钮
	public int xuanZhuang = 0;//选庄
	public int kongPai = 0;//控牌
	public int moShi = 0;//模式
	public int zhuangJia = 0;
    public static SZYPK_Cfg make(long roomId,ZYPKRoom_Cfg cfg) {
    	SZYPK_Cfg ret = new SZYPK_Cfg();
        ret.roomId = roomId;
    	ret.setCount = cfg.setCount;
        ret.playerNum = cfg.playerNum;
        ret.paymentRoomCardType = cfg.paymentRoomCardType;
        ret.kexuanwanfa = cfg.kexuanwanfa;
        ret.clubID = cfg.clubID;
        ret.createType = cfg.createType;
        ret.gameIndex = cfg.gameIndex;
        ret.chouMa = cfg.chouMa;
        ret.chuPais = cfg.chuPais;
        ret.liuPai = cfg.liuPai;
        ret.liPai = cfg.liPai;
        ret.anNius = cfg.anNius;
        ret.zhuangJia = cfg.zhuangJia;
        ret.xuanZhuang = cfg.xuanZhuang;
        ret.kongPai = cfg.kongPai;
        ret.moShi = cfg.moShi;
        return ret;
    }
}
