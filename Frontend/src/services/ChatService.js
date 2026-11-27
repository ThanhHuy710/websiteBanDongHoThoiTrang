import api from '../configs/axios';

const ChatService = {
  sendMessages: (messages) => api.post('/chat', { messages }),
};

export default ChatService;
