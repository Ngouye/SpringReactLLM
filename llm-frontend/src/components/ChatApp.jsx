import React, { useState, useEffect, useRef } from 'react';
import { Send, Bot, User, Shield, RefreshCw, LogOut } from 'lucide-react';
import { marked } from 'marked';

const ChatApp = () => {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const messagesEndRef = useRef(null);

  const API_BASE_URL = 'http://localhost:8080/api/chat';

  // Récupérer le token et le username stockés
  const token = localStorage.getItem('token');
  const currentUsername = localStorage.getItem('username'); // AJOUT : Récupération du vrai identifiant

  useEffect(() => {
    const fetchHistory = async () => {
      try {
        const response = await fetch(`${API_BASE_URL}/history`, {
          headers: {
            'Authorization': token ? `Bearer ${token}` : '',
            'X-User-Name': currentUsername || '' // AJOUT : Envoi du username pour l'historique
          }
        });
        if (response.ok) {
          const historyData = await response.json();
          const formattedMessages = historyData.map((msg, index) => ({
            id: msg.id || index,
            content: msg.content,
            sender: msg.sender,
            createdAt: msg.createdAt
          }));
          setMessages(formattedMessages);
        }
      } catch (error) {
        console.error("Erreur lors de la récupération de l'historique:", error);
      }
    };

    fetchHistory();
  }, [token, currentUsername]);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  const handleSendMessage = async (e) => {
    e.preventDefault();
    if (!input.trim()) return;

    const userMessage = {
      id: Date.now(),
      content: input,
      sender: 'USER',
      createdAt: new Date().toISOString()
    };

    setMessages((prev) => [...prev, userMessage]);
    setInput('');
    setIsLoading(true);

    try {
      const response = await fetch(API_BASE_URL, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': token ? `Bearer ${token}` : '',
          'X-User-Name': currentUsername || '' // AJOUT : Envoi du username pour associer le nouveau message
        },
        body: JSON.stringify({ message: input })
      });

      if (!response.ok) {
        throw new Error(`Serveur erreur: ${response.status}`);
      }

      const data = await response.json();

      setMessages((prev) => [...prev, {
        id: data.id || Date.now() + 1,
        content: data.content,
        sender: data.sender || 'BOT',
        createdAt: data.createdAt || new Date().toISOString()
      }]);
    } catch (error) {
      console.error("Erreur backend:", error);
      setMessages((prev) => [...prev, {
        id: Date.now() + 1,
        content: "Désolé, impossible de joindre le serveur Spring Boot. Vérifiez que votre backend tourne sur le port 8080.",
        sender: 'BOT',
        createdAt: new Date().toISOString()
      }]);
    } finally {
      setIsLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.clear();
    window.location.reload();
  };

  return (
    <div className="flex flex-col h-screen bg-slate-950 text-slate-100 font-sans">

      {/* BARRE DE NAVIGATION */}
      <header className="flex items-center justify-between px-6 py-4 bg-slate-900/50 border-b border-slate-800 backdrop-blur-md sticky top-0 z-10">
        <div className="flex items-center gap-3">
          <div className="bg-indigo-600 p-2 rounded-xl text-white shadow-lg shadow-indigo-600/30">
            <Shield size={22} />
          </div>
          <div>
            <h1 className="font-bold text-base tracking-wide bg-gradient-to-r bg-clip-text text-transparent from-white to-slate-400">
              Assistant IA Opérationnel
            </h1>
            <p className="text-xs text-emerald-400 flex items-center gap-1.5 font-medium">
              <span className="h-1.5 w-1.5 bg-emerald-500 rounded-full animate-pulse"></span>
              Modèle Llama 3.1 Connecté
            </p>
          </div>
        </div>

        {/* AFFICHAGE DU PROFIL UTILISATEUR */}
        <div className="flex items-center gap-4">
          {currentUsername && (
            <span className="text-xs bg-slate-800/80 px-3 py-1.5 rounded-lg border border-slate-700/50 text-slate-300 font-mono">
              👤 {currentUsername}
            </span>
          )}
          <button
            onClick={handleLogout}
            className="flex items-center gap-2 text-xs bg-slate-800 hover:bg-red-950/40 text-slate-400 hover:text-red-400 px-3 py-2 rounded-xl border border-slate-700/60 hover:border-red-900/40 transition-all cursor-pointer"
          >
            <LogOut size={14} />
            Déconnexion
          </button>
        </div>
      </header>

      {/* ZONE DES MESSAGES */}
      <main className="flex-1 overflow-y-auto px-4 py-6 md:px-0 scrollbar-thin scrollbar-thumb-slate-800">
        <div className="max-w-3xl mx-auto space-y-6">
          {messages.length === 0 ? (
            <div className="flex flex-col items-center justify-center h-[60vh] text-center px-4">
              <div className="bg-slate-900 p-4 rounded-full border border-slate-800 text-indigo-400 mb-4 animate-bounce">
                <Bot size={40} />
              </div>
              <h2 className="text-xl font-bold text-white mb-2">Assistant IA Opérationnel</h2>
              <p className="text-sm text-slate-400 max-w-sm">
                Posez vos questions. Les messages sont traités de manière sécurisée et sauvegardés dans PostgreSQL.
              </p>
            </div>
          ) : (
            messages.map((msg) => (
              <div
                key={msg.id}
                className={`flex gap-4 p-4 rounded-2xl border transition-all duration-200 ${
                  msg.sender === 'USER'
                    ? 'bg-slate-900/40 border-slate-800/60 ml-12'
                    : 'bg-indigo-950/20 border-indigo-900/30 mr-12'
                }`}
              >
                <div className={`h-9 w-9 rounded-xl flex items-center justify-center shrink-0 shadow-md ${
                  msg.sender === 'USER' ? 'bg-slate-800 text-slate-300' : 'bg-indigo-600 text-white'
                }`}>
                  {msg.sender === 'USER' ? <User size={18} /> : <Bot size={18} />}
                </div>

                <div className="flex-1 space-y-1 overflow-hidden">
                  <p className="text-xs font-semibold text-slate-400 tracking-wider">
                    {msg.sender === 'USER' ? 'VOUS' : 'ASSISTANT IA'}
                  </p>

                  <div className="text-sm leading-relaxed text-slate-200">
                    {msg.sender === 'USER' ? (
                      <div className="whitespace-pre-line">{msg.content}</div>
                    ) : (
                      <div
                        className="space-y-3
                                   [&>ul]:list-disc [&>ul]:pl-5 [&>ul]:space-y-1 [&>ul]:my-2
                                   [&>ol]:list-decimal [&>ol]:pl-5 [&>ol]:space-y-2 [&>ol]:my-2
                                   [&>p>strong]:text-white [&>p>strong]:font-bold
                                   [&>h2]:text-lg [&>h2]:font-bold [&>h2]:text-indigo-400 [&>h2]:mt-4
                                   [&>h3]:text-base [&>h3]:font-bold [&>h3]:text-indigo-400 [&>h3]:mt-3"
                        dangerouslySetInnerHTML={{ __html: marked.parse(msg.content) }}
                      />
                    )}
                  </div>
                </div>
              </div>
            ))
          )}

          {isLoading && (
            <div className="flex gap-4 p-4 bg-indigo-950/10 border border-indigo-900/20 rounded-2xl mr-12 animate-pulse">
              <div className="h-9 w-9 rounded-xl bg-indigo-600/50 text-white flex items-center justify-center">
                <RefreshCw size={18} className="animate-spin" />
              </div>
              <div className="flex-1 space-y-2 py-1">
                <div className="h-2 bg-slate-800 rounded w-1/4"></div>
                <div className="h-3 bg-slate-800 rounded w-3/4"></div>
              </div>
            </div>
          )}
          <div ref={messagesEndRef} />
        </div>
      </main>

      {/* ZONE DE SAISIE */}
      <footer className="p-4 bg-gradient-to-t from-slate-950 via-slate-950 to-transparent">
        <form onSubmit={handleSendMessage} className="max-w-3xl mx-auto relative flex items-center">
          <input
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Envoyez un message à l'IA..."
            className="w-full bg-slate-900 border border-slate-800 rounded-2xl pl-5 pr-14 py-4 text-sm text-slate-100 placeholder-slate-500 focus:outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500 transition-all shadow-2xl"
            disabled={isLoading}
          />
          <button
            type="submit"
            disabled={!input.trim() || isLoading}
            className="absolute right-3 p-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 disabled:bg-slate-800 text-white disabled:text-slate-600 transition-all shadow-md cursor-pointer"
          >
            <Send size={16} />
          </button>
        </form>
        <p className="text-center text-[10px] text-slate-600 mt-2 tracking-wide">
          Powered by Spring Boot AI & Groq Llama 3.1 Architecture Ngouye Gning.
        </p>
      </footer>

    </div>
  );
};

export default ChatApp;