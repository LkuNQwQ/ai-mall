package com.mall.websocket;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 商家端实时通知 WebSocket 服务端（升级至 Jakarta WebSocket 规范 + 线程安全 ConcurrentHashMap）
 * <p>用于买家支付成功后的「新订单发货提醒」与买家发起的「催发货通知」。</p>
 */
@Component
@ServerEndpoint("/ws/{sid}")
@Slf4j
public class WebSocketServer {

    /** 存放所有在线商家后台会话，使用 ConcurrentHashMap 保证并发读写安全 */
    private static final Map<String, Session> SESSION_MAP = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid) {
        log.info("商家后台 WebSocket 客户端建立连接，sid={}", sid);
        SESSION_MAP.put(sid, session);
    }

    @OnMessage
    public void onMessage(String message, @PathParam("sid") String sid) {
        log.debug("收到商家客户端 [{}] 心跳/消息：{}", sid, message);
    }

    @OnClose
    public void onClose(@PathParam("sid") String sid) {
        log.info("商家后台 WebSocket 客户端断开连接，sid={}", sid);
        SESSION_MAP.remove(sid);
    }

    /**
     * 向所有在线商家管理台广播 JSON 提醒消息
     *
     * @param message JSON 格式通知文本（type: 1=新订单待发货提醒, 2=买家催发货提醒）
     */
    public void sendToAllClient(String message) {
        SESSION_MAP.forEach((sid, session) -> {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(message);
                } catch (Exception e) {
                    log.error("向商家客户端 [{}] 推送 WebSocket 消息失败", sid, e);
                }
            }
        });
    }
}
