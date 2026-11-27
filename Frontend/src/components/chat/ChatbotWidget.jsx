import { useEffect, useRef, useState } from 'react';
import { Bot, Loader2, Send, X } from 'lucide-react';
import ChatService from '../../services/ChatService';

const MAX_HISTORY_MESSAGES = 12;
const MAX_INPUT_LENGTH = 1500;

const INITIAL_MESSAGE = {
  role: 'model',
  text: 'Dạ, em chào Quý khách! Em là trợ lý tư vấn của WatchStore. Quý khách cần tư vấn đồng hồ, phụ kiện hay chính sách bảo hành ạ?',
};

const ChatbotWidget = () => {
  const [isOpen, setIsOpen] = useState(false);
  const [messages, setMessages] = useState([INITIAL_MESSAGE]);
  const [input, setInput] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const messagesEndRef = useRef(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, isOpen]);

  const handleSend = async () => {
    const normalizedInput = input.trim();
    if (!normalizedInput || isLoading) return;

    const userMessage = { role: 'user', text: normalizedInput };
    const newMessages = [...messages, userMessage];
    const requestHistory = newMessages.slice(-MAX_HISTORY_MESSAGES);

    setMessages(newMessages);
    setInput('');
    setIsLoading(true);

    try {
      const response = await ChatService.sendMessages(requestHistory);
      const aiResponse = response.data?.text
        || 'Dạ em xin lỗi, trợ lý AI đang tạm thời gián đoạn ạ.';
      setMessages((previous) => [
        ...previous,
        { role: 'model', text: aiResponse },
      ]);
    } catch (error) {
      console.error('Chat error:', error);
      setMessages((previous) => [
        ...previous,
        {
          role: 'model',
          text: 'Dạ em xin lỗi, hệ thống đang bận. Quý khách vui lòng thử lại sau giúp em nhé!',
        },
      ]);
    } finally {
      setIsLoading(false);
    }
  };

  const handleKeyDown = (event) => {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      handleSend();
    }
  };

  return (
    <div className="fixed bottom-4 right-4 z-50 flex max-w-[calc(100vw-2rem)] flex-col items-end sm:bottom-6 sm:right-6">
      {isOpen && (
        <div className="mb-4 flex h-[min(500px,calc(100vh-7rem))] w-[calc(100vw-2rem)] max-w-96 flex-col overflow-hidden rounded-lg border border-gray-200 bg-white shadow-2xl dark:border-slate-700 dark:bg-slate-900">
          <div className="flex items-center justify-between bg-slate-800 p-4 text-white">
            <div className="flex items-center gap-2">
              <Bot size={24} />
              <h3 className="font-semibold">Tư vấn viên AI</h3>
            </div>
            <button
              type="button"
              onClick={() => setIsOpen(false)}
              aria-label="Đóng trợ lý AI"
              className="text-gray-300 transition hover:text-white"
            >
              <X size={20} />
            </button>
          </div>

          <div className="flex flex-1 flex-col gap-3 overflow-y-auto bg-gray-50 p-4 dark:bg-slate-950">
            {messages.map((message, index) => (
              <div
                key={`${message.role}-${index}`}
                className={`flex ${message.role === 'user' ? 'justify-end' : 'justify-start'}`}
              >
                <div
                  className={`flex max-w-[80%] gap-2 rounded-2xl p-3 ${
                    message.role === 'user'
                      ? 'rounded-br-sm bg-slate-800 text-white'
                      : 'rounded-bl-sm border border-gray-200 bg-white text-gray-800 shadow-sm dark:border-slate-700 dark:bg-slate-800 dark:text-slate-100'
                  }`}
                >
                  <p className="whitespace-pre-wrap text-sm leading-relaxed">{message.text}</p>
                </div>
              </div>
            ))}
            {isLoading && (
              <div className="flex justify-start">
                <div className="rounded-2xl rounded-bl-sm border border-gray-200 bg-white p-3 shadow-sm dark:border-slate-700 dark:bg-slate-800">
                  <Loader2 className="animate-spin text-slate-800 dark:text-gold" size={16} />
                </div>
              </div>
            )}
            <div ref={messagesEndRef} />
          </div>

          <div className="border-t border-gray-200 bg-white p-3 dark:border-slate-700 dark:bg-slate-900">
            <div className="flex items-center gap-2">
              <input
                type="text"
                value={input}
                maxLength={MAX_INPUT_LENGTH}
                onChange={(event) => setInput(event.target.value)}
                onKeyDown={handleKeyDown}
                placeholder="Nhập câu hỏi..."
                aria-label="Nội dung trò chuyện"
                className="flex-1 rounded-full border border-gray-300 bg-white p-2 px-4 text-sm text-gray-900 focus:border-slate-800 focus:outline-none dark:border-slate-600 dark:bg-slate-800 dark:text-white"
                disabled={isLoading}
              />
              <button
                type="button"
                onClick={handleSend}
                disabled={isLoading || !input.trim()}
                aria-label="Gửi câu hỏi"
                className="rounded-full bg-slate-800 p-2 text-white transition hover:bg-slate-700 disabled:opacity-50"
              >
                <Send size={18} />
              </button>
            </div>
          </div>
        </div>
      )}

      {!isOpen && (
        <button
          onClick={() => setIsOpen(true)}
          type="button"
          aria-label="Mở trợ lý AI WatchStore"
          className="flex items-center justify-center rounded-full border-2 border-gold bg-slate-800 p-4 text-gold shadow-lg transition-all duration-200 hover:scale-105 hover:bg-gold hover:text-primary"
        >
          <Bot size={30} strokeWidth={2} />
        </button>
      )}
    </div>
  );
};

export default ChatbotWidget;
