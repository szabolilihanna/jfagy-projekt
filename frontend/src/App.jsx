import { useCallback, useEffect, useState } from 'react';
import {
  clearAuthSession,
  loadAuthSession,
  plantsApi,
} from './api/client';
import FieldObservationsTab from './components/FieldObservationsTab';
import LoginForm from './components/LoginForm';
import PlantIdentifierTab from './components/PlantIdentifierTab';
import PlantSpeciesTab from './components/PlantSpeciesTab';

const TABS = [
  { id: 'identify', label: 'Növényhatározó' },
  { id: 'plants', label: 'Növényfajok' },
  { id: 'observations', label: 'Terepi észlelések' },
];

export default function App() {
  const [session, setSession] = useState(() => loadAuthSession());
  const [activeTab, setActiveTab] = useState('identify');
  const [plants, setPlants] = useState([]);
  const [plantsLoading, setPlantsLoading] = useState(false);
  const [globalError, setGlobalError] = useState('');

  const handleLogout = useCallback(() => {
    clearAuthSession();
    setSession(null);
    setPlants([]);
    setGlobalError('');
  }, []);

  const refreshPlants = useCallback(async () => {
    setPlantsLoading(true);
    setGlobalError('');
    try {
      const data = await plantsApi.list();
      setPlants(data || []);
    } catch (err) {
      if (err.status === 401) {
        handleLogout();
        return;
      }
      setGlobalError(err.message || 'Nem sikerült betölteni a növényfajokat.');
    } finally {
      setPlantsLoading(false);
    }
  }, [handleLogout]);

  useEffect(() => {
    if (session) {
      refreshPlants();
    }
  }, [session, refreshPlants]);

  if (!session) {
    return <LoginForm onLoginSuccess={setSession} />;
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-inner">
          <div className="brand">
            <h1>FloraFinder</h1>
            <span className="brand-sub">Botanikai határozó</span>
          </div>

          <div className="user-bar">
            <span className="user-pill">Bejelentkezve: {session.username}</span>
            <button
              type="button"
              className="btn btn-sm btn-secondary"
              onClick={handleLogout}
            >
              Kijelentkezés
            </button>
          </div>
        </div>
      </header>

      <main className="container">
        <nav className="tabs" role="tablist" aria-label="Fő navigáció">
          {TABS.map((tab) => (
            <button
              key={tab.id}
              type="button"
              role="tab"
              aria-selected={activeTab === tab.id}
              className={`tab-btn ${activeTab === tab.id ? 'tab-btn-active' : ''}`}
              onClick={() => setActiveTab(tab.id)}
            >
              {tab.label}
            </button>
          ))}
        </nav>

        {globalError && <div className="alert alert-danger">{globalError}</div>}

        {activeTab === 'identify' && (
          <PlantIdentifierTab onUnauthorized={handleLogout} />
        )}

        {activeTab === 'plants' && (
          <PlantSpeciesTab
            plants={plants}
            loading={plantsLoading}
            onRefresh={refreshPlants}
            onUnauthorized={handleLogout}
          />
        )}

        {activeTab === 'observations' && (
          <FieldObservationsTab
            plants={plants}
            onObservationsChanged={refreshPlants}
            onUnauthorized={handleLogout}
          />
        )}
      </main>
    </div>
  );
}
