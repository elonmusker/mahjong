/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.business.global.refresh;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.mgr.daily.IDailyRefresh;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefDailyWorldRefresh;
import com.ddm.server.core.database.game.bo.DailyWorldRefreshBO;

import java.util.List;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class WorldDailyRefreshContainer extends IDailyRefresh<WorldDailyRefresh> {

    private static WorldDailyRefreshContainer instance = new WorldDailyRefreshContainer();

    public static WorldDailyRefreshContainer getInstance() {
        return instance;
    }

    private DailyWorldRefreshBO bo = null;

    public WorldDailyRefreshContainer() {
        init();
    }

    public void init() {
        try {
            List<DailyWorldRefreshBO> bos = BM.getBM(DailyWorldRefreshBO.class).findAll();
            if (0 == bos.size()) {
                bo = new DailyWorldRefreshBO();
                bo.setServerStart(CommTime.getTodayZeroClockS());
                bo.insert();

            } else {
                bo = bos.get(0);
            }
        } catch (Exception e) {
            CommLogD.error("load daily world refresh db error:", e);
        }

        reload();
    }

    // 重置存储的刷新时间
    @Override
    public synchronized void gm_reset() {
        BM.getBM(DailyWorldRefreshBO.class).delAll();
        init();
    }

    // 重载配表
    @Override
    public synchronized void reload() {
        CommLogD.warn("WorldDailyRefreshMgr reload!!!");

        refreshList.clear();
        refreshMap.clear();

        try {
            for (RefDailyWorldRefresh data : RefDataMgr.getAll(RefDailyWorldRefresh.class).values()) {
                if (data.Index > bo.getIndexLastTimeSize()) {
                    CommLogD.error("reload RefDailyWorldRefresh index:{} > {}", data.Index, bo.getIndexLastTimeSize());
                    continue;
                }

                WorldDailyRefresh dailyRefresh = new WorldDailyRefresh(data, this);
                dailyRefresh.fixTime();
                refreshList.add(dailyRefresh);
                refreshMap.put(dailyRefresh.ref.getEventTypes(), dailyRefresh);
            }
        } catch (Exception e) {
            CommLogD.error("load daily world refresh db error:", e);
        }
    }

    @Override
    public int getLastRefreshTime(int index) {
        return bo.getIndexLastTime(index);
    }

    @Override
    public void setLastRefreshTime(int index, int nextRefreshTime) {
        bo.saveIndexLastTime(index, nextRefreshTime);
        // CommLogD.info(String.format("SetLastRefreshTime 【index:%s】time:%s", index,
        // CommTime.getTimeStringS(nextRefreshTime)));
    }
}
