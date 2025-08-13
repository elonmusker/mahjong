package com.ddm.server.business.global.gmmail;

import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.http.server.HttpUtils;
import com.ddm.server.business.player.item.Reward;
import com.ddm.server.core.database.game.bo.FixedTimeMailBO;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;

/**
 * 邮件管理数据类
 * 
 * 
 * @date 2016年2月14日
 */
public class TimerMailMgr {

    private static TimerMailMgr instance = new TimerMailMgr();

    public static TimerMailMgr getInstance() {
        return instance;
    }

    // 定时邮件列表
    public List<FixedTimeMailBO> timerMailList = Lists.newArrayList();

    public void init() {
        timerMailList = BM.getBM(FixedTimeMailBO.class).findAll();
        // 定期发送
        SyncTaskManager.schedule(1 * 1000, () -> {
            check2sendMail();
            return true;
        });
    }

    /**
     * 定时邮件列表
     */
    public JsonArray timerMailList() {
        JsonArray mailArray = new JsonArray();
        for (FixedTimeMailBO bo : this.timerMailList) {
            if (bo.getBeginTime() + bo.getCyclesNum() * CommTime.DaySec < CommTime.nowSecond()) {
                continue;
            }
            JsonObject mailObj = new JsonObject();
            mailObj.addProperty("mailid", bo.getMailId());
            mailObj.addProperty("name", bo.getSenderName());
            mailObj.addProperty("title", bo.getTitle());
            mailObj.addProperty("content", bo.getContent());
            JsonArray itemArray = new JsonArray();
            if (bo.getUniformIDList() != null && bo.getUniformIDList().length() > 0) {
                List<Integer> unifromIds = StringUtils.string2Integer(bo.getUniformIDList());
                List<Integer> itemCounts = StringUtils.string2Integer(bo.getUniformCountList());
                for (int index = 0; index < unifromIds.size(); index++) {
                    JsonObject itemObj = new JsonObject();
                    itemObj.addProperty("uniformId", unifromIds.get(index));
                    itemObj.addProperty("count", itemCounts.get(index));
                    itemArray.add(itemObj);
                }
            }
            mailObj.add("item", itemArray);
            mailObj.addProperty("begintime", CommTime.getTimeString(bo.getBeginTime()));
            mailObj.addProperty("cycles", bo.getCyclesNum());
            mailArray.add(mailObj);
        }
        return mailArray;
    }

    /**
     * 新增定时邮件
     * 
     * @param json
     * @throws Exception
     */
    public long addTimerMail(JsonObject json) throws Exception {
        Reward reward = new Reward(HttpUtils.getJsonArray(json, "itemlist"));
        // 循环次数
        int cycles = HttpUtils.getInt(json, "cycles");
        if (cycles < 1) {
            cycles = 1;
        }
        FixedTimeMailBO bo = new FixedTimeMailBO();
        bo.setMailId(HttpUtils.getLong(json, "mailid"));
        bo.setSenderName(HttpUtils.getString(json, "name"));
        bo.setTitle(HttpUtils.getString(json, "title"));
        bo.setContent(HttpUtils.getString(json, "content"));
        bo.setUniformIDList(reward.uniformItemIds());
        bo.setUniformCountList(reward.uniformItemCounts());
        bo.setBeginTime(HttpUtils.getTime(json, "begintime"));
        bo.setCyclesNum(cycles);
        bo.insert();
        synchronized (this) {
            this.timerMailList.add(bo);
        }
        return bo.getId();
    }

    /**
     * 删除定时邮件
     * 
     * @param mailId
     * @return
     */
    public void delTimerMail(long mailId) {
        FixedTimeMailBO find = null;
        for (FixedTimeMailBO bo : this.timerMailList) {
            if (bo.getMailId() == mailId) {
                find = bo;
                break;
            }
        }
        if (find == null) {
            return;
        }
        synchronized (this) {
            this.timerMailList.remove(find);
            find.del();
        }
    }

    /**
     * 定时发送管理
     */
    public void check2sendMail() {
        List<FixedTimeMailBO> list = null;
        synchronized (this) {
            list = Lists.newArrayList(this.timerMailList);
        }
        int nowSecond = CommTime.nowSecond();
        // 循环选取
        for (FixedTimeMailBO bo : list) {
            int beginTime = bo.getBeginTime();
            // 设置时间未到
            if (beginTime > nowSecond) {
                continue;
            }
            int hasSendNum = bo.getHasSendNum();
            // 发送次数已满
            if (hasSendNum >= bo.getCyclesNum()) {
                continue;
            }
            if (beginTime + hasSendNum * CommTime.DaySec > nowSecond) {
                continue;
            }
            // 设置下次发送
            bo.saveHasSendNum(hasSendNum + 1);
            // 发送全局邮件
            MailCenter.getInstance().sendGlobalMail(bo.getSenderName(), bo.getTitle(), bo.getContent(), 0, 0, bo.getUniformIDList(), bo.getUniformCountList());
        }
    }
}
