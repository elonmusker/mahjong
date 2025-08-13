package com.ddm.common.server.common;

import com.ddm.common.server.common.utils.Enums.LogEnum;

public class Config {

	public static int GameID() {
		return 3;// 游戏ID狠西游游戏ID
	}

	public static String getPlatform() {
		return System.getProperty("Platform", "");
	}

	// ------------------------- 服务器ID配置 -------------------------
	private static Integer serverIid = null;

	/**
	 * @return 服务器整形ID
	 */
	public static int ServerID() {
		if (serverIid == null) {
			serverIid = Integer.getInteger("ServerID_Int");
			if (serverIid == null) {
				throw new UnsupportedOperationException("ServerID_Int 不能为空");
			}
		}
		return serverIid;
	}

	private static String serverSid = null;

	/**
	 * @return 服务器字符串ID
	 */
	public static String ServerIDStr() {
		if (serverSid == null) {
			serverSid = System.getProperty("ServerID_Str");
			if (serverSid == null || serverSid.trim().isEmpty()) {
				throw new UnsupportedOperationException("ServerID_Str 不能为空");
			}
		}
		return serverSid;
	}

	// -------------------------- 数据库配置 --------------------------
	/**
	 * @return BO使用的数据库URL
	 */
	public static String DBUrl() {
		return System.getProperty("DB_URL");
	}

	/**
	 * @return BO使用的数据库用户名
	 */
	public static String DBUser() {
		return System.getProperty("DB_USER");
	}

	/**
	 * @return BO使用的数据库密码
	 */
	public static String DBPassword() {
		return System.getProperty("DB_PASSWORD");
	}

	/**
	 * @return ZLEBO使用的数据库URL
	 */
	public static String ZLEDBUrl() {
		return System.getProperty("ZLEDB_URL");
	}

	/**
	 * @return ZLEBO使用的数据库用户名
	 */
	public static String ZLEDBUser() {
		return System.getProperty("ZLEDB_USER");
	}

	/**
	 * @return ZLEBO使用的数据库密码
	 */
	public static String ZLEDBPassword() {
		return System.getProperty("ZLEDB_PASSWORD");
	}




	/**
	 * @return Log库使用的数据库URL
	 */
	public static String LogDBUrl() {
		return System.getProperty("LOGDB_URL");
	}

	/**
	 * @return Log库使用的数据库用户名
	 */
	public static String LogDBUser() {
		return System.getProperty("LOGDB_USER");
	}

	/**
	 * @return Log库使用的数据库密码
	 */
	public static String LogDBPassword() {
		return System.getProperty("LOGDB_PASSWORD");
	}




	// ---------------------------------------------------------------

	private static int startTime = 0;

	/**
	 * @return 本次服务器开服时间 单位：秒
	 */
	public static int getServerStartTime() {
		return startTime;
	}

	/**
	 * 设置开服时间
	 *
	 * @param starttime
	 */
	static void setStartTime(int starttime) {
		startTime = starttime;
	}

	/***
	 * 数据库主键起始ID
	 *
	 * @return
	 */
	public static long getInitialID() {
		return ServerID() * 100_000_000_000L;
	}

	/**
	 * 心跳地址
	 *
	 * @return
	 */
	public static String GmHeartBeatAddr() {
		String baseurl = System.getProperty("downConfUrl");
		if (baseurl == null || baseurl.isEmpty()) {
			return null;
		}
		return System.getProperty("GmHeartBeatAddr", "http://" + baseurl + "/api.php");
	}

	/**
	 * 获取跑马灯通知地址
	 *
	 * @return
	 */
	public static String PhpMargueeNoticeAddr() {
		return System.getProperty("PhpMargueeNoticeAddr");
	}

	/**
	 * 获取礼包码兑换地址
	 *
	 * @return
	 */
	public static String PhpExchangeCodeAddr() {
		return System.getProperty("PhpExchangeCodeAddr");
	}

	public static String ServerKey(){
		return System.getProperty("Server_Key");
	}

	public static boolean isOpenLog(LogEnum logEnum) {
		String Open = "1";
		try {
			switch (logEnum) {
			case Debug:
				return System.getProperty("Log_Debug").equals(Open);
			case Error:
				return System.getProperty("Log_Error").equals(Open);
			case Info:
				return System.getProperty("Log_Info").equals(Open);
			case Warn:
				return System.getProperty("Log_Warn").equals(Open);
			}
		} catch (Exception exception) {

		}
		return false;
	}

	/**
	 * 绑定工会奖励
	 * @return
	 */
	public static int bindingFamilyReward() {
		String reward = System.getProperty("bindingFamilyReward");
		return Integer.parseInt(reward);
	}

	/**
	 * 抽奖消耗房卡数量
	 * @return
	 */
	public static int luckDrawCard() {
		String reward = System.getProperty("luckDrawCard");
		return Integer.parseInt(reward);
	}

	/**
	 * 新用户赠送房卡
	 * @return
	 */
	public static int newPlayerCard() {
		String newPlayerCard = System.getProperty("newPlayerCard");
		return Integer.parseInt(newPlayerCard);
	}

	/**
	 * 新用户乐豆
	 * @return
	 */
	public static int newPlayerGold() {
		String newPlayerGold = System.getProperty("newPlayerGold");
		return Integer.parseInt(newPlayerGold);
	}
	
	/**
	 * 新用户钻石(兑换卷)
	 * @return
	 */
	public static int newPlayerCrystal() {
		String newPlayerCrystal = System.getProperty("newPlayerCrystal");
		return Integer.parseInt(newPlayerCrystal);
	}
	
	/**
	 * 微信订单号确认URl
	 * @return
	 */
	public static String wxOrderNumberURL() {
		String wxOrderNumberURL = System.getProperty("wxOrderNumberURL");
		return wxOrderNumberURL;
	}


	public static boolean DE_DEBUG() {
		String deDEBUG = System.getProperty("DE_DEBUG");
		return Integer.parseInt(deDEBUG) == 1 ? true : false;
	}

	/*
	 * 机器人头像地址
	 * */
	public static String getRobotHeadImageUrl() {
		return  System.getProperty("RobotHeadImageUrl");
	}
}
