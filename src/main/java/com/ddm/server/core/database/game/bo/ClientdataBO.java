package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ClientdataBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家ID")
    private long pid;
    @DataBaseField(type = "text(20000)", size = 8, fieldname = "vstr", comment = "自定义字段")
    private List<String> vstr;

    public ClientdataBO() {
        id = 0;
        pid = 0L;
        vstr = new ArrayList<>(8);
        for (int i = 0; i < 8; ++i) {
            vstr.add("");
        }
    }

    public ClientdataBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        vstr = new ArrayList<>(8);
        for (int i = 0; i < 8; ++i) {
            vstr.add(rs.getString(i + 3));
        }
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ClientdataBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getPid();
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `vstr_0`, `vstr_1`, `vstr_2`, `vstr_3`, `vstr_4`, `vstr_5`, `vstr_6`, `vstr_7`";
    }

    @Override
    public String getTableName() {
        return "`clientdata`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        for (int i = 0; i < vstr.size(); ++i) {
            strBuf.append("'").append(vstr.get(i) == null ? null : vstr.get(i).replace("'","''")).append("', ");
        }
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

    // 玩家ID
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

    // 自定义字段
    public int getVstrSize() { return this.vstr.size(); }
    public List<String> getVstrAll() { return new ArrayList<>(vstr); }
    public void setVstrAll(String value) { for (int i = 0; i < this.vstr.size(); ++i) this.vstr.set(i, value); }
    public void saveVstrAll(String value) { setVstrAll(value); saveAll(); }
    public String getVstr(int index) { return this.vstr.get(index); }
    public void setVstr(int index, String value) {
        if(value.equals(this.vstr.get(index)))
            return;
        this.vstr.set(index, value);
    }
    public void saveVstr(int index, String value) {
        if(value.equals(this.vstr.get(index)))
            return;
        this.vstr.set(index, value);
        saveField("vstr_" + index, this.vstr.get(index));
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        for (int i = 0; i < vstr.size(); ++i) {
            sBuilder.append(" `vstr_").append(i).append("` = '").append(vstr == null ? null : vstr.get(i).replace("'","''")).append("',");
        }
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `clientdata` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家ID',"
                + "`vstr_0` text NULL COMMENT '自定义字段',"
                + "`vstr_1` text NULL COMMENT '自定义字段',"
                + "`vstr_2` text NULL COMMENT '自定义字段',"
                + "`vstr_3` text NULL COMMENT '自定义字段',"
                + "`vstr_4` text NULL COMMENT '自定义字段',"
                + "`vstr_5` text NULL COMMENT '自定义字段',"
                + "`vstr_6` text NULL COMMENT '自定义字段',"
                + "`vstr_7` text NULL COMMENT '自定义字段',"
                + "UNIQUE INDEX `pid` (`pid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='用户自定义数段表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
