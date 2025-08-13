package com.ddm.server.core.logger.flow.impl;

import com.ddm.common.cenum.ConstEnum;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.RedisUtil;
import com.ddm.server.core.logger.flow.GameFlowLogger;
import com.ddm.server.core.server.ServerConfig;
import com.google.gson.JsonObject;
import redis.clients.jedis.Jedis;

public class RedisFlowLogger extends GameFlowLogger {

    public boolean isOpen() {
        String ADDR = System.getProperty("Redis.ADDR");
        return ADDR != null && !ADDR.trim().isEmpty();
    }

    @Override
    public void crystalChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        Jedis jedis = RedisUtil.getJedis();
        try {
            JsonObject param = new JsonObject();
            param.addProperty("srv", "4177");
            param.addProperty("type", ConstEnum.ResOpType.values()[type].toString());
            param.addProperty("@timestamp", CommTime.nowSecond());
            param.addProperty("MoneyType", "元宝");
            param.addProperty("MoneyNum", num);
            param.addProperty("cur_value", cur_remainder);
            param.addProperty("pre_value", pre_value);
            param.addProperty("Reason", "" + reason);
            param.addProperty("RoleID", pid);
            param.addProperty("ServerID", ServerConfig.ServerID());
            jedis.rpush(System.getProperty("Redis.KEY"), param.toString());
        } catch (Exception e) {
            CommLogD.warn("元宝日志发送失败:{}", e.toString());
        } finally {
            RedisUtil.returnResource(jedis);
        }
    }

}