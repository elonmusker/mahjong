package com.ddm.server.business.player.feature;

import com.ddm.common.cenum.FamilyEnum.BindingFamilyEnum;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.PlayerBindingFamily;
import com.ddm.common.proto.c2s.iclass.S2119_InitPlayerFamily;
import com.ddm.common.proto.c2s.iclass.SPlayer_BindingFamily;
import com.ddm.common.proto.c2s.iclass.SPlayer_GameList;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.common.utils.TypeUtils;
import com.ddm.common.server.common.utils.secure.MD5;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.family.Family;
import com.ddm.server.business.global.family.FamilyManager;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.database.game.bo.FamilyBO;
import com.ddm.server.core.database.game.bo.PlayerBO;
import com.ddm.server.core.database.game.bo.PlayerBindingFamilyBO;
import com.ddm.server.core.database.game.bo.PlayerFamilyBO;
import com.ddm.server.core.database.zle.bo.GameTypeBO;
import com.ddm.server.core.database.zle.bo.OnelevelAgentsBO;
import com.ddm.server.core.database.zle.bo.TopAgentsBO;
import com.ddm.server.core.database.zle.bo.VicePresidentBO;

import java.util.ArrayList;
import java.util.HashMap;

public class PlayerFamily extends Feature {
//	public static final int Reward = 6;
	
	public static final int ONE = 1;
	public static final int FAMILY = 2;
	public static final int FU_FAMILY = 3;
	public static final int PLAYER = 4;
	
	PlayerFamilyBO bo = null;

	public PlayerFamily(Player data) {
		super(data);
	}

	@Override
	public void loadDB() {
		this.bo = BM.getBM(PlayerFamilyBO.class).findOne("pid", player.getPid());
		if (null == this.bo) {
			this.bo = new PlayerFamilyBO();
			this.bo.setPid(player.getPid());
			this.bo.insert_sync();
		}
	}

	public PlayerFamilyBO getBo() {
		return this.bo;
	}

	// ---------触发接口------------
	public void onChangePlayerFamily(long familyID) {
		this.lock();
		this.bo.saveFamilyID(familyID);
		this.unlock();
		if (player.isOnline()) {
			player.pushProto("S2119_InitPlayerFamily", this.getPlayerFamilyInfo(false));
		}

	}

	// --------封包数据获取--------
	public S2119_InitPlayerFamily getPlayerFamilyInfo(boolean isInfo) {
		if (isInfo)
			loadDB();
		return S2119_InitPlayerFamily.make(this.bo.getFamilyID());
	}

	
	public void bindingFamily (WebSocketRequest request,String pidStr,BindingFamilyEnum bFamilyEnum) {
		switch (bFamilyEnum) {
		case Not:
			request.error(ErrorCode.InvalidParam, "not bindingFamily");
			break;
		case Select:
			selectFamily(request,bFamilyEnum);
			break;
		case Check:
		case BinDing:
			if (!StringUtils.isNotStrNull(pidStr))
				return;
			playerBindingFamily(request,pidStr,bFamilyEnum);
			break;
		default:
			break;
		}
	}
	
	public void selectFamily (WebSocketRequest request,BindingFamilyEnum bFamilyEnum) {
		//检查玩家是否拥有工会
		if (this.player.getFamiliID() == Family.DefaultFamilyID) {
			request.error(ErrorCode.NotAllow, "not DefaultFamilyID : " +this.player.getFamiliID());
			return;
		}
		Family family = FamilyManager.getInstance().getFamily(this.player.getFamiliID());
		if (null == family) {
			request.error(ErrorCode.NotAllow, "not Family : " +this.player.getFamiliID());
			return;
		}
		
		this.player.getReferer();
		this.player.getPlayerBO().getReal_referer();
		
		PlayerBindingFamily pBindingFamily = new PlayerBindingFamily(family.getFamilyBO().getFamilyID(), family.getFamilyBO().getName());
		bindingFamilyNotice(request,bFamilyEnum,pBindingFamily);
	}
	
	/**
	 * 玩家绑定工会
	 * 是否检查
	 */
	public void playerBindingFamily (WebSocketRequest request,String pidStr,BindingFamilyEnum bFamilyEnum) {
		if (null == bFamilyEnum || bFamilyEnum == BindingFamilyEnum.Not) {
			request.error(ErrorCode.NotAllow, "not BindingFamilyEnum  ");
			return;
		}
		//检查玩家是否拥有工会
		if (this.player.getFamiliID() > Family.DefaultFamilyID) {
			request.error(ErrorCode.NotAllow, "FamiliID : "+this.player.getFamiliID());
			return;
		}
		//获取完整的pid
		long pid = StringUtils.getPid(pidStr);
		Player bindingPlayer= PlayerMgr.getInstance().getPlayer(pid);
		//检查玩家是否存在
		if(null == bindingPlayer) {
			//工会的认证
			one(request,pidStr,bFamilyEnum);
		} else { 
			//玩家 会长、副会长、普通玩家  推荐的认证
			fu(request,bindingPlayer,pidStr,bFamilyEnum);
		}
	}
	
	/**
	 * 
	 * @param player 
	 * @param pidStr 会长、副会长、普通玩家
	 */
	public void fu (WebSocketRequest request,Player bindingPlayer,String pidStr,BindingFamilyEnum bFamilyEnum) {
		//该玩家是否有工会
		if (bindingPlayer.getFamiliID() == Family.DefaultFamilyID || bindingPlayer.getFamiliID() == 0L) {
			request.error(ErrorCode.NotAllow, "bindingPlayer  : "+bindingPlayer.getFamiliID());
			return;
		}
		Family family= FamilyManager.getInstance().getFamily(bindingPlayer.getFamiliID());
		if (family != null) {
			String huizhangStr =String.valueOf(family.getFamilyBO().getHuizhang_id());
			long ownerPid = StringUtils.getPid(huizhangStr);
			if (ownerPid == this.player.getPid()) {
				PlayerBindingFamily pBindingFamily = new PlayerBindingFamily(family.getFamilyBO().getFamilyID(), family.getFamilyBO().getName());
				if (BindingFamilyEnum.Check == bFamilyEnum) {
					bindingFamilyNotice(request,bFamilyEnum,pBindingFamily);
				} else if (BindingFamilyEnum.BinDing == bFamilyEnum) {					
					ownerFamily(bindingPlayer,family,request,bFamilyEnum,pBindingFamily,pidStr);
				}
				return;
			}
		}
		HashMap<String, Object> conditions = new HashMap<String, Object>();
		conditions.put("familyID", bindingPlayer.getFamiliID());
		conditions.put("playerID", pidStr);
		VicePresidentBO vPresidentBO = ZleBM.getBM(VicePresidentBO.class).findOne(conditions);
		if (vPresidentBO != null) {
			//如果是副会长，
			PlayerBindingFamily pBindingFamily = new PlayerBindingFamily(
					family.getFamilyBO().getFamilyID(), 
					family.getFamilyBO().getName(),
					pidStr,
					bindingPlayer.getName());

			if (BindingFamilyEnum.Check == bFamilyEnum) {
				bindingFamilyNotice(request,bFamilyEnum,pBindingFamily);
			} else if (BindingFamilyEnum.BinDing == bFamilyEnum) {
				this.player.getPlayerBO().saveReal_referer(TypeUtils.longTypeInt(bindingPlayer.getAccountID()));
				this.player.getPlayerBO().saveReferer(TypeUtils.longTypeInt(bindingPlayer.getAccountID()));
				
				this.player.getPlayerBO().saveFamilyID(bindingPlayer.getFamiliID());
				this.player.getPlayerBO().saveTop_agents_id(bindingPlayer.getTop_agents_id());
				this.player.getPlayerBO().saveOnelevel_agents_id(bindingPlayer.getOnelevel_agents_id());
				roomCardReward();
				insert(pidStr,FU_FAMILY);
				bindingFamilyNotice(request,bFamilyEnum,pBindingFamily);
			}
			return;
		}
		
		PlayerBindingFamily pBindingFamily = new PlayerBindingFamily(
				family.getFamilyBO().getFamilyID(), 
				family.getFamilyBO().getName(),
				pidStr,
				bindingPlayer.getName());		
		if (BindingFamilyEnum.Check == bFamilyEnum) {
			bindingFamilyNotice(request,bFamilyEnum,pBindingFamily);
		} else if (BindingFamilyEnum.BinDing == bFamilyEnum) {
			//普通玩家推荐
			this.player.getPlayerBO().saveReal_referer(TypeUtils.longTypeInt(bindingPlayer.getAccountID()));
			
			this.player.getPlayerBO().saveReferer(bindingPlayer.getReferer());
			
			this.player.getPlayerBO().saveFamilyID(bindingPlayer.getFamiliID());
			this.player.getPlayerBO().saveTop_agents_id(bindingPlayer.getTop_agents_id());
			this.player.getPlayerBO().saveOnelevel_agents_id(bindingPlayer.getOnelevel_agents_id());
			roomCardReward();
			insert(pidStr,PLAYER);
			bindingFamilyNotice(request,bFamilyEnum,pBindingFamily);
		}
		
	}
	
	/**
	 * 一级和工会
	 * @param request
	 * @param familyidStr
	 * @param bFamilyEnum
	 */
	public void one (WebSocketRequest request,String familyidStr,BindingFamilyEnum bFamilyEnum) {
		long familyid =  TypeUtils.StringTypeLong(familyidStr);
		//检查是否默认公会
		if (familyid == Family.DefaultFamilyID) {
			request.error(ErrorCode.NotAllow, "familyid  : "+familyid+", familyidStr"+familyidStr);
			return;
		}
		//检查公会是否存在
		Family family= FamilyManager.getInstance().getFamily(familyid);
		if (family == null) {
			request.error(ErrorCode.NotAllow, "Not Family familyidStr"+familyidStr);
			return;
		}
		
		PlayerBindingFamily pBindingFamily = new PlayerBindingFamily(family.getFamilyBO().getFamilyID(), family.getFamilyBO().getName());
		//检查验证
		if (BindingFamilyEnum.Check == bFamilyEnum) {
			bindingFamilyNotice(request,bFamilyEnum,pBindingFamily);
		} else if (BindingFamilyEnum.BinDing == bFamilyEnum) {
			//公会名称
			String familyName = family.getFamilyBO().getName();
			//公会备注
			String beiZhu = family.getFamilyBO().getBeizhu();
			//公会名称 MD5
			String familyNameMd5 = MD5.md5(familyName);
			//会长
			String huizhangStr =String.valueOf(family.getFamilyBO().getHuizhang_id());
			long ownerPid = StringUtils.getPid(huizhangStr);
			//检查是否是一级代理
			if (StringUtils.isNotStrNull(familyName) && StringUtils.isNotStrNull(beiZhu) && beiZhu.equals(familyNameMd5)) {
				String regex = "(\\d+)";
				String refStr = StringUtils.getMatcher(regex, familyName);
				if (!StringUtils.isNotStrNull(refStr)) {	
					request.error(ErrorCode.NotAllow, "Not Family refStr null ");
					return;
				}
				//一级
				this.player.getPlayerBO().saveReal_referer(Integer.parseInt(refStr));
				this.player.getPlayerBO().saveReferer(0);
				this.player.getPlayerBO().saveFamilyID(TypeUtils.longTypeInt(family.getFamilyBO().getFamilyID()));		
				this.player.getPlayerBO().saveTop_agents_id(family.getFamilyBO().getTop_agents_id());
				this.player.getPlayerBO().saveOnelevel_agents_id(family.getFamilyBO().getOnelevel_agents_id());
				roomCardReward();
				
				insert(familyidStr,ONE);
				bindingFamilyNotice(request,bFamilyEnum,pBindingFamily);
			} else {
				//公会
				Player ownerPlayer =  PlayerMgr.getInstance().getPlayer(ownerPid);
				if (null == ownerPlayer) {
					request.error(ErrorCode.NotAllow, "Not Family ownerPlayer null ");
					return;
				}				
				ownerFamily(ownerPlayer,family,request,bFamilyEnum,pBindingFamily,familyidStr);
			}
		}
	}
	
	/**
	 * 消息通知
	 * @param request
	 * @param bFamilyEnum
	 * @param pBindingFamily
	 */
	public void bindingFamilyNotice (WebSocketRequest request,BindingFamilyEnum bFamilyEnum,PlayerBindingFamily pBindingFamily){
		BaseSendMsg baseMsg= SPlayer_BindingFamily.make(this.player.getPid(), bFamilyEnum, pBindingFamily);
		request.response(baseMsg);
	}
	
	/**
	 * 赠送房卡
	 */
	public void roomCardReward() {
		player.getFeature(PlayerCurrency.class).roomCardRefererReward(Config.bindingFamilyReward());
	}
	
	public void insert(String familyidStr,int type) {
		PlayerBindingFamilyBO pFamilyBO = new PlayerBindingFamilyBO();
		pFamilyBO.setPid(this.player.getPid());
		pFamilyBO.setType(type);
		pFamilyBO.setValue(familyidStr);
		pFamilyBO.setTime(CommTime.nowSecond());
		pFamilyBO.insert();		
	}
	
	/**
	 * 工会、会长
	 * @param ownerPlayer
	 * @param family
	 * @param request
	 * @param bFamilyEnum
	 * @param pBindingFamily
	 */
	public void ownerFamily(Player ownerPlayer,Family family,WebSocketRequest request,BindingFamilyEnum bFamilyEnum,PlayerBindingFamily pBindingFamily,String value) {
		
		this.player.getPlayerBO().saveReal_referer(TypeUtils.longTypeInt(ownerPlayer.getAccountID()));
		this.player.getPlayerBO().saveReferer(TypeUtils.longTypeInt(ownerPlayer.getAccountID()));
		this.player.getPlayerBO().saveFamilyID(family.getFamilyBO().getFamilyID());		
		this.player.getPlayerBO().saveTop_agents_id(family.getFamilyBO().getTop_agents_id());
		this.player.getPlayerBO().saveOnelevel_agents_id(family.getFamilyBO().getOnelevel_agents_id());	
		roomCardReward();
		insert(value,FAMILY);
		bindingFamilyNotice(request,bFamilyEnum,pBindingFamily);
	}

	
	/**
	 * 获取顶级代理的游戏列表
	 * @param player
	 * @return
	 */
	public void getHave_youxi(WebSocketRequest request,Player player) {
		String have_youxi ="";
		
		if(this.player.getReferer() > 0) {
			PlayerBO playerBO = BM.getBM(PlayerBO.class).findOne("accountID",player.getReferer());
			if (null != playerBO) {
				String pidStr = StringUtils.Longid2Sortid(playerBO.getId());
				VicePresidentBO vPresidentBO = ZleBM.getBM(VicePresidentBO.class).findOne("playerID",pidStr);
				if (vPresidentBO != null) {
					if (StringUtils.isNotStrNull(vPresidentBO.getHave_youxi())) {
						have_youxi = vPresidentBO.getHave_youxi();
						returnHaveYouxi(request,have_youxi);
						return;
					}
				}
			}
		}
		
		FamilyBO familyBO = BM.getBM(FamilyBO.class).findOne("familyID", player.getFamiliID());
		if (null != familyBO) {
			if (StringUtils.isNotStrNull(familyBO.getHave_youxi())) {
				have_youxi = familyBO.getHave_youxi();
				returnHaveYouxi(request,have_youxi);
				return;
			}
		}
		
		OnelevelAgentsBO onelevel = ZleBM.getBM(OnelevelAgentsBO.class).findOne("id",player.getOnelevel_agents_id());
		if (null != onelevel) {
			if (!StringUtils.isNotStrNull(onelevel.getHave_youxi())) {
		        TopAgentsBO topAgentsBO = ZleBM.getBM(TopAgentsBO.class).findOne("id",player.getTop_agents_id());
		        if (null != topAgentsBO) {
		        	have_youxi = topAgentsBO.getHave_youxi();
		        }
			} else {
				have_youxi = onelevel.getHave_youxi();
			}
		}
		
		if (!StringUtils.isNotStrNull(have_youxi)) {
			ArrayList<GameTypeBO> list = (ArrayList<GameTypeBO>) ZleBM.getBM(GameTypeBO.class).findAll();
			if (null != list && list.size() > 0) {
				for (GameTypeBO gameTypeBO : list) {
					have_youxi +=  gameTypeBO.getGametype() + ",";
				}
				if(StringUtils.isNotStrNull(have_youxi)) 
					have_youxi = have_youxi.substring(0, have_youxi.lastIndexOf(","));
			}
		}
		
		returnHaveYouxi(request,have_youxi);
	}

	private void returnHaveYouxi(WebSocketRequest request,String have_youxi) {
		BaseSendMsg baseMsg = null;
		if(StringUtils.isNotStrNull(have_youxi)) {
			baseMsg = SPlayer_GameList.make(have_youxi);
		} else {
			baseMsg = SPlayer_GameList.make("");
		}
		request.response(baseMsg);
	}
	
}
