package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 兑换奖品记录
 * @author Huaxing
 *
 */
public class ExchangePrizesRecordBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "获奖用户")
    private long pid;
    @DataBaseField(type = "varchar(50)", fieldname = "nickname", comment = "玩家名称/昵称")
    private String nickname;
    @DataBaseField(type = "int(11)", fieldname = "prizeId", comment = "奖品ID")
    private int prizeId;
    @DataBaseField(type = "varchar(100)", fieldname = "prizeName", comment = "奖品名称")
    private String prizeName;
    @DataBaseField(type = "int(11)", fieldname = "crystal", comment = "消耗兑换卷")
    private int crystal;
    @DataBaseField(type = "varchar(100)", fieldname = "name", comment = "姓名")
    private String name;
    @DataBaseField(type = "varchar(300)", fieldname = "address", comment = "地址")
    private String address;
    @DataBaseField(type = "varchar(50)", fieldname = "phone", comment = "联系电话")
    private String phone;
    @DataBaseField(type = "int(2)", fieldname = "state", comment = "状态")
    private int state = 1;
    @DataBaseField(type = "int(11)", fieldname = "createTime", comment = "创建时间")
    private int createTime;
    @DataBaseField(type = "text", fieldname = "ext1", comment = "扩展字段1")
    private String ext1;
    @DataBaseField(type = "varchar(255)", fieldname = "ext2", comment = "扩展字段2")
    private String ext2;
    public ExchangePrizesRecordBO() {
        id = 0L;
        pid = 0L;
        nickname = "";
        prizeId = 0;
        prizeName = "";
        crystal = 0;
        name = "";
        address = "";
        phone = "";
        state = 1;
        createTime = 0;
        ext1 = "";
        ext2 = "";
    }

    public ExchangePrizesRecordBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        nickname = rs.getString(3);
        prizeId = rs.getInt(4);
        prizeName = rs.getString(5);
        crystal = rs.getInt(6);
        name = rs.getString(7);
        address = rs.getString(8);
        phone = rs.getString(9);
        state = rs.getInt(10);
        createTime = rs.getInt(11);
        ext1 = rs.getString(12);
        ext2 = rs.getString(13);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ExchangePrizesRecordBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `nickname`, `prizeId`, `prizeName`, `crystal`, `name`, `address`, `phone`, `state`,"
        		+ " `createTime`, `ext1`, `ext2`";
    }
    
    @Override
    public String getTableName() {
        return "`exchange_prizes_record`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(nickname == null ? null : nickname.replace("'","''")).append("', ");
        strBuf.append("'").append(prizeId).append("', ");
        strBuf.append("'").append(prizeName == null ? null : prizeName.replace("'","''")).append("', ");
        strBuf.append("'").append(crystal).append("', ");
        strBuf.append("'").append(name == null ? null : name.replace("'","''")).append("', ");
        strBuf.append("'").append(address == null ? null : address.replace("'","''")).append("', ");
        strBuf.append("'").append(phone == null ? null : phone.replace("'","''")).append("', ");

        
        strBuf.append("'").append(state).append("', ");
        strBuf.append("'").append(createTime).append("', ");
        strBuf.append("'").append(ext1 == null ? null : ext1.replace("'","''")).append("', ");
        strBuf.append("'").append(ext2 == null ? null : ext2.replace("'","''")).append("', ");

        strBuf.deleteCharAt(strBuf.length() - 2);
        return strBuf.toString();
    }

    @Override
    public ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
    }

    @Override
    public void setId(long iID) {
        id = iID;
    }

    @Override
    public long getId() {
        return id;
    }
    
    

    public long getPid() {
		return pid;
	}

	public void setPid(long pid) {
		this.pid = pid;
	}
	
	

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public int getPrizeId() {
		return prizeId;
	}

	public void setPrizeId(int prizeId) {
		this.prizeId = prizeId;
	}

	public String getPrizeName() {
		return prizeName;
	}

	public void setPrizeName(String prizeName) {
		if (!StringUtils.isNotStrNull(prizeName))
			return;
		this.prizeName = prizeName;
	}

	public int getCrystal() {
		return crystal;
	}

	public void setCrystal(int crystal) {
		this.crystal = crystal;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		if (!StringUtils.isNotStrNull(name))
			return;
		this.name = name;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		if (!StringUtils.isNotStrNull(address))
			return;
		this.address = address;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		if (!StringUtils.isNotStrNull(phone))
			return;
		this.phone = phone;
	}

	public int getState() {
		return state;
	}

	public void setState(int state) {
		this.state = state;
	}

	public int getCreateTime() {
		return createTime;
	}

	public void setCreateTime(int createTime) {
		if (this.createTime == createTime)
			return;
		this.createTime = createTime;
	}

	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `nickname` = '").append(nickname == null ? null : nickname.replace("'","''")).append("',");
        sBuilder.append(" `prizeId` = '").append(prizeId).append("',");
        sBuilder.append(" `prizeName` = '").append(prizeName == null ? null : prizeName.replace("'","''")).append("',");
        sBuilder.append(" `crystal` = '").append(crystal).append("',");
        sBuilder.append(" `name` = '").append(name == null ? null : name.replace("'","''")).append("',");
        sBuilder.append(" `address` = '").append(address == null ? null : address.replace("'","''")).append("',");
        sBuilder.append(" `phone` = '").append(phone == null ? null : phone.replace("'","''")).append("',");
        sBuilder.append(" `state` = '").append(state).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.append(" `ext1` = '").append(ext1 == null ? null : ext1.replace("'","''")).append("',");
        sBuilder.append(" `ext2` = '").append(ext2 == null ? null : ext2.replace("'","''")).append("',");

        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }
	
	public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `exchange_prizes_record` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '获奖用户',"
                + "`nickname` varchar(50) NOT NULL DEFAULT '' COMMENT '玩家名称/昵称',"
                + "`prizeId` int(11) NOT NULL DEFAULT '0' COMMENT '奖品ID',"
                + "`prizeName` varchar(100) NOT NULL DEFAULT '' COMMENT '奖品名称',"
                + "`crystal` int(11) NOT NULL DEFAULT '0' COMMENT '消耗兑换卷',"         
				+ "`name` varchar(100) NOT NULL DEFAULT '' COMMENT '姓名',"
				+ "`address` varchar(300) NOT NULL DEFAULT '' COMMENT '地址',"
				+ "`phone` varchar(50) NOT NULL DEFAULT '' COMMENT '联系电话',"
                + "`state` int(2) NOT NULL DEFAULT '1' COMMENT '状态',"
                + "`createTime` int(11) NOT NULL DEFAULT '0' COMMENT '创建时间',"
				+ "`ext1`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '扩展字段1' ,"
				+ "`ext2` varchar(255) NOT NULL DEFAULT '' COMMENT '扩展字段2',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='奖品兑换表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
