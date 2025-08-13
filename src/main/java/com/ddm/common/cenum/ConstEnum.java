package com.ddm.common.cenum;

public class ConstEnum {
	// 成就类型
	public static enum AchieveClassify {
		Serial, // 0-系列成就
		Single, // 1-单独成就
	}

	// 成就刷新类型
	public static enum AchieveReset {
		None, // 0-
		EveryWeek, // 1-每周刷新
		EveryDay, // 2-每天刷新
	}

	// 开宝箱的匹配类型
	public static enum BoxMatcherType {
		Specific, // 0-特定次数匹配
		PerN, // 1-每N次匹配
		Any, // 2-任意匹配
	}

	// 每日刷新值
	public static enum DailyRefresh {
		None, // 0-
		ArenaChallenge, // 竞技场挑战次数
		ArenaResetFightCD, // 清除竞技场挑战CD次数
		ArenaResetRefreshCD, // 清除竞技场刷新对手CD次数
		DroiyanSearch, // 决战检索次数
		EquipInstanceBuyTimes, // 装备副本购买挑战次数
		MeridianInstanceBuyTimes, // 经脉副本购买挑战次数
		GemInstanceBuyTimes, // 宝石副本购买挑战次数
		ArenaBuyChallengeTimes, // 购买竞技场挑战次数
		PackageBuyTimes, // 购买背包次数
	}

	// 商品打折类型
	public static enum DiscountType {
		None, // 0-未知类型
		Item, // 1-物品
		ItemBox, // 2-金银宝箱
		CardChip, // 3-卡牌碎片
		Card, // 4-卡牌
		Equip, // 5-装备
		EquipChip, // 6-装备碎片
		Rune, // 7-符文
		Gem, // 8-宝石
		Signet, // 9-罗盘
		Pet, // 10-宠物
		PetChip, // 11-宠物碎片
	}

	// 商店解锁条件
	public static enum GoodsUnLockType {
		None, // 0-无
		GuildLevel, // 1-公会等级
		TowerStar, // 2-千劫塔星级
		ArenaRank, // 3-竞技场排名
		TeamLevel, // 4-队伍等级
	}

	// 踢人类型
	public static enum KickOutType {
		None, // 0-
		KickOut_PlayerBanned, // 1-系统封禁玩家
		KickOut_OtherDevicceLogin, // 2-已在其他设备登录
	}

	// 关卡类型
	public static enum LevelType {
		None, // 0-
		NORMAL, // 1-小怪关卡
		BOSS, // 2-BOSS关卡
		FEEDER, // 3-支线关卡
		BOX, // 4-宝箱关卡
	}

	// 邮件类型
	public static enum MailType {
		None, // 0-无
		Message, // 1-消息邮件
		Prize, // 2-奖励邮件
		Custom, // 3-自定义邮件
		CustomReward, // 4-自定义奖励邮件
	}

	// 任务类型
	public static enum TaskClassify {
		MainTask, // 0-主线任务
		Achievement, // 1-成就任务
		DailyTask, // 2-每日任务
		ActivityTask, // 3-活动任务
		Competitive, // 4-竞技场成就
		TJCompetitive, // 5-手动竞技场成就
		ZoneArena, // 6-跨服竞技场
	}

	// 全服公告格式
	public static enum UniverseMessageFormat {
		None, // 0-
		CommonAnounce, // 1-普通公告SystemAnounce
		Marquee,// 2- 跑马灯公告
	}

	// 全服公告类型
	public static enum UniverseMessageType {
		None, // 0-
		CommonAnounce, // 1-普通公告SystemAnounce
		BeginGame, // 2-游戏开始公告
		FirstCharge, // 3-玩家首充
		KillWorldBoss, // 4-击杀世界Boss
		Strengthen, // 5-装备强化达到100级
		Wing, // 6-翅膀升阶段
		UnlockChar, // 7-解锁新角色
		Gift, // 8-礼包
		DroiyanRedName, // 决战红名
		DropTreasure, // 掉落藏宝图
		RobTreasure, // 抢夺藏宝图
		UseTreasure, // 使用藏宝图
		FindTreasure, // 寻宝
		MakeRedEquip,// 合成红装
	}

	// VIP礼包类型
	public static enum VIPGiftType {
		None, // 0-
		Daily, // 1-每日福利礼包
		Weekly, // 2-每周福利礼包
	}

	// 排名奖励类型
	public static enum RankRewardType {
		None, // 0-
		WingRank, // 羽翼榜
		DungeonRank, // 闯关榜
		LevelRank, // 等级
		PowerRank, // 战力
		DroiyanRank, // 决战
		ArenaRank, // 竞技场
		GumuRank, // 古墓
		TianLongRank, // 天龙
		XiaoyaoRank,// 逍遥
	}

	// 资源(货币、物品等)操作类型
	public static enum ResOpType {
		None, // 0-
		Gain, // 1-获得
		Lose, // 2-消耗
		Fallback, // 3-回退
		Revoke, // 4撤销
		Again, // 5重新洗牌
		LuckDraw, // 6抽奖消耗
		SendGift, // 7发送消耗
		Arena,// 比赛场消耗
		Club,//俱乐部消耗
		ClubLoseBack,//俱乐部转化
		RoomCardLoseBack,//房卡赠送与获得
	}

}
