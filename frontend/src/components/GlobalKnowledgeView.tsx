import React, { useEffect, useState } from 'react';
import {
  Search,
  Database,
  RefreshCw,
  Play,
  Pause,
  RotateCcw,
  ExternalLink,
  Layers,
  GitBranch,
  FileCheck2,
  Sliders,
  Sparkles,
  Download,
  Lock,
  X,
} from 'lucide-react';
import {
  CategoryDto,
  GkeAdminOverviewDto,
  KnowledgeEntityDossierDto,
  KnowledgeEntitySummaryDto,
} from '../types/api';
import { api } from '../services/api';
import { CandidateAvatar } from './CandidateAvatar';

interface GlobalKnowledgeViewProps {
  categories: CategoryDto[];
  onRefreshGlobal: () => void;
}

type GkeSubTab = 'explorer' | 'discovery' | 'sources' | 'jobs' | 'quality';

export const GlobalKnowledgeView: React.FC<GlobalKnowledgeViewProps> = ({
  categories,
  onRefreshGlobal,
}) => {
  const [subTab, setSubTab] = useState<GkeSubTab>('explorer');

  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('');
  const [selectedQuality, setSelectedQuality] = useState('');
  const [entities, setEntities] = useState<KnowledgeEntitySummaryDto[]>([]);
  const [totalEntitiesFound, setTotalEntitiesFound] = useState(0);
  const [loadingEntities, setLoadingEntities] = useState(false);

  const [selectedDossier, setSelectedDossier] = useState<KnowledgeEntityDossierDto | null>(null);

  const [onlineQuery, setOnlineQuery] = useState('');
  const [onlineCategory, setOnlineCategory] = useState('movies');
  const [onlineSource, setOnlineSource] = useState('MULTI_SOURCE');
  const [discoveringOnline, setDiscoveringOnline] = useState(false);
  const [onlineResults, setOnlineResults] = useState<KnowledgeEntitySummaryDto[]>([]);
  const [statusBanner, setStatusBanner] = useState<string | null>(null);
  const [errorBanner, setErrorBanner] = useState<string | null>(null);

  const [adminOverview, setAdminOverview] = useState<GkeAdminOverviewDto | null>(null);
  const [loadingOverview, setLoadingOverview] = useState(false);
  const [hasAdminToken, setHasAdminToken] = useState<boolean>(
    () => !!localStorage.getItem('oraculum_admin_token')
  );
  const [adminUser, setAdminUser] = useState('admin');
  const [adminPass, setAdminPass] = useState('Admin@Oraculum2026!');

  const loadUnifiedSearch = async (
    q = searchQuery,
    cat = selectedCategory,
    qual = selectedQuality
  ) => {
    setLoadingEntities(true);
    try {
      const res = await api.searchGkeEntities(q, cat, qual, 0, 24);
      setEntities(res.items);
      setTotalEntitiesFound(res.totalElements);
    } catch (err: any) {
      setErrorBanner(err.message || 'Failed to search knowledge entities.');
    } finally {
      setLoadingEntities(false);
    }
  };

  const loadAdminOverview = async () => {
    if (!localStorage.getItem('oraculum_admin_token')) {
      setHasAdminToken(false);
      return;
    }
    setLoadingOverview(true);
    try {
      const overview = await api.getGkeAdminOverview();
      setAdminOverview(overview);
      setHasAdminToken(true);
    } catch {
      setHasAdminToken(false);
    } finally {
      setLoadingOverview(false);
    }
  };

  useEffect(() => {
    loadUnifiedSearch();
    loadAdminOverview();
  }, []);

  const handleOpenDossier = async (id: number) => {
    try {
      const dossier = await api.getGkeEntityDossier(id);
      setSelectedDossier(dossier);
    } catch (err: any) {
      setErrorBanner(err.message);
    }
  };

  const handleOnlineDiscovery = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!onlineQuery.trim()) return;
    setDiscoveringOnline(true);
    setErrorBanner(null);
    setStatusBanner(null);
    try {
      const res = await api.discoverOnlineAndIngest({
        query: onlineQuery.trim(),
        categorySlug: onlineCategory || undefined,
        sourceCode: onlineSource === 'MULTI_SOURCE' ? undefined : onlineSource,
        limit: 4,
      });
      setOnlineResults(res.discoveredEntities || []);
      setStatusBanner(res.message);
      await loadUnifiedSearch();
      await loadAdminOverview();
      onRefreshGlobal();
    } catch (err: any) {
      setErrorBanner(err.message || 'Online discovery failed.');
    } finally {
      setDiscoveringOnline(false);
    }
  };

  const handleQuickAdminAuth = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorBanner(null);
    try {
      const res = await api.loginAdmin(adminUser, adminPass);
      localStorage.setItem('oraculum_admin_token', res.token);
      setHasAdminToken(true);
      await loadAdminOverview();
    } catch (err: any) {
      setErrorBanner(err.message || 'Authentication failed');
    }
  };

  const handleStartGlobalDiscovery = async () => {
    setDiscoveringOnline(true);
    setErrorBanner(null);
    try {
      const res = await api.startGkeGlobalDiscovery(2);
      setStatusBanner(
        `Global discovery job #${res.jobId} completed: imported ${res.importedRecords} records.`
      );
      await loadUnifiedSearch();
      await loadAdminOverview();
      onRefreshGlobal();
    } catch (err: any) {
      setErrorBanner(err.message);
    } finally {
      setDiscoveringOnline(false);
    }
  };

  const handleStartCategoryDiscovery = async (catSlug: string) => {
    setDiscoveringOnline(true);
    setErrorBanner(null);
    try {
      const res = await api.startGkeCategoryDiscovery({
        categorySlug: catSlug,
        sourceCode: onlineSource === 'MULTI_SOURCE' ? undefined : onlineSource,
        limit: 4,
      });
      setStatusBanner(
        `Category discovery (${catSlug}) job #${res.jobId} completed: imported ${res.importedRecords} records.`
      );
      await loadUnifiedSearch();
      await loadAdminOverview();
      onRefreshGlobal();
    } catch (err: any) {
      setErrorBanner(err.message);
    } finally {
      setDiscoveringOnline(false);
    }
  };

  const handleToggleSource = async (code: string) => {
    try {
      await api.toggleGkeSource(code);
      await loadAdminOverview();
    } catch (err: any) {
      setErrorBanner(err.message);
    }
  };

  const handleRebuildAttributes = async (entityId: number) => {
    try {
      await api.rebuildGkeEntityAttributes(entityId);
      setStatusBanner('Rebuilt entity attributes and synchronized with game candidate.');
      await handleOpenDossier(entityId);
      await loadAdminOverview();
    } catch (err: any) {
      setErrorBanner(err.message);
    }
  };

  const handleExpandRelated = async (entityId: number) => {
    setDiscoveringOnline(true);
    try {
      const res = await api.expandGkeRelatedEntities(entityId);
      setStatusBanner(`Expanded graph: imported ${res.importedRecords} related entities.`);
      await loadUnifiedSearch();
      await loadAdminOverview();
      onRefreshGlobal();
    } catch (err: any) {
      setErrorBanner(err.message);
    } finally {
      setDiscoveringOnline(false);
    }
  };

  const handleMergeDuplicate = async (dupId: number) => {
    try {
      await api.mergeGkeDuplicate(dupId);
      setStatusBanner('Duplicate merged.');
      await loadAdminOverview();
      await loadUnifiedSearch();
    } catch (err: any) {
      setErrorBanner(err.message);
    }
  };

  const handleGenerateQualityReport = async () => {
    try {
      await api.generateGkeQualityReport();
      setStatusBanner('Generated Data Quality Report.');
      await loadAdminOverview();
    } catch (err: any) {
      setErrorBanner(err.message);
    }
  };

  const handleExportReportJson = () => {
    if (!adminOverview) return;
    const blob = new Blob([JSON.stringify(adminOverview, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `oraculum-gke-report-${new Date().toISOString().slice(0, 10)}.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  const sidebarItems: { id: GkeSubTab; label: string; icon: React.ComponentType<{ className?: string }>; count?: number }[] = [
    { id: 'explorer', label: 'Knowledge Explorer', icon: Search, count: totalEntitiesFound },
    { id: 'discovery', label: 'Online Discovery', icon: Sparkles },
    { id: 'sources', label: 'Data Sources', icon: Database, count: 7 },
    { id: 'jobs', label: 'Ingestion Jobs', icon: Sliders, count: adminOverview?.recentJobs.length },
    { id: 'quality', label: 'Quality & Provenance', icon: FileCheck2 },
  ];

  return (
    <div className="max-w-6xl w-full mx-auto px-4 sm:px-6 py-6 flex-1 flex flex-col md:flex-row gap-6">
      {/* Minimal Left Sidebar */}
      <aside className="w-full md:w-56 shrink-0 rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-3 h-fit space-y-4">
        <div className="space-y-1">
          <div className="px-2.5 py-2 text-[11px] font-semibold uppercase tracking-wider text-[#858595] dark:text-[#9496A4]">
            Knowledge Engine
          </div>
          {sidebarItems.map((tab) => {
            const Icon = tab.icon;
            const active = subTab === tab.id;
            return (
              <button
                key={tab.id}
                onClick={() => setSubTab(tab.id)}
                className={`w-full flex items-center justify-between rounded-lg px-2.5 py-2 text-xs font-medium transition-colors ${
                  active
                    ? 'bg-[#7257E8]/10 text-[#7257E8] dark:bg-[#7257E8]/20 dark:text-[#A594F9]'
                    : 'text-[#858595] dark:text-[#9496A4] hover:text-[#17171D] dark:hover:text-[#F3F4F6] hover:bg-black/[0.02] dark:hover:bg-white/[0.03]'
                }`}
              >
                <span className="flex items-center gap-2 truncate">
                  <Icon className="w-3.5 h-3.5 shrink-0" />
                  <span className="truncate">{tab.label}</span>
                </span>
                {tab.count !== undefined && (
                  <span className="text-[10px] font-mono px-1.5 py-0.5 rounded bg-[#FAFAFC] dark:bg-[#0F1014] text-[#858595]">
                    {tab.count}
                  </span>
                )}
              </button>
            );
          })}
        </div>

        <div className="pt-3 border-t border-[#ECECF1] dark:border-[#262833] space-y-2">
          {hasAdminToken && (
            <button
              onClick={handleStartGlobalDiscovery}
              disabled={discoveringOnline}
              className="w-full inline-flex items-center justify-center gap-1.5 rounded-xl bg-[#7257E8] hover:bg-[#6045D5] py-2 px-3 text-xs font-medium text-white disabled:opacity-50"
            >
              <Play className="w-3 h-3 fill-white" />
              <span>{discoveringOnline ? 'Running...' : 'Global Discovery'}</span>
            </button>
          )}
          <button
            onClick={() => {
              loadUnifiedSearch();
              loadAdminOverview();
            }}
            className="w-full inline-flex items-center justify-center gap-1.5 rounded-xl border border-[#ECECF1] dark:border-[#262833] py-2 px-3 text-xs font-medium text-[#858595] hover:text-[#17171D] dark:hover:text-white"
          >
            <RefreshCw
              className={`w-3.5 h-3.5 ${loadingEntities || loadingOverview ? 'animate-spin' : ''}`}
            />
            <span>Sync</span>
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex-1 min-w-0 space-y-5">
        {/* Analytics Strip */}
        {adminOverview && (
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3.5">
            <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
              <div className="text-xs text-[#858595]">Total Entities</div>
              <div className="mt-1 text-xl font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                {adminOverview.totalEntities}
              </div>
              <div className="text-[11px] text-[#858595] mt-0.5">
                {adminOverview.verifiedRecords} verified
              </div>
            </div>

            <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
              <div className="text-xs text-[#858595]">Taxonomy</div>
              <div className="mt-1 text-xl font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                {adminOverview.totalCategories} / {adminOverview.totalSubcategories}
              </div>
              <div className="text-[11px] text-[#858595] mt-0.5">Categories / Subcategories</div>
            </div>

            <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
              <div className="text-xs text-[#858595]">Licensed Images</div>
              <div className="mt-1 text-xl font-semibold text-[#16A36A]">
                {adminOverview.totalImages}
              </div>
              <div className="text-[11px] text-[#858595] mt-0.5">CC0 / CC BY-SA verified</div>
            </div>

            <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
              <div className="text-xs text-[#858595]">Data Quality</div>
              <div className="mt-1 text-xl font-semibold text-[#7257E8]">
                {adminOverview.latestQualityReport.averageQualityScore}%
              </div>
              <div className="text-[11px] text-[#858595] mt-0.5">
                {adminOverview.totalAttributes} active traits
              </div>
            </div>
          </div>
        )}

        {statusBanner && (
          <div className="rounded-xl bg-[#16A36A]/10 border border-[#16A36A]/30 px-4 py-2.5 text-xs text-[#16A36A] flex justify-between items-center">
            <span>{statusBanner}</span>
            <button onClick={() => setStatusBanner(null)} className="underline">
              Dismiss
            </button>
          </div>
        )}

        {errorBanner && (
          <div className="rounded-xl bg-[#DC5555]/10 border border-[#DC5555]/30 px-4 py-2.5 text-xs text-[#DC5555] flex justify-between items-center">
            <span>{errorBanner}</span>
            <button onClick={() => setErrorBanner(null)} className="underline">
              Dismiss
            </button>
          </div>
        )}

        {/* TAB 1: KNOWLEDGE EXPLORER */}
        {subTab === 'explorer' && (
          <div className="space-y-4">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                loadUnifiedSearch(searchQuery, selectedCategory, selectedQuality);
              }}
              className="flex flex-wrap items-center gap-2.5"
            >
              <div className="relative flex-1 min-w-[220px]">
                <Search className="w-3.5 h-3.5 text-[#858595] absolute left-3 top-2.5" />
                <input
                  type="text"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  placeholder="Search entities by name, alias, franchise, or external ID..."
                  className="w-full rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] pl-9 pr-3 py-2 text-xs text-[#17171D] dark:text-[#F3F4F6] focus:border-[#7257E8] focus:outline-none"
                />
              </div>

              <select
                value={selectedCategory}
                onChange={(e) => {
                  setSelectedCategory(e.target.value);
                  loadUnifiedSearch(searchQuery, e.target.value, selectedQuality);
                }}
                className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs text-[#17171D] dark:text-[#F3F4F6]"
              >
                <option value="">All Categories</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.slug}>
                    {c.name}
                  </option>
                ))}
              </select>

              <button
                type="submit"
                className="rounded-xl bg-[#7257E8] hover:bg-[#6045D5] px-4 py-2 text-xs font-medium text-white"
              >
                Search
              </button>
            </form>

            {/* Clean Entity Table */}
            <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] overflow-hidden">
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse text-xs">
                  <thead>
                    <tr className="border-b border-[#ECECF1] dark:border-[#262833] bg-[#FAFAFC] dark:bg-[#0F1014] text-[#858595]">
                      <th className="py-2.5 px-4 font-medium">Entity</th>
                      <th className="py-2.5 px-4 font-medium">Category</th>
                      <th className="py-2.5 px-4 font-medium">Quality</th>
                      <th className="py-2.5 px-4 font-medium text-right">Dossier</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#ECECF1] dark:divide-[#262833]">
                    {entities.map((ent) => (
                      <tr
                        key={ent.id}
                        onClick={() => handleOpenDossier(ent.id)}
                        className="cursor-pointer hover:bg-[#FAFAFC] dark:hover:bg-[#1E2028]/50 transition-colors"
                      >
                        <td className="py-2.5 px-4">
                          <div className="flex items-center gap-2.5">
                            <CandidateAvatar
                              name={ent.primaryName}
                              imageUrl={ent.primaryImageUrl}
                              className="w-8 h-8 shrink-0"
                            />
                            <div>
                              <div className="font-medium text-[#17171D] dark:text-[#F3F4F6]">
                                {ent.primaryName}
                              </div>
                              <div className="text-[11px] text-[#858595] line-clamp-1 max-w-md">
                                {ent.shortDescription}
                              </div>
                            </div>
                          </div>
                        </td>
                        <td className="py-2.5 px-4 text-[#858595]">
                          {ent.categoryName}
                          {ent.subcategoryName ? ` • ${ent.subcategoryName}` : ''}
                        </td>
                        <td className="py-2.5 px-4">
                          <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded bg-[#16A36A]/10 text-[#16A36A] text-[10px] font-medium">
                            {ent.qualityStatus} ({ent.dataQualityScore}%)
                          </span>
                        </td>
                        <td className="py-2.5 px-4 text-right font-medium text-[#7257E8]">
                          Inspect →
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* TAB 2: ONLINE DISCOVERY */}
        {subTab === 'discovery' && (
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
            <div className="lg:col-span-6 rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5 space-y-4">
              <div>
                <h3 className="text-sm font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                  Live Online Entity Discovery
                </h3>
                <p className="text-xs text-[#858595] mt-0.5">
                  Search Wikidata, Wikipedia, GBIF, TVMaze, and Open Library to verify and import
                  entities with structured attributes.
                </p>
              </div>

              <form onSubmit={handleOnlineDiscovery} className="space-y-3.5">
                <input
                  type="text"
                  required
                  value={onlineQuery}
                  onChange={(e) => setOnlineQuery(e.target.value)}
                  placeholder="e.g., Rajinikanth, Virat Kohli, Mohanlal, Taj Mahal..."
                  className="w-full rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3.5 py-2.5 text-xs text-[#17171D] dark:text-[#F3F4F6] focus:border-[#7257E8] focus:outline-none"
                />

                <div className="grid grid-cols-2 gap-2.5">
                  <select
                    value={onlineCategory}
                    onChange={(e) => setOnlineCategory(e.target.value)}
                    className="rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                  >
                    {categories.map((c) => (
                      <option key={c.id} value={c.slug}>
                        {c.name}
                      </option>
                    ))}
                  </select>

                  <select
                    value={onlineSource}
                    onChange={(e) => setOnlineSource(e.target.value)}
                    className="rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                  >
                    <option value="MULTI_SOURCE">All Sources</option>
                    <option value="WIKIDATA">Wikidata</option>
                    <option value="WIKIPEDIA">Wikipedia</option>
                    <option value="TVMAZE">TVMaze</option>
                    <option value="GBIF">GBIF</option>
                    <option value="OPEN_LIBRARY">Open Library</option>
                  </select>
                </div>

                <div className="flex flex-wrap gap-1.5">
                  {[
                    { q: 'Rajinikanth', cat: 'movies' },
                    { q: 'Mohanlal', cat: 'movies' },
                    { q: 'Virat Kohli', cat: 'sports' },
                    { q: 'Taj Mahal', cat: 'geography-history' },
                  ].map((preset) => (
                    <button
                      type="button"
                      key={preset.q}
                      onClick={() => {
                        setOnlineQuery(preset.q);
                        setOnlineCategory(preset.cat);
                      }}
                      className="rounded-lg border border-[#ECECF1] dark:border-[#262833] px-2.5 py-1 text-[11px] text-[#858595] hover:text-[#17171D] dark:hover:text-white"
                    >
                      {preset.q}
                    </button>
                  ))}
                </div>

                <button
                  type="submit"
                  disabled={discoveringOnline}
                  className="w-full rounded-xl bg-[#7257E8] hover:bg-[#6045D5] py-2.5 text-xs font-medium text-white disabled:opacity-50"
                >
                  {discoveringOnline ? 'Discovering & Extracting Attributes...' : 'Discover & Import'}
                </button>
              </form>

              {onlineResults.length > 0 && (
                <div className="pt-3 border-t border-[#ECECF1] dark:border-[#262833] space-y-2">
                  <div className="text-xs font-medium text-[#16A36A]">Imported Entities:</div>
                  {onlineResults.map((ent) => (
                    <div
                      key={ent.id}
                      onClick={() => handleOpenDossier(ent.id)}
                      className="cursor-pointer flex items-center justify-between rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] p-2.5 text-xs"
                    >
                      <span className="font-medium truncate">{ent.primaryName}</span>
                      <span className="text-[#7257E8] font-medium">View Dossier →</span>
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="lg:col-span-6 rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5 space-y-4">
              <div className="flex items-center justify-between">
                <div>
                  <h3 className="text-sm font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                    Category Batch Discovery
                  </h3>
                  <p className="text-xs text-[#858595] mt-0.5">
                    Trigger resumable category discovery pipelines.
                  </p>
                </div>
              </div>

              {!hasAdminToken ? (
                <form
                  onSubmit={handleQuickAdminAuth}
                  className="rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] p-4 space-y-3"
                >
                  <div className="text-xs font-medium flex items-center gap-1.5">
                    <Lock className="w-3.5 h-3.5 text-[#7257E8]" />
                    <span>Unlock Batch Discovery Controls</span>
                  </div>
                  <div className="grid grid-cols-2 gap-2">
                    <input
                      type="text"
                      value={adminUser}
                      onChange={(e) => setAdminUser(e.target.value)}
                      className="rounded-lg bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] px-2.5 py-1.5 text-xs"
                    />
                    <input
                      type="password"
                      value={adminPass}
                      onChange={(e) => setAdminPass(e.target.value)}
                      className="rounded-lg bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] px-2.5 py-1.5 text-xs"
                    />
                  </div>
                  <button
                    type="submit"
                    className="w-full rounded-lg bg-[#7257E8] py-2 text-xs font-medium text-white"
                  >
                    Authenticate
                  </button>
                </form>
              ) : (
                <div className="divide-y divide-[#ECECF1] dark:divide-[#262833] max-h-80 overflow-y-auto">
                  {categories.map((cat) => (
                    <div
                      key={cat.id}
                      className="py-2.5 flex items-center justify-between text-xs"
                    >
                      <div>
                        <div className="font-medium text-[#17171D] dark:text-[#F3F4F6]">
                          {cat.name}
                        </div>
                        <div className="text-[11px] text-[#858595]">
                          {cat.candidateCount} entities
                        </div>
                      </div>
                      <button
                        onClick={() => handleStartCategoryDiscovery(cat.slug)}
                        disabled={discoveringOnline}
                        className="rounded-lg border border-[#ECECF1] dark:border-[#262833] hover:border-[#7257E8] px-3 py-1 font-medium text-[#17171D] dark:text-[#F3F4F6]"
                      >
                        Discover
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}

        {/* TAB 3: DATA SOURCES */}
        {subTab === 'sources' && adminOverview && (
          <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse text-xs">
                <thead>
                  <tr className="border-b border-[#ECECF1] dark:border-[#262833] bg-[#FAFAFC] dark:bg-[#0F1014] text-[#858595]">
                    <th className="py-2.5 px-4 font-medium">Adapter</th>
                    <th className="py-2.5 px-4 font-medium">Rate Limit</th>
                    <th className="py-2.5 px-4 font-medium">Quota Today</th>
                    <th className="py-2.5 px-4 font-medium">Entities</th>
                    <th className="py-2.5 px-4 font-medium text-right">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[#ECECF1] dark:divide-[#262833]">
                  {adminOverview.dataSources.map((ds) => (
                    <tr key={ds.id}>
                      <td className="py-3 px-4">
                        <div className="font-medium text-[#17171D] dark:text-[#F3F4F6]">
                          {ds.name}
                        </div>
                        <div className="text-[11px] text-[#858595]">{ds.licensePolicy}</div>
                      </td>
                      <td className="py-3 px-4 font-mono text-[#858595]">
                        {ds.rateLimitRpm} req/min
                      </td>
                      <td className="py-3 px-4 font-mono text-[#858595]">
                        {ds.requestsToday} / {ds.dailyQuota}
                      </td>
                      <td className="py-3 px-4 font-mono text-[#858595]">
                        {adminOverview.sourceEntityDistribution[ds.code] || 0}
                      </td>
                      <td className="py-3 px-4 text-right">
                        <button
                          onClick={() => handleToggleSource(ds.code)}
                          className={`rounded-lg px-2.5 py-1 text-xs font-medium ${
                            ds.enabled
                              ? 'bg-[#16A36A]/10 text-[#16A36A]'
                              : 'bg-[#858595]/15 text-[#858595]'
                          }`}
                        >
                          {ds.enabled ? 'Enabled' : 'Disabled'}
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* TAB 4: INGESTION JOBS */}
        {subTab === 'jobs' && adminOverview && (
          <div className="space-y-4">
            <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] overflow-hidden">
              <div className="px-5 py-3.5 border-b border-[#ECECF1] dark:border-[#262833]">
                <h3 className="text-xs font-semibold uppercase tracking-wider">Ingestion Jobs</h3>
              </div>
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse text-xs">
                  <thead>
                    <tr className="border-b border-[#ECECF1] dark:border-[#262833] bg-[#FAFAFC] dark:bg-[#0F1014] text-[#858595]">
                      <th className="py-2.5 px-4 font-medium">Job</th>
                      <th className="py-2.5 px-4 font-medium">Source</th>
                      <th className="py-2.5 px-4 font-medium">Processed / Imported</th>
                      <th className="py-2.5 px-4 font-medium">Status</th>
                      <th className="py-2.5 px-4 font-medium text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#ECECF1] dark:divide-[#262833]">
                    {adminOverview.recentJobs.map((job) => (
                      <tr key={job.id}>
                        <td className="py-2.5 px-4 font-medium">
                          #{job.id} {job.jobType}{' '}
                          {job.queryText ? `("${job.queryText}")` : ''}
                        </td>
                        <td className="py-2.5 px-4 font-mono text-[#858595]">{job.sourceCode}</td>
                        <td className="py-2.5 px-4 font-mono text-[#858595]">
                          {job.processedRecords} / {job.importedRecords}
                        </td>
                        <td className="py-2.5 px-4">
                          <span className="px-2 py-0.5 rounded bg-[#16A36A]/10 text-[#16A36A] text-[10px] font-medium">
                            {job.status}
                          </span>
                        </td>
                        <td className="py-2.5 px-4 text-right space-x-1">
                          <button
                            onClick={async () => {
                              await api.pauseGkeJob(job.id);
                              loadAdminOverview();
                            }}
                            className="p-1 rounded hover:bg-[#ECECF1] dark:hover:bg-[#262833]"
                          >
                            <Pause className="w-3.5 h-3.5" />
                          </button>
                          <button
                            onClick={async () => {
                              await api.resumeGkeJob(job.id);
                              loadAdminOverview();
                            }}
                            className="p-1 rounded hover:bg-[#ECECF1] dark:hover:bg-[#262833]"
                          >
                            <Play className="w-3.5 h-3.5" />
                          </button>
                          <button
                            onClick={async () => {
                              await api.retryGkeJob(job.id);
                              loadAdminOverview();
                            }}
                            className="p-1 rounded hover:bg-[#ECECF1] dark:hover:bg-[#262833]"
                          >
                            <RotateCcw className="w-3.5 h-3.5" />
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* TAB 5: QUALITY & PROVENANCE */}
        {subTab === 'quality' && adminOverview && (
          <div className="space-y-4">
            <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5 flex flex-wrap items-center justify-between gap-4">
              <div>
                <h3 className="text-sm font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                  Data Quality & Provenance Audit
                </h3>
                <p className="text-xs text-[#858595]">
                  Average quality score:{' '}
                  <strong className="text-[#17171D] dark:text-white">
                    {adminOverview.latestQualityReport.averageQualityScore}%
                  </strong>
                </p>
              </div>
              <div className="flex gap-2">
                <button
                  onClick={handleGenerateQualityReport}
                  className="rounded-xl bg-[#7257E8] hover:bg-[#6045D5] px-4 py-2 text-xs font-medium text-white"
                >
                  Run Audit
                </button>
                <button
                  onClick={handleExportReportJson}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-[#ECECF1] dark:border-[#262833] px-4 py-2 text-xs font-medium"
                >
                  <Download className="w-3.5 h-3.5" />
                  <span>Export JSON</span>
                </button>
              </div>
            </div>

            {adminOverview.duplicates.length > 0 && (
              <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5 space-y-3">
                <h4 className="text-xs font-semibold uppercase tracking-wider">
                  Duplicate Suspects ({adminOverview.duplicates.length})
                </h4>
                <div className="divide-y divide-[#ECECF1] dark:divide-[#262833]">
                  {adminOverview.duplicates.map((dup) => (
                    <div
                      key={dup.id}
                      className="py-2.5 flex items-center justify-between text-xs"
                    >
                      <span>
                        {dup.entityAName} ({dup.entityACategory}) ↔ {dup.entityBName} (
                        {dup.entityBCategory})
                      </span>
                      <button
                        onClick={() => handleMergeDuplicate(dup.id)}
                        className="rounded-lg border border-[#ECECF1] dark:border-[#262833] px-3 py-1 font-medium"
                      >
                        Merge
                      </button>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        )}
      </div>

      {/* CLEAN ENTITY DOSSIER MODAL */}
      {selectedDossier && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-[2px] p-4 overflow-y-auto">
          <div className="w-full max-w-2xl rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-6 shadow-xl max-h-[88vh] overflow-y-auto space-y-5">
            <div className="flex items-start justify-between gap-4 border-b border-[#ECECF1] dark:border-[#262833] pb-4">
              <div className="flex items-center gap-3.5">
                <CandidateAvatar
                  name={selectedDossier.entity.primaryName}
                  imageUrl={selectedDossier.entity.primaryImageUrl}
                  className="w-14 h-14 shrink-0"
                />
                <div>
                  <div className="flex items-center gap-2">
                    <span className="text-[10px] font-medium px-2 py-0.5 rounded bg-[#16A36A]/10 text-[#16A36A]">
                      {selectedDossier.entity.qualityStatus} ({selectedDossier.entity.dataQualityScore}%)
                    </span>
                  </div>
                  <h2 className="text-lg font-semibold text-[#17171D] dark:text-[#F3F4F6] mt-0.5">
                    {selectedDossier.entity.primaryName}
                  </h2>
                  <p className="text-xs text-[#858595]">
                    {selectedDossier.entity.categoryName}
                    {selectedDossier.entity.subcategoryName
                      ? ` • ${selectedDossier.entity.subcategoryName}`
                      : ''}
                  </p>
                </div>
              </div>

              <button
                onClick={() => setSelectedDossier(null)}
                className="p-1.5 rounded-lg text-[#858595] hover:text-[#17171D] dark:hover:text-white"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <p className="text-xs text-[#858595] dark:text-[#9496A4] leading-relaxed">
              {selectedDossier.entity.shortDescription}
            </p>

            {/* External IDs */}
            <div className="rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] p-3.5 space-y-1.5">
              <div className="text-[11px] font-semibold uppercase tracking-wider text-[#858595]">
                Source Identifiers
              </div>
              {selectedDossier.externalIdentifiers.map((ext, i) => (
                <div key={i} className="flex items-center justify-between text-xs">
                  <span className="font-mono text-[#17171D] dark:text-[#F3F4F6]">
                    [{ext.sourceCode}] {ext.externalId}
                  </span>
                  {ext.externalUrl && (
                    <a
                      href={ext.externalUrl}
                      target="_blank"
                      rel="noreferrer"
                      className="inline-flex items-center gap-1 text-[#7257E8] hover:underline"
                    >
                      <span>Open</span>
                      <ExternalLink className="w-3 h-3" />
                    </a>
                  )}
                </div>
              ))}
            </div>

            {/* Extracted Attributes */}
            <div className="space-y-2.5">
              <div className="flex items-center justify-between">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-[#858595]">
                  Extracted Guessing Attributes ({selectedDossier.attributes.length})
                </span>
                {hasAdminToken && (
                  <div className="flex gap-2">
                    <button
                      onClick={() => handleRebuildAttributes(selectedDossier.entity.id)}
                      className="rounded-lg border border-[#ECECF1] dark:border-[#262833] px-2.5 py-1 text-xs font-medium hover:border-[#7257E8]"
                    >
                      Rebuild
                    </button>
                    <button
                      onClick={() => handleExpandRelated(selectedDossier.entity.id)}
                      className="inline-flex items-center gap-1 rounded-lg border border-[#ECECF1] dark:border-[#262833] px-2.5 py-1 text-xs font-medium hover:border-[#7257E8]"
                    >
                      <GitBranch className="w-3 h-3" />
                      <span>Expand Related</span>
                    </button>
                  </div>
                )}
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 max-h-48 overflow-y-auto">
                {selectedDossier.attributes.map((a) => (
                  <div
                    key={a.id}
                    className="rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] p-2.5 text-xs flex items-center justify-between"
                  >
                    <span className="truncate mr-2">{a.attributeName}</span>
                    <span
                      className={`font-mono font-medium text-[11px] px-1.5 py-0.5 rounded ${
                        a.triStateValue === 'TRUE'
                          ? 'bg-[#16A36A]/10 text-[#16A36A]'
                          : a.triStateValue === 'FALSE'
                          ? 'bg-[#DC5555]/10 text-[#DC5555]'
                          : 'text-[#858595]'
                      }`}
                    >
                      {a.triStateValue}
                    </span>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
