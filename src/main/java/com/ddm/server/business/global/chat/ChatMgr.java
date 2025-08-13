package com.ddm.server.business.global.chat;

import BaseTask.SyncTask.SyncTaskManager;
import BaseThread.BaseMutexObject;
import com.ddm.common.cenum.ChatType;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.mgr.sensitive.SensitiveWordMgr;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.Lists;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.database.game.bo.ChatMessageBO;
import com.ddm.server.core.network.proto.ChatMessage;
import com.google.common.collect.Maps;

import java.util.*;
import java.util.stream.Collectors;

public class ChatMgr {

	// 单例获取聊天管理
	private static ChatMgr instance;

	public static ChatMgr getInstance() {
		if (instance == null) {
			instance = new ChatMgr();
		}
		return instance;
	}

	public ChatMgr() {
		loadChatMessages();
		broadCastWorldChat();
		chatRecordCount = RefDataMgr.getFactor("ChatRecordCount", 30);
		systemRecordCount = RefDataMgr.getFactor("ChatSystemRecordCount", 10);
	}

	final protected BaseMutexObject m_mutex = new BaseMutexObject();

	public void lock() {
		m_mutex.lock();
	}

	public void unlock() {
		m_mutex.unlock();
	}

	// 世界聊天记录
	public final Queue<ChatMessageBO> worldChat = new LinkedList<>();
	// 公会聊天记录 <公会ID, 聊天信息列表>
	public final Map<Long, Queue<ChatMessageBO>> guildChat = Maps.newConcurrentMap();
	// 私聊
	public final Map<Long, Queue<ChatMessageBO>> companyChat = Maps.newConcurrentMap();
	// 系统消息
	public final LinkedList<ChatMessageBO> systemChat = new LinkedList<>();
	// 广播消息队列
	public final Queue<ChatMessageBO> chatQueue = new LinkedList<>();

	private int chatRecordCount;
	private int systemRecordCount;

	@SuppressWarnings("incomplete-switch")
	public boolean loadChatMessages() {
		List<ChatMessageBO> all = BM.getBM(ChatMessageBO.class).findAll();
		Collections.sort(all, (ChatMessageBO o1, ChatMessageBO o2) -> o1.getSendTime() - o2.getSendTime());

		for (ChatMessageBO bo : all) {
			switch (ChatType.valueOf(bo.getChatType())) {
			case CHATTYPE_WORLD:
				worldChat.add(bo);
				break;
			case CHATTYPE_GUILD:
				// Player player =
				// PlayerMgr.getInstance().getPlayer(bo.getSenderCId());
				// long guildId = ((IGuildMemberFeature)
				// player.getFeatureL(GuildMemberFeature.class)).getGuildID();
				// Queue<ChatMessageBO> guildchat = guildChat.get(guildId);
				// if (guildchat == null) {
				// guildchat = Lists.newLinkedList();
				// guildChat.put(guildId, guildchat);
				// }
				// guildchat.add(bo);
				break;
			case CHATTYPE_COMPANY:
				Queue<ChatMessageBO> sender = companyChat.get(bo.getSenderCId());
				if (sender == null) {
					sender = Lists.newLinkedList();
					companyChat.put(bo.getSenderCId(), sender);
				}
				sender.add(bo);

				Queue<ChatMessageBO> company = companyChat.get(bo.getReceiveCId());
				if (company == null) {
					company = Lists.newLinkedList();
					companyChat.put(bo.getReceiveCId(), company);
				}
				company.add(bo);
				break;
			case CHATTYPE_SYSTEM:
				systemChat.push(bo);
				break;
			}
		}
		return true;
	}

	public boolean broadCastWorldChat() {
		SyncTaskManager.schedule(1 * 100, () -> {
			broadcast();
			return true;
		});
		return true;
	}

	public int getChatRecordCount() {

		return chatRecordCount;
	}

	public int getSystemRecordCount() {
		return systemRecordCount;
	}

	/**
	 * 聊天
	 * 
	 * @param sender
	 * @param content
	 * @param type
	 * @param toCId
	 * @throws WSException
	 */
	public void addChat(Player sender, String content, ChatType type, long toCId, int quickID) throws WSException {
		// 聊天记录
		ChatMessageBO bo = new ChatMessageBO();
		bo.saveSenderCId(sender.getId());
		bo.setReceiveCId(toCId);
		bo.setChatType(type.ordinal());
		if (sender != null)
			bo.setSenderCId(sender.getPid());
		bo.setContent(content);
		bo.setSendTime(CommTime.nowSecond());
		bo.setQuickID(quickID);
		if (type != ChatType.CHATTYPE_ROOM)
			bo.insert();
		this.chatQueue.add(bo);

	}

	/**
	 * 广播
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void broadcast() {
		// 最新聊天
		ChatMessageBO bo = this.chatQueue.poll();
		if (bo == null) {
			return;
		}
		Player player;
		this.lock();
		switch (ChatType.values()[bo.getChatType()]) {
		case CHATTYPE_WORLD:
			worldChatAdd(bo);
			broadcastToAllOnline(bo);
			break;
		case CHATTYPE_SYSTEM:
			SystemChatAdd(bo);
			broadcastToAllOnline(bo);
			break;
		case CHATTYPE_GUILD:
			player = PlayerMgr.getInstance().getOnlinePlayerByPid(bo.getSenderCId());
			// GuildL guildL =
			// player.getFeatureL(GuildMemberFeature.class).getGuild();
			// if (guildL != null) {
			// for (Long cid : guildL.getMembers()) {
			//
			// Player p = PlayerMgr.getInstance().getPlayer(cid);
			// if
			// (p.getFeatureL(FriendFeature.class).isBlack(bo.getSenderCId())) {
			// continue;
			// }
			// p.pushProto(SBuilder_ChatNotify.build(parseProto(bo)));
			// }
			// guildChatAdd(guildL.getGuildId(), bo);
			// // guildL.broadcast(SBuilder_ChatNotify.build(parseProto(bo)));
			// }
			break;
		case CHATTYPE_COMPANY:
			player = PlayerMgr.getInstance().getOnlinePlayerByPid(bo.getReceiveCId());
			// 玩家不在线，保存聊天记录
			if (player != null) {
				player.pushProto("chat", parseProto(bo));
			}
			Player sender = PlayerMgr.getInstance().getPlayer(bo.getSenderCId());
			sender.pushProto("chat", parseProto(bo));
			companyChatAdd(bo);
			break;
		case CHATTYPE_ROOM:
			RoomDelegateAbstract room = RoomMgr.getInstance().getRoom(bo.getReceiveCId());
			if (room != null) {
				ChatMessage msg = parseProto(bo);
				room.notify2All(msg);
				// 添加聊天记录
				List<ChatMessage> chatList = room.getChatList();
				if (chatList.size() >= 20) {
					chatList.remove(0);
				}
				chatList.add(msg);
				break;
			}
			// bo.del();
			break;
		default:
			break;
		}
		this.unlock();

	}

	/**
	 * 对所有在线的人进行广播
	 * 
	 * @param bo
	 */
	public void broadcastToAllOnline(ChatMessageBO bo) {
		for (Player p : PlayerMgr.getInstance().getOnlinePlayers()) {
			p.pushProto("chat", parseProto(bo));
		}
	}

	/**
	 * 添加系统消息
	 * 
	 * @param bo
	 */
	public void SystemChatAdd(ChatMessageBO bo) {
		if (this.systemChat.size() >= this.getSystemRecordCount()) {
			ChatMessageBO chatMessageBO = this.systemChat.poll();
			chatMessageBO.del();
		}
		this.systemChat.add(bo);
	}

	private void addChat(Queue<ChatMessageBO> list, ChatMessageBO chat) {
		if (list.size() >= this.getChatRecordCount()) {
			ChatMessageBO chatMessageBO = list.poll();
			chatMessageBO.del();
		}
		list.add(chat);
	}

	/**
	 * 添加世界消息
	 * 
	 * @param bo
	 */
	public void worldChatAdd(ChatMessageBO bo) {
		addChat(this.worldChat, bo);
	}

	/**
	 * 添加公会消息
	 * 
	 * @param guildid
	 * 
	 * @param bo
	 */
	public void guildChatAdd(long guildId, ChatMessageBO bo) {
		Queue<ChatMessageBO> guildchat = this.guildChat.get(guildId);
		if (guildchat == null) {
			guildchat = Lists.newLinkedList();
			this.guildChat.put(guildId, guildchat);
		}
		addChat(guildchat, bo);
	}

	/**
	 * 添加私聊消息
	 * 
	 * @param bo
	 */
	public void companyChatAdd(ChatMessageBO bo) {
		// 接收者
		Queue<ChatMessageBO> receiveChat = this.companyChat.get(bo.getReceiveCId());
		if (receiveChat == null) {
			receiveChat = Lists.newLinkedList();
			this.companyChat.put(bo.getReceiveCId(), receiveChat);
		}
		if (receiveChat.size() >= this.getChatRecordCount()) {
			ChatMessageBO chatMessageBO = receiveChat.poll();
			tryDel(chatMessageBO);
		}
		receiveChat.add(bo);

		// 发送者
		Queue<ChatMessageBO> sendChat = this.companyChat.get(bo.getSenderCId());
		if (sendChat == null) {
			sendChat = Lists.newLinkedList();
			this.companyChat.put(bo.getSenderCId(), sendChat);
		}
		if (sendChat.size() >= this.getChatRecordCount()) {
			ChatMessageBO chatMessageBO = sendChat.poll();
			tryDel(chatMessageBO);
		}
		sendChat.add(bo);
	}

	private void tryDel(ChatMessageBO bo) {
		Queue<ChatMessageBO> sender = this.companyChat.get(bo.getSenderCId());
		Queue<ChatMessageBO> receiver = this.companyChat.get(bo.getReceiveCId());
		if ((sender == null || !sender.contains(bo)) && (receiver == null || !receiver.contains(bo))) {
			bo.del();
		}
	}

	/**
	 * 加载离线消息
	 * 
	 * @param player
	 * @return
	 */
	public List<ChatMessage> loadMessage(Player player) {
		List<ChatMessageBO> worldChat = new ArrayList<>(this.worldChat);

		// 加载公会聊天记录
		// GuildL guildL =
		// player.getFeatureL(GuildMemberFeature.class).getGuild();
		// if (guildL != null) {
		// Queue<ChatMessageBO> guildChat =
		// this.guildChat.get(guildL.getGuildId());
		// if (guildChat != null) {
		// worldChat.addAll(guildChat);
		// }
		// }

		// 加载私聊记录
		if (this.companyChat.get(player.getPid()) != null) {
			worldChat.addAll(this.companyChat.get(player.getPid()));
		}

		// FriendFeatureL friendFeatureL =
		// player.getFeatureL(FriendFeature.class);

		// 系统消息包含在世界聊天中
		worldChat.addAll(this.systemChat);
		// return worldChat.stream().filter(chat ->
		// !friendFeatureL.isBlack(chat.getSenderCId())).sorted((o1, o2) -> {
		// return o2.getSendTime() - o1.getSendTime();
		// }).limit(30).map(this::parseProto).collect(Collectors.toList());
		return worldChat.stream().sorted((o1, o2) -> {
			return o2.getSendTime() - o1.getSendTime();
		}).limit(30).map(this::parseProto).collect(Collectors.toList());
	}

	/**
	 * 清除私聊信息
	 * 
	 * @param player
	 */
	public void cleanCompanyMessage(Player player) {
		if (this.companyChat.get(player.getPid()) == null) {
			return;
		}
		this.lock();
		try {
			Queue<ChatMessageBO> list = this.companyChat.get(player.getPid());
			for (ChatMessageBO bo : list) {
				bo.del();
			}
			this.companyChat.remove(player.getPid());
		} finally {
			this.unlock();
		}
	}

	/**
	 * 公会解散。清除公会的聊天信息记录
	 * 
	 * @param player
	 */
	public void cleanGuildMessage(long guildId) {
		Queue<ChatMessageBO> guildChat = this.guildChat.remove(guildId);
		if (guildChat == null) {
			return;
		}
		for (ChatMessageBO chat : guildChat) {
			chat.del();
		}
		guildChat.clear();
	}

	public ChatMessage parseProto(ChatMessageBO bo) {
		ChatMessage builder = new ChatMessage();
		builder.setId(bo.getId());

		ChatType chatType = ChatType.values()[bo.getChatType()];
		builder.setType(chatType);
		builder.setSenderPid(bo.getSenderCId());

		Player player = PlayerMgr.getInstance().getPlayer(bo.getSenderCId());
		if (player != null) {
			builder.setSenderName(player.getPlayerBO().getName());
			builder.setSenderLv(player.getPlayerBO().getLv());
			builder.setSenderVipLv(player.getPlayerBO().getVipLevel());
			builder.setSenderIcon(player.getPlayerBO().getIcon());

		} else
			builder.setSenderName("GM");

		String message = SensitiveWordMgr.getInstance().replaceSensitiveWord(bo.getContent(), 1, "*");
		builder.setMessage(message);
		builder.setContent(bo.getContent());
		builder.setSendTime(bo.getSendTime());
		builder.setReceivePid(bo.getReceiveCId());
		builder.setQuickID(bo.getQuickID());
		if (chatType != ChatType.CHATTYPE_ROOM) {
			Player receive = PlayerMgr.getInstance().getPlayer(bo.getReceiveCId());
			if (receive != null) {
				builder.setReceiveName(receive.getName());
			}
		}
		return builder;

	}
}
