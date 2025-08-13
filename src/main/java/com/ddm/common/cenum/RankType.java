package com.ddm.common.cenum;


public enum RankType {
    None(0), // 0默认-无
    Arena(1), // 1竞技场排名
    Droiyan(2), // 2决战排行榜
    WorldBoss1(3), // 3世界BOSS1排行榜
    WorldBoss2(4), // 4世界BOSS2排行榜
    WorldBoss3(5), // 5世界BOSS3排行榜
    WorldBoss4(6), // 6世界BOSS4排行榜
    Level(7), // 7等级榜
    WingLevel(8), // /翅膀榜
    Dungeon(9), // 9关卡榜
    Power(10), // 10战力榜
    TianLongPower(11), // 11天龙战力
    GuMuPower(12), // 12古墓战力
    XiaoYaoPower(13),// 13逍遥战力
    WinSetCount(14),// 14获胜局
    Integral(15),// 15获得积分
    
	;
	private int value;
	private RankType(int value) {this.value = value;}
	public int value() {return value;}
	public static RankType valueOf(int value) {
		for (RankType flow : RankType.values()) {
			if (flow.value == value) {
				return flow;
			}
		}
		return RankType.None;
	}

}