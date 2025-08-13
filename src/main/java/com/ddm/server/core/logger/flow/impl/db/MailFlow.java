package com.ddm.server.core.logger.flow.impl.db;

import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.logger.flow.db.DBFlowBase;
import com.ddm.server.core.server.ServerConfig;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MailFlow extends DBFlowBase {

    @DataBaseField(type = "bigint(20)", fieldname = "cid", comment = "玩家cid")
    private long cid = 0; // 玩家cid
    @DataBaseField(type = "bigint(20)", fieldname = "accountID", comment = "账号open_id")
    private long accountID = 0; // 账号open_id
    @DataBaseField(type = "int(11)", fieldname = "vip_level", comment = "VIP等级")
    private int vip_level = 0; // VIP等级
    @DataBaseField(type = "int(11)", fieldname = "level", comment = "队伍等级")
    private int level = 0; // 队伍等级
    @DataBaseField(type = "bigint(20)", fieldname = "mail_id", comment = "邮件实例ID")
    private long mail_id = 0; // 邮件实例ID
    @DataBaseField(type = "varchar(500)", fieldname = "title", comment = "邮件标题")
    private String title = ""; // 邮件标题
    @DataBaseField(type = "varchar(500)", fieldname = "item_ids", comment = "物品ID列表")
    private String item_ids = ""; // 物品ID列表
    @DataBaseField(type = "varchar(500)", fieldname = "item_nums", comment = "物品数量列表")
    private String item_nums = ""; // 物品数量列表
    @DataBaseField(type = "varchar(500)", fieldname = "sender", comment = "发送者")
    private String sender = ""; // 发送者
    @DataBaseField(type = "varchar(500)", fieldname = "type", comment = "类型：新增/领取")
    private String type = ""; // 类型：新增/领取

    public MailFlow() {
    }

    public MailFlow(long cid, long accountID, int vip_level, int level, long mail_id, String title, String item_ids, String item_nums, String sender, String type) {
        this.cid = cid;
        this.accountID = accountID;
        this.vip_level = vip_level;
        this.level = level;
        this.mail_id = mail_id;
        this.title = title;
        this.item_ids = item_ids;
        this.item_nums = item_nums;
        this.sender = sender;
        this.type = type;
    }

    public static String TABLE_NAME = "Mail";

    @Override
    public String getTableName() {
        return TABLE_NAME;
    }

    @Override
    public String getInsertSql() {
        return "INSERT INTO Mail"
                + "(`server_id`, `timestamp`, `date_time`, `cid`, `accountID`, `vip_level`, `level`, `mail_id`, `title`, `item_ids`, `item_nums`, `sender`, `type`)"
                + "values(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    public static String getCreateTableSQL() {
        String sql = "CREATE TABLE IF NOT EXISTS `Mail` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`server_id` int(11) NOT NULL DEFAULT '0' COMMENT '服务器ID',"
                + "`timestamp` int(11) NOT NULL DEFAULT '0' COMMENT '日志时间(时间戳)',"
				+ "`date_time` varchar(500) NOT NULL DEFAULT '20160801' COMMENT '日志时间(yyyymmdd)',"
                + "`cid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家cid',"
                + "`accountID` bigint(20) NOT NULL DEFAULT '0' COMMENT '账号open_id',"
                + "`vip_level` int(11) NOT NULL DEFAULT '0' COMMENT 'VIP等级',"
                + "`level` int(11) NOT NULL DEFAULT '0' COMMENT '队伍等级',"
                + "`mail_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件实例ID',"
                + "`title` varchar(500) NOT NULL DEFAULT '' COMMENT '邮件标题',"
                + "`item_ids` varchar(500) NOT NULL DEFAULT '' COMMENT '物品ID列表',"
                + "`item_nums` varchar(500) NOT NULL DEFAULT '' COMMENT '物品数量列表',"
                + "`sender` varchar(500) NOT NULL DEFAULT '' COMMENT '发送者',"
                + "`type` varchar(500) NOT NULL DEFAULT '' COMMENT '类型：新增/领取',"


                + "PRIMARY KEY (`id`)"
                + ") COMMENT='User Info 玩家邮件日志表' DEFAULT CHARSET=utf8";
        return sql;
    }

    @Override
    public void addToBatch(PreparedStatement pstmt) throws SQLException {
        pstmt.setInt(1, ServerConfig.ServerID());
        pstmt.setInt(2, CommTime.nowSecond());
		pstmt.setString(3, CommTime.getNowTimeStringYMD());
        pstmt.setLong(4, cid);
        pstmt.setLong(5, accountID);
        pstmt.setInt(6, vip_level);
        pstmt.setInt(7, level);
        pstmt.setLong(8, mail_id);
        pstmt.setString(9, title);
        pstmt.setString(10, item_ids);
        pstmt.setString(11, item_nums);
        pstmt.setString(12, sender);
        pstmt.setString(13, type);
    }
}
