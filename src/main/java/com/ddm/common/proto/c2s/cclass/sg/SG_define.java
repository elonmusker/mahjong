package com.ddm.common.proto.c2s.cclass.sg;

/*
 * 三公宏定义
 * @author zaf
 * **/
public class SG_define {

	//牛牛类型
	public static enum SG_GameType{
		SG_ZYQZ(0), //自由抢庄
		SG_SGSZ(1), //三公上庄
		SG_GDZJ(2), //固定庄家
		SG_TBSG(3), //通比三公
		SG_MPQZ(4), //明牌抢庄
		;

		private int value;
		private SG_GameType(int value) {this.value = value;}
		public int value() {return this.value;}

		public static SG_GameType getGameType(String value) {
			String gameTypyName = value.toUpperCase();
			for (SG_GameType flow : SG_GameType.values()) {
				if (flow.toString().equals(gameTypyName)) {
					return flow;
				}
			}
			return SG_GameType.SG_ZYQZ;
		}

		public static SG_GameType valueOf(int value) {
			for (SG_GameType flow : SG_GameType.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return SG_GameType.SG_ZYQZ;
		}
	};

	//牛牛游戏状态
	public static enum SG_GameStatus{
		SG_GAME_STATUS_NOMAL(-1), //通比牛牛特殊
		SG_GAME_STATUS_HOG(0), //抢庄
		SG_GAME_STATUS_ONSURECALLBACKER(1), //确认庄家
		SG_GAME_STATUS_BET(2), //下注
		SG_GAME_STATUS_RESULT(3), //结算
		;

		private int value;
		private SG_GameStatus(int value) {this.value = value;}
		public int value() {return this.value;}

		public static SG_GameStatus getGameStatus(String value) {
			String gameTypyName = value.toUpperCase();
			for (SG_GameStatus flow : SG_GameStatus.values()) {
				if (flow.toString().equals(gameTypyName)) {
					return flow;
				}
			}
			return SG_GameStatus.SG_GAME_STATUS_HOG;
		}

		public static SG_GameStatus valueOf(int value) {
			for (SG_GameStatus flow : SG_GameStatus.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return SG_GameStatus.SG_GAME_STATUS_HOG;
		}
	};

}
