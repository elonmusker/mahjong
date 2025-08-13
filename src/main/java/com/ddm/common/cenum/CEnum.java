package com.ddm.common.cenum;

public class CEnum {
	public static enum GameType {
		HZMJ(0), // 红中麻将
		SSS(1), // 十三水
		LYMJ(2), // 龙岩麻将
		XMMJ(3), // 厦门麻将
		NN(4), // 牛牛
		FZMJ(5), // 福州麻将
		QZMJ(6), // 泉州麻将
		PDK(7), // 跑得快
		ZZMJ(8), // 漳州麻将
		ZJH(9), // 炸金花
		PTMJ(10), // 莆田麻将
		NDMJ(11), // 宁德麻将
		SMMJ(12), // 三明麻将
		NPMJ(13), // 南平麻将
		XYMJ(14), // 仙游麻将
		SSMJ(15), // 石狮麻将
		NAMJ(16), // 南安麻将
		PT13MJ(17), // 莆田十三张麻将
		SG(18), // 三公
		YGMJ(19), // 余干麻将
		YGLFL(20), // 余干六副里
		NPGZMJ(21), // 南平光泽麻将
		ZJJHMJ(22), // 浙江金华麻将
		HBYXMJ(23), // 湖北阳新麻将
		ZYPK(24), // 自由扑克
		QDMJ(27), // 青岛麻将
		;

		private int value;

		private GameType(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static GameType getGameType(String value) {
			String gameTypyName = value.toUpperCase();
			for (GameType flow : GameType.values()) {
				if (flow.toString().equals(gameTypyName)) {
					return flow;
				}
			}
			return GameType.HZMJ;
		}

		public static GameType valueOf(int value) {
			for (GameType flow : GameType.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return GameType.HZMJ;
		}
	};

	public static enum ClassType {
		MJ(1), // 麻将
		PK(2),// 扑克
		;
		private int value;

		private ClassType(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static ClassType valueOf(int value) {
			for (ClassType flow : ClassType.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return ClassType.MJ;
		}
	}

	/**
	 * 创建房间类型
	 *
	 * @author Huaxing
	 *
	 */
	public static enum CreateType {
		/** 正常 */
		NORMAL(1),
		/** 代开房 */
		HELP(2),
		/* 俱乐部 */
		CLUB(3),
		/** 比赛场 */
		ARENA(4),;
		private int value;

		private CreateType(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static CreateType valueOf(int value) {
			for (CreateType flow : CreateType.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return CreateType.NORMAL;
		}
	}

	public enum RoomState {
		Init(0), // 准备阶段
		Playing(1), // 游戏阶段
		// Compare(2),//游戏比较阶段
		End(2), // 游戏结算，点赞阶段
		// Prepare(3), // 每局准备阶段

		;
		private int value;

		private RoomState(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static RoomState valueOf(int value) {
			for (RoomState flow : RoomState.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return RoomState.Init;
		}
	}

	public enum SetState {
		Init(0), // 开始发牌中
		// Waiting(1), // 等待操作中
		Playing(1), // 执行操作中
		End(2), // 游戏已结束
		Waiting(3),

		;
		private int value;

		private SetState(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static SetState valueOf(int value) {
			for (SetState flow : SetState.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return SetState.Init;
		}
	}

	/**
	 * 充值类型
	 *
	 * @author Huaxing
	 *
	 */
	public enum RechargeType {
		Not(0), DirectCharge(1), // 直充
		Platform(2), // 平台
		Exchange(3), // 兑换
		Reward(4), // 奖励
		Reward_Sign(5), // 签到奖励
		Login_In(6), // 连续登录
		LuckDraw(7), // 抽奖
		CLUB(8),

		;
		private int value;

		private RechargeType(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static RechargeType valueOf(int value) {
			for (RechargeType flow : RechargeType.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return RechargeType.DirectCharge;
		}
	}

	/**
	 * 房间托管状态
	 *
	 * @author Huaxing
	 *
	 */
	public enum TrusteeshipState {
		// 正常托管
		Normal(0),
		// 发起解散
		Dissolve(1),
		// 继续游戏
		Continue(2),
		// 等待
		Wait(3),
		// 结束定时器
		End(4),;
		private int value;

		private TrusteeshipState(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static TrusteeshipState valueOf(int value) {
			for (TrusteeshipState flow : TrusteeshipState.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return TrusteeshipState.Normal;
		}
	}

}