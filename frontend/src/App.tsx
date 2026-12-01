import React, { useEffect, useState, useCallback } from 'react';
import { Sun, Moon, ExternalLink } from 'lucide-react';
import { CategoryDto, PublicStatsDto } from './types/api';
import { api } from './services/api';
import { GameplayView } from './components/GameplayView';
import { AdminDashboardView } from './components/AdminDashboardView';
import { GlobalKnowledgeView } from './components/GlobalKnowledgeView';

export const App: React.FC = () => {
  const [activeView, setActiveView] = useState<'play' | 'gke' | 'admin'>('play');
  const [categories, setCategories] = useState<CategoryDto[]>([]);
  const [stats, setStats] = useState<PublicStatsDto | null>(null);
  const [initializing, setInitializing] = useState(true);
  const [darkMode, setDarkMode] = useState<boolean>(() => {
    return localStorage.getItem('oraculum_theme') === 'dark';
  });

  useEffect(() => {
    const root = document.documentElement;
    if (darkMode) {
      root.classList.add('dark');
      localStorage.setItem('oraculum_theme', 'dark');
    } else {
      root.classList.remove('dark');
      localStorage.setItem('oraculum_theme', 'light');
    }
  }, [darkMode]);

  const loadGlobalData = useCallback(async () => {
    try {
      const [cats, st] = await Promise.all([api.getCategories(), api.getStatistics()]);
      setCategories(cats);
      setStats(st);
    } catch {
      // handled gracefully by components
    } finally {
      setInitializing(false);
    }
  }, []);

  useEffect(() => {
    loadGlobalData();
  }, [loadGlobalData]);

  return (
    <div className="min-h-screen flex flex-col bg-[#FAFAFC] dark:bg-[#0F1014] text-[#17171D] dark:text-[#F3F4F6] transition-colors duration-150">
      {/* Minimal Top Navigation */}
      <header className="sticky top-0 z-30 border-b border-[#ECECF1] dark:border-[#262833] bg-white/90 dark:bg-[#16171D]/90 backdrop-blur-sm">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 h-14 flex items-center justify-between">
          <button
            onClick={() => setActiveView('play')}
            className="flex items-center gap-2.5 text-left focus:outline-none group"
          >
            <div className="w-7 h-7 rounded-lg bg-[#7257E8] flex items-center justify-center text-white font-semibold text-xs shadow-sm group-hover:bg-[#6045D5] transition-colors">
              O
            </div>
            <span className="font-semibold text-sm tracking-tight text-[#17171D] dark:text-[#F3F4F6]">
              Oraculum
            </span>
          </button>

          <nav className="flex items-center gap-1 sm:gap-1.5">
            {[
              { id: 'play', label: 'Play' },
              { id: 'gke', label: 'Knowledge Engine' },
              { id: 'admin', label: 'Admin' },
            ].map((item) => {
              const isActive = activeView === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => setActiveView(item.id as 'play' | 'gke' | 'admin')}
                  className={`rounded-lg px-3 py-1.5 text-xs font-medium transition-colors ${
                    isActive
                      ? 'bg-[#7257E8]/10 text-[#7257E8] dark:bg-[#7257E8]/20 dark:text-[#A594F9]'
                      : 'text-[#858595] dark:text-[#9496A4] hover:text-[#17171D] dark:hover:text-[#F3F4F6] hover:bg-black/[0.03] dark:hover:bg-white/[0.04]'
                  }`}
                >
                  {item.label}
                </button>
              );
            })}

            <div className="h-4 w-px bg-[#ECECF1] dark:bg-[#262833] mx-1" />

            <a
              href="http://localhost:8080/swagger-ui.html"
              target="_blank"
              rel="noreferrer"
              className="hidden sm:inline-flex items-center gap-1 rounded-lg px-2.5 py-1.5 text-xs font-medium text-[#858595] dark:text-[#9496A4] hover:text-[#17171D] dark:hover:text-[#F3F4F6] transition-colors"
              title="OpenAPI Documentation"
            >
              <span>API</span>
              <ExternalLink className="w-3 h-3" />
            </a>

            <button
              onClick={() => setDarkMode((prev) => !prev)}
              aria-label="Toggle color theme"
              className="p-1.5 rounded-lg border border-[#ECECF1] dark:border-[#262833] bg-white dark:bg-[#1E2028] text-[#858595] dark:text-[#9496A4] hover:text-[#17171D] dark:hover:text-[#F3F4F6] transition-colors"
            >
              {darkMode ? <Sun className="w-3.5 h-3.5" /> : <Moon className="w-3.5 h-3.5" />}
            </button>
          </nav>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 flex flex-col">
        {initializing && categories.length === 0 ? (
          <div className="max-w-3xl w-full mx-auto px-4 pt-16 space-y-6">
            <div className="h-8 w-64 mx-auto rounded-lg bg-[#ECECF1] dark:bg-[#1E2028] animate-pulse" />
            <div className="h-4 w-96 max-w-full mx-auto rounded-lg bg-[#ECECF1] dark:bg-[#1E2028] animate-pulse" />
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 pt-6">
              {Array.from({ length: 8 }).map((_, i) => (
                <div
                  key={i}
                  className="h-20 rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] animate-pulse"
                />
              ))}
            </div>
          </div>
        ) : activeView === 'play' ? (
          <GameplayView
            categories={categories}
            stats={stats}
            onRefreshStats={loadGlobalData}
            onCategoryCreated={(newCat) => setCategories((prev) => [...prev, newCat])}
          />
        ) : activeView === 'gke' ? (
          <GlobalKnowledgeView categories={categories} onRefreshGlobal={loadGlobalData} />
        ) : (
          <AdminDashboardView categories={categories} onRefreshGlobal={loadGlobalData} />
        )}
      </main>

      {/* Minimal Footer */}
      <footer className="border-t border-[#ECECF1] dark:border-[#262833] bg-white dark:bg-[#16171D] py-4 text-xs text-[#858595] dark:text-[#9496A4]">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 flex flex-col sm:flex-row items-center justify-between gap-2">
          <span>Oraculum — Bayesian Inference & Knowledge Graph Engine</span>
          <span>Spring Boot 3 • MySQL 8 • React 18</span>
        </div>
      </footer>
    </div>
  );
};

export default App;
