package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EquipBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家id")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "equip_id", comment = "装备id")
    private int equip_id;
    @DataBaseField(type = "int(11)", size = 6, fieldname = "attr", comment = "浮动属性")
    private List<Integer> attr;
    @DataBaseField(type = "int(11)", fieldname = "pos", comment = "装备位置")
    private int pos;
    @DataBaseField(type = "int(11)", fieldname = "char_id", comment = "装备的角色")
    private int char_id;
    @DataBaseField(type = "int(11)", fieldname = "gain_time", comment = "获取时间")
    private int gain_time;

    public EquipBO() {
        id = 0;
        pid = 0L;
        equip_id = 0;
        attr = new ArrayList<>(6);
        for (int i = 0; i < 6; ++i) {
            attr.add(0);
        }
        pos = 0;
        char_id = 0;
        gain_time = 0;
    }

    public EquipBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        equip_id = rs.getInt(3);
        attr = new ArrayList<>(6);
        for (int i = 0; i < 6; ++i) {
            attr.add(rs.getInt(i + 4));
        }
        pos = rs.getInt(10);
        char_id = rs.getInt(11);
        gain_time = rs.getInt(12);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new EquipBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `equip_id`, `attr_0`, `attr_1`, `attr_2`, `attr_3`, `attr_4`, `attr_5`, `pos`, `char_id`, `gain_time`";
    }

    @Override
    public String getTableName() {
        return "`equip`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(equip_id).append("', ");
        for (int i = 0; i < attr.size(); ++i) {
            strBuf.append("'").append(attr.get(i)).append("', ");
        }
        strBuf.append("'").append(pos).append("', ");
        strBuf.append("'").append(char_id).append("', ");
        strBuf.append("'").append(gain_time).append("', ");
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

    // 玩家id
    public long getPid() { return this.pid; }
    public void setPid(long pid) {
        if(pid==this.pid) 
            return;
        this.pid = pid; 
    }
    public void savePid(long pid) {
        if(pid==this.pid) 
            return;
        this.pid = pid;
        saveField("pid", pid);
    }

    // 装备id
    public int getEquipId() { return this.equip_id; }
    public void setEquipId(int equip_id) {
        if(equip_id==this.equip_id) 
            return;
        this.equip_id = equip_id; 
    }
    public void saveEquipId(int equip_id) {
        if(equip_id==this.equip_id) 
            return;
        this.equip_id = equip_id;
        saveField("equip_id", equip_id);
    }

    // 浮动属性
    public int getAttrSize() { return this.attr.size(); }
    public List<Integer> getAttrAll() { return new ArrayList<>(attr); }
    public void setAttrAll(int value) { for (int i = 0; i < this.attr.size(); ++i) this.attr.set(i, value); }
    public void saveAttrAll(int value) { setAttrAll(value); saveAll(); }
    public int getAttr(int index) { return this.attr.get(index); }
    public void setAttr(int index, int value) {
        if(value==this.attr.get(index))
            return;
        this.attr.set(index, value);
    }
    public void saveAttr(int index, int value) {
        if(value==this.attr.get(index))
            return;
        this.attr.set(index, value);
        saveField("attr_" + index, this.attr.get(index));
    }

    // 装备位置
    public int getPos() { return this.pos; }
    public void setPos(int pos) {
        if(pos==this.pos) 
            return;
        this.pos = pos; 
    }
    public void savePos(int pos) {
        if(pos==this.pos) 
            return;
        this.pos = pos;
        saveField("pos", pos);
    }

    // 装备的角色
    public int getCharId() { return this.char_id; }
    public void setCharId(int char_id) {
        if(char_id==this.char_id) 
            return;
        this.char_id = char_id; 
    }
    public void saveCharId(int char_id) {
        if(char_id==this.char_id) 
            return;
        this.char_id = char_id;
        saveField("char_id", char_id);
    }

    // 获取时间
    public int getGainTime() { return this.gain_time; }
    public void setGainTime(int gain_time) {
        if(gain_time==this.gain_time) 
            return;
        this.gain_time = gain_time; 
    }
    public void saveGainTime(int gain_time) {
        if(gain_time==this.gain_time) 
            return;
        this.gain_time = gain_time;
        saveField("gain_time", gain_time);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `equip_id` = '").append(equip_id).append("',");
        for (int i = 0; i < attr.size(); ++i) {
            sBuilder.append(" `attr_").append(i).append("` = '").append(attr.get(i)).append("',");
        }
        sBuilder.append(" `pos` = '").append(pos).append("',");
        sBuilder.append(" `char_id` = '").append(char_id).append("',");
        sBuilder.append(" `gain_time` = '").append(gain_time).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `equip` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家id',"
                + "`equip_id` int(11) NOT NULL DEFAULT '0' COMMENT '装备id',"
                + "`attr_0` int(11) NOT NULL DEFAULT '0' COMMENT '浮动属性',"
                + "`attr_1` int(11) NOT NULL DEFAULT '0' COMMENT '浮动属性',"
                + "`attr_2` int(11) NOT NULL DEFAULT '0' COMMENT '浮动属性',"
                + "`attr_3` int(11) NOT NULL DEFAULT '0' COMMENT '浮动属性',"
                + "`attr_4` int(11) NOT NULL DEFAULT '0' COMMENT '浮动属性',"
                + "`attr_5` int(11) NOT NULL DEFAULT '0' COMMENT '浮动属性',"
                + "`pos` int(11) NOT NULL DEFAULT '0' COMMENT '装备位置',"
                + "`char_id` int(11) NOT NULL DEFAULT '0' COMMENT '装备的角色',"
                + "`gain_time` int(11) NOT NULL DEFAULT '0' COMMENT '获取时间',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='玩家信息表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
