package com.ddm.server.business.global.room.base;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.ShareDefine;
import com.ddm.common.proto.c2s.cclass.BaseRoomCfgAbstract;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.fzmj.FZMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.hbyxmj.HBYXRoomCfg;
import com.ddm.common.proto.c2s.cclass.hzmj.HZRoomCfg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.namj.NAMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.ndmj.NDMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.nn.NNRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.npgzmj.NPGZMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.npmj.NPMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.pt13mj.PT13MJRoomCfg;
import com.ddm.common.proto.c2s.cclass.ptmj.PTMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.qdmj.QDRoomCfg;
import com.ddm.common.proto.c2s.cclass.qzmj.QZMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.sg.SGRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.smmj.SMMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.ssmj.SSMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.xmmj.XMMJRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.xymj.XYMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.ygmj.YGMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.zjjhmj.ZJJHMJRoomCfg;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.zzmj.ZZMJRoomCfg;
import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.StringUtils;
import com.google.gson.Gson;

/**
 * 房间类型管理器
 * @author Huaxing
 *
 */
public class RoomClassMgr {
	
	private static RoomClassMgr instance = new RoomClassMgr();
	public static RoomClassMgr getInstance() {
		return instance;
	}
	
	public BaseRoomConfigure RoomConfigure (BaseRoomConfigure bRoomConfigure) {
		return RoomConfigure(bRoomConfigure,null);
	}
	
	/**
	 * 获取房间配置
	 * @param bRoomConfigure
	 * @param cfgStr
	 * @return
	 */
	public BaseRoomConfigure RoomConfigure (BaseRoomConfigure bRoomConfigure,String cfgStr) {
		BaseRoomCfgAbstract roomCfg = null;
        switch (bRoomConfigure.getGameType()) {
		case HZMJ:
			bRoomConfigure.setGameType(GameType.HZMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_HZ);
	    	
	    	bRoomConfigure.setClassType(ClassType.MJ);
	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {	    		
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, HZRoomCfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new HZRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0) 
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, HZRoomCfg.class));
	    	}
			break;
		case LYMJ:
			bRoomConfigure.setGameType(GameType.LYMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_LYMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);
	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, LYMJRoom_Cfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new LYMJRoom_Cfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, LYMJRoom_Cfg.class));
	    	}
			break;
		case SSS:
			bRoomConfigure.setGameType(GameType.SSS);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_SSS);
	    	bRoomConfigure.setPlayerNum(ShareDefine.MAXPLAYERNUM_SSS);
	    	bRoomConfigure.setClassType(ClassType.PK);
	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, SSSRoom_Cfg.class));
	    		} else {
		    		SSSRoom_Cfg cfg = new SSSRoom_Cfg();
		    		cfg.playerNum = ShareDefine.MAXPLAYERNUM_SSS;
		    		bRoomConfigure.setRoomCfg(cfg);
	    		}

	    		

	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, SSSRoom_Cfg.class));
	    	}
			break;
		case XMMJ:
			bRoomConfigure.setGameType(GameType.XMMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_XMMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, XMMJRoom_Cfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new XMMJRoom_Cfg());
	    		}
	    	} else if (StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0 )
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, XMMJRoom_Cfg.class));
	    	}
			break;
		case NN:
			bRoomConfigure.setGameType(GameType.NN);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_NN);
	    	bRoomConfigure.setPlayerNum(ShareDefine.MAXPLAYERNUM_NN);
	    	bRoomConfigure.setClassType(ClassType.PK);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, NNRoom_Cfg.class));
	    		} else {
		    		NNRoom_Cfg cfg = new NNRoom_Cfg();
		    		cfg.playerNum = ShareDefine.MAXPLAYERNUM_NN;
		    		bRoomConfigure.setRoomCfg(cfg);
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, NNRoom_Cfg.class));
	    	}
			break;
		case SG:
			bRoomConfigure.setGameType(GameType.SG);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_SG);
	    	bRoomConfigure.setPlayerNum(ShareDefine.MAXPLAYERNUM_SG);
	    	bRoomConfigure.setClassType(ClassType.PK);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, SGRoom_Cfg.class));
	    		} else {
		    		SGRoom_Cfg cfg = new SGRoom_Cfg();
		    		cfg.playerNum = ShareDefine.MAXPLAYERNUM_SG;
		    		bRoomConfigure.setRoomCfg(cfg);
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, SGRoom_Cfg.class));
	    	}
			break;
		case FZMJ:
			bRoomConfigure.setGameType(GameType.FZMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_FZMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, FZMJRoomCfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new FZMJRoomCfg());
	    		}
	    	} else if (StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0 )
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, FZMJRoomCfg.class));
	    	}
			break;
		case QZMJ:
			bRoomConfigure.setGameType(GameType.QZMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_QZMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, QZMJRoomCfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new QZMJRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, QZMJRoomCfg.class));
	    	}
			break;
		case ZZMJ:
			bRoomConfigure.setGameType(GameType.ZZMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_ZZMJ);	   
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, ZZMJRoomCfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new ZZMJRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, ZZMJRoomCfg.class));
	    	}
			break;
		case ZJH:
			bRoomConfigure.setGameType(GameType.ZJH);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_ZJH);
	    	bRoomConfigure.setPlayerNum(ShareDefine.MAXPLAYERNUM_ZJH);
	    	bRoomConfigure.setClassType(ClassType.PK);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, ZJHRoom_Cfg.class));
	    		} else {
			    	ZJHRoom_Cfg cfg = new ZJHRoom_Cfg();
			    	cfg.baseMark = bRoomConfigure.getBaseMark();
			    	cfg.playerNum = ShareDefine.MAXPLAYERNUM_ZJH;
		    		bRoomConfigure.setRoomCfg(cfg);
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, ZJHRoom_Cfg.class));
	    	}
			break;
			
		case PTMJ:
			bRoomConfigure.setGameType(GameType.PTMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_PTMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, PTMJRoomCfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new PTMJRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, PTMJRoomCfg.class));
	    	}
			break;
		case XYMJ:
			bRoomConfigure.setGameType(GameType.XYMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_XYMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, XYMJRoomCfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new XYMJRoomCfg());
	    		}
	    	} else if (StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0 )
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, XYMJRoomCfg.class));
	    	}
			break;
		case NDMJ:
			bRoomConfigure.setGameType(GameType.NDMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_NDMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, NDMJRoomCfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new NDMJRoomCfg());
	    		}
	    	} else if (StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0 )
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, NDMJRoomCfg.class));
	    	}
			break;
		case NPMJ:
			bRoomConfigure.setGameType(GameType.NPMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_NPMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, NPMJRoomCfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new NPMJRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, NPMJRoomCfg.class));
	    	}
			break;
		case SSMJ:
			bRoomConfigure.setGameType(GameType.SSMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_SSMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, SSMJRoomCfg.class));
	    		} else {
	    			bRoomConfigure.setRoomCfg(new SSMJRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, SSMJRoomCfg.class));
	    	}
			break;
		case PDK:
			bRoomConfigure.setGameType(GameType.PDK);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_PDK);
	    	bRoomConfigure.setClassType(ClassType.PK);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, PDKRoom_Cfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new PDKRoom_Cfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, PDKRoom_Cfg.class));
	    	}
			break;
		case YGLFL:
			bRoomConfigure.setGameType(GameType.YGLFL);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_YGLFL);
	    	bRoomConfigure.setClassType(ClassType.PK);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, YGLFLRoom_Cfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new YGLFLRoom_Cfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, YGLFLRoom_Cfg.class));
	    	}
			break;
		case NAMJ:
			bRoomConfigure.setGameType(GameType.NAMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_NAMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, NAMJRoomCfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new NAMJRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, NAMJRoomCfg.class));
	    	}
	    	
			break;
		case SMMJ:
			bRoomConfigure.setGameType(GameType.SMMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_SMMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, SMMJRoomCfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new SMMJRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, SMMJRoomCfg.class));
	    	}	
			break;
		case PT13MJ:
			bRoomConfigure.setGameType(GameType.PT13MJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_PT13MJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, PT13MJRoomCfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new PT13MJRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, PT13MJRoomCfg.class));
	    	}	
			break;
		case NPGZMJ:
			bRoomConfigure.setGameType(GameType.NPGZMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_NPGZMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, NPGZMJRoomCfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new NPGZMJRoomCfg());
	    		}
	    	} else if (StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0 )
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, NPGZMJRoomCfg.class));
	    	}	
	    	
			break;
		case ZJJHMJ:
			bRoomConfigure.setGameType(GameType.ZJJHMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_ZJJHMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, ZJJHMJRoomCfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new ZJJHMJRoomCfg());
	    		}
	    	} else if (StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0 )
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, ZJJHMJRoomCfg.class));
	    	}	
			break;
		case HBYXMJ:
			bRoomConfigure.setGameType(GameType.HBYXMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_HBYXMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, HBYXRoomCfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new HBYXRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, HBYXRoomCfg.class));
	    	}	
			break;
		case QDMJ:
			bRoomConfigure.setGameType(GameType.QDMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_QDMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, QDRoomCfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new QDRoomCfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, QDRoomCfg.class));
	    	}	
			break;	
		case ZYPK:
			bRoomConfigure.setGameType(GameType.ZYPK);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_ZYPK);
	    	bRoomConfigure.setClassType(ClassType.PK);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, ZYPKRoom_Cfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new ZYPKRoom_Cfg());
	    		}
	    	} else if ( StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0)
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, ZYPKRoom_Cfg.class));
	    	}

			break;
		case YGMJ:
			bRoomConfigure.setGameType(GameType.YGMJ);
	    	bRoomConfigure.setItemFlow(ItemFlow.CreateRoom_YGMJ);
	    	bRoomConfigure.setClassType(ClassType.MJ);

	    	if (PrizeType.Gold.equals(bRoomConfigure.getPrizeType())) {
	    		if(CreateType.ARENA.value() == bRoomConfigure.getCreateType()) {
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, YGMJRoomCfg.class));
	    		} else {
		    		bRoomConfigure.setRoomCfg(new YGMJRoomCfg());
	    		}
	    	} else if (StringUtils.isNotStrNull(cfgStr)) {
	    		if(bRoomConfigure.getClubID() > 0 )
	    			bRoomConfigure.setRoomCfg(classCfg(cfgStr, YGMJRoomCfg.class));
	    	}	

			break;

		default:
			return null;
		}
		roomCfg = (BaseRoomCfgAbstract) bRoomConfigure.getRoomCfg();
		bRoomConfigure.setPaymentRoomCardType(roomCfg.paymentRoomCardType);
		bRoomConfigure.setPlayerNum(roomCfg.playerNum);
		bRoomConfigure.setSetCount(roomCfg.setCount);
		bRoomConfigure.setCreateType(roomCfg.createType);
		if(StringUtils.isNotStrNull(cfgStr) && bRoomConfigure.getClubID() > 0){
		}else if(PrizeType.RoomCard.equals(bRoomConfigure.getPrizeType())) {
	    	//配置俱乐部
			bRoomConfigure.setGameIndex(roomCfg.gameIndex);
	    	bRoomConfigure.setClubID(roomCfg.clubID);
		}
		return bRoomConfigure;

	}
	
	/**
	 * 通过json解析
	 * @param cfgStr
	 * @param className
	 * @return
	 */
	public <T extends BaseRoomCfgAbstract> T classCfg(String cfgStr, Class<T> className) {
	    T clientPack = null;
	    try {
	        clientPack = new Gson().<T>fromJson(cfgStr, className);
	    } catch (Exception e) {
	        CommLogD.error("classCfg:" + e.toString());
	    }
	    if (clientPack == null) {
	        try {
	            clientPack = className.newInstance(); // 这里可能需要改为 getDeclaredConstructor().newInstance()
	        } catch (InstantiationException | IllegalAccessException e) {
	            e.printStackTrace();
	        }
	    }
	    return clientPack;
	}


	
	public BaseRoomCfgAbstract RoomCfgAbstract (BaseCreateRoomAbstract clientPack,BaseRoomCfgAbstract roomCfg) {
//		BaseRoomCfgAbstract roomCfg = new BaseRoomCfgAbstract();
		roomCfg.playerNum = clientPack.playerNum;
		roomCfg.setCount = clientPack.setCount;
		roomCfg.paymentRoomCardType = clientPack.paymentRoomCardType;
		roomCfg.wanfa = clientPack.wanfa;
		roomCfg.kexuanwanfa = clientPack.kexuanwanfa;
		roomCfg.clubID = clientPack.clubID;
		roomCfg.gameIndex = clientPack.gameIndex;
		roomCfg.createType = clientPack.createType;
		return roomCfg;

	}
	
	
	
}
