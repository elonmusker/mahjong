package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EMailBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "createTime", comment = "邮件创建时间")
    private long createTime;
    @DataBaseField(type = "varchar(255)", fieldname = "title", comment = "邮件标题")
    private String title;
    @DataBaseField(type = "text", fieldname = "msgInfo", comment = "邮件正文")
    private String msgInfo;
    @DataBaseField(type = "varchar(255)", fieldname = "sender", comment = "邮件发送者")
    private String sender;
    @DataBaseField(type = "int(8)", fieldname = "status", comment = "邮件状态  0x00 默认状态   0x01已读  0x02 以获取奖励  0x04 已删除")
    private int status;
    @DataBaseField(type = "int(4)", fieldname = "isHaveAnyAttachment", comment = "是否有附件 1有  0没有")
    private int isHaveAnyAttachment;
    @DataBaseField(type = "text", fieldname = "rewardString", comment = "邮件奖励json字符串  [{'prizeType':6,'count':5}]  prizeType: 1-金币  2-(水晶)兑换券 6-房卡 count:数量")
    private String rewardString;
    @DataBaseField(type = "int(12)", fieldname = "playerID", comment = "邮件属于谁")
    private int playerID;
    @DataBaseField(type = "bigint(20)", fieldname = "deleteTime", comment = "邮件删除时间")
    private long deleteTime;
    
    public EMailBO() {
        id = 0L;
        createTime = 0L;
        title = "";
        msgInfo = "";
        sender = "";
        status = 0;
        isHaveAnyAttachment = 0;
        rewardString = "";
        playerID = 0;
        deleteTime = 0L;
    }

    public EMailBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        createTime = rs.getLong(2);
        title = rs.getString(3);
        msgInfo = rs.getString(4);
        sender = rs.getString(5);
        status = rs.getInt(6);
        isHaveAnyAttachment = rs.getInt(7);
        rewardString = rs.getString(8);
        playerID = rs.getInt(9);
        deleteTime = rs.getLong(10);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new EMailBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `createTime`, `title`, `msgInfo`, `sender`, `status`, `isHaveAnyAttachment`, `rewardString`, `playerID`, `deleteTime`";
    }

    @Override
    public String getTableName() {
        return "`email`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(createTime).append("', ");
        strBuf.append("'").append(title).append("', ");
        strBuf.append("'").append(msgInfo ).append("', ");
        strBuf.append("'").append(sender).append("', ");
        strBuf.append("'").append(status).append("', ");
        strBuf.append("'").append(isHaveAnyAttachment).append("', ");
        strBuf.append("'").append(rewardString).append("', ");
        strBuf.append("'").append(playerID).append("', ");
        strBuf.append("'").append(deleteTime).append("', ");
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

    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.append(" `title` = '").append(title).append("',");
        sBuilder.append(" `msgInfo` = '").append(msgInfo).append("',");
        sBuilder.append(" `sender` = '").append(sender).append("',");
        sBuilder.append(" `status` = '").append(status).append("',");
        sBuilder.append(" `isHaveAnyAttachment` = '").append(isHaveAnyAttachment).append("',");
        sBuilder.append(" `rewardString` = '").append(rewardString).append("',");
        sBuilder.append(" `playerID` = '").append(playerID).append("',");
        sBuilder.append(" `deleteTime` = '").append(deleteTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `email` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`createTime` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件创建时间',"
                + "`title` varchar(255) NOT NULL DEFAULT ''  COMMENT '邮件标题',"
                + "`msgInfo` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL  COMMENT '邮件正文',"
                + "`sender` varchar(255) NOT NULL DEFAULT '' COMMENT '邮件发送者',"
                + "`status` int(8) NOT NULL DEFAULT '0' COMMENT '邮件状态  0x00 默认状态   0x01已读  0x02 以获取奖励  0x04 已删除',"
                + "`isHaveAnyAttachment` int(4) NOT NULL DEFAULT '0' COMMENT '是否有附件 1有  0没有',"
                + "`rewardString` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL  COMMENT '邮件奖励json字符串prizeType: 1-金币  2-(水晶)兑换券 6-房卡 count:数量',"
                + "`playerID` int(12) NOT NULL DEFAULT '0' COMMENT '邮件属于谁',"
                + "`deleteTime` bigint(20) NOT NULL DEFAULT '0' COMMENT '邮件删除时间',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='邮件表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }

	/**
	 * @return createTime
	 */
	public long getCreateTime() {
		return createTime;
	}

	/**
	 * @param createTime 要设置的 createTime
	 */
	public void setCreateTime(long createTime) {
		this.createTime = createTime;
	}

	/**
	 * @return title
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * @param title 要设置的 title
	 */
	public void setTitle(String title) {
		this.title = title;
	}

	/**
	 * @return msgInfo
	 */
	public String getMsgInfo() {
		return msgInfo;
	}

	/**
	 * @param msgInfo 要设置的 msgInfo
	 */
	public void setMsgInfo(String msgInfo) {
		this.msgInfo = msgInfo;
	}

	/**
	 * @return sender
	 */
	public String getSender() {
		return sender;
	}

	/**
	 * @param sender 要设置的 sender
	 */
	public void setSender(String sender) {
		this.sender = sender;
	}

	/**
	 * @return status
	 */
	public int getStatus() {
		return status;
	}

	/**
	 * @param status 要设置的 status
	 */
	public void setStatus(int status) {
		this.status = status;
	}

	/**
	 * @return isHaveAnyAttachment
	 */
	public int getIsHaveAnyAttachment() {
		return isHaveAnyAttachment;
	}

	/**
	 * @param isHaveAnyAttachment 要设置的 isHaveAnyAttachment
	 */
	public void setIsHaveAnyAttachment(int isHaveAnyAttachment) {
		this.isHaveAnyAttachment = isHaveAnyAttachment;
	}

	/**
	 * @return rewardString
	 */
	public String getRewardString() {
		return rewardString;
	}

	/**
	 * @param rewardString 要设置的 rewardString
	 */
	public void setRewardString(String rewardString) {
		this.rewardString = rewardString;
	}

	/**
	 * @return playerID
	 */
	public int getPlayerID() {
		return playerID;
	}

	/**
	 * @param playerID 要设置的 playerID
	 */
	public void setPlayerID(int playerID) {
		this.playerID = playerID;
	}

	/**
	 * @return deleteTime
	 */
	public long getDeleteTime() {
		return deleteTime;
	}

	/**
	 * @param deleteTime 要设置的 deleteTime
	 */
	public void setDeleteTime(long deleteTime) {
		this.deleteTime = deleteTime;
	}
}
