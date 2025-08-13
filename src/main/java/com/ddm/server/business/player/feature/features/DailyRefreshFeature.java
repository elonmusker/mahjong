/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.business.player.feature.features;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.mgr.daily.IDailyRefresh;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefDailyPlayerRefresh;
import com.ddm.server.core.database.game.bo.DailyPlayerRefreshBO;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class DailyRefreshFeature extends IDailyRefresh<PlayerDailyRefresh> {

    private DailyPlayerRefreshBO bo = null;

    private Player player;

    public DailyRefreshFeature(Player player) {
        this.player = player;
        init();
    }

    public void init() {
        try {
            bo = BM.getBM(DailyPlayerRefreshBO.class).findOne("pid", player.getPid());
            if (null == bo) {
                bo = new DailyPlayerRefreshBO();
                bo.setPid(player.getPid());
                bo.insert();
            }
        } catch (Exception e) {
            CommLogD.error("load daily player refresh db error:", e);
        }

        reload();
    }

    // 重置存储的刷新时间
    @Override
    public synchronized void gm_reset() {
        bo.del();
        init();
    }

    // 重载配表
    @Override
    public synchronized void reload() {

        refreshList.clear();
        refreshMap.clear();

        boolean needSave = false; // 统一存一次，避免在初始化阶段，多次save
        try {
            for (RefDailyPlayerRefresh data : RefDataMgr.getAll(RefDailyPlayerRefresh.class).values()) {
                if (data.Index > bo.getIndexLastTimeSize()) {
                    CommLogD.error("reload RefDailyPlayerRefresh index:{} > {}", data.Index, bo.getIndexLastTimeSize());
                    continue;
                }
                
                PlayerDailyRefresh dailyRefresh = new PlayerDailyRefresh(data, this);
                // 这个逻辑在fixTime里有，这里是为了统一save bo，避免fixTime单独save字段
                if (dailyRefresh.getLastRefreshTime() == 0) {
                    needSave = true;
                    bo.setIndexLastTime(data.Index, dailyRefresh.getInitLastSec());
                } else {
                    dailyRefresh.fixTime();
                }
                refreshList.add(dailyRefresh);
                refreshMap.put(dailyRefresh.ref.getEventTypes(), dailyRefresh);
            }
        } catch (Exception e) {
            CommLogD.error("load daily player refresh db error:", e);
        }

        if (needSave)
            bo.saveAll();
    }

    @Override
    public int getLastRefreshTime(int index) {
        return bo.getIndexLastTime(index);
    }

    @Override
    public void setLastRefreshTime(int index, int nextRefreshTime) {
        bo.saveIndexLastTime(index, nextRefreshTime);
    }

    public Player getPlayer() {
        return player;
    }
}
