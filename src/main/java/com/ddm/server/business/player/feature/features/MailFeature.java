package com.ddm.server.business.player.feature.features;

import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.Lists;
import com.ddm.server.business.global.gmmail.MailCenter;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.Feature;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.database.game.bo.GlobalMailBO;
import com.ddm.server.core.database.game.bo.PlayerMailBO;
import com.ddm.server.core.network.proto.MailInfo;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年2月15日
 */
public class MailFeature extends Feature {

    public MailFeature(Player owner) {
        super(owner);
    }

    public final Map<Long, PlayerMailBO> mailMap = new ConcurrentHashMap<>();

    @Override
    public void loadDB() {
        this.mailMap.clear();
        MailCenter logic = MailCenter.getInstance();
        List<PlayerMailBO> boList = logic.loadPrivateMail(player.getPid());
        for (PlayerMailBO bo : boList) {
            this.mailMap.put(bo.getId(), bo);
        }
        logic.delPrivateMail(player.getPid());
    }

    /**
     * 领取全局邮件
     */
    public void onConnect() {
        achieveGlobalMail();
    }

    /**
     * 领取全局邮件[多处调用需加锁保护]
     */
    public void achieveGlobalMail() {
        synchronized (this) {
            // 当前系统时间
            int curTime = CommTime.nowSecond();
            // 玩家创建时间
            int playerCreateTime = (int) (player.getPlayerBO().getCreateTime()/1000);
            // 当前领取ID
            long oldCheckId = 0;
            // 新的领取ID
            long newCheckId = oldCheckId;
            // 全局邮件
            List<GlobalMailBO> gms = MailCenter.getInstance().getGlobalMailList();
            // 倒序拉取
            for (int index = gms.size() - 1; index >= 0; index--) {
                GlobalMailBO bo = gms.get(index);
                // 邮件Id小于玩家拥有的邮件Id,则不添加邮件
                if (bo.getId() <= oldCheckId) {
                    break;
                }
                // 邮件建立时间比建号时间早,则不添加邮件
                if (bo.getCreateTime() < playerCreateTime) {
                    continue;
                }
                // 邮件建立时间+保留时间小于当前时间,则邮件过期,则不添加邮件
                if (bo.getCreateTime() + bo.getExistTime() < curTime) {
                    continue;
                }
                // 玩家邮件
                PlayerMailBO pmail = new PlayerMailBO();
                pmail.setPid(player.getPid());
                pmail.setSenderName(bo.getSenderName());
                pmail.setTitle(bo.getTitle());
                pmail.setContent(bo.getContent());
                pmail.setCreateTime(bo.getCreateTime());
                pmail.setExistTime(bo.getExistTime());
                pmail.setPickUpExistTime(bo.getPickUpExistTime());
                pmail.setUniformIDList(bo.getUniformIDList());
                pmail.setUniformCountList(bo.getUniformCountList());
                pmail.setGlobalMailID(bo.getId());
                // 保存邮件
                pmail.insert();
                // 缓存邮件
                addMail(pmail);
                // 新的领取ID
                newCheckId = Math.max(newCheckId, pmail.getGlobalMailID());
            }
            if (oldCheckId != newCheckId) {
                player.getFeature(PlayerCurrency.class).updateMaxGlobalMailID(newCheckId);
            }
        }
    }

    /**
     * 邮件生存时间
     * 
     * @param bo
     * @return
     */
    private int getExistTime(PlayerMailBO bo) {
        if (bo.getPickUpTime() == 0) {
            return bo.getCreateTime() + bo.getExistTime();
        }
        return bo.getPickUpTime() + bo.getPickUpExistTime();
    }

    /**
     * 新增邮件
     * 
     * @param bo
     */
    public void addMail(PlayerMailBO bo) {
        this.mailMap.put(bo.getId(), bo);
        player.pushProto("addMail", parseToProto(bo));
    }

    /**
     * 删除邮件
     * 
     * @param bo
     */
    public void removeMail(PlayerMailBO bo) {
        this.mailMap.remove(bo.getId());
        bo.del();
    }

    /**
     * 请求列表
     * 
     * @return
     */
    public List<MailInfo> cmd_getMailList() {
        List<PlayerMailBO> mailList = Lists.newArrayList();
        List<PlayerMailBO> overdueMailList = Lists.newArrayList();
        // 当前时间
        int curTime = CommTime.nowSecond();
        // 分类处理
        for (PlayerMailBO bo : this.mailMap.values()) {
            int maxExistTime = getExistTime(bo);
            if (maxExistTime < curTime) {
                overdueMailList.add(bo);
                continue;
            }
            mailList.add(bo);
        }
        // 排序：可领取->剩余时间
        Collections.sort(mailList, (PlayerMailBO o1, PlayerMailBO o2) -> {
            if (o2.getPickUpTime() == 0 && o1.getPickUpTime() != 0) {
                return 1;
            } else if (o2.getPickUpTime() != 0 && o1.getPickUpTime() == 0) {
                return -1;
            }
            int o1Max = getExistTime(o1);
            int o2Max = getExistTime(o2);
            return o1Max - o2Max;
        });
        // 选取前50条
        int MaxMailCount = RefDataMgr.getFactor("MaxMailCount", 50);
        if (mailList.size() >= MaxMailCount) {
            mailList = mailList.subList(0, MaxMailCount);
        }
        // 清除过期邮件
        for (PlayerMailBO bo : overdueMailList) {
            removeMail(bo);
        }
        // 封装邮件列表
        List<MailInfo> protoList = Lists.newArrayList();
        for (PlayerMailBO bo : mailList) {
            protoList.add(parseToProto(bo));
        }
        return protoList;
    }

//    /**
//     * 领取指定邮件
//     * 
//     * @param mailId
//     * @param response
//     */
//    public void pickUpMail(long mailId, WebSocketRequest request) {
//        PlayerMailBO PlayerMailBO = this.mailMap.get(mailId);
//        if (PlayerMailBO == null) {
//            request.error(ErrorCode.NotAllow, "没有找到邮件，邮件id:" + mailId);
//            return;
//        }
//        if (PlayerMailBO.getPickUpTime() != 0) {
//            request.error(ErrorCode.NotAllow, "邮件已领取，邮件id:%s,领取时间%s", mailId, PlayerMailBO.getPickUpTime());
//            return;
//        }
//
//        request.response(pickUp(mailId));
//    }
//
//    /**
//     * 领取所有邮件
//     * 
//     * @param response
//     */
//    public void pickUpAllReward(WebSocketRequest request) {
//        if (this.mailMap.isEmpty()) {
//            request.error(ErrorCode.NotAllow, "邮箱里没有邮件");
//            return;
//        }
//        List<MailInfo> protoList = Lists.newArrayList();
//        for (PlayerMailBO bo : this.mailMap.values()) {
//            if ("".equals(bo.getUniformIDList())) {
//                continue;
//            }
//            if (bo.getPickUpTime() != 0) {
//                continue;
//            }
//            protoList.add(pickUp(bo.getId()));
//        }
//        request.response(protoList);
//    }

//    /**
//     * 领取邮件，信息邮件添加领取时间，奖励邮件，得到奖励，删除邮件
//     * 
//     * @param mailId
//     */
//    private core.network.proto.MailInfo pickUp(long mailId) {
//        PlayerMailBO bo = this.mailMap.get(mailId);
//        MailInfo mailInfo = new MailInfo(bo);
//
//        // 物品信息
//        List<Integer> idList = CommString.getIntegerList(bo.getUniformIDList(), ";");
//        List<Integer> countList = CommString.getIntegerList(bo.getUniformCountList(), ";");
//        // 奖励信息
//        Reward reward = null;
//        if (idList.size() != 0) {
//            reward = new Reward(idList, countList);
//        }
//        if (reward != null) {
//            player.getFeature(PlayerItem.class).gain(reward, ItemFlow.Mail);
//        } else {
//
//        }
//        // 领取后没有存活时间，立即删除
//        if (bo.getPickUpExistTime() == 0) {
//            removeMail(bo);
//            mailInfo.setLeftTime(0);
//        } else { // 更新时间
//            int nowSecond = CommTime.nowSecond();
//            bo.savePickUpTime(nowSecond);
//            int leftTime = getExistTime(bo) - nowSecond;
//            mailInfo.setPickUpTime(nowSecond);
//            mailInfo.setLeftTime(Math.max(0, leftTime));
//        }
//        // 封装结果
//
//        return mailInfo;
//    }

    /**
     * 封装邮件信息
     * 
     * @param bo
     * @return
     */
    public MailInfo parseToProto(PlayerMailBO bo) {
        MailInfo mailInfo = new MailInfo(bo);
        int leftTime = getExistTime(bo) - CommTime.nowSecond();
        mailInfo.setLeftTime(leftTime);

        return mailInfo;
    }
}
