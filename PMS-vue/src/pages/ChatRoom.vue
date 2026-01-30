<template>
  <div class="chat-page">
    <div class="chat-content" ref="chatContent">
      <div v-for="(msg, index) in messageList" :key="index" :class="['message-item', getMsgClass(msg)]">
        <div class="message-role">{{ msg.sender }}</div>
        <div class="message-content">{{ msg.content }}</div>
        <div class="message-time">{{ msg.time }}</div>
      </div>
    </div>
    <div class="chat-input" ref="chatInput">
      <van-field
        v-model="inputMsg"
        placeholder="请输入消息..."
        :disabled="!wsConnected"
        @keyup.enter.native="sendMessage"
      />
      <van-button class="send-btn" type="primary" @click="sendMessage" :disabled="!wsConnected || !inputMsg.trim()">发送</van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted, onUnmounted, nextTick } from 'vue'
  import { useRoute } from 'vue-router'
  import myAxios from '../plugings/myAxios'

  // 定义消息类型接口
  interface ChatMessageItem {
    sender: string  // 发送者（我/用户X/系统）
    content: string // 消息内容（后端msgContent）
    time: string    // 发送时间（后端sendTime）
    type: string    // 消息类型（HISTORY/USER/SYSTEM/SELF）
  }

  // 响应式数据
  const wsInstance = ref<WebSocket | null>(null)
  const wsConnected = ref(false)
  const messageList = ref<ChatMessageItem[]>([])
  const inputMsg = ref('')
  const chatContent = ref<HTMLDivElement | null>(null)
  const myUserId = ref();
  const myUsername = ref('');
  const userNameMap = ref<Record<string, string>>({});
  const route = useRoute();
  const teamId = route.query.teamId;
  const chatInput = ref<HTMLDivElement | null>(null);
  const paddingBottomValue = ref(80);

  // WebSocket地址
  const WS_URL = `ws://localhost:5173/pms/chat/${teamId}`;
  const PAGE_SIZE = 20;
  const allMessages = ref<ChatMessageItem[]>([]);
  const visibleStartIndex = ref(0);

  const getUsernameById = (uid: any) => {
    const key = String(uid ?? '');
    if (userNameMap.value[key]) return userNameMap.value[key];
    if (String(uid) === String(myUserId.value ?? '')) return myUsername.value || `用户${uid}`;
    return `用户${uid}`;
  }
  // 格式化时间（适配后端sendTime）
  const formatMsgTime = (time: string) => {
    if (!time) return new Date().toLocaleString('zh-CN', {
      year: '2-digit', month: '2-digit', day: '2-digit',
      hour: '2-digit', minute: '2-digit', second: '2-digit'
    })
    return new Date(time).toLocaleString('zh-CN', {
      year: '2-digit', month: '2-digit', day: '2-digit',
      hour: '2-digit', minute: '2-digit', second: '2-digit'
    })
  }

  // 消息样式类（区分自己/他人/系统）
  const getMsgClass = (msg: ChatMessageItem) => {
    return {
      self: msg.type === 'SELF',
      other: msg.type === 'HISTORY' || msg.type === 'USER',
      system: msg.type === 'SYSTEM'
    }
  }

  // 添加消息到列表
  const addMessageToChat = (msgItem: ChatMessageItem) => {
    if (!msgItem.content.trim()) return;
    allMessages.value.push(msgItem);
    messageList.value = allMessages.value.slice(visibleStartIndex.value);
    nextTick(() => {
      if (chatContent.value) {
        chatContent.value.scrollTop = chatContent.value.scrollHeight;
      }
    });
  };

  const setInitialHistoryView = (items: ChatMessageItem[]) => {
    allMessages.value = items;
    visibleStartIndex.value = 0;
    messageList.value = allMessages.value; // 显示所有历史消息
    nextTick(() => {
      if (chatContent.value) {
        const lastMessage = chatContent.value.querySelector('.message-item:last-child') as HTMLElement;
        if (lastMessage) {
          lastMessage.scrollIntoView({ behavior: 'smooth', block: 'end' });
        }
      }
    });
  };

  const loadMoreOnScroll = () => {
    if (!chatContent.value) return;
    if (chatContent.value.scrollTop <= 0 && visibleStartIndex.value > 0) {
      const prevHeight = chatContent.value.scrollHeight;
      visibleStartIndex.value = Math.max(0, visibleStartIndex.value - PAGE_SIZE);
      messageList.value = allMessages.value.slice(visibleStartIndex.value);
      nextTick(() => {
        if (chatContent.value) {
          chatContent.value.scrollTop = chatContent.value.scrollHeight - prevHeight;
        }
      });
    }
  };

  // 处理历史消息（根据当前用户 id 区分自己/他人）
  const handleHistoryMessage = (historyList: any[]) => {
    if (!Array.isArray(historyList) || historyList.length === 0) {
      setInitialHistoryView([]);
      return
    }
    const items: ChatMessageItem[] = historyList.map((msg: any) => {
      const isSelf = String(msg.userId) === String(myUserId.value ?? '');
      return {
        sender: getUsernameById(msg.userId),
        content: msg.msgContent,
        time: formatMsgTime(msg.sendTime),
        type: isSelf ? 'SELF' : 'HISTORY'
      };
    });
    setInitialHistoryView(items);
  }

  // 处理实时消息（系统/用户消息，统一取msgContent）
  const handleRealTimeMessage = (msg: any) => {
    // 系统消息（msgType=SYSTEM_MSG，userId=0）
    if (msg.msgType === 'SYSTEM_MSG') {
      addMessageToChat({
        sender: '系统',
        content: msg.msgContent, // 后端msgContent
        time: formatMsgTime(msg.sendTime),
        type: 'SYSTEM'
      })
    }
    // 其他用户消息（msgType=USER_MSG）
    else if (msg.msgType === 'USER_MSG') {
      if (String(msg.userId) === String(myUserId.value ?? '')) return
      addMessageToChat({
        sender: getUsernameById(msg.userId),
        content: msg.msgContent,
        time: formatMsgTime(msg.sendTime),
        type: 'USER'
      })
    }
  }

  // 连接WebSocket
  const connectWs = () => {
    if (wsInstance.value) wsInstance.value.close()
    wsInstance.value = new WebSocket(WS_URL)

    wsInstance.value.onopen = () => {
      wsConnected.value = true
    }

    // 接收消息（完全匹配后端字段）
    wsInstance.value.onmessage = (event: MessageEvent) => {
      try {
        const resData = JSON.parse(event.data)
        console.log('收到消息：', resData)

        // 历史消息包（msgType=HISTORY_MSG）
        if (resData.msgType === 'HISTORY_MSG') {
          handleHistoryMessage(resData.historyMsgList)
        }
        // 实时消息（系统/用户消息）
        else {
          handleRealTimeMessage(resData)
        }
      } catch (error) {
        console.warn('消息解析失败：', error)
      }
    }

    wsInstance.value.onerror = (err: Event) => {
      addMessageToChat({
        sender: '系统',
        content: `连接出错：${(err as Error).message}`,
        time: formatMsgTime(''),
        type: 'SYSTEM'
      })
    }

    wsInstance.value.onclose = (event: CloseEvent) => {
      wsConnected.value = false
      addMessageToChat({
        sender: '系统',
        content: `连接关闭（状态码：${event.code}）`,
        time: formatMsgTime(''),
        type: 'SYSTEM'
      })
    }
  }

  // 发送消息
  const sendMessage = () => {
    if (!wsConnected.value || !inputMsg.value.trim()) return

    // 发送到后端
    wsInstance.value?.send(inputMsg.value)
    // 自己的消息先显示
    addMessageToChat({
      sender: getUsernameById(myUserId.value),
      content: inputMsg.value.trim(),
      time: formatMsgTime(''),
      type: 'SELF'
    })
    inputMsg.value = ''
  }

  // 断开连接
  const disconnectWs = () => {
    if (wsInstance.value) {
      wsInstance.value.close()
      wsConnected.value = false
    }
  }

  const fetchCurrentUser = async () => {
    const res = await myAxios.get('/user/current')
    if (res.code === 200 && res.data) {
      myUserId.value = res.data.id
      myUsername.value = res.data.username || ''
      return true
    }
    addMessageToChat({
      sender: '系统',
      content: '获取当前用户失败',
      time: formatMsgTime(''),
      type: 'SYSTEM'
    })
    return false
  }
  const fetchTeamUsers = async () => {
    if (!teamId) return
    const res = await myAxios.get('/team/list/user', { params: { teamId } })
    if (res.code === 200 && res.data) {
      res.data.forEach((user: any) => {
        userNameMap.value[String(user.id)] = user.username
      })
    }
  }
  const setupScrollListener = () => {
    if (chatContent.value) {
      chatContent.value.addEventListener('scroll', loadMoreOnScroll);
    }
  }
  const initChat = async () => {
    await fetchCurrentUser()
    await fetchTeamUsers()
    connectWs()
    setupScrollListener()
  }
  onMounted(() => {
    initChat()
  })
  onUnmounted(() => {
    if (chatContent.value) {
      chatContent.value.removeEventListener('scroll', loadMoreOnScroll);
    }
    disconnectWs()
  })
</script>

<style scoped>
  .chat-page {
    display: flex;
    flex-direction: column;
    min-height: 100vh;
  }
  .chat-content {
    flex: 1;
    padding: 16px 16px 80px 16px;
    overflow-y: auto;
    background-color: #f9fafb;
    scroll-behavior: smooth;
    display: flex;
    flex-direction: column;
  }
  .message-item {
    margin-bottom: 16px;
    max-width: 70%;
  }
  .message-item.self {
    margin-left: auto;
  }
  .message-item.other {
    margin-right: auto;
  }
  .message-item.system {
    margin: 16px auto;
    max-width: 50%;
  }
  .message-role {
    font-size: 12px;
    color: #666;
    margin-bottom: 4px;
  }
  .message-item.system .message-role {
    text-align: center;
    color: #94a3b8;
  }
  .message-content {
    padding: 8px 12px;
    border-radius: 8px;
    background-color: white;
    box-shadow: 0 1px 2px rgba(0,0,0,0.1);
    word-wrap: break-word;
  }
  .message-item.self .message-content {
    background-color: #3b82f6;
    color: white;
  }
  .message-item.system .message-content {
    background-color: #f3f4f6;
    color: #64748b;
    text-align: center;
  }
  .message-time {
    font-size: 10px;
    color: #999;
    margin-top: 4px;
    text-align: right;
  }
  .message-item.system .message-time {
    text-align: center;
    color: #cbd5e1;
  }
  .chat-input {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    background: #fff;
    padding: 12px 16px;
    border-top: 1px solid #e5e7eb;
    display: flex;
    gap: 8px;
    z-index: 1000;
  }
  .chat-input .send-btn {
    white-space: nowrap;
    writing-mode: horizontal-tb;
  }
</style>
