package com.ddm.server.core.logger.flow.impl.db;

import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.logger.flow.db.DBFlowBase;
import com.ddm.server.core.server.ServerConfig;

import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * 玩家房间日志
 * 统计开房次数、游戏总局数、平均局数
 * @author Administrator
 *
 */
public class PlayerRoomLogFlow extends DBFlowBase {

    @DataBaseField(type = "bigint(20)", fieldname = "ownner_id", comment = "房主ID")
    private long ownner_id = 0; // 房主ID
    @DataBaseField(type = "bigint(20)", fieldname = "room_id", comment = "房间ID")
    private long room_id = 0; //玩家注册时间
    @DataBaseField(type = "int(11)", fieldname = "set_count", comment = "局数")
    private int set_count = 0; //是否试玩

    public PlayerRoomLogFlow() {
    }

    public PlayerRoomLogFlow(long ownner_id, long room_id, int set_count) {
        this.ownner_id = ownner_id;
        this.room_id = room_id;
        this.set_count = set_count;
    }

    public static String TABLE_NAME = "PlayerRoomLog";

    @Override
    public String getTableName() {
        return TABLE_NAME;
    }

    @Override
    public String getInsertSql() {
        return "INSERT INTO PlayerRoomLog"
                + "(`server_id`, `timestamp`, `date_time`, `ownner_id`, `room_id`, `set_count`)"
                + "values(?, ?, ?, ?, ?, ?)";
    }

    public static String getCreateTableSQL() {
        String sql = "CREATE TABLE IF NOT EXISTS `PlayerRoomLog` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`server_id` int(11) NOT NULL DEFAULT '0' COMMENT '服务器ID',"
                + "`timestamp` int(11) NOT NULL DEFAULT '0' COMMENT '日志时间(时间戳)',"
				+ "`date_time` varchar(500) NOT NULL DEFAULT '20160801' COMMENT '日志时间(yyyymmdd)',"
                + "`ownner_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '房主ID',"
                + "`room_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '房间ID',"
                + "`set_count` int(11) NOT NULL DEFAULT '0' COMMENT '局数',"            
                +"PRIMARY KEY (`id`),"
                +"KEY `DT` (`date_time`(15))"
                + ") COMMENT='玩家房间日志' DEFAULT CHARSET=utf8";
        return sql;
    }

    @Override
    public void addToBatch(PreparedStatement pstmt) throws SQLException {
        pstmt.setInt(1, ServerConfig.ServerID());
        pstmt.setInt(2, CommTime.nowSecond());
		pstmt.setString(3, CommTime.getNowTimeStringYMD());
        pstmt.setLong(4, ownner_id);
        pstmt.setLong(5, room_id);
        pstmt.setInt(6, set_count);
    }
}
