package com.ddm.server.business.global.pvp;

import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.core.config.refdata.RefDataMgr;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class EncouterManager {

    public static enum NewsType {
        None, // 无
        Drop, // 掉落
        Rob, // 抢夺
        Open,// 开启宝藏
    }

    public static class EncouterNews {

        public NewsType type;
        public String player;
        public int treasureId;
        public int time;
    }

    private static EncouterManager instacne = null;

    public static EncouterManager getInstance() {
        if (instacne == null) {
            instacne = new EncouterManager();
        }
        return instacne;
    }

    private EncouterManager() {
        this.news = new LinkedList<>();
    }

    private LinkedList<EncouterNews> news;

    public void addNews(NewsType type, String player, int treasureId) {
        EncouterNews news = new EncouterNews();
        news.type = type;
        news.player = player;
        news.treasureId = treasureId;
        news.time = CommTime.nowSecond();

        this.news.add(news);
        if (this.news.size() > RefDataMgr.getFactor("Encouter_NewsSize", 30)) {
            this.news.poll();
        }
    }

    public List<EncouterNews> getEncouterNews() {
        return new ArrayList<>(this.news);
    }
}
