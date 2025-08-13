package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.ActivityType;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

public class RefActivity extends RefBaseGame {

    @RefField(iskey = true)
    public ActivityType id; // 类型
    public int ActNo;// 活动编号
    public boolean Open; // 默认状态 0关闭 1开启
    public int BeginTime;// 开始时间
    public int EndTime;// 结束时间
    public int CloseTime;// 关闭时间
    public String MailTitle;// 邮件标题
    public String MailContent;// 邮件内容
    public String MailSender;// 邮件发送人
    public String Json; // 默认配置(json格式)

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
