package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GlobalRichRiskBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "int(11)", fieldname = "mapId", comment = "地图Id-RichRiskMap表ID")
    private int mapId;
    @DataBaseField(type = "int(11)", fieldname = "chapter", comment = "地图章节")
    private int chapter;
    @DataBaseField(type = "int(11)", fieldname = "width", comment = "宽度")
    private int width;
    @DataBaseField(type = "int(11)", fieldname = "height", comment = "高度")
    private int height;
    @DataBaseField(type = "int(11)", fieldname = "createTime", comment = "创建时间")
    private int createTime;

    public GlobalRichRiskBO() {
        id = 0;
        mapId = 0;
        chapter = 0;
        width = 0;
        height = 0;
        createTime = 0;
    }

    public GlobalRichRiskBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        mapId = rs.getInt(2);
        chapter = rs.getInt(3);
        width = rs.getInt(4);
        height = rs.getInt(5);
        createTime = rs.getInt(6);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new GlobalRichRiskBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getChapter();
    }

    @Override
    public String getItemsName() {
        return "`id`, `mapId`, `chapter`, `width`, `height`, `createTime`";
    }

    @Override
    public String getTableName() {
        return "`globalRichRisk`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(mapId).append("', ");
        strBuf.append("'").append(chapter).append("', ");
        strBuf.append("'").append(width).append("', ");
        strBuf.append("'").append(height).append("', ");
        strBuf.append("'").append(createTime).append("', ");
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

    // 地图Id-RichRiskMap表ID
    public int getMapId() { return this.mapId; }
    public void setMapId(int mapId) {
        if(mapId==this.mapId) 
            return;
        this.mapId = mapId; 
    }
    public void saveMapId(int mapId) {
        if(mapId==this.mapId) 
            return;
        this.mapId = mapId;
        saveField("mapId", mapId);
    }

    // 地图章节
    public int getChapter() { return this.chapter; }
    public void setChapter(int chapter) {
        if(chapter==this.chapter) 
            return;
        this.chapter = chapter; 
    }
    public void saveChapter(int chapter) {
        if(chapter==this.chapter) 
            return;
        this.chapter = chapter;
        saveField("chapter", chapter);
    }

    // 宽度
    public int getWidth() { return this.width; }
    public void setWidth(int width) {
        if(width==this.width) 
            return;
        this.width = width; 
    }
    public void saveWidth(int width) {
        if(width==this.width) 
            return;
        this.width = width;
        saveField("width", width);
    }

    // 高度
    public int getHeight() { return this.height; }
    public void setHeight(int height) {
        if(height==this.height) 
            return;
        this.height = height; 
    }
    public void saveHeight(int height) {
        if(height==this.height) 
            return;
        this.height = height;
        saveField("height", height);
    }

    // 创建时间
    public int getCreateTime() { return this.createTime; }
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



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `mapId` = '").append(mapId).append("',");
        sBuilder.append(" `chapter` = '").append(chapter).append("',");
        sBuilder.append(" `width` = '").append(width).append("',");
        sBuilder.append(" `height` = '").append(height).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `globalRichRisk` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`mapId` int(11) NOT NULL DEFAULT '0' COMMENT '地图Id-RichRiskMap表ID',"
                + "`chapter` int(11) NOT NULL DEFAULT '0' COMMENT '地图章节',"
                + "`width` int(11) NOT NULL DEFAULT '0' COMMENT '宽度',"
                + "`height` int(11) NOT NULL DEFAULT '0' COMMENT '高度',"
                + "`createTime` int(11) NOT NULL DEFAULT '0' COMMENT '创建时间',"
                + "KEY `chapter` (`chapter`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='大富翁地图信息表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
