import React, { useEffect, useState } from 'react';
import {
  Lock,
  LogOut,
  BarChart2,
  Users,
  Database,
  UploadCloud,
  CheckSquare,
  Sliders,
  Plus,
  Trash2,
  Edit2,
  Check,
  X,
  Search,
  RefreshCw,
  Play,
  Pause,
  RotateCcw,
} from 'lucide-react';
import {
  AdminDashboardDto,
  AttributeDto,
  CandidateDetailDto,
  CandidateSummaryDto,
  CategoryDto,
  CsvImportResponse,
  GkeAdminOverviewDto,
  SubmissionDto,
} from '../types/api';
import { api } from '../services/api';
import { CandidateAvatar } from './CandidateAvatar';

interface AdminDashboardViewProps {
  categories: CategoryDto[];
  onRefreshGlobal: () => void;
}

type AdminSection =
  | 'overview'
  | 'entities'
  | 'sources'
  | 'imports'
  | 'attributes'
  | 'verification';

const SAMPLE_CSV = `name,category_slug,description,image_url,popularity_score,attributes
Geralt of Rivia,fictional-characters,Monster hunter known as the White Wolf from The Witcher wielding silver and steel swords.,https://api.dicebear.com/9.x/bottts-neutral/svg?seed=Geralt,91,is_fictional=1.0;is_living_being=1.0;is_human=0.75;is_male=1.0;from_video_game=1.0;has_superpowers=1.0;uses_weapon_sword=1.0;from_europe_uk=1.0`;

export const AdminDashboardView: React.FC<AdminDashboardViewProps> = ({
  categories,
  onRefreshGlobal,
}) => {
  const [token, setToken] = useState<string | null>(() =>
    localStorage.getItem('oraculum_admin_token')
  );
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('');
  const [authError, setAuthError] = useState<string | null>(null);
  const [loggingIn, setLoggingIn] = useState(false);

  const [section, setSection] = useState<AdminSection>('overview');
  const [dashboard, setDashboard] = useState<AdminDashboardDto | null>(null);
  const [gkeOverview, setGkeOverview] = useState<GkeAdminOverviewDto | null>(null);
  const [candidates, setCandidates] = useState<CandidateSummaryDto[]>([]);
  const [attributes, setAttributes] = useState<AttributeDto[]>([]);
  const [submissions, setSubmissions] = useState<SubmissionDto[]>([]);
  const [loadingData, setLoadingData] = useState(false);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  // Entity Management Filter & Form State
  const [candidateFilter, setCandidateFilter] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('');
  const [showEntityForm, setShowEntityForm] = useState(false);
  const [editingCandidate, setEditingCandidate] = useState<CandidateDetailDto | null>(null);
  const [candName, setCandName] = useState('');
  const [candCatId, setCandCatId] = useState<number>(categories[0]?.id || 1);
  const [candDesc, setCandDesc] = useState('');
  const [candImage, setCandImage] = useState('');
  const [candPopularity, setCandPopularity] = useState<number>(80);
  const [candAttrMap, setCandAttrMap] = useState<Record<string, number>>({});

  // Attribute & Category Form State
  const [attrCode, setAttrCode] = useState('');
  const [attrName, setAttrName] = useState('');
  const [attrQuestion, setAttrQuestion] = useState('');
  const [attrWeight, setAttrWeight] = useState(1.6);
  const [newCatName, setNewCatName] = useState('');
  const [newCatDesc, setNewCatDesc] = useState('');

  // Import & Online Discovery State
  const [csvText, setCsvText] = useState(SAMPLE_CSV);
  const [csvResult, setCsvResult] = useState<CsvImportResponse | null>(null);
  const [onlineQuery, setOnlineQuery] = useState('');
  const [runningDiscovery, setRunningDiscovery] = useState(false);

  const loadAdminData = async () => {
    if (!token) return;
    setLoadingData(true);
    setErrorMessage(null);
    try {
      const [dashData, gkeData, candsData, attrsData, subsData] = await Promise.all([
        api.getAdminDashboard(),
        api.getGkeAdminOverview(),
        api.getAdminCandidates(),
        api.getAdminAttributes(),
        api.getAdminSubmissions(),
      ]);
      setDashboard(dashData);
      setGkeOverview(gkeData);
      setCandidates(candsData);
      setAttributes(attrsData);
      setSubmissions(subsData);
    } catch (err: any) {
      if (err.message?.includes('401') || err.message?.includes('403')) {
        handleLogout();
      } else {
        setErrorMessage(err.message || 'Failed to load admin data');
      }
    } finally {
      setLoadingData(false);
    }
  };

  useEffect(() => {
    if (token) {
      loadAdminData();
    }
  }, [token]);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoggingIn(true);
    setAuthError(null);
    try {
      const res = await api.loginAdmin(username, password);
      localStorage.setItem('oraculum_admin_token', res.token);
      setToken(res.token);
      setPassword('');
    } catch (err: any) {
      setAuthError(err.message || 'Invalid credentials');
    } finally {
      setLoggingIn(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('oraculum_admin_token');
    setToken(null);
    setDashboard(null);
    setGkeOverview(null);
  };

  const handleSelectCandidateForEdit = async (id: number) => {
    try {
      const detail = await api.getAdminCandidateDetail(id);
      setEditingCandidate(detail);
      setCandName(detail.name);
      setCandCatId(detail.categoryId);
      setCandDesc(detail.description);
      setCandImage(detail.imageUrl || '');
      setCandPopularity(detail.popularityScore);
      const map: Record<string, number> = {};
      detail.attributes.forEach((a) => {
        map[a.attributeCode] = a.value;
      });
      setCandAttrMap(map);
      setShowEntityForm(true);
    } catch (err: any) {
      setErrorMessage(err.message);
    }
  };

  const handleResetCandidateForm = () => {
    setEditingCandidate(null);
    setCandName('');
    setCandDesc('');
    setCandImage('');
    setCandPopularity(80);
    setCandAttrMap({});
    setShowEntityForm(false);
  };

  const handleSaveCandidate = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      if (editingCandidate) {
        await api.updateAdminCandidate(editingCandidate.id, {
          name: candName,
          categoryId: candCatId,
          description: candDesc,
          imageUrl: candImage || undefined,
          popularityScore: candPopularity,
          attributes: candAttrMap,
        });
        setStatusMessage(`Updated '${candName}'.`);
      } else {
        await api.createAdminCandidate({
          name: candName,
          categoryId: candCatId,
          description: candDesc,
          imageUrl: candImage || undefined,
          popularityScore: candPopularity,
          attributes: candAttrMap,
        });
        setStatusMessage(`Created '${candName}'.`);
      }
      handleResetCandidateForm();
      await loadAdminData();
      onRefreshGlobal();
    } catch (err: any) {
      setErrorMessage(err.message);
    }
  };

  const handleDeleteCandidate = async (id: number, name: string) => {
    setErrorMessage(null);
    try {
      await api.deleteAdminCandidate(id);
      setStatusMessage(`Deleted '${name}'.`);
      await loadAdminData();
      onRefreshGlobal();
    } catch (err: any) {
      setErrorMessage(err.message);
    }
  };

  const handleCsvImport = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      const res = await api.importCandidatesCsv(csvText);
      setCsvResult(res);
      setStatusMessage(
        `CSV import completed: ${res.createdCandidates} created, ${res.updatedCandidates} updated.`
      );
      await loadAdminData();
      onRefreshGlobal();
    } catch (err: any) {
      setErrorMessage(err.message);
    }
  };

  const handleCreateAttribute = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      await api.createAdminAttribute({
        code: attrCode.trim().toLowerCase(),
        name: attrName.trim(),
        questionText: attrQuestion.trim(),
        weight: attrWeight,
      });
      setAttrCode('');
      setAttrName('');
      setAttrQuestion('');
      setAttrWeight(1.6);
      setStatusMessage('Created attribute and question.');
      await loadAdminData();
      onRefreshGlobal();
    } catch (err: any) {
      setErrorMessage(err.message);
    }
  };

  const handleDeleteAttribute = async (id: number) => {
    try {
      await api.deleteAdminAttribute(id);
      setStatusMessage('Attribute deleted.');
      await loadAdminData();
    } catch (err: any) {
      setErrorMessage(err.message);
    }
  };

  const handleCreateCategory = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.createCustomCategory({
        name: newCatName.trim(),
        description: newCatDesc.trim(),
        iconName: 'Sparkles',
      });
      setNewCatName('');
      setNewCatDesc('');
      setStatusMessage('Category created.');
      onRefreshGlobal();
    } catch (err: any) {
      setErrorMessage(err.message);
    }
  };

  const handleApproveSubmission = async (id: number) => {
    try {
      await api.approveSubmission(id, 'Approved via Admin Console', 75);
      setStatusMessage('Submission approved and added to verified entities.');
      await loadAdminData();
      onRefreshGlobal();
    } catch (err: any) {
      setErrorMessage(err.message);
    }
  };

  const handleRejectSubmission = async (id: number) => {
    try {
      await api.rejectSubmission(id, 'Rejected via Admin Console');
      setStatusMessage('Submission rejected.');
      await loadAdminData();
    } catch (err: any) {
      setErrorMessage(err.message);
    }
  };

  // ============================================================================
  // MINIMAL ADMIN LOGIN VIEW
  // ============================================================================
  if (!token) {
    return (
      <div className="flex-1 flex items-center justify-center px-4 py-12">
        <div className="w-full max-w-sm rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-7 shadow-sm">
          <div className="w-9 h-9 rounded-lg bg-[#7257E8]/10 text-[#7257E8] flex items-center justify-center mb-4">
            <Lock className="w-4 h-4" />
          </div>
          <h2 className="text-lg font-semibold text-[#17171D] dark:text-[#F3F4F6]">
            Admin Sign In
          </h2>
          <p className="text-xs text-[#858595] dark:text-[#9496A4] mt-1">
            Authenticate to access analytics, entities, sources, and verification queues.
          </p>

          {authError && (
            <div className="mt-4 rounded-lg bg-[#DC5555]/10 border border-[#DC5555]/30 px-3 py-2 text-xs text-[#DC5555]">
              {authError}
            </div>
          )}

          <form onSubmit={handleLogin} className="mt-5 space-y-3.5">
            <div>
              <label className="block text-xs font-medium text-[#17171D] dark:text-[#F3F4F6] mb-1">
                Username
              </label>
              <input
                type="text"
                required
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                className="w-full rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs text-[#17171D] dark:text-[#F3F4F6] focus:border-[#7257E8] focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-[#17171D] dark:text-[#F3F4F6] mb-1">
                Password
              </label>
              <input
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••"
                className="w-full rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs text-[#17171D] dark:text-[#F3F4F6] focus:border-[#7257E8] focus:outline-none"
              />
            </div>

            <div className="flex justify-end">
              <button
                type="button"
                onClick={() => {
                  setUsername('admin');
                  setPassword('Admin@Oraculum2026!');
                }}
                className="text-[11px] font-medium text-[#7257E8] hover:text-[#6045D5]"
              >
                Use default credentials
              </button>
            </div>

            <button
              type="submit"
              disabled={loggingIn}
              className="w-full rounded-xl bg-[#7257E8] hover:bg-[#6045D5] py-2.5 text-xs font-medium text-white transition-colors disabled:opacity-50"
            >
              {loggingIn ? 'Signing in...' : 'Sign In'}
            </button>
          </form>
        </div>
      </div>
    );
  }

  const filteredCandidates = candidates.filter((c) => {
    const matchesName =
      c.name.toLowerCase().includes(candidateFilter.toLowerCase()) ||
      c.description.toLowerCase().includes(candidateFilter.toLowerCase());
    const matchesCategory = !categoryFilter || c.categorySlug === categoryFilter;
    return matchesName && matchesCategory;
  });

  const navItems: { id: AdminSection; label: string; icon: React.ComponentType<{ className?: string }>; badge?: number }[] = [
    { id: 'overview', label: 'Analytics Overview', icon: BarChart2 },
    { id: 'entities', label: 'Entity Management', icon: Users, badge: candidates.length },
    { id: 'sources', label: 'Source Management', icon: Database, badge: gkeOverview?.dataSources.length || 7 },
    { id: 'imports', label: 'Import & Jobs', icon: UploadCloud, badge: gkeOverview?.recentJobs.length || 0 },
    { id: 'attributes', label: 'Attributes & Schema', icon: Sliders, badge: attributes.length },
    {
      id: 'verification',
      label: 'Verification Queue',
      icon: CheckSquare,
      badge: (dashboard?.pendingSubmissionsCount || 0) + (gkeOverview?.duplicateRecordsCount || 0),
    },
  ];

  // ============================================================================
  // MINIMAL SIDEBAR ADMIN DASHBOARD LAYOUT
  // ============================================================================
  return (
    <div className="max-w-6xl w-full mx-auto px-4 sm:px-6 py-6 flex-1 flex flex-col md:flex-row gap-6">
      {/* Minimal Sidebar */}
      <aside className="w-full md:w-56 shrink-0 flex flex-col justify-between rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-3 h-fit">
        <div className="space-y-1">
          <div className="px-2.5 py-2 text-[11px] font-semibold uppercase tracking-wider text-[#858595] dark:text-[#9496A4]">
            Workspace
          </div>
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = section === item.id;
            return (
              <button
                key={item.id}
                onClick={() => setSection(item.id)}
                className={`w-full flex items-center justify-between rounded-lg px-2.5 py-2 text-xs font-medium transition-colors ${
                  active
                    ? 'bg-[#7257E8]/10 text-[#7257E8] dark:bg-[#7257E8]/20 dark:text-[#A594F9]'
                    : 'text-[#858595] dark:text-[#9496A4] hover:text-[#17171D] dark:hover:text-[#F3F4F6] hover:bg-black/[0.02] dark:hover:bg-white/[0.03]'
                }`}
              >
                <span className="flex items-center gap-2 truncate">
                  <Icon className="w-3.5 h-3.5 shrink-0" />
                  <span className="truncate">{item.label}</span>
                </span>
                {item.badge !== undefined && (
                  <span className="text-[10px] font-mono px-1.5 py-0.5 rounded bg-[#FAFAFC] dark:bg-[#0F1014] text-[#858595]">
                    {item.badge}
                  </span>
                )}
              </button>
            );
          })}
        </div>

        <div className="mt-6 pt-3 border-t border-[#ECECF1] dark:border-[#262833] space-y-1">
          <button
            onClick={loadAdminData}
            disabled={loadingData}
            className="w-full flex items-center gap-2 rounded-lg px-2.5 py-2 text-xs font-medium text-[#858595] hover:text-[#17171D] dark:hover:text-[#F3F4F6]"
          >
            <RefreshCw className={`w-3.5 h-3.5 ${loadingData ? 'animate-spin' : ''}`} />
            <span>Refresh Data</span>
          </button>
          <button
            onClick={handleLogout}
            className="w-full flex items-center gap-2 rounded-lg px-2.5 py-2 text-xs font-medium text-[#DC5555] hover:bg-[#DC5555]/10"
          >
            <LogOut className="w-3.5 h-3.5" />
            <span>Sign Out</span>
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 min-w-0 space-y-5">
        {statusMessage && (
          <div className="rounded-xl bg-[#16A36A]/10 border border-[#16A36A]/30 px-4 py-2.5 text-xs text-[#16A36A] flex justify-between items-center">
            <span>{statusMessage}</span>
            <button onClick={() => setStatusMessage(null)} className="underline">
              Dismiss
            </button>
          </div>
        )}

        {errorMessage && (
          <div className="rounded-xl bg-[#DC5555]/10 border border-[#DC5555]/30 px-4 py-2.5 text-xs text-[#DC5555] flex justify-between items-center">
            <span>{errorMessage}</span>
            <button onClick={() => setErrorMessage(null)} className="underline">
              Dismiss
            </button>
          </div>
        )}

        {/* SECTION 1: ANALYTICS OVERVIEW */}
        {section === 'overview' && dashboard && (
          <div className="space-y-5">
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3.5">
              <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
                <div className="text-xs text-[#858595]">Total Sessions</div>
                <div className="mt-1 text-xl font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                  {dashboard.publicStats.totalGamesPlayed}
                </div>
                <div className="text-[11px] text-[#858595] mt-0.5">
                  {dashboard.activeSessionsCount} active now
                </div>
              </div>

              <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
                <div className="text-xs text-[#858595]">Prediction Accuracy</div>
                <div className="mt-1 text-xl font-semibold text-[#16A36A]">
                  {dashboard.publicStats.accuracyRate}%
                </div>
                <div className="text-[11px] text-[#858595] mt-0.5">
                  Avg {dashboard.publicStats.averageQuestionsToGuess} questions/guess
                </div>
              </div>

              <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
                <div className="text-xs text-[#858595]">Verified Entities</div>
                <div className="mt-1 text-xl font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                  {dashboard.publicStats.totalVerifiedCandidates}
                </div>
                <div className="text-[11px] text-[#858595] mt-0.5">
                  {dashboard.publicStats.totalAttributes} active traits
                </div>
              </div>

              <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
                <div className="text-xs text-[#858595]">Quality Score</div>
                <div className="mt-1 text-xl font-semibold text-[#7257E8]">
                  {gkeOverview ? `${gkeOverview.latestQualityReport.averageQualityScore}%` : '95%'}
                </div>
                <div className="text-[11px] text-[#858595] mt-0.5">
                  {dashboard.pendingSubmissionsCount} pending review
                </div>
              </div>
            </div>

            {/* Clean Question Analytics Table */}
            <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] overflow-hidden">
              <div className="px-5 py-3.5 border-b border-[#ECECF1] dark:border-[#262833] flex items-center justify-between">
                <h3 className="text-xs font-semibold uppercase tracking-wider text-[#17171D] dark:text-[#F3F4F6]">
                  Question Selection & Information Gain Telemetry
                </h3>
              </div>
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse text-xs">
                  <thead>
                    <tr className="border-b border-[#ECECF1] dark:border-[#262833] text-[#858595] bg-[#FAFAFC] dark:bg-[#0F1014]">
                      <th className="py-2.5 px-4 font-medium">Question</th>
                      <th className="py-2.5 px-4 font-medium">Attribute Code</th>
                      <th className="py-2.5 px-4 font-medium">Weight</th>
                      <th className="py-2.5 px-4 font-medium text-right">Times Asked</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#ECECF1] dark:divide-[#262833]">
                    {dashboard.topQuestions.slice(0, 10).map((q) => (
                      <tr key={q.questionId} className="hover:bg-[#FAFAFC] dark:hover:bg-[#1E2028]/50">
                        <td className="py-2.5 px-4 text-[#17171D] dark:text-[#F3F4F6]">
                          {q.questionText}
                        </td>
                        <td className="py-2.5 px-4 font-mono text-[#858595]">{q.attributeCode}</td>
                        <td className="py-2.5 px-4 text-[#858595]">{q.weight}</td>
                        <td className="py-2.5 px-4 text-right font-mono font-medium text-[#7257E8]">
                          {q.timesAsked}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* SECTION 2: ENTITY MANAGEMENT */}
        {section === 'entities' && (
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="flex flex-wrap items-center gap-2 flex-1">
                <div className="relative flex-1 min-w-[200px]">
                  <Search className="w-3.5 h-3.5 text-[#858595] absolute left-3 top-2.5" />
                  <input
                    type="text"
                    value={candidateFilter}
                    onChange={(e) => setCandidateFilter(e.target.value)}
                    placeholder="Filter entities by name or description..."
                    className="w-full rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] pl-9 pr-3 py-2 text-xs text-[#17171D] dark:text-[#F3F4F6] focus:border-[#7257E8] focus:outline-none"
                  />
                </div>
                <select
                  value={categoryFilter}
                  onChange={(e) => setCategoryFilter(e.target.value)}
                  className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs text-[#17171D] dark:text-[#F3F4F6]"
                >
                  <option value="">All Categories</option>
                  {categories.map((c) => (
                    <option key={c.id} value={c.slug}>
                      {c.name}
                    </option>
                  ))}
                </select>
              </div>

              <button
                onClick={() => {
                  handleResetCandidateForm();
                  setShowEntityForm(true);
                }}
                className="inline-flex items-center gap-1.5 rounded-xl bg-[#7257E8] hover:bg-[#6045D5] px-3.5 py-2 text-xs font-medium text-white"
              >
                <Plus className="w-3.5 h-3.5" />
                <span>Add Entity</span>
              </button>
            </div>

            {showEntityForm && (
              <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5 space-y-4">
                <div className="flex items-center justify-between">
                  <h4 className="text-sm font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                    {editingCandidate ? `Edit Entity: ${editingCandidate.name}` : 'Create Entity'}
                  </h4>
                  <button
                    onClick={handleResetCandidateForm}
                    className="text-xs text-[#858595] hover:text-[#17171D]"
                  >
                    Close
                  </button>
                </div>

                <form onSubmit={handleSaveCandidate} className="space-y-3.5">
                  <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                    <input
                      type="text"
                      required
                      value={candName}
                      onChange={(e) => setCandName(e.target.value)}
                      placeholder="Name *"
                      className="rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                    />
                    <select
                      value={candCatId}
                      onChange={(e) => setCandCatId(Number(e.target.value))}
                      className="rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                    >
                      {categories.map((cat) => (
                        <option key={cat.id} value={cat.id}>
                          {cat.name}
                        </option>
                      ))}
                    </select>
                    <input
                      type="number"
                      min={1}
                      max={500}
                      value={candPopularity}
                      onChange={(e) => setCandPopularity(Number(e.target.value))}
                      placeholder="Popularity (1-500)"
                      className="rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                    />
                  </div>

                  <textarea
                    required
                    minLength={10}
                    rows={2}
                    value={candDesc}
                    onChange={(e) => setCandDesc(e.target.value)}
                    placeholder="Description *"
                    className="w-full rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                  />

                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 max-h-44 overflow-y-auto p-2 rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833]">
                    {attributes.map((attr) => {
                      const val = candAttrMap[attr.code] ?? 0.0;
                      return (
                        <div
                          key={attr.id}
                          className="flex items-center justify-between text-[11px] py-1 px-2"
                        >
                          <span className="truncate text-[#858595] mr-2">{attr.name}</span>
                          <select
                            value={val}
                            onChange={(e) =>
                              setCandAttrMap((prev) => ({
                                ...prev,
                                [attr.code]: Number(e.target.value),
                              }))
                            }
                            className="rounded bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] px-1.5 py-0.5 text-[11px]"
                          >
                            <option value={1.0}>Yes (1.0)</option>
                            <option value={0.75}>Prob (0.75)</option>
                            <option value={0.5}>? (0.5)</option>
                            <option value={0.0}>No (0.0)</option>
                          </select>
                        </div>
                      );
                    })}
                  </div>

                  <div className="flex justify-end gap-2">
                    <button
                      type="submit"
                      className="rounded-lg bg-[#7257E8] hover:bg-[#6045D5] px-4 py-2 text-xs font-medium text-white"
                    >
                      {editingCandidate ? 'Save Changes' : 'Create Entity'}
                    </button>
                  </div>
                </form>
              </div>
            )}

            {/* Clean Entities Data Table */}
            <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] overflow-hidden">
              <div className="overflow-x-auto max-h-[520px]">
                <table className="w-full text-left border-collapse text-xs">
                  <thead className="sticky top-0 bg-[#FAFAFC] dark:bg-[#0F1014] border-b border-[#ECECF1] dark:border-[#262833] text-[#858595]">
                    <tr>
                      <th className="py-2.5 px-4 font-medium">Entity</th>
                      <th className="py-2.5 px-4 font-medium">Category</th>
                      <th className="py-2.5 px-4 font-medium">Popularity</th>
                      <th className="py-2.5 px-4 font-medium">Guesses</th>
                      <th className="py-2.5 px-4 font-medium text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#ECECF1] dark:divide-[#262833]">
                    {filteredCandidates.map((c) => (
                      <tr key={c.id} className="hover:bg-[#FAFAFC] dark:hover:bg-[#1E2028]/50">
                        <td className="py-2.5 px-4">
                          <div className="flex items-center gap-2.5">
                            <CandidateAvatar
                              name={c.name}
                              imageUrl={c.imageUrl}
                              className="w-7 h-7 shrink-0"
                            />
                            <div>
                              <div className="font-medium text-[#17171D] dark:text-[#F3F4F6]">
                                {c.name}
                              </div>
                              <div className="text-[11px] text-[#858595] line-clamp-1 max-w-xs">
                                {c.description}
                              </div>
                            </div>
                          </div>
                        </td>
                        <td className="py-2.5 px-4 text-[#858595]">{c.categoryName}</td>
                        <td className="py-2.5 px-4 font-mono text-[#858595]">
                          {c.popularityScore}
                        </td>
                        <td className="py-2.5 px-4 font-mono text-[#858595]">
                          {c.timesGuessed} ({c.timesCorrect} won)
                        </td>
                        <td className="py-2.5 px-4 text-right">
                          <div className="inline-flex items-center gap-1">
                            <button
                              onClick={() => handleSelectCandidateForEdit(c.id)}
                              className="p-1.5 rounded-lg text-[#858595] hover:text-[#17171D] dark:hover:text-white hover:bg-[#ECECF1]/50 dark:hover:bg-[#262833]"
                              title="Edit"
                            >
                              <Edit2 className="w-3.5 h-3.5" />
                            </button>
                            <button
                              onClick={() => handleDeleteCandidate(c.id, c.name)}
                              className="p-1.5 rounded-lg text-[#858595] hover:text-[#DC5555] hover:bg-[#DC5555]/10"
                              title="Delete"
                            >
                              <Trash2 className="w-3.5 h-3.5" />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* SECTION 3: SOURCE MANAGEMENT */}
        {section === 'sources' && gkeOverview && (
          <div className="space-y-4">
            <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] overflow-hidden">
              <div className="px-5 py-3.5 border-b border-[#ECECF1] dark:border-[#262833]">
                <h3 className="text-xs font-semibold uppercase tracking-wider text-[#17171D] dark:text-[#F3F4F6]">
                  Configured Knowledge Adapters
                </h3>
              </div>
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse text-xs">
                  <thead>
                    <tr className="border-b border-[#ECECF1] dark:border-[#262833] bg-[#FAFAFC] dark:bg-[#0F1014] text-[#858595]">
                      <th className="py-2.5 px-4 font-medium">Source</th>
                      <th className="py-2.5 px-4 font-medium">License Policy</th>
                      <th className="py-2.5 px-4 font-medium">Quota Today</th>
                      <th className="py-2.5 px-4 font-medium">Status</th>
                      <th className="py-2.5 px-4 font-medium text-right">Toggle</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#ECECF1] dark:divide-[#262833]">
                    {gkeOverview.dataSources.map((ds) => (
                      <tr key={ds.id}>
                        <td className="py-3 px-4">
                          <div className="font-medium text-[#17171D] dark:text-[#F3F4F6]">
                            {ds.name}
                          </div>
                          <div className="font-mono text-[10px] text-[#858595]">{ds.code}</div>
                        </td>
                        <td className="py-3 px-4 text-[#858595]">{ds.licensePolicy}</td>
                        <td className="py-3 px-4 font-mono text-[#858595]">
                          {ds.requestsToday} / {ds.dailyQuota}
                        </td>
                        <td className="py-3 px-4">
                          <span
                            className={`inline-block px-2 py-0.5 rounded text-[10px] font-medium ${
                              ds.enabled
                                ? 'bg-[#16A36A]/10 text-[#16A36A]'
                                : 'bg-[#858595]/15 text-[#858595]'
                            }`}
                          >
                            {ds.enabled ? 'Enabled' : 'Disabled'}
                          </span>
                        </td>
                        <td className="py-3 px-4 text-right">
                          <button
                            onClick={async () => {
                              await api.toggleGkeSource(ds.code);
                              loadAdminData();
                            }}
                            className="rounded-lg border border-[#ECECF1] dark:border-[#262833] px-2.5 py-1 text-xs font-medium text-[#17171D] dark:text-[#F3F4F6] hover:border-[#7257E8]"
                          >
                            {ds.enabled ? 'Disable' : 'Enable'}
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

        {/* SECTION 4: IMPORT & JOBS */}
        {section === 'imports' && (
          <div className="space-y-5">
            {/* Online Discovery Trigger */}
            <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5 space-y-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div>
                  <h3 className="text-sm font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                    Online Knowledge Discovery
                  </h3>
                  <p className="text-xs text-[#858595]">
                    Fetch and verify entities from Wikidata, Wikipedia, GBIF, TVMaze, and Open
                    Library.
                  </p>
                </div>
                <button
                  onClick={async () => {
                    setRunningDiscovery(true);
                    try {
                      const res = await api.startGkeGlobalDiscovery(2);
                      setStatusMessage(
                        `Job #${res.jobId} completed: ${res.importedRecords} records imported.`
                      );
                      await loadAdminData();
                      onRefreshGlobal();
                    } finally {
                      setRunningDiscovery(false);
                    }
                  }}
                  disabled={runningDiscovery}
                  className="rounded-xl bg-[#7257E8] hover:bg-[#6045D5] px-4 py-2 text-xs font-medium text-white disabled:opacity-50"
                >
                  {runningDiscovery ? 'Running...' : 'Run Global Discovery'}
                </button>
              </div>

              <div className="flex gap-2 pt-1">
                <input
                  type="text"
                  value={onlineQuery}
                  onChange={(e) => setOnlineQuery(e.target.value)}
                  placeholder="Query specific entity (e.g., Virat Kohli, Taj Mahal)..."
                  className="flex-1 rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                />
                <button
                  disabled={runningDiscovery || !onlineQuery.trim()}
                  onClick={async () => {
                    setRunningDiscovery(true);
                    try {
                      const res = await api.discoverOnlineAndIngest({
                        query: onlineQuery.trim(),
                        limit: 3,
                      });
                      setStatusMessage(res.message);
                      setOnlineQuery('');
                      await loadAdminData();
                      onRefreshGlobal();
                    } finally {
                      setRunningDiscovery(false);
                    }
                  }}
                  className="rounded-xl border border-[#ECECF1] dark:border-[#262833] hover:border-[#7257E8] px-4 py-2 text-xs font-medium"
                >
                  Import Online
                </button>
              </div>
            </div>

            {/* Recent Jobs Table */}
            {gkeOverview && (
              <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] overflow-hidden">
                <div className="px-5 py-3.5 border-b border-[#ECECF1] dark:border-[#262833]">
                  <h3 className="text-xs font-semibold uppercase tracking-wider text-[#17171D] dark:text-[#F3F4F6]">
                    Ingestion Jobs
                  </h3>
                </div>
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse text-xs">
                    <thead>
                      <tr className="border-b border-[#ECECF1] dark:border-[#262833] bg-[#FAFAFC] dark:bg-[#0F1014] text-[#858595]">
                        <th className="py-2.5 px-4 font-medium">Job</th>
                        <th className="py-2.5 px-4 font-medium">Source</th>
                        <th className="py-2.5 px-4 font-medium">Processed / Imported</th>
                        <th className="py-2.5 px-4 font-medium">Status</th>
                        <th className="py-2.5 px-4 font-medium text-right">Controls</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-[#ECECF1] dark:divide-[#262833]">
                      {gkeOverview.recentJobs.map((job) => (
                        <tr key={job.id}>
                          <td className="py-2.5 px-4">
                            <div className="font-medium text-[#17171D] dark:text-[#F3F4F6]">
                              #{job.id} {job.jobType}
                            </div>
                            {job.queryText && (
                              <div className="text-[11px] text-[#858595]">{job.queryText}</div>
                            )}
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
                                loadAdminData();
                              }}
                              className="p-1 rounded hover:bg-[#ECECF1] dark:hover:bg-[#262833]"
                              title="Pause"
                            >
                              <Pause className="w-3.5 h-3.5" />
                            </button>
                            <button
                              onClick={async () => {
                                await api.resumeGkeJob(job.id);
                                loadAdminData();
                              }}
                              className="p-1 rounded hover:bg-[#ECECF1] dark:hover:bg-[#262833]"
                              title="Resume"
                            >
                              <Play className="w-3.5 h-3.5" />
                            </button>
                            <button
                              onClick={async () => {
                                await api.retryGkeJob(job.id);
                                loadAdminData();
                              }}
                              className="p-1 rounded hover:bg-[#ECECF1] dark:hover:bg-[#262833]"
                              title="Retry"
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
            )}

            {/* Bulk CSV Import */}
            <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5 space-y-3">
              <h3 className="text-sm font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                Bulk CSV Import
              </h3>
              <form onSubmit={handleCsvImport} className="space-y-3">
                <textarea
                  rows={5}
                  value={csvText}
                  onChange={(e) => setCsvText(e.target.value)}
                  className="w-full rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] p-3 font-mono text-xs text-[#17171D] dark:text-[#F3F4F6]"
                />
                <div className="flex items-center justify-between">
                  {csvResult ? (
                    <span className="text-xs text-[#16A36A]">
                      Imported {csvResult.createdCandidates} new, updated{' '}
                      {csvResult.updatedCandidates}
                    </span>
                  ) : (
                    <span />
                  )}
                  <button
                    type="submit"
                    className="rounded-xl bg-[#7257E8] hover:bg-[#6045D5] px-4 py-2 text-xs font-medium text-white"
                  >
                    Import CSV
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}

        {/* SECTION 5: ATTRIBUTES & SCHEMA */}
        {section === 'attributes' && (
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
            <div className="lg:col-span-7 rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] overflow-hidden">
              <div className="px-5 py-3.5 border-b border-[#ECECF1] dark:border-[#262833]">
                <h3 className="text-xs font-semibold uppercase tracking-wider">
                  Attributes ({attributes.length})
                </h3>
              </div>
              <div className="divide-y divide-[#ECECF1] dark:divide-[#262833] max-h-[480px] overflow-y-auto">
                {attributes.map((a) => (
                  <div key={a.id} className="px-4 py-3 flex items-center justify-between text-xs">
                    <div className="min-w-0 pr-3">
                      <div className="font-medium text-[#17171D] dark:text-[#F3F4F6]">
                        {a.name}{' '}
                        <span className="font-mono text-[11px] text-[#858595]">({a.code})</span>
                      </div>
                      <div className="text-[#858595] truncate">{a.questionText}</div>
                    </div>
                    <div className="flex items-center gap-2 shrink-0">
                      <span className="font-mono text-[11px] text-[#858595]">w={a.weight}</span>
                      <button
                        onClick={() => handleDeleteAttribute(a.id)}
                        className="p-1 text-[#858595] hover:text-[#DC5555]"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className="lg:col-span-5 space-y-5">
              <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5">
                <h4 className="text-xs font-semibold uppercase tracking-wider mb-3">
                  New Attribute
                </h4>
                <form onSubmit={handleCreateAttribute} className="space-y-3">
                  <input
                    type="text"
                    required
                    pattern="^[a-z0-9_]+$"
                    value={attrCode}
                    onChange={(e) => setAttrCode(e.target.value)}
                    placeholder="Code (e.g., wears_glasses)"
                    className="w-full rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                  />
                  <input
                    type="text"
                    required
                    value={attrName}
                    onChange={(e) => setAttrName(e.target.value)}
                    placeholder="Display Name"
                    className="w-full rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                  />
                  <input
                    type="text"
                    required
                    minLength={10}
                    value={attrQuestion}
                    onChange={(e) => setAttrQuestion(e.target.value)}
                    placeholder="Question Text"
                    className="w-full rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                  />
                  <button
                    type="submit"
                    className="w-full rounded-xl bg-[#7257E8] hover:bg-[#6045D5] py-2 text-xs font-medium text-white"
                  >
                    Create Attribute
                  </button>
                </form>
              </div>

              <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5">
                <h4 className="text-xs font-semibold uppercase tracking-wider mb-3">
                  New Category
                </h4>
                <form onSubmit={handleCreateCategory} className="space-y-3">
                  <input
                    type="text"
                    required
                    value={newCatName}
                    onChange={(e) => setNewCatName(e.target.value)}
                    placeholder="Category Name"
                    className="w-full rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                  />
                  <input
                    type="text"
                    required
                    value={newCatDesc}
                    onChange={(e) => setNewCatDesc(e.target.value)}
                    placeholder="Category Description"
                    className="w-full rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                  />
                  <button
                    type="submit"
                    className="w-full rounded-xl border border-[#ECECF1] dark:border-[#262833] hover:border-[#7257E8] py-2 text-xs font-medium"
                  >
                    Create Category
                  </button>
                </form>
              </div>
            </div>
          </div>
        )}

        {/* SECTION 6: VERIFICATION & MODERATION QUEUE */}
        {section === 'verification' && (
          <div className="space-y-5">
            <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5 space-y-3">
              <h3 className="text-xs font-semibold uppercase tracking-wider">
                Player Candidate Submissions ({submissions.length})
              </h3>
              {submissions.length === 0 ? (
                <p className="text-xs text-[#858595] py-4">No candidate submissions in queue.</p>
              ) : (
                <div className="divide-y divide-[#ECECF1] dark:divide-[#262833]">
                  {submissions.map((sub) => (
                    <div
                      key={sub.id}
                      className="py-3 flex flex-col sm:flex-row sm:items-center justify-between gap-3 text-xs"
                    >
                      <div>
                        <div className="font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                          {sub.name}{' '}
                          <span className="font-normal text-[#858595]">({sub.categoryName})</span>
                        </div>
                        <p className="text-[#858595] mt-0.5">{sub.description}</p>
                      </div>
                      {sub.status === 'PENDING' ? (
                        <div className="flex items-center gap-2 shrink-0">
                          <button
                            onClick={() => handleApproveSubmission(sub.id)}
                            className="inline-flex items-center gap-1 rounded-lg bg-[#16A36A] px-3 py-1.5 text-white font-medium"
                          >
                            <Check className="w-3.5 h-3.5" />
                            <span>Approve</span>
                          </button>
                          <button
                            onClick={() => handleRejectSubmission(sub.id)}
                            className="inline-flex items-center gap-1 rounded-lg border border-[#ECECF1] dark:border-[#262833] px-3 py-1.5 text-[#DC5555]"
                          >
                            <X className="w-3.5 h-3.5" />
                            <span>Reject</span>
                          </button>
                        </div>
                      ) : (
                        <span className="text-[11px] font-mono text-[#858595]">{sub.status}</span>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>

            {gkeOverview && gkeOverview.duplicates.length > 0 && (
              <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5 space-y-3">
                <h3 className="text-xs font-semibold uppercase tracking-wider">
                  Duplicate Suspects ({gkeOverview.duplicates.length})
                </h3>
                <div className="divide-y divide-[#ECECF1] dark:divide-[#262833]">
                  {gkeOverview.duplicates.map((dup) => (
                    <div
                      key={dup.id}
                      className="py-3 flex items-center justify-between gap-3 text-xs"
                    >
                      <div>
                        <div className="font-medium">
                          {dup.entityAName} ({dup.entityACategory}) ↔ {dup.entityBName} (
                          {dup.entityBCategory})
                        </div>
                        <div className="text-[#858595]">{dup.matchReason}</div>
                      </div>
                      <button
                        onClick={async () => {
                          await api.mergeGkeDuplicate(dup.id);
                          loadAdminData();
                        }}
                        className="rounded-lg border border-[#ECECF1] dark:border-[#262833] px-3 py-1.5 font-medium hover:border-[#7257E8]"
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
    </div>
  );
};
