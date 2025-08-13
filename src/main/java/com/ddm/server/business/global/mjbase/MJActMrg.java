package com.ddm.server.business.global.mjbase;

import com.ddm.common.cenum.mj.MJOpEnum.*;
import com.ddm.server.business.global.mjbase.optype.*;
import com.ddm.server.business.global.mjbase.optype.impl.*;
import com.ddm.server.business.global.mjbase.optype.impl.hbyx.ChiJinImpl;
import com.ddm.server.business.global.mjbase.optype.impl.hbyx.KaiJinHBXYImpl;
import com.ddm.server.business.global.mjbase.optype.impl.qdmj.ChiCardQDImpl;
import com.ddm.server.business.global.mjbase.optype.impl.qdmj.KouTingQDImpl;
import com.ddm.server.business.global.mjbase.optype.impl.qdmj.NiuCardQDImpl;
import com.ddm.server.business.global.mjbase.optype.impl.qdmj.TingQDMJImpl;
import com.ddm.server.business.global.mjbase.optype.impl.ting.*;
import com.ddm.server.business.global.mjbase.optype.impl.ygmj.ChiJin_YGImpl;
import com.ddm.server.business.global.mjbase.optype.impl.ygmj.KaiJinJJ_YGImpl;

import java.util.HashMap;

/**
 * 麻将行为管理
 * @author Huaxing
 *
 */
public final class MJActMrg {
	
	//正常情况
	public static final int NORMAL = MJ_Normal.NORMAL.value();


	
	/**
	 * 暗杠
	 */
	private static HashMap<Integer, AnGangCard> anGangMap = new HashMap<>();
	static {
		anGangMap.put(NORMAL, new AnGangCardImpl());
		anGangMap.put(MJ_AnGang.AnGang_Jin.value(), new AnGangJinImpl());

	}

	public static AnGangCard getAnGang(int statusCode) {
		return anGangMap.get(statusCode);
	}
	
	
	/**
	 * 扭
	 */
	private static HashMap<Integer, NiuCard> niuMap = new HashMap<>();
	static {
		niuMap.put(NORMAL, new NiuCardQDImpl());

	}

	public static NiuCard getNiu(int statusCode) {
		return niuMap.get(statusCode);
	}
	
	/**
	 * 吃
	 */
	private static HashMap<Integer, ChiCard> chiMap = new HashMap<>();
	static {
		chiMap.put(NORMAL, new ChiCardImpl());
		chiMap.put(MJ_Chi.Not_BaiBan.value(), new ChiCardWBImpl());
		chiMap.put(MJ_Chi.Chi_Jin.value(), new ChiJinImpl());
		chiMap.put(MJ_Chi.Chi_Liang.value(), new LiangChiCardImpl());
		chiMap.put(MJ_Chi.Chi_YG.value(), new ChiJin_YGImpl());
		chiMap.put(MJ_Chi.Chi_QD.value(), new ChiCardQDImpl());

	}

	public static ChiCard getChi(int statusCode) {
		return chiMap.get(statusCode);
	}

	/**
	 * 杠
	 */
	private static HashMap<Integer, GangCard> gangMap = new HashMap<>();
	static {
		gangMap.put(NORMAL, new GangCardImpl());
		gangMap.put(MJ_Gang.MJ_PGang.value(), new GangPengImpl());
		gangMap.put(MJ_Gang.Gang_Jin.value(), new GangJinImpl());


	}

	public static GangCard getGang(int statusCode) {
		return gangMap.get(statusCode);
	}

	/**
	 * 接杠
	 */
	private static HashMap<Integer, JieGangCard> jieGangMap = new HashMap<>();
	static {
		jieGangMap.put(NORMAL, new JieGangCardImpl());
		jieGangMap.put(MJ_JieGang.JieGang_Jin.value(), new JieGangJinImpl());

	}

	public static JieGangCard getJieGang(int statusCode) {
		return jieGangMap.get(statusCode);
	}

	/**
	 * 碰
	 */
	private static HashMap<Integer, PengCard> pengMap = new HashMap<>();
	static {
		pengMap.put(NORMAL, new PengCardImpl());
		pengMap.put(MJ_Peng.Peng_Jin.value(), new PengJinImpl());

	}

	public static PengCard getPeng(int statusCode) {
		return pengMap.get(statusCode);
	}

	/**
	 * 听
	 */
	private static HashMap<Integer, TingCard> tingMap = new HashMap<>();
	static {
		tingMap.put(NORMAL, new TingNormalImpl());
		tingMap.put(MJ_Ting.BaiBan.value(), new TingBanJinImpl());
		tingMap.put(MJ_Ting.FZMJ.value(), new TingFZImpl());
		tingMap.put(MJ_Ting.NDMJ.value(), new TingNDImpl());
		tingMap.put(MJ_Ting.NPMJ.value(), new TingNPImpl());
		tingMap.put(MJ_Ting.SMMJ.value(), new TingSMImpl());
		tingMap.put(MJ_Ting.NPGZMJ.value(), new TingNPGZImpl());
		tingMap.put(MJ_Ting.ZJJHMJ.value(), new TingZJJHImpl());
		tingMap.put(MJ_Ting.HBYXMJ.value(), new TingHBYXImpl());
		tingMap.put(MJ_Ting.YGMJ.value(), new TingYGMJImpl());
		tingMap.put(MJ_Ting.KouTing_QDMJ.value(), new KouTingQDImpl());
		tingMap.put(MJ_Ting.Ting_QDMJ.value(), new TingQDMJImpl());
	}

	public static TingCard getTing(int statusCode) {
		return tingMap.get(statusCode);
	}
	
	/**
	 * 白板
	 */
	private static HashMap<Integer, BaiBan> baiBanMap = new HashMap<>();
	static {
		baiBanMap.put(NORMAL, new BaiBanImpl());
	}

	public static BaiBan getBaiBan(int statusCode) {
		return baiBanMap.get(statusCode);
	}
	
	/**
	 * 补花
	 */
	private static HashMap<Integer, BuHua> buHuaMap = new HashMap<>();
	static {
		buHuaMap.put(NORMAL, new BuHuaImpl());
	}
	public static BuHua getBuHua(int statusCode) {
		return buHuaMap.get(statusCode);
	}
	
	
	/**
	 * 开金
	 */
	private static HashMap<Integer, KaiJin> kaiJinMap = new HashMap<>();
	static {
		kaiJinMap.put(NORMAL, new KaiJinImpl());
		kaiJinMap.put(MJ_KaiJin.Not_Hua.value(), new KaiJinWuHuaImpl());
		kaiJinMap.put(MJ_KaiJin.JinJin.value(),new KaiJinJJImpl());
		kaiJinMap.put(MJ_KaiJin.HBYX.value(),new KaiJinHBXYImpl());
		kaiJinMap.put(MJ_KaiJin.Jin_YG.value(),new KaiJinJJ_YGImpl());


		
	}
	public static KaiJin getKaiJin(int statusCode) {
		return kaiJinMap.get(statusCode);
	}
}
