package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class RankRecordBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "owner", comment = "所属者id")
    private long owner;
    @DataBaseField(type = "varchar(50)", fieldname = "name", comment = "名称")
    private String name;
    @DataBaseField(type = "varchar(300)", fieldname = "headImageUrl", comment = "头像url地址")
    private String iconUrl;
    @DataBaseField(type = "int(11)", fieldname = "ext1", comment = "扩展字段1")
    private int ext1;
    @DataBaseField(type = "int(11)", fieldname = "ext2", comment = "扩展字段2")
    private int ext2;
    @DataBaseField(type = "int(11)", fieldname = "ext3", comment = "扩展字段3")
    private int ext3;
    @DataBaseField(type = "varchar(200)", fieldname = "ext4", comment = "扩展字段4")
    private String ext4;
    @DataBaseField(type = "varchar(200)", fieldname = "ext5", comment = "扩展字段5")
    private String ext5;

    public RankRecordBO() {
        id = 0;
        owner = 0L;
        name = "";
        iconUrl = "";
        ext1 = 0;
        ext2 = 0;
        ext3 = 0;
        ext4 = "";
        ext5 = "";
    }

    public RankRecordBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        owner = rs.getLong(2);
        name = rs.getString(3);
        iconUrl = rs.getString(4);
        ext1 = rs.getInt(5);
        ext2 = rs.getInt(6);
        ext3 = rs.getInt(7);
        ext4 = rs.getString(8);
        ext5 = rs.getString(9);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new RankRecordBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `owner`, `name`, `iconUrl`, `ext1`, `ext2`, `ext3`, `ext4`, `ext5`";
    }

    @Override
    public String getTableName() {
        return "`rank_record`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(owner).append("', ");
        strBuf.append("'").append(StringUtils.escapeExprSpecialWord(name)).append("', ");
        strBuf.append("'").append(iconUrl).append("', ");
        strBuf.append("'").append(ext1).append("', ");
        strBuf.append("'").append(ext2).append("', ");
        strBuf.append("'").append(ext3).append("', ");
        strBuf.append("'").append(ext4 == null ? null : ext4.replace("'","''")).append("', ");
        strBuf.append("'").append(ext5 == null ? null : ext5.replace("'","''")).append("', ");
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



    // 所属者id
    public long getOwner() { return this.owner; }
    public void setOwner(long owner) {
        if(owner==this.owner) 
            return;
        this.owner = owner; 
    }
    public void saveOwner(long owner) {
        if(owner==this.owner) 
            return;
        this.owner = owner;
        saveField("owner", owner);
    }




    // 扩展字段1
    public int getExt1() { return this.ext1; }
    public void setExt1(int ext1) {
        if(ext1==this.ext1) 
            return;
        this.ext1 = ext1; 
    }
    public void saveExt1(int ext1) {
        if(ext1==this.ext1) 
            return;
        this.ext1 = ext1;
        saveField("ext1", ext1);
    }

    // 扩展字段2
    public int getExt2() { return this.ext2; }
    public void setExt2(int ext2) {
        if(ext2==this.ext2) 
            return;
        this.ext2 = ext2; 
    }
    public void saveExt2(int ext2) {
        if(ext2==this.ext2) 
            return;
        this.ext2 = ext2;
        saveField("ext2", ext2);
    }

    // 扩展字段3
    public int getExt3() { return this.ext3; }
    public void setExt3(int ext3) {
        if(ext3==this.ext3) 
            return;
        this.ext3 = ext3; 
    }
    public void saveExt3(int ext3) {
        if(ext3==this.ext3) 
            return;
        this.ext3 = ext3;
        saveField("ext3", ext3);
    }

    // 扩展字段4
    public String getExt4() { return this.ext4; }
    public void setExt4(String ext4) {
        if(ext4.equals(this.ext4)) 
            return;
        this.ext4 = ext4; 
    }
    public void saveExt4(String ext4) {
        if(ext4.equals(this.ext4)) 
            return;
        this.ext4 = ext4;
        saveField("ext4", ext4);
    }

    // 扩展字段5
    public String getExt5() { return this.ext5; }
    public void setExt5(String ext5) {
        if(ext5.equals(this.ext5)) 
            return;
        this.ext5 = ext5; 
    }
    public void saveExt5(String ext5) {
        if(ext5.equals(this.ext5)) 
            return;
        this.ext5 = ext5;
        saveField("ext5", ext5);
    }


    
    

    public String getName() {
		return name;
	}

	public void setName(String name) {
		if (this.name.equals(name))
			return;
		this.name = StringUtils.escapeExprSpecialWord(name);;
	}
	
	public void saveName(String name) {
		if (this.name.equals(name))
			return;
		this.name = StringUtils.escapeExprSpecialWord(name);
		saveField("name", this.name);
	}


	public String getIconUrl() {
		return iconUrl;
	}

	public void setIconUrl(String iconUrl) {
		if (this.iconUrl.equals(iconUrl))
			return;
		this.iconUrl = iconUrl;
	}

	public void saveIconUrl(String iconUrl) {
		if (this.iconUrl.equals(iconUrl))
			return;
		this.iconUrl = iconUrl;
		saveField("iconUrl", iconUrl);
	}
	
	public void cleanAll () {
        ext1 = 0;
        ext2 = 0;
        ext3 = 0;
	}
	
	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `owner` = '").append(owner).append("',");
        sBuilder.append(" `name` = '").append(StringUtils.escapeExprSpecialWord(name)).append("',");
        sBuilder.append(" `iconUrl` = '").append(iconUrl).append("',");
        sBuilder.append(" `ext1` = '").append(ext1).append("',");
        sBuilder.append(" `ext2` = '").append(ext2).append("',");
        sBuilder.append(" `ext3` = '").append(ext3).append("',");
        sBuilder.append(" `ext4` = '").append(ext4 == null ? null : ext4.replace("'","''")).append("',");
        sBuilder.append(" `ext5` = '").append(ext5 == null ? null : ext5.replace("'","''")).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `rank_record` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`owner` bigint(20) NOT NULL DEFAULT '0' COMMENT '所属者id',"
                + "`name` varchar(50) NOT NULL DEFAULT '' COMMENT '名称',"
                + "`iconUrl` varchar(300) NOT NULL DEFAULT '' COMMENT '头像url地址',"
                + "`ext1` int(11) NOT NULL DEFAULT '0' COMMENT '扩展字段1',"
                + "`ext2` int(11) NOT NULL DEFAULT '0' COMMENT '扩展字段2',"
                + "`ext3` int(11) NOT NULL DEFAULT '0' COMMENT '扩展字段3',"
                + "`ext4` varchar(200) NOT NULL DEFAULT '' COMMENT '扩展字段4',"
                + "`ext5` varchar(200) NOT NULL DEFAULT '' COMMENT '扩展字段5',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='排行表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
