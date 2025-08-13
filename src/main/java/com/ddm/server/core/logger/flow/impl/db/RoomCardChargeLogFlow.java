package com.ddm.server.core.logger.flow.impl.db;

import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.logger.flow.db.DBFlowBase;
import com.ddm.server.core.server.ServerConfig;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RoomCardChargeLogFlow extends DBFlowBase {

    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家pid")
    private long pid = 0; // 玩家pid
    @DataBaseField(type = "int(11)", fieldname = "vip_level", comment = "VIP等级")
    private int vip_level = 0; // VIP等级
    @DataBaseField(type = "int(11)", fieldname = "level", comment = "队伍等级")
    private int level = 0; // 队伍等级
    @DataBaseField(type = "int(11)", fieldname = "reason", comment = "产生原因类型")
    private int reason = 0; // 产生原因类型
    @DataBaseField(type = "int(11)", fieldname = "num", comment = "数量")
    private int num = 0; // 数量
    @DataBaseField(type = "int(11)", fieldname = "cur_remainder", comment = "当前剩余")
    private int cur_remainder = 0; // 当前剩余
    @DataBaseField(type = "int(11)", fieldname = "pre_value", comment = "前值")
    private int pre_value = 0; // 前值
    @DataBaseField(type = "int(11)", fieldname = "type", comment = "类型(1:获得,2:消耗)")
    private int type = 0; // 类型(1:获得,2:消耗)

	@DataBaseField(type = "int(11)", fieldname = "referer", comment ="推荐人")
    private int referer;
    @DataBaseField(type = "bigint(20)", fieldname = "familyID", comment = "工会ID")
    private long familyID;
    @DataBaseField(type = "int(11)", fieldname = "onelevel_agents_id", comment ="一级代理ID")
    private int onelevel_agents_id;
    @DataBaseField(type = "int(11)", fieldname = "top_agents_id", comment ="顶级代理ID")
    private int top_agents_id;
    @DataBaseField(type = "int(11)", fieldname = "gameType", comment ="游戏类型")
    private int gameType;
    
    @DataBaseField(type = "int(11)", fieldname = "rechargeType", comment = "类型(1:直充,2:平台)")
    private int rechargeType = 0; // 类型(1:直充,2:平台)
    public RoomCardChargeLogFlow() {
    }

    public RoomCardChargeLogFlow(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type,int referer,long familyID,int onelevel_agents_id,int top_agents_id,int gameType,int rechargeType) {
        this.pid = pid;
        this.vip_level = vip_level;
        this.level = level;
        this.reason = reason;
        this.num = num;
        this.cur_remainder = cur_remainder;
        this.pre_value = pre_value;
        this.type = type;
        
        this.referer = referer;
        this.familyID = familyID;
        this.onelevel_agents_id = onelevel_agents_id;
        this.top_agents_id = top_agents_id;
        this.gameType = gameType;
        this.rechargeType = rechargeType;
    }

    public static String TABLE_NAME = "RoomCardChargeLog";

    @Override
    public String getTableName() {
        return TABLE_NAME;
    }

    @Override
    public String getInsertSql() {
        return "INSERT INTO RoomCardChargeLog"
                + "(`server_id`, `timestamp`, `date_time`, `pid`, `vip_level`, `level`, `reason`, `num`, `cur_remainder`, `pre_value`, `type`,`referer`,`familyID`,`onelevel_agents_id`,`top_agents_id`,`gameType`,`rechargeType`)"
                + "values(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?,?,?,?,?,?)";
    }

    public static String getCreateTableSQL() {
        String sql = "CREATE TABLE IF NOT EXISTS `RoomCardChargeLog` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`server_id` int(11) NOT NULL DEFAULT '0' COMMENT '服务器ID',"
                + "`timestamp` int(11) NOT NULL DEFAULT '0' COMMENT '日志时间(时间戳)',"
				+ "`date_time` varchar(500) NOT NULL DEFAULT '20160801' COMMENT '日志时间(yyyymmdd)',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家pid',"
                + "`vip_level` int(11) NOT NULL DEFAULT '0' COMMENT 'VIP等级',"
                + "`level` int(11) NOT NULL DEFAULT '0' COMMENT '队伍等级',"
                + "`reason` int(11) NOT NULL DEFAULT '0' COMMENT '产生原因类型',"
                + "`num` int(11) NOT NULL DEFAULT '0' COMMENT '数量',"
                + "`cur_remainder` int(11) NOT NULL DEFAULT '0' COMMENT '当前剩余',"
                + "`pre_value` int(11) NOT NULL DEFAULT '0' COMMENT '前值',"
                + "`type` int(11) NOT NULL DEFAULT '0' COMMENT '类型(1:获得,2:消耗)',"
                + "`referer` int(11) NOT NULL DEFAULT '0' COMMENT '推荐人',"
                + "`familyID` bigint(20) NOT NULL DEFAULT '0' COMMENT '工会ID',"
                + "`onelevel_agents_id` int(11) NOT NULL DEFAULT '0' COMMENT '一级代理ID',"
                + "`top_agents_id` int(11) NOT NULL DEFAULT '0' COMMENT '顶级代理ID',"
                + "`gameType` int(11) NOT NULL DEFAULT '-1' COMMENT '游戏类型',"
                + "`rechargeType` int(11) NOT NULL DEFAULT '0' COMMENT '类型(1:直充,2:平台)',"
                + "PRIMARY KEY (`id`),"
                + "KEY `PRD` (`pid`,`rechargeType`,`date_time`(255)) USING BTREE,"
                + "KEY `DTR` (`date_time`(255),`type`,`rechargeType`) USING BTREE"
                + ") COMMENT='Room Card 房卡消费日志' DEFAULT CHARSET=utf8";
        return sql;
    }

    @Override
    public void addToBatch(PreparedStatement pstmt) throws SQLException {
        pstmt.setInt(1, ServerConfig.ServerID());
        pstmt.setInt(2, CommTime.nowSecond());
		pstmt.setString(3, CommTime.getNowTimeStringYMD());
        pstmt.setLong(4, pid);
        pstmt.setInt(5, vip_level);
        pstmt.setInt(6, level);
        pstmt.setInt(7, reason);
        pstmt.setInt(8, num);
        pstmt.setInt(9, cur_remainder);
        pstmt.setInt(10, pre_value);
        pstmt.setInt(11, type);
        pstmt.setInt(12,referer);
        pstmt.setLong(13, familyID);
        pstmt.setInt(14, onelevel_agents_id);
        pstmt.setInt(15, top_agents_id);
        pstmt.setInt(16, gameType);
        pstmt.setInt(17, rechargeType);

        
    }
}
