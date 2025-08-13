package com.ddm.server.core.logger.flow.impl.db;

import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.logger.flow.db.DBFlowBase;
import com.ddm.server.core.server.ServerConfig;

import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * 玩家数据日志
 * 该表可以统计，注册用户、试玩、日活跃、试玩比例、老用户登录人数、老玩家比例、次日留存、7日留存、30日留存
 * @author Administrator
 *
 */
public class PlayerDataLogFlow extends DBFlowBase {

    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家pid")
    private long pid = 0; // 玩家pid
    @DataBaseField(type = "bigint(20)", fieldname = "reg_time", comment = "玩家注册时间")
    private long reg_time = 0; //玩家注册时间
    @DataBaseField(type = "int(11)", fieldname = "trial_mark", comment = "试玩标记（1、试玩）")
    private int trial_mark = 0; //是否试玩

    public PlayerDataLogFlow() {
    }

    public PlayerDataLogFlow(long pid, long reg_time, int trial_mark) {
        this.pid = pid;
        this.reg_time = reg_time;
        this.trial_mark = trial_mark;
    }

    public static String TABLE_NAME = "PlayerDataLog";

    @Override
    public String getTableName() {
        return TABLE_NAME;
    }

    @Override
    public String getInsertSql() {
        return "INSERT INTO PlayerDataLog"
                + "(`server_id`, `timestamp`, `date_time`, `pid`, `reg_time`, `trial_mark`)"
                + "values(?, ?, ?, ?, ?, ?)";
    }

    public static String getCreateTableSQL() {
        String sql = "CREATE TABLE IF NOT EXISTS `PlayerDataLog` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`server_id` int(11) NOT NULL DEFAULT '0' COMMENT '服务器ID',"
                + "`timestamp` int(11) NOT NULL DEFAULT '0' COMMENT '日志时间(时间戳)',"
				+ "`date_time` varchar(500) NOT NULL DEFAULT '20160801' COMMENT '日志时间(yyyymmdd)',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家pid',"
                + "`reg_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家注册时间',"
                + "`trial_mark` int(11) NOT NULL DEFAULT '0' COMMENT '试玩标记',"
                +"PRIMARY KEY (`id`),"
                +"KEY `DT_TM` (`date_time`(15),`trial_mark`),"
                +"KEY `RT` (`reg_time`)"
                + ") COMMENT='玩家数据日志' DEFAULT CHARSET=utf8";
        return sql;
    }

    @Override
    public void addToBatch(PreparedStatement pstmt) throws SQLException {
        pstmt.setInt(1, ServerConfig.ServerID());
        pstmt.setInt(2, CommTime.nowSecond());
		pstmt.setString(3, CommTime.getNowTimeStringYMD());
        pstmt.setLong(4, pid);
        pstmt.setLong(5, reg_time);
        pstmt.setInt(6, trial_mark);
    }
}
