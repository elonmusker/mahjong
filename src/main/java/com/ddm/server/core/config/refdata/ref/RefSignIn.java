package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.SignInType;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

import java.util.List;

public class RefSignIn extends RefBaseGame {
    @RefField(iskey = true)
    public int id; // 唯一id
    public int Day; // 天数
    public SignInType Type; // 签到类型
    public List<Integer> UniformitemId; // 奖励ID
    public List<Integer> Count; // 奖励数量


    @RefField(isfield = false)
    public static int DailySignInMaxDay = 1;
    @RefField(isfield = false)
    public static int DailySignInMinDay = 1;
    @RefField(isfield = false)
    public static int DailySignInCount = 0;
    @RefField(isfield = false)
    public static int LoginInMaxDay = 1;//最大的登录天数
    @RefField(isfield = false)
    public static int SignInPrizeMaxDay = 1;

    @Override
    public boolean Assert() {
        if (id % 1000 != Day) {
            CommLogD.error("[DailySignIn]数据出错,ID%1000要等于day");
            return false;
        }
        if (Type == SignInType.SignIn) {
            DailySignInCount++;
            DailySignInMaxDay = Day > DailySignInMaxDay ? Day : DailySignInMaxDay;
            DailySignInMinDay = Day < DailySignInMinDay ? Day : DailySignInMinDay;
        }
        
        if (Type == SignInType.LoginIn) {
        	LoginInMaxDay = Day > LoginInMaxDay ? Day : LoginInMaxDay;
        }
        
//        if (Type == SignInType.SignInOpenServer && Day > SignInOpenServerMaxDay) {
//            SignInOpenServerMaxDay = Day;
//        }
//        if (Type == SignInType.SignInPrize && Day > SignInPrizeMaxDay) {
//            SignInPrizeMaxDay = Day;
//        }
//        if (!RefAssert.listSize(UniformitemId, Count)) {
//            return false;
//        }
//        if (!RefAssert.inRef(UniformitemId, RefUniformItem.class, "id")) {
//            return false;
//        }
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        if (DailySignInMinDay != 1) {
            CommLogD.error("[RefSignIn表DailySignIn]签到天数最小为1");
            return false;
        }


        if (DailySignInCount == 0) {
            CommLogD.error("[RefSignIn表DailySignIn]缺少数据,签到的记录数目为0");
            return false;
        }

        if (DailySignInMaxDay != DailySignInCount) {
            CommLogD.error("[RefSignIn表DailySignIn]活动数目出错,天数出错");
            return false;
        }
        return true;
    }
}
