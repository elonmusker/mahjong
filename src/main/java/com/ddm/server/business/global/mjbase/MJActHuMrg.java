package com.ddm.server.business.global.mjbase;

import com.ddm.common.cenum.mj.MJOpEnum.*;
import com.ddm.server.business.global.mjbase.hutype.*;
import com.ddm.server.business.global.mjbase.hutype.hbyx.DDHu_HBYXImpl;
import com.ddm.server.business.global.mjbase.hutype.hbyx.HHDD_HBYXImpl;
import com.ddm.server.business.global.mjbase.hutype.hbyx.HYS_HDD_HBYXImpl;
import com.ddm.server.business.global.mjbase.hutype.hbyx.PiHu_HBYXImpl;
import com.ddm.server.business.global.mjbase.hutype.impl.*;
import com.ddm.server.business.global.mjbase.hutype.qdmj.*;
import com.ddm.server.business.global.mjbase.hutype.ygmj.DDHu_YGImpl;
import com.ddm.server.business.global.mjbase.hutype.ygmj.PIHu_YGImpl;
import com.ddm.server.business.global.mjbase.hutype.ygmj.PPHu_YGImpl;
import com.ddm.server.business.global.mjbase.hutype.ygmj.SSLHu_YGImpl;
import com.ddm.server.business.global.mjbase.hutype.zjjh.*;

import java.util.HashMap;

/**
 * 麻将胡行为管理
 * 
 * @author Huaxing
 *
 */
public class MJActHuMrg {

	// 正常情况
	public static final int NORMAL = MJ_Normal.NORMAL.value();
	/**
	 * 自摸
	 */
	private static HashMap<Integer, HuUtil> ziMoMap = new HashMap<>();
	static {
		ziMoMap.put(NORMAL, HuUtil.getInstance());
	}
	public static HuUtil getZiMo(int statusCode) {
		return ziMoMap.get(statusCode);
	}
	
	/**
	 * 胡
	 */
	private static HashMap<Integer, HuCard> huMap = new HashMap<>();
	static {
		huMap.put(MJ_Hu.PiHu_HBYX.value(), new PiHu_HBYXImpl());//阳新屁胡
		huMap.put(MJ_Hu.PiHu_YG.value(), new PIHu_YGImpl());//余干胡
		huMap.put(MJ_Hu.QingLong_QD.value(), new QingLong_QDImpl());//青龙
		huMap.put(MJ_Hu.SanAnKe_QD.value(), new SanAnKe_QDImpl());//三暗刻
	}
	public static HuCard getHu(int statusCode) {
		return huMap.get(statusCode);
	}
	
	

	/**
	 * 对对胡
	 */
	private static HashMap<Integer, HuCard> ddHuMap = new HashMap<>();
	static {
		ddHuMap.put(NORMAL, new DDHuCardImpl());
		ddHuMap.put(MJ_DDHu.HHDDHu.value(), new HaoHuaDDHuImpl());
		ddHuMap.put(MJ_DDHu.HHDDHu_HBYX.value(), new HHDD_HBYXImpl());
		ddHuMap.put(MJ_DDHu.DDHu_HBYX.value(), new DDHu_HBYXImpl());
		ddHuMap.put(MJ_DDHu.DDHu_YG.value(),new DDHu_YGImpl());//余干对对胡
		ddHuMap.put(MJ_DDHu.DDHu_QD.value(), new HHDD_QDImpl());
		
		
	}
	public static HuCard getDDHu(int statusCode) {
		return ddHuMap.get(statusCode);
	}
	
	/**
	 * 金胡 - 金倒
	 */
	private static HashMap<Integer, JinHuCard> jinHuMap = new HashMap<>();
	static {
		jinHuMap.put(NORMAL, new JinHuCardImpl());
	}
	public static JinHuCard getJinHu(int statusCode) {
		return jinHuMap.get(statusCode);
	}
	
	/**
	 * 抢金胡
	 */
	private static HashMap<Integer, QiangJinHuCard> qiangJinMap = new HashMap<>();
	static {
		qiangJinMap.put(NORMAL, new QiangJinHuCardImpl());
		qiangJinMap.put(MJ_QiangJin.NORMAL.value(), new QiangJinNormalImpl());
		qiangJinMap.put(MJ_QiangJin.FZMJ.value(), new QiangJinFZImpl());
		
		
	}
	public static QiangJinHuCard getQiangJinHu(int statusCode) {
		return qiangJinMap.get(statusCode);
	}
	
	/**
	 * 抢杠胡
	 */
	private static HashMap<Integer, QiangGangHuCard> qiangGangHuMap = new HashMap<>();
	static {
		qiangGangHuMap.put(NORMAL, new QiangGangHuCardImpl());
	}
	public static QiangGangHuCard getQiangGangHu(int statusCode) {
		return qiangGangHuMap.get(statusCode);
	}
	
	/**
	 * 游金胡
	 */
	private static HashMap<Integer, YouJinHuCard> youJinMap = new HashMap<>();
	static {
		youJinMap.put(NORMAL, new YouJinHuCardImpl());
		youJinMap.put(MJ_YouJin.PTMJ.value(), new YouJinPTImpl());
		youJinMap.put(MJ_YouJin.XYMJ.value(), new YouJinXYImpl());
		youJinMap.put(MJ_YouJin.ZJJHMJ.value(), new YouJinJHImpl());

	}
	public static YouJinHuCard getYouJin(int statusCode) {
		return youJinMap.get(statusCode);
	}

	
	
	/**
	 * 金雀胡
	 */
	private static HashMap<Integer, JinQueHu> jinQueMap = new HashMap<>();
	static {
		jinQueMap.put(NORMAL, new JinQueImpl());
	}
	public static JinQueHu getJinQueHu(int statusCode) {
		return jinQueMap.get(statusCode);
	}

	/**
	 * 金龙胡
	 */
	private static HashMap<Integer, JinLongHu> jinLongMap = new HashMap<>();
	static {
		jinLongMap.put(NORMAL, new JinLongImpl());
	}
	public static JinLongHu getJinLongHu(int statusCode) {
		return jinLongMap.get(statusCode);
	}
	
	/**
	 * 清一色
	 */
	private static HashMap<Integer, HuCard> qingYiSeMap = new HashMap<>();
	static {
		qingYiSeMap.put(NORMAL, new QingYiSeImpl());
		qingYiSeMap.put(MJ_QingYiSe.QYS_DD.value(), new QingYiSeDDImpl());
		qingYiSeMap.put(MJ_QingYiSe.QYS_HDD.value(), new QingYiSeHDDImpl());	
		qingYiSeMap.put(MJ_QingYiSe.CHECK_QYS.value(), new CheckQYSImpl());
		qingYiSeMap.put(MJ_QingYiSe.QYS_DQ.value(), new QingYiSeQDImpl());
	}
	public static HuCard getQingYiSe(int statusCode) {
		return qingYiSeMap.get(statusCode);
	}
	
	/**
	 * 混一色
	 */
	private static HashMap<Integer, HuCard> hunYiSeMap = new HashMap<>();
	static {
		hunYiSeMap.put(NORMAL, new HunYiSeImpl());
		hunYiSeMap.put(MJ_HYS.CHECK_HYS.value(), new CheckHYSImpl());
		hunYiSeMap.put(MJ_HYS.HYS_HDD_HBYX.value(), new HYS_HDD_HBYXImpl());
		hunYiSeMap.put(MJ_HYS.HYS_QD.value(), new HYS_HDD_QDImpl());
	}
	public static HuCard getHunYiSe(int statusCode) {
		return hunYiSeMap.get(statusCode);
	}

	
	/**
	 * 一张花
	 */
	private static HashMap<Integer, YiZhangHuaHu> yiZhangHuaMap = new HashMap<>();
	static {
		yiZhangHuaMap.put(NORMAL, new YiZhangHuaImpl());
	}
	public static YiZhangHuaHu getYiZhangHua(int statusCode) {
		return yiZhangHuaMap.get(statusCode);
	}
	
	/**
	 * 无胡无杠
	 */
	private static HashMap<Integer, WHuWGangHu> wHuWGangMap = new HashMap<>();
	static {
		wHuWGangMap.put(NORMAL, new WHuWGangImpl());
	}
	public static WHuWGangHu getWHuWGang(int statusCode) {
		return wHuWGangMap.get(statusCode);
	}
	
	/**
	 * 无水胡
	 */
	private static HashMap<Integer, WuShuiHu> wuShuiHu = new HashMap<>();
	static {
		wuShuiHu.put(NORMAL, new WuShuiHuImpl());
	}
	public static WuShuiHu getWuShuiHu(int statusCode) {
		return wuShuiHu.get(statusCode);
	}
	
	/**
	 * 金杠
	 */
	private static HashMap<Integer, JinGangHu> jinGangMap = new HashMap<>();
	static {
		jinGangMap.put(NORMAL, new JinGangHuImpl());
	}
	public static JinGangHu getJinGang(int statusCode) {
		return jinGangMap.get(statusCode);
	}

	/**
	 * 大碰对
	 */
	private static HashMap<Integer, HuCard> daPengDuiMap = new HashMap<>();
	static {
		daPengDuiMap.put(NORMAL, new PengPengDuiImpl());
		daPengDuiMap.put(MJ_DaDuiPeng.DaSanYuan.value(), new DaSanYuanImpl());
		daPengDuiMap.put(MJ_DaDuiPeng.PPHu_YG.value(), new PPHu_YGImpl());//余干碰碰胡
		daPengDuiMap.put(MJ_DaDuiPeng.DDH_QD.value(), new DuiDuiHuQDiImpl());
	}
	public static HuCard getDaPengDui(int statusCode) {
		return daPengDuiMap.get(statusCode);
	}


	
	/**
	 * 乱风
	 */
	private static HashMap<Integer, HuCard> luanFengMap = new HashMap<>();
	static {
		luanFengMap.put(NORMAL, new LuanFengImpl());
	}
	public static HuCard getLuanFeng(int statusCode) {
		return luanFengMap.get(statusCode);
	}
	
	/**
	 * 十三不靠
	 */
	private static HashMap<Integer, HuCard> ssbkMap = new HashMap<>();
	static {
		ssbkMap.put(NORMAL, new SSBKImpl());
		ssbkMap.put(MJ_SSBK.SSBK_Qing.value(), new SSBKQingImpl());
		ssbkMap.put(MJ_SSBK.SSBK_YG.value(), new SSLHu_YGImpl());
	

	}
	public static HuCard getSsbk(int statusCode) {
		return ssbkMap.get(statusCode);
	}
	
	
	/**
	 * 财神头
	 */
	private static HashMap<Integer, HuCard> CSTMap = new HashMap<>();
	static {
		CSTMap.put(NORMAL, new CaiShenTouImpl());
	}
	public static HuCard getCST(int statusCode) {
		return CSTMap.get(statusCode);
	}

	/**
	 * 三财一刻
	 */
	private static HashMap<Integer, HuCard> SCYKMap = new HashMap<>();
	static {
		SCYKMap.put(NORMAL, new SanCaiYiKeImpl());
	}
	public static HuCard getSCYK(int statusCode) {
		return SCYKMap.get(statusCode);
	}
	
	/**
	 * 财归
	 */
	private static HashMap<Integer, HuCard> CaiGuiMap = new HashMap<>();
	static {
		CaiGuiMap.put(NORMAL, new CaiGuiHuImpl());
	}
	public static HuCard getCaiGui(int statusCode) {
		return CaiGuiMap.get(statusCode);
	}


}
