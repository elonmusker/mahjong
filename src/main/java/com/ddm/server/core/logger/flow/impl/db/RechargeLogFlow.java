package com.ddm.server.core.logger.flow.impl.db;

import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.logger.flow.db.DBFlowBase;
import com.ddm.server.core.server.ServerConfig;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RechargeLogFlow extends DBFlowBase {

    @DataBaseField(type = "bigint(20)", fieldname = "cid", comment = "玩家cid")
    private long cid = 0; // 玩家cid
    @DataBaseField(type = "bigint(20)", fieldname = "accountID", comment = "账号open_id")
    private long accountID = 0; // 账号open_id
    @DataBaseField(type = "int(11)", fieldname = "vip_level", comment = "VIP等级")
    private int vip_level = 0; // VIP等级
    @DataBaseField(type = "int(11)", fieldname = "level", comment = "队伍等级")
    private int level = 0; // 队伍等级
    @DataBaseField(type = "varchar(500)", fieldname = "order_id", comment = "订单号")
    private String order_id = ""; // 订单号
    @DataBaseField(type = "varchar(500)", fieldname = "tp_order_id", comment = "第三方订单号")
    private String tp_order_id = ""; // 第三方订单号
    @DataBaseField(type = "varchar(500)", fieldname = "goods_id", comment = "充值货物ID")
    private String goods_id = ""; // 充值货物ID
    @DataBaseField(type = "int(11)", fieldname = "money", comment = "充值金额")
    private int money = 0; // 充值金额
    @DataBaseField(type = "int(11)", fieldname = "coin_num", comment = "货币数量")
    private int coin_num = 0; // 货币数量
    @DataBaseField(type = "varchar(500)", fieldname = "status", comment = "充值状态")
    private String status = ""; // 充值状态
    @DataBaseField(type = "int(11)", fieldname = "pay_time", comment = "充值时间")
    private int pay_time = 0; // 充值时间
    @DataBaseField(type = "varchar(500)", fieldname = "pay_time_date", comment = "充值时间date")
    private String pay_time_date = ""; // 充值时间date
    @DataBaseField(type = "int(11)", fieldname = "order_time", comment = "下单时间")
    private int order_time = 0; // 下单时间
    @DataBaseField(type = "varchar(500)", fieldname = "order_time_date", comment = "下单时间date")
    private String order_time_date = ""; // 下单时间date
    @DataBaseField(type = "varchar(500)", fieldname = "adfrom", comment = "渠道")
    private String adfrom = ""; // 渠道
    @DataBaseField(type = "varchar(500)", fieldname = "adfrom2", comment = "二级渠道")
    private String adfrom2 = ""; // 二级渠道
    @DataBaseField(type = "varchar(500)", fieldname = "ar_ip", comment = "账号注册IP")
    private String ar_ip = ""; // 账号注册IP
    @DataBaseField(type = "int(11)", fieldname = "ar_time", comment = "账号注册时间")
    private int ar_time = 0; // 账号注册时间
    @DataBaseField(type = "varchar(500)", fieldname = "ar_time_date", comment = "账号注册时间date")
    private String ar_time_date = ""; // 账号注册时间date
    @DataBaseField(type = "varchar(500)", fieldname = "adid", comment = "设备ID")
    private String adid = ""; // 设备ID

	@DataBaseField(type = "int(11)", fieldname = "referer", comment ="推荐人")
    private int referer;
    @DataBaseField(type = "bigint(20)", fieldname = "familyID", comment = "工会ID")
    private long familyID;
    @DataBaseField(type = "int(11)", fieldname = "onelevel_agents_id", comment ="一级代理ID")
    private int onelevel_agents_id;
    @DataBaseField(type = "int(11)", fieldname = "top_agents_id", comment ="顶级代理ID")
    private int top_agents_id;
    
    public RechargeLogFlow() {
    }

    public RechargeLogFlow(long cid, long accountID, int vip_level, int level, String order_id, String tp_order_id, String goods_id, int money, int coin_num, String status, int pay_time, String pay_time_date, int order_time, String order_time_date, String adfrom, String adfrom2, String ar_ip, int ar_time, String ar_time_date, String adid,int referer,long familyID,int onelevel_agents_id,int top_agents_id) {
        this.cid = cid;
        this.accountID = accountID;
        this.vip_level = vip_level;
        this.level = level;
        this.order_id = order_id;
        this.tp_order_id = tp_order_id;
        this.goods_id = goods_id;
        this.money = money;
        this.coin_num = coin_num;
        this.status = status;
        this.pay_time = pay_time;
        this.pay_time_date = pay_time_date;
        this.order_time = order_time;
        this.order_time_date = order_time_date;
        this.adfrom = adfrom;
        this.adfrom2 = adfrom2;
        this.ar_ip = ar_ip;
        this.ar_time = ar_time;
        this.ar_time_date = ar_time_date;
        this.adid = adid;
        
        this.referer = referer;
        this.familyID = familyID;
        this.onelevel_agents_id = onelevel_agents_id;
        this.top_agents_id = top_agents_id;
    }

    public static String TABLE_NAME = "RechargeLog";

    @Override
    public String getTableName() {
        return TABLE_NAME;
    }

    @Override
    public String getInsertSql() {
        return "INSERT INTO RechargeLog"
                + "(`server_id`, `timestamp`, `date_time`, `cid`, `accountID`, `vip_level`, `level`, `order_id`, `tp_order_id`, `goods_id`, `money`, `coin_num`, `status`, `pay_time`, `pay_time_date`, `order_time`, `order_time_date`, `adfrom`, `adfrom2`, `ar_ip`, `ar_time`, `ar_time_date`, `adid`,`referer`,`familyID`,`onelevel_agents_id`,`top_agents_id`)"
                + "values(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?,?,?,?)";
    }

    public static String getCreateTableSQL() {
        String sql = "CREATE TABLE IF NOT EXISTS `RechargeLog` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`server_id` int(11) NOT NULL DEFAULT '0' COMMENT '服务器ID',"
                + "`timestamp` int(11) NOT NULL DEFAULT '0' COMMENT '日志时间(时间戳)',"
				+ "`date_time` varchar(500) NOT NULL DEFAULT '20160801' COMMENT '日志时间(yyyymmdd)',"
                + "`cid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家cid',"
                + "`accountID` bigint(20) NOT NULL DEFAULT '0' COMMENT '账号open_id',"
                + "`vip_level` int(11) NOT NULL DEFAULT '0' COMMENT 'VIP等级',"
                + "`level` int(11) NOT NULL DEFAULT '0' COMMENT '队伍等级',"
                + "`order_id` varchar(500) NOT NULL DEFAULT '' COMMENT '订单号',"
                + "`tp_order_id` varchar(500) NOT NULL DEFAULT '' COMMENT '第三方订单号',"
                + "`goods_id` varchar(500) NOT NULL DEFAULT '' COMMENT '充值货物ID',"
                + "`money` int(11) NOT NULL DEFAULT '0' COMMENT '充值金额',"
                + "`coin_num` int(11) NOT NULL DEFAULT '0' COMMENT '货币数量',"
                + "`status` varchar(500) NOT NULL DEFAULT '' COMMENT '充值状态',"
                + "`pay_time` int(11) NOT NULL DEFAULT '0' COMMENT '充值时间',"
                + "`pay_time_date` varchar(500) NOT NULL DEFAULT '' COMMENT '充值时间date',"
                + "`order_time` int(11) NOT NULL DEFAULT '0' COMMENT '下单时间',"
                + "`order_time_date` varchar(500) NOT NULL DEFAULT '' COMMENT '下单时间date',"
                + "`adfrom` varchar(500) NOT NULL DEFAULT '' COMMENT '渠道',"
                + "`adfrom2` varchar(500) NOT NULL DEFAULT '' COMMENT '二级渠道',"
                + "`ar_ip` varchar(500) NOT NULL DEFAULT '' COMMENT '账号注册IP',"
                + "`ar_time` int(11) NOT NULL DEFAULT '0' COMMENT '账号注册时间',"
                + "`ar_time_date` varchar(500) NOT NULL DEFAULT '' COMMENT '账号注册时间date',"
                + "`adid` varchar(500) NOT NULL DEFAULT '' COMMENT '设备ID',"

                + "`referer` int(11) NOT NULL DEFAULT '0' COMMENT '推荐人',"
                + "`familyID` bigint(20) NOT NULL DEFAULT '0' COMMENT '工会ID',"
                + "`onelevel_agents_id` int(11) NOT NULL DEFAULT '0' COMMENT '一级代理ID',"
                + "`top_agents_id` int(11) NOT NULL DEFAULT '0' COMMENT '顶级代理ID',"
                
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='Recharge 充值订单记录日志表' DEFAULT CHARSET=utf8";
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
        pstmt.setString(8, order_id);
        pstmt.setString(9, tp_order_id);
        pstmt.setString(10, goods_id);
        pstmt.setInt(11, money);
        pstmt.setInt(12, coin_num);
        pstmt.setString(13, status);
        pstmt.setInt(14, pay_time);
        pstmt.setString(15, pay_time_date);
        pstmt.setInt(16, order_time);
        pstmt.setString(17, order_time_date);
        pstmt.setString(18, adfrom);
        pstmt.setString(19, adfrom2);
        pstmt.setString(20, ar_ip);
        pstmt.setInt(21, ar_time);
        pstmt.setString(22, ar_time_date);
        pstmt.setString(23, adid);
        
        pstmt.setInt(24,referer);
        pstmt.setLong(25, familyID);
        pstmt.setInt(26, onelevel_agents_id);
        pstmt.setInt(27, top_agents_id);

    }
}
