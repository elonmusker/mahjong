package com.ddm.server.core.network.proto;

import com.ddm.server.business.player.item.Reward;

public class OpenServerRankRewardInfo {
    int count;
    boolean isPicked;
    Reward reward;

    public OpenServerRankRewardInfo(int count, boolean isPicked) {
        this.count = count;
        this.isPicked = isPicked;
    }

    public OpenServerRankRewardInfo(int count, boolean isPicked, Reward reward) {
        this.count = count;
        this.isPicked = isPicked;
        this.reward = reward;
    }
}
