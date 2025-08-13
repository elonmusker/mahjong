package com.ddm.server.core.logger.flow.impl.db;

import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.logger.flow.db.DBFlowBase;
import com.ddm.server.core.server.ServerConfig;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PlayerOnLineChargeLogFlow extends DBFlowBase {

    @DataBaseField(type = "int(11)", fieldname = "onlineCount", comment = "在线人数")
    private int onlineCount = 0; // 在线人数

    public PlayerOnLineChargeLogFlow() {
    }

    public PlayerOnLineChargeLogFlow(int onlineCount) {
        this.onlineCount = onlineCount;
    }

    public static String TABLE_NAME = "PlayerOnLineChargeLog";

    @Override
    public String getTableName() {
        return TABLE_NAME;
    }

    @Override
    public String getInsertSql() {
        return "INSERT INTO PlayerOnLineChargeLog"
                + "(`server_id`, `timestamp`, `date_time`, `onlineCount`)"
                + "values(?, ?, ?, ?)";
    }

    public static String getCreateTableSQL() {
        String sql = "CREATE TABLE IF NOT EXISTS `PlayerOnLineChargeLog` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`server_id` int(11) NOT NULL DEFAULT '0' COMMENT '服务器ID',"
                + "`timestamp` int(11) NOT NULL DEFAULT '0' COMMENT '日志时间(时间戳)',"
				+ "`date_time` varchar(500) NOT NULL DEFAULT '20160801' COMMENT '日志时间(yyyymmdd)',"
                + "`onlineCount` int(11) NOT NULL DEFAULT '0' COMMENT '在线人数',"


                + "PRIMARY KEY (`id`)"
                + ") COMMENT='Player Online 在线人数' DEFAULT CHARSET=utf8";
        return sql;
    }

    @Override
    public void addToBatch(PreparedStatement pstmt) throws SQLException {
        pstmt.setInt(1, ServerConfig.ServerID());
        pstmt.setInt(2, CommTime.nowSecond());
		pstmt.setString(3, CommTime.getNowTimeStringYMD());
        pstmt.setInt(4, onlineCount);
    }
}
