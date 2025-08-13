package com.ddm.common.proto.c2s.iclass.zypk;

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

public class CZYPK_Cfg extends BaseCreateRoomAbstract {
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
    public static CZYPK_Cfg make(long roomId,int setCount,int paymentRoomCardType, int playerNum, ArrayList<Integer> kexuanwanfa, boolean isContinue,long clubID, long gameIndex, int createType,
    		int chouMa,ArrayList<Byte> chuPais,int liuPai,int liPai,List<Integer> anNius,int zhuangJia,int xuanZhuang,int kongPai,int moShi) {
    	CZYPK_Cfg ret = new CZYPK_Cfg();
        ret.roomId = roomId;
    	ret.setCount = setCount;
        ret.playerNum = playerNum;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.kexuanwanfa = kexuanwanfa;
        ret.isContinue = isContinue;
        ret.clubID = clubID;
        ret.createType = createType;
        ret.gameIndex = gameIndex;

        ret.chouMa = chouMa;
        ret.chuPais = chuPais;
        ret.liuPai = liuPai;
        ret.liPai = liPai;
        ret.anNius = anNius;
        ret.zhuangJia = zhuangJia;
        ret.xuanZhuang = xuanZhuang;
        ret.kongPai = kongPai;
        ret.moShi = moShi;
        return ret;
    }
}
