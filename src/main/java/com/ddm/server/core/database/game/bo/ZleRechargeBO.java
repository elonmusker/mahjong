package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ZleRechargeBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "keyId", comment = "会长或副会长ID")
    private long keyId;
    @DataBaseField(type = "bigint(20)", fieldname = "toId", comment = "目标玩家ID")
    private long toId;
    @DataBaseField(type = "int(11)", fieldname = "roomCard", comment = "房卡值")
    private int roomCard;
    @DataBaseField(type = "int(11)", fieldname = "createTime", comment = "创建时间")
    private int createTime;
    @DataBaseField(type = "int(11)", fieldname = "buy_roomcard_num", comment = "买房卡值")
    private int buy_roomcard_num;
    @DataBaseField(type = "int(11)", fieldname = "give_roomcard_num", comment = "给房卡值")
    private int give_roomcard_num;
    @DataBaseField(type = "int(11)", fieldname = "type", comment = "类型")
    private int type = 1;
    
    
    public ZleRechargeBO() {
        id = 0L;
        keyId = 0;
        toId = 0;
        roomCard = 0;
        createTime = 0;
        buy_roomcard_num = 0;
        give_roomcard_num = 0;
        type = 1;
    }

    public ZleRechargeBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        keyId = rs.getLong(2);
        toId = rs.getLong(3);
        roomCard = rs.getInt(4);
        createTime = rs.getInt(5);
        buy_roomcard_num = rs.getInt(6);
        give_roomcard_num = rs.getInt(7);
        type =  rs.getInt(8);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ZleRechargeBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `keyId`, `toId`, `roomCard`, `createTime`,`buy_roomcard_num`,`give_roomcard_num`,`type`";
    }

    @Override
    public String getTableName() {
        return "`zleRecharge`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(keyId).append("', ");
        strBuf.append("'").append(toId).append("', ");
        strBuf.append("'").append(roomCard).append("', ");
        strBuf.append("'").append(createTime).append("', ");
        strBuf.append("'").append(buy_roomcard_num).append("', ");
        strBuf.append("'").append(give_roomcard_num).append("', ");
        strBuf.append("'").append(type).append("', ");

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



    

    public long getKeyId() {
		return keyId;
	}

	public void setKeyId(long keyId) {
        if(keyId==this.keyId) 
            return;
		this.keyId = keyId;
	}
	
	public void saveKeyId(long keyId) {
        if(keyId==this.keyId) 
            return;
		this.keyId = keyId;
        saveField("keyId", keyId);
	}

	public long getToId() {
		return toId;
	}

	public void setToId(long toId) {
        if(toId==this.toId) 
            return;
		this.toId = toId;
	}
	
	public void saveToId(int toId) {
        if(toId==this.toId) 
            return;
		this.toId = toId;
        saveField("toId", toId);
	}

	public int getRoomCard() {
		return roomCard;
	}

	public void setRoomCard(int roomCard) {
        if(roomCard==this.roomCard) 
            return;
		this.roomCard = roomCard;
	}
	
	public void saveRoomCard(int roomCard) {
        if(roomCard==this.roomCard) 
            return;
		this.roomCard = roomCard;
        saveField("roomCard", roomCard);
	}
	
	public int getCreateTime() {
		return createTime;
	}

	public void setCreateTime(int createTime) {
        if(createTime==this.createTime) 
            return;
		this.createTime = createTime;
	}
	
	public void saveCreateTime(int createTime) {
        if(createTime==this.createTime) 
            return;
		this.createTime = createTime;
		saveField("createTime", createTime);
	}
	
	
	

	public int getBuy_roomcard_num() {
		return buy_roomcard_num;
	}

	public void setBuy_roomcard_num(int buy_roomcard_num) {
		if (buy_roomcard_num == this.buy_roomcard_num)
			return;
		this.buy_roomcard_num = buy_roomcard_num;
	}

	public void saveBuy_roomcard_num(int buy_roomcard_num) {
		if (buy_roomcard_num == this.buy_roomcard_num)
			return;
		this.buy_roomcard_num = buy_roomcard_num;
		saveField("buy_roomcard_num", buy_roomcard_num);
	}
	
	public int getGive_roomcard_num() {
		return give_roomcard_num;
	}

	public void setGive_roomcard_num(int give_roomcard_num) {
		if (give_roomcard_num == this.give_roomcard_num)
			return;
		this.give_roomcard_num = give_roomcard_num;
	}
	
	public void saveGive_roomcard_num(int give_roomcard_num) {
		if (give_roomcard_num == this.give_roomcard_num)
			return;
		this.give_roomcard_num = give_roomcard_num;
		saveField("give_roomcard_num", give_roomcard_num);
	}

	
	
	
	public int getType() {
		return type;
	}

	public void setType(int type) {
		if (type == this.type)
			return;
		this.type = type;
	}
	
	public void saveType(int type) {
		if (type == this.type)
			return;
		this.type = type;
		saveField("type", type);
	}

	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `keyId` = '").append(keyId).append("',");
        sBuilder.append(" `toId` = '").append(toId).append("',");
        sBuilder.append(" `roomCard` = '").append(roomCard).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.append(" `buy_roomcard_num` = '").append(buy_roomcard_num).append("',");
        sBuilder.append(" `give_roomcard_num` = '").append(give_roomcard_num).append("',");
        sBuilder.append(" `type` = '").append(type).append("',");

        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `zleRecharge` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`keyId` bigint(20) NOT NULL DEFAULT '0' COMMENT '会长或副会长ID',"
                + "`toId` bigint(20) NOT NULL DEFAULT '0' COMMENT '目标玩家ID',"
                + "`roomCard` int(11) NOT NULL DEFAULT '0' COMMENT '房卡值',"
                + "`createTime` int(11) NOT NULL DEFAULT '0' COMMENT '创建时间',"
                + "`buy_roomcard_num` int(11) NOT NULL DEFAULT '0' COMMENT '买房卡值',"
                + "`give_roomcard_num` int(11) NOT NULL DEFAULT '0' COMMENT '给房卡值',"
                + "`type` int(11) NOT NULL DEFAULT '1' COMMENT '类型',"

                + "PRIMARY KEY (`id`)"
                + ") COMMENT='掌乐充值'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=1";
        return sql;
    }
}
