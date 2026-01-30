package com.pms.ws;

import com.pms.config.GetHttpSessionConfig;
import com.pms.pojo.ChatMessage;
import com.pms.pojo.User;
import com.pms.pojo.message.GroupChatMessage;
import com.pms.pojo.requests.HistoryMsgResponse;
import com.pms.service.ChatMessageService;
import com.pms.utils.GsonUtil;
import com.pms.utils.SpringContextUtil;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpSession;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.text.ParseException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;


@ServerEndpoint(value = "/chat/{teamId}",configurator = GetHttpSessionConfig.class)
@Component
public class ChatWebSocketServer {
    // 第一层 key：队伍房间号（teamId），第二层 key：用户id（user_id），value：WebSocket 会话对象
    private static final ConcurrentMap<Long, ConcurrentHashMap<Long, Session>> roomOnlineClients = new ConcurrentHashMap<>();

    private static final String USER_LOGIN_STATE = "userLoginState";
    private HttpSession httpSession;

    private static ChatMessageService chatMessageService;
    static {
        try {
            chatMessageService = SpringContextUtil.getBean(ChatMessageService.class);
        } catch (Exception e) {
            throw new RuntimeException("init ChatMessageMapper Error");
        }
    }
    //连接建立成功时触发（用户进入群聊房间）
    @OnOpen
    public void onOpen(Session session,EndpointConfig config ,@PathParam("teamId") String teamId) throws ParseException {
        // 1. 初始化该房间的在线用户集合（若房间不存在则创建）
        this.httpSession = (HttpSession) config.getUserProperties().get(HttpSession.class.getName());
        User currentUser = (User) this.httpSession.getAttribute(USER_LOGIN_STATE);
        Long teamIdLong = Long.valueOf(teamId);
        Long userId = currentUser.getId();
        //验证用户是否存在，是否属于同一个队伍
        if (currentUser == null) {
            throw new RuntimeException("no user");
        }

        roomOnlineClients.putIfAbsent(teamIdLong, new ConcurrentHashMap<>());
        ConcurrentHashMap<Long, Session> roomClients = roomOnlineClients.get(teamIdLong);

        // 将当前用户加入该房间的在线列表
        String username = currentUser.getUsername();
        roomClients.put(userId, session);

        // 3. 构建系统通知消息（结构化对象）
        GroupChatMessage systemMsg = new GroupChatMessage(
                teamIdLong,
                0L,
                "用户 " + username + " 已进入队伍房间",
                GsonUtil.getFormattedNowTime(),
                GroupChatMessage.MsgType.SYSTEM_MSG
        );
        chatMessageService.insertMessageCache(systemMsg,true);
        // 3. 新增：查询该队伍24小时内的历史消息（核心逻辑）
        List<ChatMessage> historyMsgList = chatMessageService.getHistoryMessage(teamIdLong);

        // 4. 封装历史消息推送格式（便于前端解析，推荐统一格式）
        HistoryMsgResponse historyMsgResponse = new HistoryMsgResponse();
        historyMsgResponse.setMsgType("HISTORY_MSG");
        historyMsgResponse.setTeamId(teamIdLong);
        historyMsgResponse.setHistoryMsgList(historyMsgList);
        historyMsgResponse.setTip("已加载历史消息");
        String historyMsgJson = GsonUtil.toJson(historyMsgResponse);
        sendMessage(session, historyMsgJson);

        // 4. 序列化消息对象为 JSON 字符串，广播给该房间所有在线用户
        String jsonMsg = GsonUtil.toJson(systemMsg);
        broadcastToRoom(teamIdLong,userId, jsonMsg);
    }

    @OnMessage
    public void onMessage(String message, @PathParam("teamId") String teamId) {
        try {
            Long teamIdLong = Long.parseLong(teamId);
            User currentUser = (User) this.httpSession.getAttribute(USER_LOGIN_STATE);
            Long userId = currentUser.getId();
            // 广播用户发送的消息
            GroupChatMessage chatMsg = new GroupChatMessage(
                    teamIdLong,
                    userId,
                    message,
                    GsonUtil.getFormattedNowTime(),
                    GroupChatMessage.MsgType.USER_MSG
            );
            broadcastToRoom(teamIdLong,userId,GsonUtil.toJson(chatMsg));
            chatMessageService.insertMessageCache(chatMsg,false);
        } catch (Exception e) {
            System.err.println("处理消息失败：" + e.getMessage());
        }
    }

    @OnClose
    public void onClose(Session session,@PathParam("teamId") String teamId) {
        try {
            Long teamIdLong = Long.parseLong(teamId);
            User currentUser = (User) httpSession.getAttribute(USER_LOGIN_STATE);
            Long userId = currentUser.getId();

            ConcurrentHashMap<Long, Session> roomClients = roomOnlineClients.get(teamIdLong);
            if (roomClients != null) {
                roomClients.remove(currentUser.getId());
                if(roomClients.isEmpty()) roomOnlineClients.remove(teamIdLong);
                // 广播退出消息
                GroupChatMessage systemMsg = new GroupChatMessage(
                        teamIdLong,
                        userId,
                        "用户 " + currentUser.getUsername() + " 已退出队伍房间",
                        GsonUtil.getFormattedNowTime(),
                        GroupChatMessage.MsgType.SYSTEM_MSG
                );
                chatMessageService.insertMessageCache(systemMsg,true);
                broadcastToRoom(teamIdLong,userId,GsonUtil.toJson(systemMsg));
            }
        } catch (Exception e) {
            System.err.println("关闭连接失败：" + e.getMessage());
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        System.err.println("连接异常：" + error.getMessage());
        closeSession(session, "连接异常");
    }

    //广播信息
    private void broadcastToRoom(Long teamId, Long userId, String jsonMsg) {
        // 1. 获取该房间的在线用户集合
        ConcurrentHashMap<Long, Session> roomClients = roomOnlineClients.get(teamId);
        if (roomClients == null || roomClients.isEmpty()) {
            return;
        }

        // 2. 遍历该房间所有在线用户，发送消息（排除userId对应的Session）
        try {
            // 遍历entrySet（同时获取用户ID和对应的Session），方便排除指定userId
            for (Map.Entry<Long, Session> entry : roomClients.entrySet()) {
                Long currentUserId = entry.getKey();
                Session currentSession = entry.getValue();

                // 去掉自己发送
                if (userId != null && userId.equals(currentUserId)) {
                    continue;
                }

                // 向非排除用户发送广播消息
                currentSession.getBasicRemote().sendText(jsonMsg);
            }
        } catch (IOException e) {
            System.err.println("单发消息失败：" + e.getMessage());
        }
    }


    private void sendMessage(Session session, String message) {
        if (session == null || !session.isOpen()) {
            return;
        }
        try {
            // 向当前会话的前端推送消息（仅当前用户可见）
            session.getBasicRemote().sendText(message);
        } catch (IOException e) {
            System.err.println("向单个用户推送消息失败：" + e.getMessage());
        }
    }

    private void closeSession(Session session, String reason) {
        try {
            if (session != null && session.isOpen()) {
                session.close(new CloseReason(CloseReason.CloseCodes.NORMAL_CLOSURE, reason));
            }
        } catch (IOException e) {
            System.err.println("关闭会话失败：" + e.getMessage());
        }
    }
}