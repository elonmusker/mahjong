/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.utils.Random;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author blade
 */
public class RefRobot extends RefBaseGame {

    @RefField(iskey = true)
    public int id; //
    public int Count; // 数量
    public int VIP; // 等级
    public int Level; // 等级
    public int DungeonLevel; // 副本初始等级
    public List<Integer> Characters1; // 模拟生成的队伍配置1
    public List<Integer> Characters2; // 模拟生成的队伍配置2
    public List<Integer> Characters3; // 模拟生成的队伍配置3
    public List<Integer> Characters4; // 模拟生成的队伍配置4
    public List<Integer> Characters5; // 模拟生成的队伍配置5

    public List<Integer> randTeam() {
        List<List<Integer>> teams = new ArrayList<>();
        if (!Characters1.isEmpty())
            teams.add(Characters1);

        if (!Characters2.isEmpty())
            teams.add(Characters2);

        if (!Characters3.isEmpty())
            teams.add(Characters3);

        if (!Characters4.isEmpty())
            teams.add(Characters4);

        if (!Characters5.isEmpty())
            teams.add(Characters5);
        return teams.get(Random.nextInt(teams.size()));
    }

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }

}
