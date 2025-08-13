package com.ddm.server.core.server;

import BaseServer.Monitor;
import ConsoleTask.ConsoleTaskManager;
import bsh.EvalError;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.IApp;
import com.ddm.common.server.common.db.DBCons;
import com.ddm.common.server.common.db.DatabaseFactory;
import com.ddm.common.server.common.db.mgr.Game_DBVersionManager;
import com.ddm.common.server.common.db.mgr.Log_DBVersionManager;
import com.ddm.common.server.common.mgr.sensitive.SensitiveWordMgr;
import com.ddm.common.server.http.server.HttpDispather;
import com.ddm.common.server.http.server.MGHttpServer;
import com.ddm.common.server.logger.flow.db.DBFlowMgr;
import com.ddm.server.business.global.GM.MaintainServerMgr;
import com.ddm.server.business.global.arena.ArenaMgr;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.eMail.EMailMgr;
import com.ddm.server.business.global.family.FamilyManager;
import com.ddm.server.business.global.gameconfig.GameConfigMgr;
import com.ddm.server.business.global.notice.NoticeMgr;
import com.ddm.server.business.global.rank.RankMgr;
import com.ddm.server.business.global.refresh.RefreshMgr;
import com.ddm.server.business.global.room.RoomKeyMgr;
import com.ddm.server.business.global.room.RoomRecordMgr;
import com.ddm.server.business.global.room.UselessKeyMgr;
import com.ddm.server.business.global.room.base.PlayBackMgr;
import com.ddm.server.business.global.world.WorldInfoManager;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.RobotMgr;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.logger.flow.FlowLogger;
import com.ddm.server.core.logger.flow.GameFlowLogger;
import com.ddm.server.core.network.client2game.ClientAcceptor;
import com.ddm.server.core.network.http.handler.Recharge;
import com.sun.net.httpserver.HttpServer;

import java.io.File;

public class GameServer extends IApp {
//	public final static boolean DEBUG = false;
	// //公共修改设置-----暂时。
	public final static boolean ROOMTEST = false;

	public static void main(String[] args) throws EvalError {
		GameServer app = new GameServer();
		app.init(args);
		app.start();
	}


	public void startup(String[] args) {

		GameServer app = new GameServer();
		app.init(args);
		app.start();

	}


	@Override
	protected void beforeInit(String configDir) {
		CommLogD.info("beforeInit start >>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
		loadBasicConfig(configDir, "logback_game.xml");
		loadRemoteConfig("server_id", System.getProperty("game_sid"), configDir, "game.properties");
		CommLogD.info("beforeInit finished >>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
	}

	@Override
	protected boolean initBase() {

		// 基础管理器初始化
		ConsoleTaskManager.GetInstance().setRunner(new BshRunner());
		CommLogD.info("===========基础管理器初始化完成==============");
		RefDataMgr.getInstance().reload();

		SensitiveWordMgr.getInstance().init(RefDataMgr.getInstance().getRefPath() + File.separator + "keywords.txt");
		SensitiveWordMgr.getInstance().reload();

		// 载入db
		// 游戏数据库
		DBCons.setDBFactory(
				new DatabaseFactory(ServerConfig.DBUrl(), ServerConfig.DBUser(), ServerConfig.DBPassword()));
		// 后台数据库
		DBCons.setZleDBFactory(
				new DatabaseFactory(ServerConfig.ZLEDBUrl(), ServerConfig.ZLEDBUser(), ServerConfig.ZLEDBPassword()));
		// 日志数据库
		DBCons.setLogDBFactory(
				new DatabaseFactory(ServerConfig.LogDBUrl(), ServerConfig.LogDBUser(), ServerConfig.LogDBPassword()));
		// 检查并且更新版本
		Game_DBVersionManager.getInstance().checkAndUpdateVersion("core.database.game.bo");
		DBFlowMgr.getInstance().updateDB("core.logger.flow.impl.db");

		// db 自动更新
		Game_DBVersionManager.getInstance().setNewestVersion("1.0.0.1");
		Log_DBVersionManager.getInstance().setNewestVersion("1.0.0.1");

		if (!Game_DBVersionManager.getInstance().runAutoVersionUpdate("core.database.game.update")
				|| !Log_DBVersionManager.getInstance().runAutoVersionUpdate("core.database.log.update")) {
			CommLogD.error("!!!!!!!!! 数据库版本升级失败 !!!!!!!!!!");
			return false;
		}

		// 初始化流水日志
		FlowLogger.getInstance().init(GameFlowLogger.class, "core.logger.flow.impl");
		DBFlowMgr.getInstance().start();// 延迟启动日志流水定时器

		// 初始化开服时间
		OpenSeverTime.getInstance().init();
		// 注册内存清理策略
		Monitor.getInstance().regCleanMemory(CleanMemory.GetInstance());
		return true;
	}

	@Override
	protected boolean initNetwork() {
		ClientAcceptor.getInstance().startSocket(Integer.getInteger("GameServer.ClientPort"));
		starHttp();
		return true;
	}

	@Override
	protected boolean initLogic() {
		
		// 服务器配置
		DynamicConfig.init();
		// 全服数据
		WorldInfoManager.getInstance().init();
		// 服务器维护
		MaintainServerMgr.getInstance().init();
		// 公告管理
		NoticeMgr.getInstance().init();
		// 排行榜
		RankMgr.getInstance().init();
		// 每日刷新
		RefreshMgr.getInstance().init();
		// 玩家管理
		PlayerMgr.getInstance().init();
		// 机器人管理
		RobotMgr.getInstance().init();
		GameConfigMgr.getInstance().init();
		// 记录
		RoomRecordMgr.getInstance().init();
		// 工会管理
		FamilyManager.getInstance().init();
		//初始化roomkey
		RoomKeyMgr.getInstance().init();
		UselessKeyMgr.getInstance().init();
		// 俱乐部
		ClubMgr.getInstance().init();
		//邮件
		EMailMgr.getInstance().init();
		// 回放码管理器
		PlayBackMgr.getInstance().init();
		//
		ArenaMgr.getInstance().init();
		
		return true;
	}

	@Override
	protected void afterInit() {

	}

	@Override
	protected void start() {
//		HeartBeat.start();
	}

	public void starHttp() {
		try {
			HttpDispather dispather = new HttpDispather();
			String pack = Recharge.class.getPackage().getName();
			dispather.init(pack);
			HttpServer httpServer = MGHttpServer.createServer(Integer.getInteger("Server.HttpServer", 9888), dispather,
					"/");
			httpServer.start();
		} catch (Exception e) {
			CommLogD.error("启动Http错误", e);
			System.exit(-1);
		}
	}

	public static void reload() {
		RefDataMgr.getInstance().reload();
		SensitiveWordMgr.getInstance().reload();
	}
}
