package com.ddm.server.business.global.refresh;

import BaseTask.SyncTask.SyncTask;
import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;

import java.util.LinkedList;
import java.util.List;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class RefreshMgr {

    public static int INTERVAL = 3 * 1000;
    private static RefreshMgr instance = new RefreshMgr();
    public List<Long> cids = new LinkedList<>(); // 缓存正在处理的玩家对象

    public static RefreshMgr getInstance() {
        return instance;
    }

    /**
     * 如果一轮没有执行完，则立即重新注册任务继续执行
     * 执行完一轮等待间隔进入下一轮
     */
    public void init() {
        SyncTaskManager.task(new SyncTask() {

            @Override
            public void run() {
                int wait = INTERVAL;
                try {
                    wait = process();
                } catch (Exception e) {
                    CommLogD.error("RefreshMgr.init", e);
                }
                SyncTaskManager.task(this, wait);
            }
        }, INTERVAL);
    }

    public void gm_reset() {
        WorldDailyRefreshContainer.getInstance().gm_reset();
        for (Player player : PlayerMgr.getInstance().getOnlinePlayers()) {
            if (player.isDailyRefreshLoaded())
                player.getDailyRefreshFeature().gm_reset();
        }
    }

    public void reload() {
        WorldDailyRefreshContainer.getInstance().reload();
        for (Player player : PlayerMgr.getInstance().getOnlinePlayers()) {
            if (player.isDailyRefreshLoaded())
                player.getDailyRefreshFeature().reload();
        }
    }

    public int process() {
        // TODO 增加服务器停服情况下的处理
        // if (!ServerControl.getInstance().isRunning())
        // return 0;

        int curSec = CommTime.nowSecond();

        /// 进入一次轮循环中
        if (this.cids.size() > 0) {
            int cnt = 0;
            while (this.cids.size() > 0 && cnt < 10) {
                cnt += 1;
                Long cid = this.cids.remove(0);
                try {
                    checkPlayer(cid, curSec);
                } catch (Exception e) {
                    CommLogD.error("refresh cid:{}", cid, e);
                }
            }
        }

        /// 新一轮刷新
        else {
            // 1. 全局刷新
            try {
                checkGlobal(curSec);
            } catch (Exception e) {
                throw (e);
            }
            // 2. 记录单人刷新名单
            this.cids.addAll(PlayerMgr.getInstance().getOnlinePlayerIDList());
        }

        if (this.cids.size() > 0)
            return 0;

        int wait = 20;
        int next = (curSec + 20) % 60;

        if (next != 0 && next < 20) {// 保证触发每分钟的刷新
            wait = 20 - next;
        }
        return wait * 1000;
    }

    public void checkGlobal(int curSec) {
        WorldDailyRefreshContainer.getInstance().process(curSec);
    }

    public void checkPlayer(final long cid, final int curSec) {
        SyncTaskManager.task(() -> {
            Player player = PlayerMgr.getInstance().getOnlinePlayerByPid(cid);
            if (null == player)
                return;

            player.getDailyRefreshFeature().process(curSec);
        });
    }
}
