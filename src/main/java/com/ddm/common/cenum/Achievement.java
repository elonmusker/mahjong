package com.ddm.common.cenum;

public class Achievement {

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

    // 成就信息
    public static enum AchievementType {
        None, // 0-
        Smelt, // 1- 装备熔炼
        Strengthen, // 2-装备强化
        SkillUp, // 3-技能升级
        EquipInstance, // 4-装备副本通关次数
        GemInstance, // 5-宝石副本通关次数
        MeridianInstance, // 6-经脉副本通关次数
        ArenaFightTimes, // 7-竞技场战斗次数
        WingUp, // 8-翅膀升级次数
        DroiyanFightTimes, // 9-决斗战斗次数
        StarUp, // 10-装备升星
        CrystalConsume, // 11-商城消耗元宝
        ChatTimes, // 12-聊天系统使用次数
        FindTreasureTimes, // 13-寻宝次数
        PlayerLevel, // 14-玩家等级
        DungeonLevel, // 15-通关关卡等级
        StrengthTotal, // 16-总装备强化等级
        MeridianTotal, // 17-总经脉等级
        SkillTotal, // 18- 总技能等级
        StarMax, // 19-最高升星等级
        GemMax, // 20-最高宝石等级
        PowerTotal, // 21-总战斗力
        UnlockChar, // 22-拥有角色
        DroiyanAttack, // 23-决斗攻击次数
        MonthCardCrystal, // 24-月卡
        YearCardCrystal, // 25-年卡
        // 主线任务
        Smelt_M1, // 26-熔炼
        Smelt_M2, // 26-熔炼
        Smelt_M3, // 26-熔炼
        Smelt_M4, // 26-熔炼
        Smelt_M5, // 26-熔炼
        Smelt_M6, // 26-熔炼
        Smelt_M7, // 26-熔炼
        Smelt_M8, // 26-熔炼
        Smelt_M9, // 26-熔炼
        Strengthen_M1, // 27-强化
        Strengthen_M2, // 27-强化
        Strengthen_M3, // 27-强化
        Strengthen_M4, // 27-强化
        Strengthen_M5, // 27-强化
        Strengthen_M6, // 27-强化
        Strengthen_M7, // 27-强化
        Strengthen_M8, // 27-强化
        Strengthen_M9, // 27-强化
        SkillUp_M1, // 28-技能升级
        SkillUp_M2, // 28-技能升级
        SkillUp_M3, // 28-技能升级
        SkillUp_M4, // 28-技能升级
        SkillUp_M5, // 28-技能升级
        SkillUp_M6, // 28-技能升级
        SkillUp_M7, // 28-技能升级
        SkillUp_M8, // 28-技能升级
        SkillUp_M9, // 28-技能升级
        EquipInstance_M1, // 29-装备副本
        EquipInstance_M2, // 29-装备副本
        EquipInstance_M3, // 29-装备副本
        EquipInstance_M4, // 29-装备副本
        EquipInstance_M5, // 29-装备副本
        EquipInstance_M6, // 29-装备副本
        EquipInstance_M7, // 29-装备副本
        GemInstance_M1, // 30-宝石副本
        GemInstance_M2, // 30-宝石副本
        MeridianInstance_M1, // 31-经脉副本
        MeridianInstance_M2, // 31-经脉副本
        MeridianInstance_M3, // 31-经脉副本
        MeridianInstance_M4, // 31-经脉副本
        ArenaFightTimes_M1, // 32-竞技场战斗次数
        ArenaFightTimes_M2, // 32-竞技场战斗次数
        WingUp_M1, // 33-翅膀升级
        WingUp_M2, // 33-翅膀升级
        WingUp_M3, // 33-翅膀升级
        WingUp_M4, // 33-翅膀升级
        WingUp_M5, // 33-翅膀升级
        WingUp_M6, // 33-翅膀升级
        WingUp_M7, // 33-翅膀升级
        WingUp_M8, // 33-翅膀升级
        DroiyanFightTimes_M1, // 34-决战次数
        DroiyanFightTimes_M2, // 34-决战次数
        DroiyanFightTimes_M3, // 34-决战次数
        DroiyanFightTimes_M4, // 34-决战次数
        ChatTimes_M1, // 35-聊天次数
        ChatTimes_M2, // 35-聊天次数
        FindTreasureTimes_M1, // 36-寻宝次数
        FindTreasureTimes_M2, // 36-寻宝次数
        DungeonLevel_M1, // 37-通过关卡等级
        DungeonLevel_M2, // 37-通过关卡等级
        DungeonLevel_M3, // 37-通过关卡等级
        DungeonLevel_M4, // 37-通过关卡等级
        DungeonLevel_M5, // 37-通过关卡等级
        DungeonLevel_M6, // 37-通过关卡等级
        DungeonLevel_M7, // 37-通过关卡等级
        DungeonLevel_M8, // 37-通过关卡等级
        DungeonLevel_M9, // 37-通过关卡等级
        DungeonLevel_M10, // 37-通过关卡等级
        DungeonLevel_M11, // 37-通过关卡等级
        DungeonLevel_M12, // 37-通过关卡等级
        DungeonLevel_M13, // 37-通过关卡等级
        DungeonLevel_M14, // 37-通过关卡等级
        DungeonLevel_M15, // 37-通过关卡等级

        MeridianTotal_M1, // 38-总经脉等级
        MeridianTotal_M2, // 38-总经脉等级
        MeridianTotal_M3, // 38-总经脉等级
        MeridianTotal_M4, // 38-总经脉等级
        MeridianTotal_M5, // 38-总经脉等级
        MeridianTotal_M6, // 38-总经脉等级
        MeridianTotal_M7, // 38-总经脉等级
        MeridianTotal_M8, // 38-总经脉等级
        MeridianTotal_M9, // 38-总经脉等级
        GemMax_M1, // 39-最高宝石
        GemMax_M2, // 39-最高宝石
        StarMax_M1, // 40-最高升星
        StarMax_M2, // 40-最高升星
        ShoppingTimes_M1, // 41-商城购买次数
        ShoppingTimes_M2, // 41-商城购买次数
        OneKeyEquip_M1, // 42-一键装备次数
        OneKeyEquip_M2, // 42-一键装备次数
        OneKeyEquip_M3, // 42-一键装备次数
        OneKeyEquip_M4, // 42-一键装备次数
        OneKeyEquip_M5, // 42-一键装备次数
        OneKeyEquip_M6, // 42-一键装备次数
        OneKeyEquip_M7, // 42-一键装备次数
        OneKeyEquip_M8,// 42-一键装备次数

    }
}
