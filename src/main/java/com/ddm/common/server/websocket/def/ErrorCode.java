package com.ddm.common.server.websocket.def;

public enum ErrorCode {

	Success(0), // 消息成功发送
	Server_Maintain(10), // 服务端维护
	// 基础错误
	Unknown(100), // 消息成功发送
	InvalidParam(101), // 参数错误
	ErrorSysMsg(102), // 错误回报系统提示码
	NotAllow(103), // 非法操作

	// 常见错误
	Request_IncorrectSession(200), // session类型不匹配
	Request_NullResponse(201), // 没有对应response
	Request_UnknownMesaggeType(202), // 未知消息类型
	Request_RequestTimeout(203), // 请求超时
	Request_ServerNotConnected(204), // 服务器未连接
	Request_NotFoundHandler(205), // 未找到协议处理器

	// 未归类部分
	NotFound_Achievement(411), // 未找到已完成的成就

	// 主副本相关
	Dungeon_WinCD(601), // 副本CD中
	Dungeon_NotBegin(602), // 主副本未开始

	// 未归类部分
	NotEnough_CompleteCount(626), // 完成次数不足
	NotEnough_CompleteLevel(627), // 完成阶段不足
	NotEnough_UnlockCond(641), // 解锁条件不足

	NotEnough_CheckGold(800), // 玩家金币不符合。
	NotEnough_CheckRoomCard(801), // 玩家房卡不符合。

	// 数量不足
	NotEnough_Currency(900), // 货币不足
	NotEnough_Crystal(901), // 钻石不足
	NotEnough_Gold(902), // 游戏币不足
	NotEnough_RoomCard(903), // 房卡不足
	NotEnough_GoldHigh(904), // 游戏币过高
	NotEnough_RoomCardByXiPai(905), // 房卡不足,洗牌失败，不用提示充值
	NotEnough_ChouMa(906), // 筹码不足
	NotEnough_RoomCardByGive(907), // 房卡不足,赠送不足
	ALREADY_FETCH(1306), // 已经领取了该奖励

	// 活动相关
	Signin_AlreadySigned(1501), // 已经签到
	Activity_Close(1502), // 活动已经关闭
	Not_Enough(1503), // 条件未达成
	Already_Picked(1504), // 已经领取
	Receive_NumberNot(1505), // 领取次数上限

	// 世界BOSS
	WorldBoss_NotChallengeTimes(1803), // 挑战次数已用完
	WorldBoss_FightInCD(1804), // 处于CD状态
	WorldBoss_IsDeath(1806), // 世界boss已被消灭
	WorldBoss_NotOpen(1811), // 世界Boss未开启
	WorldBoss_InspireFull(1812), // 世界Boss未开启
	WorldBoss_NotEnoughRank(1813), // 世界Boss伤害排名不够

	// 副本
	Instance_Locked(3001), // 副本未解锁
	Instance_NotEounghTimes(3002), // 副本未解锁
	Instance_NotEounghMaterial(3003), // 材料不够
	Instance_Full(3004), // 副本已全部挑战完
	Instance_NotPassed(3004), // 副本已全部挑战完

	// 商店相关
	Store_RefreshFull(4001), // 刷新次数已满
	NotEnough_StoreRefreshCost(4002), // 刷新次数已满
	Goods_HasRefresh(4003), //
	Goods_Soldout(4004), //
	Goods_NotEnough(4005), //
	NotFound_RefGoodsInfo(4006), //
	Goods_PriceLess(4007), //

	// 流动房间
	NotFind_Player(5000), // 找不到房间
	NotFind_Room(5001), // 找不到房间
	NotFind_Pos(5002), // 找不到座位
	NotEnough_CreateRoom(5003), // 可以创建的房间数量不足
	NotEmpty_Pos(5004), // 座位非空
	NoPower_RoomOwnner(5005), // 没有权限
	NoPower_RoomJoinner(5006), // 没有权限
	NoPower_Pos(5007), // 没有权限
	NoPower_SetState(5008), //
	NoPower_SetPos(5009), //

	NotExist_CurSet(5010), // 不存在当前局
	NotExist_Ranked(5011), // 不存在牌序
	Exist_OtherRoom(5012), // 已在其他房间
	Player_PidError(5013), // 用户PID错误
	DissolveRoom_Already_Exists(5014), // 已经发起了房间解散

	PlayBack_Error(5015), PlayBack_NotExist(5016), PlayBack_Expire(5017),

	Card_Error(5018), ExitROOM_ERROR(5019), // 退出房间失败
	ExitROOM_ERROR_NOTFINDROOM(5020), // 退出房间失败 找不到房间
	NotExist_Family(5110), // 工会不存在

	CLUB_MAXCRATESET(6001), // 俱乐部创建配置达到最大值
	CLUB_NOTMINISTER(6002), // 不是管理员
	CLUB_NOTCLUBMEMBER(6003), // 不是俱乐部会员

	ARENA_NOT_JOIN_ROOMCARD(7001), // 比赛场中，不能加入房卡场或金币场。
	ARENA_NOT_QUALIFICATION(7002), // 比赛场中，玩家不属于该指定俱乐部。
	ARENA_EXCLUSIVE_KEY_NOT(7003), // 比赛场中,找不到专属Key
	ARENA_ENROLL(7004), // 玩家已经报名
	ARENA_NOT_WAIT(7005), // 比赛场不在等待中
	ARENA_NOT_START(7006), // 比赛场未开始或已经结束
	ARENA_ENEOLL_LIMIT(7007), // 报名次数受限
	// 请在中间添加,不可以超过10000,客户端判断使用
	PackNot_Action(10000), PackRun_Error(10001), KickOut_LoginError(10002), KickOut_CreateNewHeroError(10003), KickOut_NotCreateToken(10004), KickOut_OtherLogin(10005), KickOut_AccountNotFind(10006), KickOut_AccountPswError(10007), KickOut_AccountAuthorizationFail(10008), KickOut_TokenExpire(10009), Http_ServerNotStart(10010), Http_PackRunError(10011), Http_PackNotAction(10012), Http_NotFindPack(10013), Http_RequestAccountServerFail(10014), Http_RequestOrderServerFail(10015), KickOut_ServerClose(10016), KickOut_AccountLoginError(10017), KickOut_AccountTokenError(10018), KickOut_NotFreePortID(
			10019), PackRun_NotFindPack(10020), KickOut_ClientVersion(10021),

	Request_BeatError(10086);// 心跳异常
	;

	private short value;

	private ErrorCode(int value) {
		this.value = (short) value;
	}

	public short value() {
		return this.value;
	}
}