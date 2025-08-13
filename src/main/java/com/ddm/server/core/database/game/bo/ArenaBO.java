package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 竞技场
 * exclusive_key 做一个索引
 * @author Huaxing
 *
 */
public class ArenaBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "admin_id", comment = "管理员ID")
    private long admin_id;
    @DataBaseField(type = "int(3)", fieldname = "admin_type", comment = "管理员类型")
    private int admin_type;
    @DataBaseField(type = "varchar(255)", fieldname = "arena_name", comment = "名称")
    private String arena_name;
    @DataBaseField(type = "varchar(255)", fieldname = "arena_icon", comment = "图标")
    private String arena_icon;
    @DataBaseField(type = "int(11)", fieldname = "arena_cost", comment = "费用")
    private int arena_cost;
    @DataBaseField(type = "text", fieldname = "arena_survey", comment = "概况")
    private String arena_survey;
    @DataBaseField(type = "text", fieldname = "arena_explain", comment = "说明、规则")
    private String arena_explain;
    @DataBaseField(type = "text", fieldname = "arena_prize", comment = "奖品信息")
    private String arena_prize;
    @DataBaseField(type = "text", fieldname = "arena_cfg", comment = "游戏玩法")
    private String arena_cfg;
    @DataBaseField(type = "int(11)", fieldname = "start_condition", comment = "启动条件(arena_start_type:1、时间，2、人数)")
    private int start_condition;
    @DataBaseField(type = "int(5)", fieldname = "game_type", comment = "游戏类型")
    private int game_type;    
    @DataBaseField(type = "int(2)", fieldname = "prize_type", comment = "消耗类型")
    private int prize_type;
    @DataBaseField(type = "int(2)", fieldname = "arena_start_type", comment = "开始类型(1、时间，2、人数)")
    private int arena_start_type;
    @DataBaseField(type = "int(2)", fieldname = "arena_type", comment = "竞技场类型(1、大众场，2、专属场)")
    private int arena_type;
    @DataBaseField(type = "int(11)", fieldname = "exclusive_key", comment = "专属场Key(2、专属场使用)")
    private int exclusive_key;
    @DataBaseField(type = "int(2)", fieldname = "arena_state", comment = "竞技场状态")
    private int arena_state;
    @DataBaseField(type = "int(2)", fieldname = "format_type", comment = "赛制状态1.定局积分赛(默认)2.打立出局赛.3.瑞士移位赛")
    private int format_type;
    @DataBaseField(type = "text", fieldname = "format_state", comment = "赛制设置与format_type匹配")
    private String format_state;
    @DataBaseField(type = "int(2)", fieldname = "time_type", comment = "玩家参加次数限制,1:无限次,2:按日,3:按周")
    private int time_type;
    @DataBaseField(type = "int(11)", fieldname = "time_state", comment = "与time_typ	e匹配,次数")
    private int time_state;
    @DataBaseField(type = "int(11)", fieldname = "close_time", comment = "关闭时间(若不为空则该比赛在此时关闭)")
    private int close_time;
    
    @DataBaseField(type = "int(11)", fieldname = "update_time", comment = "更新时间")
    private int update_time;
    @DataBaseField(type = "int(11)", fieldname = "start_time_type", comment = "启动条件的时间类型(1、正常，2、每日、3、每周)")
    private int start_time_type;
    @DataBaseField(type = "int(11)", fieldname = "create_time", comment = "创建时间")
    private int create_time;
    
    @DataBaseField(type = "int(11)", fieldname = "arena_round", comment = "赛事轮数(默认1)")
    private int arena_round;
    @DataBaseField(type = "int(11)", fieldname = "club_id", comment = "俱乐部ID")
    private int club_id = 0;
    @DataBaseField(type = "text", fieldname = "level_list", comment = "代理俱乐部等级列表")
    private String level_list;

    
    
    public ArenaBO() {
        id = 0L;
        admin_id = 0L;
        admin_type = 0;
        arena_name = "";
        arena_icon = "";
        arena_cost = 0;
        arena_survey = "";
        arena_explain = "";
        arena_prize = "";
        arena_cfg = "";
        start_condition = 0;
        game_type = 0;
        prize_type = 0;
        arena_start_type = 0;
        arena_type = 0;
        exclusive_key = 0;
        arena_state = 0;
        format_type = 0;
        format_state = "";
        time_type = 0;
        time_state = 0;
        close_time = 0;
        update_time = 0;
        start_time_type = 1;
        create_time = 0;
        arena_round = 1;
        club_id = 0;
        level_list = "";
    }

    public ArenaBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        admin_id = rs.getLong(2);
        admin_type = rs.getInt(3);
        arena_name = rs.getString(4);
        arena_icon = rs.getString(5);
        arena_cost = rs.getInt(6);
        arena_survey = rs.getString(7);
        arena_explain = rs.getString(8);
        arena_prize = rs.getString(9);
        arena_cfg = rs.getString(10);
        start_condition = rs.getInt(11);
        game_type = rs.getInt(12);
        prize_type = rs.getInt(13);
        arena_start_type = rs.getInt(14);
        arena_type = rs.getInt(15);
        exclusive_key = rs.getInt(16);
        arena_state = rs.getInt(17);
        
        format_type = rs.getInt(18);
        format_state = rs.getString(19);
        time_type = rs.getInt(20);
        time_state = rs.getInt(21);
        close_time = rs.getInt(22);
        update_time = rs.getInt(23);
       start_time_type = rs.getInt(24);
       create_time = rs.getInt(25);
       arena_round = rs.getInt(26);
       club_id = rs.getInt(27);
       level_list = rs.getString(28);
        
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ArenaBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `admin_id`, `admin_type`, `arena_name`, `arena_icon`, `arena_cost`, `arena_survey`, `arena_explain`, `arena_prize`,"
        		+ " `arena_cfg`, `start_condition`, `game_type`, `prize_type`, `arena_start_type`, `arena_type`, `exclusive_key`, `arena_state`"
        		+ ", `format_type`, `format_state`, `time_type`, `time_state`, `close_time`, `update_time`, `start_time_type`, `create_time`, `arena_round`"
        		+ ", `club_id`, `level_list`";
    }
    
    @Override
    public String getTableName() {
        return "`arena`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(admin_id).append("', ");
        strBuf.append("'").append(admin_type).append("', ");
        strBuf.append("'").append(arena_name == null ? null : arena_name.replace("'","''")).append("', ");
        strBuf.append("'").append(arena_icon == null ? null : arena_icon.replace("'","''")).append("', ");
        strBuf.append("'").append(arena_cost).append("', ");
        strBuf.append("'").append(arena_survey == null ? null : arena_survey.replace("'","''")).append("', ");
        strBuf.append("'").append(arena_explain == null ? null : arena_explain.replace("'","''")).append("', ");
        strBuf.append("'").append(arena_prize == null ? null : arena_prize.replace("'","''")).append("', ");
        strBuf.append("'").append(arena_cfg == null ? null : arena_cfg.replace("'","''")).append("', ");
        strBuf.append("'").append(start_condition).append("', ");
        strBuf.append("'").append(game_type).append("', ");
        strBuf.append("'").append(prize_type).append("', ");
        strBuf.append("'").append(arena_start_type).append("', ");
        strBuf.append("'").append(arena_type).append("', ");
        strBuf.append("'").append(exclusive_key).append("', ");
        strBuf.append("'").append(arena_state).append("', ");
        strBuf.append("'").append(format_type).append("', ");
        strBuf.append("'").append(format_state == null ? null : format_state.replace("'","''")).append("', ");
        strBuf.append("'").append(time_type).append("', ");
        strBuf.append("'").append(time_state).append("', ");
        strBuf.append("'").append(close_time).append("', ");

        strBuf.append("'").append(update_time).append("', ");
        strBuf.append("'").append(start_time_type).append("', ");
        strBuf.append("'").append(create_time).append("', ");
        strBuf.append("'").append(arena_round).append("', ");
        strBuf.append("'").append(club_id).append("', ");
        strBuf.append("'").append(level_list == null ? null : level_list.replace("'","''")).append("', ");

        
        
        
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
        sBuilder.append(" `admin_id` = '").append(admin_id).append("',");
        sBuilder.append(" `admin_type` = '").append(admin_type).append("',");
        sBuilder.append(" `arena_name` = '").append(arena_name == null ? null : arena_name.replace("'","''")).append("',");
        sBuilder.append(" `arena_icon` = '").append(arena_icon == null ? null : arena_icon.replace("'","''")).append("',");
        sBuilder.append(" `arena_cost` = '").append(arena_cost).append("',");
        sBuilder.append(" `arena_survey` = '").append(arena_survey == null ? null : arena_survey.replace("'","''")).append("',");
        sBuilder.append(" `arena_explain` = '").append(arena_explain == null ? null : arena_explain.replace("'","''")).append("',");
        sBuilder.append(" `arena_prize` = '").append(arena_prize == null ? null : arena_prize.replace("'","''")).append("',");
        sBuilder.append(" `arena_cfg` = '").append(arena_cfg == null ? null : arena_cfg.replace("'","''")).append("',");
        sBuilder.append(" `start_condition` = '").append(start_condition).append("',");
        sBuilder.append(" `game_type` = '").append(game_type).append("',");
        sBuilder.append(" `prize_type` = '").append(prize_type).append("',");
        sBuilder.append(" `arena_start_type` = '").append(arena_start_type).append("',");
        sBuilder.append(" `arena_type` = '").append(arena_type).append("',");
        sBuilder.append(" `exclusive_key` = '").append(exclusive_key).append("',");
        sBuilder.append(" `arena_state` = '").append(arena_state).append("',");
        
        sBuilder.append(" `format_type` = '").append(format_type).append("',");
        sBuilder.append(" `format_state` = '").append(format_state == null ? null : format_state.replace("'","''")).append("',");
        sBuilder.append(" `time_type` = '").append(time_type).append("',");
        sBuilder.append(" `time_state` = '").append(time_state).append("',");
        sBuilder.append(" `close_time` = '").append(close_time).append("',");

        sBuilder.append(" `update_time` = '").append(update_time).append("',");
        sBuilder.append(" `start_time_type` = '").append(start_time_type).append("',");
        sBuilder.append(" `create_time` = '").append(create_time).append("',");
        sBuilder.append(" `arena_round` = '").append(arena_round).append("',");
        sBuilder.append(" `club_id` = '").append(club_id).append("',");
        sBuilder.append(" `level_list` = '").append(level_list == null ? null : level_list.replace("'","''")).append("',");

        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    

    /**
     * 获取管理员ID
     * @return
     */
    public long getAdminId() {
		return admin_id;
	}
    
    /**
     * 设置管理员ID
     * @param admin_id
     */
	public void setAdminId(long admin_id) {
		if (this.admin_id == admin_id)
			return;
		this.admin_id = admin_id;
	}
	
	/**
	 * 保存管理员ID
	 * @param admin_id
	 */
	public void saveAdminId(long admin_id) {
		if (this.admin_id == admin_id)
			return;
		this.admin_id = admin_id;
		saveField("admin_id", admin_id);
	}

	/**
	 * 获取管理员类型
	 * @return
	 */
	public int getAdminType() {
		return admin_type;
	}
	
	/**
	 * 设置管理员类型
	 * @param admin_type
	 */
	public void setAdminType(int admin_type) {
		if (this.admin_type == admin_type)
			return;
		this.admin_type = admin_type;
	}
	
	/**
	 * 保存管理员类型
	 * @param admin_type
	 */
	public void saveAdminType(int admin_type) {
		if (this.admin_type == admin_type)
			return;
		this.admin_type = admin_type;
		saveField("admin_type", admin_type);
	}

	/**
	 * 获取竞技场名称
	 * @return
	 */
	public String getArenaName() {
		return arena_name;
	}
	
	/**
	 * 设置竞技场名称
	 * @param arena_name
	 */
	public void setArenaName(String arena_name) {
		if (this.arena_name.equals(arena_name))
			return;
		this.arena_name = arena_name;
	}

	/**
	 * 保存竞技场名称
	 * @param arena_name
	 */
	public void saveArenaName(String arena_name) {
		if (this.arena_name.equals(arena_name))
			return;
		this.arena_name = arena_name;
		saveField("arena_name", arena_name);
	}

	/**
	 * 获取竞技场图标
	 * @return
	 */
	public String getArenaIcon() {
		return arena_icon;
	}
	
	/**
	 * 设置竞技场图标
	 * @param arena_icon
	 */
	public void setArenaIcon(String arena_icon) {
		if (this.arena_icon.equals(arena_icon))
			return;
		this.arena_icon = arena_icon;
	}
	
	/**
	 * 保存竞技场图标
	 * @param arena_icon
	 */
	public void saveArenaIcon(String arena_icon) {
		if (this.arena_icon.equals(arena_icon))
			return;
		this.arena_icon = arena_icon;
		saveField("arena_icon", arena_icon);
	}

	/**
	 * 获取竞技场入场费
	 * @return
	 */
	public int getArenaCost() {
		return arena_cost;
	}

	/**
	 * 设置竞技场入场费
	 * @param arena_point
	 */
	public void setArenaCost(int arena_point) {
		if (this.arena_cost == arena_point)
			return;
		this.arena_cost = arena_point;
	}

	/**
	 * 保存竞技场入场费
	 * @param arena_point
	 */
	public void saveArenaCost(int arena_point) {
		if (this.arena_cost == arena_point)
			return;
		this.arena_cost = arena_point;
		saveField("arena_cost", arena_point);
	}

	/**
	 * 获取竞技场概况
	 * @return
	 */
	public String getArenaSurvey() {
		return arena_survey;
	}
	
	/**
	 * 设置竞技场概况
	 * @param arena_survey
	 */
	public void setArenaSurvey(String arena_survey) {
		if (this.arena_survey.equals(arena_survey)) 
			return;
		this.arena_survey = arena_survey;
	}
	
	/**
	 * 保存竞技场概况
	 * @param arena_survey
	 */
	public void saveArenaSurvey(String arena_survey) {
		if (this.arena_survey.equals(arena_survey)) 
			return;
		this.arena_survey = arena_survey;
		saveField("arena_survey", arena_survey);
	}

	/**
	 * 获取说明、规则
	 * @return
	 */
	public String getArenaExplain() {
		return arena_explain;
	}
	
	/**
	 * 设置说明、规则
	 * @param arena_explain
	 */
	public void setArenaExplain(String arena_explain) {
		if (this.arena_explain.equals(arena_explain))
			return;
		this.arena_explain = arena_explain;
	}
		
	/**
	 * 保存说明、规则
	 * @param arena_explain
	 */
	public void saveArenaExplain(String arena_explain) {
		if (this.arena_explain.equals(arena_explain))
			return;
		this.arena_explain = arena_explain;
		saveField("arena_explain", arena_explain);
	}

	/**
	 * 获取奖品信息
	 * @return
	 */
	public String getArenaPrize() {
		return arena_prize;
	}

	/**
	 * 设置奖品信息
	 * @return
	 */
	public void setArenaPrize(String arena_prize) {
		if (this.arena_prize.equals(arena_prize))
			return;
		this.arena_prize = arena_prize;
	}

	/**
	 * 保存奖品信息
	 * @return
	 */
	public void saveArenaPrize(String arena_prize) {
		if (this.arena_prize.equals(arena_prize))
			return;
		this.arena_prize = arena_prize;
		saveField("arena_prize", arena_prize);
	}

	/**
	 * 获取竞技场玩法
	 * @return
	 */
	public String getArenaCfg() {
		return arena_cfg;
	}

	/**
	 * 设置竞技场玩法
	 * @return
	 */
	public void setArenaCfg(String arena_cfg) {
		if (this.arena_cfg.equals(arena_cfg))
			return;
		this.arena_cfg = arena_cfg;
	}

	/**
	 * 保存竞技场玩法
	 * @return
	 */
	public void saveArenaCfg(String arena_cfg) {
		if (this.arena_cfg.equals(arena_cfg))
			return;
		this.arena_cfg = arena_cfg;
		saveField("arena_cfg", arena_cfg);
	}

	
	/**
	 * 获取启动条件(arena_start_type:1、时间，2、人数)
	 * @return
	 */
	public int getStartCondition() {
		return start_condition;
	}
	
	/**
	 * 设置启动条件(arena_start_type:1、时间，2、人数)
	 * @param start_condition
	 */
	public void setStartCondition(int start_condition) {
		if (this.start_condition == start_condition)
			return;
		this.start_condition = start_condition;
	}

	/**
	 * 保存启动条件(arena_start_type:1、时间，2、人数)
	 * @param start_condition
	 */
	public void saveStartCondition(int start_condition) {
		if (this.start_condition == start_condition)
			return;
		this.start_condition = start_condition;
		saveField("start_condition", start_condition);
	}

	/**
	 * 获取 游戏类型
	 * @return
	 */
	public int getGameType() {
		return game_type;
	}
	
	/**
	 * 设置 游戏类型
	 * @param game_type
	 */
	public void setGameType(int game_type) {
		if (this.game_type == game_type)
			return;
		this.game_type = game_type;
	}
	
	/**
	 * 保存 游戏类型
	 * @param game_type
	 */
	public void saveGameType(int game_type) {
		if (this.game_type == game_type)
			return;
		this.game_type = game_type;
		saveField("game_type", game_type);
	}

	/**
	 * 获取 消耗类型
	 * @return
	 */
	public int getPrizeType() {
		return prize_type;
	}
	
	/**
	 * 设置 消耗类型
	 * @param prize_type
	 */
	public void setPrizeType(int prize_type) {
		if (this.prize_type == prize_type)
			return;
		this.prize_type = prize_type;
	}
	
	/**
	 * 保存 消耗类型
	 * @param prize_type
	 */
	public void savePrizeType(int prize_type) {
		if (this.prize_type == prize_type)
			return;
		this.prize_type = prize_type;
		saveField("prize_type", prize_type);
	}

	/**
	 * 获取 开始类型(1、时间，2、人数)
	 * @return
	 */
	public int getArenaStartType() {
		return arena_start_type;
	}

	/**
	 * 设置 开始类型(1、时间，2、人数)
	 * @param arena_start_type
	 */
	public void setArenaStartType(int arena_start_type) {
		if (this.arena_start_type == arena_start_type)
			return;
		this.arena_start_type = arena_start_type;
	}
	
	/**
	 * 保存 开始类型(1、时间，2、人数)
	 * @param arena_start_type
	 */
	public void saveArenaStartType(int arena_start_type) {
		if (this.arena_start_type == arena_start_type)
			return;
		this.arena_start_type = arena_start_type;
		saveField("arena_start_type", arena_start_type);
	}

	/**
	 * 获取 竞技场类型
	 * @return
	 */
	public int getArenaType() {
		return arena_type;
	}
	
	/**
	 * 设置 竞技场类型
	 * @param arena_type
	 */
	public void setArenaType(int arena_type) {
		if (this.arena_type == arena_type)
			return;
		this.arena_type = arena_type;
	}
	
	/**
	 * 保存 竞技场类型
	 * @param arena_type
	 */
	public void saveArenaType(int arena_type) {
		if (this.arena_type == arena_type)
			return;
		this.arena_type = arena_type;
		saveField("arena_type", arena_type);
	}

	/**
	 * 获取 专属场 密码
	 * @return
	 */
	public int getExclusiveKey() {
		return exclusive_key;
	}

	/**
	 * 设置 专属场 密码
	 * @param exclusive_key
	 */
	public void setExclusiveKey(int exclusive_key) {
		if (this.exclusive_key == exclusive_key)
			return;
		this.exclusive_key = exclusive_key;
	}

	/**
	 * 保存 专属场 密码
	 * @param exclusive_key
	 */
	public void saveExclusiveKey(int exclusive_key) {
		if (this.exclusive_key == exclusive_key)
			return;
		this.exclusive_key = exclusive_key;
		saveField("exclusive_key", exclusive_key);
	}

	
	
	/**
	 * 获取 竞技场状态
	 * @return
	 */
	public int getArenaState() {
		return arena_state;
	}

	/**
	 * 设置 竞技场状态
	 * @param arena_state
	 */
	public void setArenaState(int arena_state) {
		if (this.arena_state == arena_state)
			return;
		this.arena_state = arena_state;
	}
	
	/**
	 * 保存 竞技场状态
	 * @param arena_state
	 */
	public void saveArenaState(int arena_state) {
		if (this.arena_state == arena_state)
			return;
		this.arena_state = arena_state;
		saveField("arena_state", arena_state);
	}

	
	
	
	
	
	public int getFormat_type() {
		return format_type;
	}

	public void setFormat_type(int format_type) {
		if (this.format_type == format_type)
			return;
		this.format_type = format_type;
	}

	public void saveFormat_type(int format_type) {
		if (this.format_type == format_type)
			return;
		this.format_type = format_type;
		saveField("format_type", format_type);

	}

	
	public String getFormat_state() {
		return format_state;
	}

	public void setFormat_state(String format_state) {
		if (this.format_state.equals(format_state))
			return;
		this.format_state = format_state;
	}
	
	public void saveFormat_state(String format_state) {
		if (this.format_state.equals(format_state))
			return;
		this.format_state = format_state;
		saveField("format_state", format_state);
	}


	public int getTime_type() {
		return time_type;
	}

	public void setTime_type(int time_type) {
		if (this.time_type == time_type)
			return;
		this.time_type = time_type;
	}
	
	public void saveTime_type(int time_type) {
		if (this.time_type == time_type)
			return;
		this.time_type = time_type;
		saveField("time_type", time_type);
	}


	public int getTime_state() {
		return time_state;
	}

	public void setTime_state(int time_state) {
		if (this.time_state == time_state)
			return;
		this.time_state = time_state;
	}
	
	public void saveTime_state(int time_state) {
		if (this.time_state == time_state)
			return;
		this.time_state = time_state;
		saveField("time_state", time_state);
	}


	public int getClose_time() {
		return close_time;
	}

	public void setClose_time(int close_time) {
		if (this.close_time == close_time)
			return;
		this.close_time = close_time;
	}
	
	public void saveClose_time(int close_time) {
		if (this.close_time == close_time)
			return;
		this.close_time = close_time;
		saveField("close_time", close_time);
	}

	/**
	 * 获取 更新时间
	 * @return
	 */
	public int getupdate_time() {
		return update_time;
	}
	
	/**
	 * 设置 更新时间
	 * @param update_time
	 */
	public void setupdate_time(int update_time) {
		if (this.update_time == update_time)
			return;
		this.update_time = update_time;
	}
	
	/**
	 * 保存 更新时间
	 * @param update_time
	 */
	public void saveupdate_time(int update_time) {
		if (this.update_time == update_time)
			return;
		this.update_time = update_time;
		saveField("update_time", update_time);
	}
	
	
	
	public int getStart_time_type() {
		return start_time_type;
	}

	public void setStart_time_type(int start_time_type) {
		if (this.start_time_type == start_time_type)
			return;
		this.start_time_type = start_time_type;
	}

	public void saveStart_time_type(int start_time_type) {
		if (this.start_time_type == start_time_type)
			return;
		this.start_time_type = start_time_type;
		saveField("start_time_type", start_time_type);
	}

	
	public int getcreate_time() {
		return create_time;
	}

	public void setcreate_time(int create_time) {
		if (this.create_time == create_time)
			return;
		this.create_time = create_time;
	}
	
	public void savecreate_time(int create_time) {
		if (this.create_time == create_time)
			return;
		this.create_time = create_time;
		saveField("create_time", create_time);
	}

	

	public int getArena_round() {
		return arena_round;
	}

	public void setArena_round(int arena_round) {
		if (this.arena_round == arena_round) {
			return;
		}
		this.arena_round = arena_round;
	}

	public void saveArena_round(int arena_round) {
		if (this.arena_round == arena_round) {
			return;
		}
		this.arena_round = arena_round;
		saveField("arena_round", arena_round);
	}
	
	
	
	public int getClub_id() {
		return club_id;
	}

	public void setClub_id(int club_id) {
		if (this.club_id == club_id)
			return;
		this.club_id = club_id;
	}

	public void saveClub_id(int club_id) {
		if (this.club_id == club_id)
			return;
		this.club_id = club_id;
		saveField("club_id", club_id);
	}
	
	
	

	public String getLevel_list() {
		return level_list;
	}

	public void setLevel_list(String level_list) {
		if (this.level_list.equals(level_list))
			return;
		this.level_list = level_list;
	}

	public void saveLevel_list(String level_list) {
		if (this.level_list.equals(level_list))
			return;
		this.level_list = level_list;
		saveField("level_list", level_list);
	}

	
	public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `arena` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`admin_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '管理员ID',"
                + "`admin_type` int(3) NOT NULL DEFAULT '0' COMMENT '管理员类型',"
                + "`arena_name` varchar(255) NOT NULL DEFAULT '' COMMENT '名称',"
                + "`arena_icon` varchar(255) NOT NULL DEFAULT '' COMMENT '图标',"
                + "`arena_cost` int(11) NOT NULL DEFAULT '0' COMMENT '费用',"
				+ "`arena_survey`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '概况' ,"
				+ "`arena_explain`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '说明、规则' ,"
				+ "`arena_prize`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '奖品信息' ,"
				+ "`arena_cfg`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '游戏玩法' ,"
                + "`start_condition` int(11) NOT NULL DEFAULT '0' COMMENT '启动条件(arena_start_type:1、时间，2、人数)',"
                + "`game_type` int(5) NOT NULL DEFAULT '0' COMMENT '游戏类型',"
                + "`prize_type` int(2) NOT NULL DEFAULT '0' COMMENT '消耗类型',"
                + "`arena_start_type` int(2) NOT NULL DEFAULT '0' COMMENT '开始类型(1、时间，2、人数)',"
                + "`arena_type` int(2) NOT NULL DEFAULT '0' COMMENT '竞技场类型(1、大众场，2、专属场)',"
                + "`exclusive_key` int(11) NOT NULL DEFAULT '0' COMMENT '专属场Key(2、专属场使用)',"
                + "`arena_state` int(2) NOT NULL DEFAULT '0' COMMENT '竞技场状态',"
                + "`format_type` int(2) NOT NULL DEFAULT '1' COMMENT '赛制状态1.定局积分赛(默认)2.打立出局赛.3.瑞士移位赛',"
                + "`format_state` text NOT NULL COMMENT '赛制设置与format_type匹配',"
  			  	+ "`time_type` int(2) NOT NULL DEFAULT '0' COMMENT '玩家参加次数限制,1:无限次,2:按日,3:按周',"
  			  	+ "`time_state` int(11) NOT NULL DEFAULT '0' COMMENT '与time_type匹配,次数',"
  			  	+ "`close_time` int(11) NOT NULL COMMENT '关闭时间(若不为空则该比赛在此时关闭)',"
                + "`update_time` int(11) NOT NULL DEFAULT '0' COMMENT '更新时间',"              
                + "`start_time_type` int(11) NOT NULL DEFAULT '1' COMMENT '启动条件的时间类型(1、正常，2、每日、3、每周)',"      
                + "`create_time` int(11) NOT NULL DEFAULT '0' COMMENT '创建时间',"      
                + "`arena_round` int(11) NOT NULL DEFAULT '1' COMMENT '赛事轮数(默认1)',"      
                + "`club_id` int(11) NOT NULL DEFAULT '0' COMMENT '俱乐部ID',"
                + "`level_list`  text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '代理俱乐部等级列表' ,"  
                + "PRIMARY KEY (`id`),"
                + "KEY `exclusive_key` (`exclusive_key`,`arena_state`)"
                + ") COMMENT='竞技场'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
	

	
}
