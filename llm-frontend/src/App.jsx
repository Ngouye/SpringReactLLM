//import React, { useState } from 'react';
import Auth from './Auth';
//import Auth from './components/Auth';       // <-- Ajout de /components
//import ChatApp from './components/ChatApp'; // <-- Ajout de /components
import React, { useState, useEffect } from 'react';
//import Auth from './components/Auth';
import ChatApp from './components/ChatApp';

function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);

  // Vérifier si l'utilisateur est déjà connecté au chargement de la page
  useEffect(() => {
    const token = localStorage.getItem('token');
    if (token) {
      setIsAuthenticated(true);
    }
  }, []);

  return (
    <>
      {isAuthenticated ? (
        <ChatApp />
      ) : (
        <Auth onAuthSuccess={() => setIsAuthenticated(true)} />
      )}
    </>
  );
}

export default App;