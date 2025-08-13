/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.core.config.refdata;

import com.ddm.common.server.common.data.AbstractRefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefBaseGame;

import java.io.File;
import java.net.URL;
import java.util.Objects;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 *
 * @date 2016年1月12日
 */
public class RefDataMgr extends AbstractRefDataMgr {

    private static final String Defaule_RefData_Path = "data" + File.separatorChar + "refData";
    private String _refPath = System.getProperty("GameServer.RefPath", Defaule_RefData_Path);

    private static RefDataMgr _instance = new RefDataMgr();

    public static RefDataMgr getInstance() {
        return _instance;
    }

    @Override
    protected void onCustomLoad() {
        load(RefBaseGame.class);
    }

    @Override
    public String getRefPath() {
        return "./configs/client";
    }

    @Override
    protected boolean assertAll() {
        return true;
    }
}
