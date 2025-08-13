package com.ddm.common.proto.c2s.cclass.club;

/*
 * 俱乐部
 * @author zaf
 * **/
public class Club_define {

	//俱乐部 状态 1未批准,2已拒绝,3为已加入,4为已踢出,5已邀请
	public static enum Club_Player_Status{
		PLAYER_NOMARL(0x00), //默认状态
		PLAYER_WEIPIZHUN(0x01), //未批准
		PLAYER_JUJIE(0x02), //已拒绝
		PLAYER_JIARU(0x04), //为已加入
		PLAYER_TICHU(0x08), //为已踢出
		PLAYER_YAOQING(0x10), //已邀请
		PLAYER_JUJIEYAOQING(0x20), //邀请被拒
		PLAYER_TUICHU(0x40), //已退出
		PLAYER_ALL(0x7F), //所有
		;

		private int value;
		private Club_Player_Status(int value) {this.value = value;}
		public int value() {return this.value;}

		public static Club_Player_Status getClubStatus(String value) {
			String gameTypyName = value.toUpperCase();
			for (Club_Player_Status flow : Club_Player_Status.values()) {
				if (flow.toString().equals(gameTypyName))
					return flow;
			}
			return Club_Player_Status.PLAYER_NOMARL;
		}

		public static Club_Player_Status valueOf(int value) {
			for (Club_Player_Status flow : Club_Player_Status.values()) {
				if (flow.value == value)
					return flow;
			}
			return Club_Player_Status.PLAYER_NOMARL;
		}
	};

	//状态 1为正常,2为已解散
	public static enum Club_Status{
		CLUB_STATUS_NOMARL(0), //初始状态
		CLUB_STATUS_OPEN(1), //正常
		CLUB_STATUS_CLOSE(2), //已解散
		;

		private int value;
		private Club_Status(int value) {this.value = value;}
		public int value() {return this.value;}

		public static Club_Status getClubStatus(String value) {
			String gameTypyName = value.toUpperCase();
			for (Club_Status flow : Club_Status.values()) {
				if (flow.toString().equals(gameTypyName))
					return flow;
			}
			return Club_Status.CLUB_STATUS_NOMARL;
		}

		public static Club_Status valueOf(int value) {
			for (Club_Status flow : Club_Status.values()) {
				if (flow.value == value)
					return flow;
			}
			return Club_Status.CLUB_STATUS_NOMARL;
		}
	};

	//状态 1为正常,2为已解散
	public static enum Club_CreateGameSetStatus{
		CLUB_CRATE_GAME_SET_STATUS_NOMARL(0), //正常
		CLUB_CRATE_GAME_SET_STATUS_DISABLE(1), //禁用
		CLUB_CRATE_GAME_SET_STATUS_DELETE(2), //解算
//		CLUB_CRATE_GAME_SET_STATUS_CHANGE(3), //修改
		;

		private int value;
		private Club_CreateGameSetStatus(int value) {this.value = value;}
		public int value() {return this.value;}

		public static Club_CreateGameSetStatus getClubStatus(String value) {
			String gameTypyName = value.toUpperCase();
			for (Club_CreateGameSetStatus flow : Club_CreateGameSetStatus.values()) {
				if (flow.toString().equals(gameTypyName))
					return flow;
			}
			return Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_NOMARL;
		}

		public static Club_CreateGameSetStatus valueOf(int value) {
			for (Club_CreateGameSetStatus flow : Club_CreateGameSetStatus.values()) {
				if (flow.value == value)
					return flow;
			}
			return Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_NOMARL;
		}
	};

	//状态 1为正常,2为已解散
	public static enum Club_MINISTER{
		Club_MINISTER_GENERAL (0), //普通成员
		Club_MINISTER_MGR(1), //管理者
		Club_MINISTER_CREATER(2), //创建
		;

		private int value;
		private Club_MINISTER(int value) {this.value = value;}
		public int value() {return this.value;}

		public static Club_MINISTER getClubStatus(String value) {
			String gameTypyName = value.toUpperCase();
			for (Club_MINISTER flow : Club_MINISTER.values()) {
				if (flow.toString().equals(gameTypyName))
					return flow;
			}
			return Club_MINISTER.Club_MINISTER_GENERAL;
		}

		public static Club_MINISTER valueOf(int value) {
			for (Club_MINISTER flow : Club_MINISTER.values()) {
				if (flow.value == value)
					return flow;
			}
			return Club_MINISTER.Club_MINISTER_GENERAL;
		}
	};
}
