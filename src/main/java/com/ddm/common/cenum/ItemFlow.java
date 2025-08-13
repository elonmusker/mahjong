package com.ddm.common.cenum;

public enum ItemFlow {

	Unkwon(0), // 未知类型
	Command(1001), // 作弊命令获得
	Simulate(1002), // 模拟机器人获得

	PlayerCreate(2001), // 创号获得
	Recharge(2002), // 玩家充值获得
	Mail(2003), // 邮件获得
	Achievement(2004), // 成就获得
	Offline(2005), // 离线获得++
	UnlockChar(2006), // 解锁新角色

	StrengthenLevelUp(2101), // 强化升级
	GemLevelUp(2102), // 宝石升级
	StarLevelUp(2103), // 星级升级
	MerLevelUp(2104), // 经脉升级
	WingLevelUp(2105), // 翅膀升级
	SkillLevelUp(2106), // 技能升级
	MakeRedEquip(2110), // 合成红装

	Smelt(2200), // 熔炼获得

	Dungeon_Win(3001), // 副本获胜获得

	ArenaFight(4001), // 竞技场挑战
	ArenaClearFightCD(4002), // 竞技场清楚CD
	ArenaAddChallenge(4003), // 竞技场增加挑战次数

	DroiyanFight(4101), // 决战取消红名
	DroiyanClearRed(4102), // 决战取消红名
	DroiyanTreasure(4103), // 打开宝藏
	DroiyanSearch(4104), // 决战检索

	WorldBoss_DamageReward(4501), // 世界Boss伤害奖励
	WorldBoss_KillReward(4502), // 世界Boss击杀奖励
	WorldBoss_Inspiring(4503), // 世界Boss鼓励

	InstanceWin(4601), // 装备、材料副本获得

	Instance(6001), // 副本
	AddInstanceChallenge(6002),

	RefreshStore(7001), // 刷新商店
	BuyItem(7002), //
	FindTreasure(7101), // 寻宝

	BuyPackage(7201), // 购买背包

	TaskActiveGain(7202), // 日常任务

	Activity_SignInDaily(7203), // 日常签到
	Rebirth(7204), // 转生
	RankReward(7205), // 排名奖励

	VIP_PrivilegeGift(7210), // VIP礼包

	CardExchangeBean(9000), // 房卡兑换乐豆
	RefererReward(9001), // 推广奖励

	CreateRoom_HZ(10001), // 开房红中麻将
	EndRoom_HZ(10002), // 开房红中麻将
	Reward_HZ(10003), // 打赏红中麻将

	CreateRoom_SSS(11001), // 开房十三水
	EndRoom_SSS(11002), // 开房十三水
	TakeIn_SSS(11003), // 带入十三水
	Reward_SSS(11004), // 打赏红中麻将

	CreateRoom_LYMJ(12001), // 开房龙岩麻将

	CreateRoom_XMMJ(13001), // 开房厦门麻将

	CreateRoom_NN(14001), // 开房牛牛

	CreateRoom_FZMJ(15001), // 开房福州麻将

	CreateRoom_QZMJ(16001), // 开房泉州麻将

	CreateRoom_PDK(17001), // 跑得快

	CreateRoom_ZZMJ(18001), // 开房漳州麻将

	CreateRoom_ZJH(19001), // 炸金花

	CreateRoom_PTMJ(20001), // 开房莆田麻将

	CreateRoom_NDMJ(21001), // 开房宁德麻将

	CreateRoom_SMMJ(22001), // 开房三明麻将

	CreateRoom_NPMJ(23001), // 开房南平麻将

	CreateRoom_XYMJ(24001), // 开房仙游麻将

	CreateRoom_SSMJ(25001), // 开房仙游麻将

	CreateRoom_NAMJ(26001), // 开房南安麻将

	CreateRoom_PT13MJ(27001), // 开房南安麻将

	CreateRoom_SG(28001), // 开房三公

	CreateRoom_XZDDMJ(29001), // 开房血战到底

	CreateRoom_NPGZMJ(30001), // 开房南平光泽

	CreateRoom_ZJJHMJ(31001), // 开房浙江金华麻将

	CreateRoom_HBYXMJ(32001), // 开房湖北阳新麻将
	CreateRoom_ZYPK(33001), // 开房自由扑克

	CreateRoom_YGMJ(34001), // 开房余干麻将

	CreateRoom_YGLFL(35001), // 开房余干六副里

	CreateRoom_KPMJ(36001), // 开房扣牌麻将

	CreateRoom_QDMJ(37001), // 开房扣牌麻将

	SendGift(9002), // 发送表情消耗
	XiPai(9003), // 洗牌消耗
	Arena(9004),// 比赛场消耗
	CreateClub(9005),// 俱乐部创建消耗
	GiveRoomCard(9005),// 房卡赠送
	;

	private int value;

	private ItemFlow(int value) {
		this.value = value;
	}

	public int value() {
		return this.value;
	}

	public static ItemFlow itemFlow(int value) {
		for (ItemFlow flow : ItemFlow.values()) {
			if (flow.value == value) {
				return flow;
			}
		}
		return ItemFlow.Unkwon;
	}
}
