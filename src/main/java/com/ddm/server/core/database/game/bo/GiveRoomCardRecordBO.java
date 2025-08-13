package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GiveRoomCardRecordBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "createTime", comment = "赠送时间")
    private long createTime;
    @DataBaseField(type = "bigint(20)", fieldname = "givePlayerID", comment = "赠送者ID")
    private long  givePlayerID;
    @DataBaseField(type = "bigint(20)", fieldname = "receiverPlayerID", comment = "接受者ID")
    private long  receiverPlayerID;
//    @DataBaseField(type = "text", fieldname = "msgInfo", comment = "赠送正文")
//    private String msgInfo;
    @DataBaseField(type = "int(12)", fieldname = "giveRoomCard", comment = "赠送房卡数量")
    private int giveRoomCard;
    
    public GiveRoomCardRecordBO() {
        id = 0L;
        createTime = 0L;
        givePlayerID = 0L;
        receiverPlayerID = 0L;
//        msgInfo = "";
        giveRoomCard = 0;
    }

    public GiveRoomCardRecordBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        createTime = rs.getLong(2);
        givePlayerID = rs.getLong(3);
        receiverPlayerID = rs.getLong(4);
//        msgInfo = rs.getString(5);
        giveRoomCard = rs.getInt(5);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new GiveRoomCardRecordBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `createTime`, `givePlayerID`, `receiverPlayerID`,  `giveRoomCard`";
    }

    @Override
    public String getTableName() {
        return "`giveroomcardrecord`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(createTime).append("', ");
        strBuf.append("'").append(givePlayerID).append("', ");
        strBuf.append("'").append(receiverPlayerID ).append("', ");
//        strBuf.append("'").append(msgInfo).append("', ");
        strBuf.append("'").append(giveRoomCard).append("', ");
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
        sBuilder.append(" `givePlayerID` = '").append(givePlayerID).append("',");
        sBuilder.append(" `receiverPlayerID` = '").append(receiverPlayerID).append("',");
//        sBuilder.append(" `msgInfo` = '").append(msgInfo).append("',");
        sBuilder.append(" `giveRoomCard` = '").append(giveRoomCard).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `giveroomcardrecord` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`createTime` bigint(20) NOT NULL DEFAULT '0' COMMENT '赠送时间',"
                + "`givePlayerID` bigint(20) NOT NULL DEFAULT '0' COMMENT '赠送者ID',"
                + "`receiverPlayerID` bigint(20) NOT NULL DEFAULT '0' COMMENT '接受者ID',"
//                + "`msgInfo` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL  COMMENT '赠送正文',"
                + "`giveRoomCard` int(12) NOT NULL DEFAULT '0' COMMENT '赠送房卡数量',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='邮件表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }

	public long getCreateTime() {
		return createTime;
	}

	public void setCreateTime(long createTime) {
		this.createTime = createTime;
	}

	public long getGivePlayerID() {
		return givePlayerID;
	}

	public void setGivePlayerID(long givePlayerID) {
		this.givePlayerID = givePlayerID;
	}

	public long getReceiverPlayerID() {
		return receiverPlayerID;
	}

	public void setReceiverPlayerID(long receiverPlayerID) {
		this.receiverPlayerID = receiverPlayerID;
	}

//	public String getMsgInfo() {
//		return msgInfo;
//	}
//
//	public void setMsgInfo(String msgInfo) {
//		this.msgInfo = msgInfo;
//	}

	public int getGiveRoomCard() {
		return giveRoomCard;
	}

	public void setGiveRoomCard(int giveRoomCard) {
		this.giveRoomCard = giveRoomCard;
	}

	
}
