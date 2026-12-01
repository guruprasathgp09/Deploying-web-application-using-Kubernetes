import React, { useEffect, useState, useCallback } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Shield,
  Film,
  Swords,
  BookOpen,
  Star,
  Crown,
  PawPrint,
  Rocket,
  Box,
  Globe,
  Trophy,
  Check,
  X,
  ArrowLeft,
  RotateCcw,
  Search,
  Plus,
  AlertCircle,
  Sparkles,
  ChevronRight,
} from 'lucide-react';
import {
  AnswerType,
  AttributeDto,
  CandidateSummaryDto,
  CategoryDto,
  GameStateResponse,
  PublicStatsDto,
} from '../types/api';
import { api } from '../services/api';
import { AstralGenie, GenieMood } from './AstralGenie';
import { CandidateAvatar } from './CandidateAvatar';

interface GameplayViewProps {
  categories: CategoryDto[];
  stats: PublicStatsDto | null;
  onRefreshStats: () => void;
  onCategoryCreated: (cat: CategoryDto) => void;
}

const ICON_MAP: Record<string, React.ComponentType<{ className?: string }>> = {
  Shield,
  Film,
  Swords,
  BookOpen,
  Star,
  Crown,
  PawPrint,
  Rocket,
  Box,
  Sparkles,
  Globe,
  Trophy,
};

const ANSWER_OPTIONS: {
  type: AnswerType;
  label: string;
  keyHint: string;
}[] = [
  { type: 'YES', label: 'Yes', keyHint: '1' },
  { type: 'PROBABLY', label: 'Probably', keyHint: '2' },
  { type: 'DONT_KNOW', label: "Don't Know", keyHint: '3' },
  { type: 'PROBABLY_NOT', label: 'Probably Not', keyHint: '4' },
  { type: 'NO', label: 'No', keyHint: '5' },
];

export const GameplayView: React.FC<GameplayViewProps> = ({
  categories,
  stats,
  onRefreshStats,
  onCategoryCreated,
}) => {
  const [selectedCategorySlug, setSelectedCategorySlug] = useState<string>('all');
  const [gameState, setGameState] = useState<GameStateResponse | null>(null);
  const [stateSnapshots, setStateSnapshots] = useState<GameStateResponse[]>([]);
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  // Custom Category Modal
  const [showCustomCatModal, setShowCustomCatModal] = useState(false);
  const [customCatName, setCustomCatName] = useState('');
  const [customCatDesc, setCustomCatDesc] = useState('');
  const [creatingCat, setCreatingCat] = useState(false);

  // Learning / Discovery State
  const [learningMode, setLearningMode] = useState<'online' | 'search' | 'create'>('online');
  const [onlineDiscoverQuery, setOnlineDiscoverQuery] = useState('');
  const [onlineDiscovering, setOnlineDiscovering] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState<CandidateSummaryDto[]>([]);
  const [searching, setSearching] = useState(false);
  const [selectedExistingId, setSelectedExistingId] = useState<number | null>(null);

  const [newCandName, setNewCandName] = useState('');
  const [newCandCategoryId, setNewCandCategoryId] = useState<number>(1);
  const [newCandDesc, setNewCandDesc] = useState('');
  const [newCandImage, setNewCandImage] = useState('');
  const [availableAttributes, setAvailableAttributes] = useState<AttributeDto[]>([]);
  const [customTraitOverrides, setCustomTraitOverrides] = useState<Record<string, number>>({});
  const [learningFeedbackResult, setLearningFeedbackResult] = useState<string | null>(null);

  useEffect(() => {
    if (categories.length > 0 && newCandCategoryId === 1) {
      setNewCandCategoryId(categories[0].id);
    }
  }, [categories, newCandCategoryId]);

  const handleStartGame = async (catSlug?: string) => {
    const slugToUse = catSlug || selectedCategorySlug;
    setLoading(true);
    setError(null);
    setLearningFeedbackResult(null);
    setStateSnapshots([]);
    try {
      const state = await api.startGame(slugToUse);
      setGameState(state);
    } catch (err: any) {
      setError(err.message || 'Failed to start game session.');
    } finally {
      setLoading(false);
    }
  };

  const handleAnswer = useCallback(
    async (answerType: AnswerType) => {
      if (!gameState || !gameState.nextQuestion || loading) return;
      setLoading(true);
      setError(null);
      try {
        setStateSnapshots((prev) => [...prev, gameState]);
        const updated = await api.submitAnswer(
          gameState.sessionId,
          gameState.nextQuestion.questionId,
          answerType
        );
        setGameState(updated);
      } catch (err: any) {
        setError(err.message || 'Failed to record answer.');
      } finally {
        setLoading(false);
      }
    },
    [gameState, loading]
  );

  const handleBackStep = async () => {
    if (!gameState || loading) return;
    if (gameState.questionCount > 0) {
      setLoading(true);
      setError(null);
      try {
        const updated = await api.undoAnswer(gameState.sessionId);
        setGameState(updated);
      } catch (err: any) {
        setError(err.message || 'Could not undo previous answer.');
      } finally {
        setLoading(false);
      }
    } else {
      handleResetToHome();
    }
  };

  // Keyboard shortcuts 1-5
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (
        !gameState ||
        gameState.readyToGuess ||
        gameState.fallbackRequired ||
        gameState.status !== 'IN_PROGRESS' ||
        loading
      ) {
        return;
      }
      if (['INPUT', 'TEXTAREA', 'SELECT'].includes((e.target as HTMLElement)?.tagName)) {
        return;
      }
      const keyMap: Record<string, AnswerType> = {
        '1': 'YES',
        '2': 'PROBABLY',
        '3': 'DONT_KNOW',
        '4': 'PROBABLY_NOT',
        '5': 'NO',
      };
      if (keyMap[e.key]) {
        e.preventDefault();
        handleAnswer(keyMap[e.key]);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [gameState, loading, handleAnswer]);

  const handleConfirmGuess = async () => {
    if (!gameState || !gameState.topPrediction || loading) return;
    setLoading(true);
    setError(null);
    try {
      const updated = await api.confirmGuess(
        gameState.sessionId,
        gameState.topPrediction.id,
        5,
        'Confirmed via Oraculum gameplay'
      );
      setGameState(updated);
      onRefreshStats();
    } catch (err: any) {
      setError(err.message || 'Failed to confirm guess.');
    } finally {
      setLoading(false);
    }
  };

  const handleRejectGuess = async () => {
    if (!gameState || !gameState.topPrediction || loading) return;
    setLoading(true);
    setError(null);
    try {
      const updated = await api.rejectGuess(gameState.sessionId, gameState.topPrediction.id);
      setGameState(updated);
      if (updated.fallbackRequired || updated.status === 'LOST') {
        loadLearningResources();
      }
      onRefreshStats();
    } catch (err: any) {
      setError(err.message || 'Failed to reject guess.');
    } finally {
      setLoading(false);
    }
  };

  const loadLearningResources = async () => {
    try {
      const [cands, attrs] = await Promise.all([
        api.searchCandidates('', undefined, 12),
        api.listPublicAttributes(),
      ]);
      setSearchResults(cands);
      setAvailableAttributes(attrs.slice(0, 12));
    } catch {
      // ignore
    }
  };

  useEffect(() => {
    if (gameState && (gameState.fallbackRequired || gameState.status === 'LOST')) {
      loadLearningResources();
    }
  }, [gameState?.fallbackRequired, gameState?.status]);

  const handleCandidateSearch = async (q: string) => {
    setSearchQuery(q);
    setSearching(true);
    try {
      const results = await api.searchCandidates(q, undefined, 12);
      setSearchResults(results);
    } catch {
      // ignore
    } finally {
      setSearching(false);
    }
  };

  const handleSubmitLearning = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!gameState) return;
    setLoading(true);
    setError(null);
    try {
      if (learningMode === 'search') {
        if (!selectedExistingId) {
          setError('Please select a candidate from the list.');
          setLoading(false);
          return;
        }
        const res = await api.submitLearning(gameState.sessionId, {
          existingCandidateId: selectedExistingId,
          comment: 'User identified existing candidate after session',
        });
        setLearningFeedbackResult(res.message);
      } else if (learningMode === 'create') {
        if (!newCandName.trim() || newCandDesc.trim().length < 10) {
          setError('Please provide a name and a description of at least 10 characters.');
          setLoading(false);
          return;
        }
        const res = await api.submitLearning(gameState.sessionId, {
          newCandidateName: newCandName.trim(),
          categoryId: newCandCategoryId,
          description: newCandDesc.trim(),
          imageUrl: newCandImage.trim() || undefined,
          customAttributes: customTraitOverrides,
        });
        setLearningFeedbackResult(res.message);
      }
      onRefreshStats();
    } catch (err: any) {
      setError(err.message || 'Failed to submit learning data.');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateCustomCategory = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!customCatName.trim() || !customCatDesc.trim()) return;
    setCreatingCat(true);
    setError(null);
    try {
      const created = await api.createCustomCategory({
        name: customCatName.trim(),
        description: customCatDesc.trim(),
        iconName: 'Sparkles',
      });
      onCategoryCreated(created);
      setSelectedCategorySlug(created.slug);
      setShowCustomCatModal(false);
      setCustomCatName('');
      setCustomCatDesc('');
    } catch (err: any) {
      setError(err.message || 'Could not create category.');
    } finally {
      setCreatingCat(false);
    }
  };

  const handleResetToHome = () => {
    setGameState(null);
    setStateSnapshots([]);
    setError(null);
    setLearningFeedbackResult(null);
    setSelectedExistingId(null);
    setNewCandName('');
    setNewCandDesc('');
    setNewCandImage('');
    setCustomTraitOverrides({});
    onRefreshStats();
  };

  const genieMood: GenieMood = !gameState
    ? 'idle'
    : gameState.status === 'WON'
    ? 'victory'
    : gameState.readyToGuess
    ? 'reveal'
    : gameState.fallbackRequired || gameState.status === 'LOST'
    ? 'learning'
    : (gameState.topPrediction?.probability || 0) >= 0.65
    ? 'confident'
    : 'thinking';

  // ============================================================================
  // 1. LANDING PAGE & MINIMAL CATEGORY SELECTION
  // ============================================================================
  if (!gameState) {
    return (
      <div className="max-w-4xl w-full mx-auto px-4 sm:px-6 pt-12 pb-20">
        {error && (
          <div className="mb-6 rounded-xl bg-[#DC5555]/10 border border-[#DC5555]/30 px-4 py-3 text-xs text-[#DC5555] flex items-center justify-between">
            <div className="flex items-center gap-2">
              <AlertCircle className="w-4 h-4 shrink-0" />
              <span>{error}</span>
            </div>
            <button onClick={() => setError(null)} className="font-medium underline">
              Dismiss
            </button>
          </div>
        )}

        {/* Centered Minimal Hero */}
        <div className="text-center max-w-xl mx-auto space-y-5">
          <div className="flex justify-center">
            <AstralGenie mood="idle" size="md" />
          </div>

          <h1 className="text-2xl sm:text-4xl font-semibold tracking-tight text-[#17171D] dark:text-[#F3F4F6]">
            Think of something. I&apos;ll figure it out.
          </h1>

          <p className="text-sm sm:text-base text-[#858595] dark:text-[#9496A4] leading-relaxed">
            Pick a domain below or play with everything. Answer a few high-information questions and
            watch the Bayesian engine narrow down your thought.
          </p>

          <div className="pt-2 flex flex-col sm:flex-row items-center justify-center gap-3">
            <button
              onClick={() => handleStartGame(selectedCategorySlug)}
              disabled={loading}
              className="w-full sm:w-auto inline-flex items-center justify-center gap-2 rounded-xl bg-[#7257E8] hover:bg-[#6045D5] active:scale-[0.99] px-7 py-3 text-sm font-medium text-white shadow-sm transition-all disabled:opacity-50"
            >
              <span>{loading ? 'Starting Session...' : 'Start Playing'}</span>
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Clean Category Selection Grid */}
        <div className="mt-12">
          <div className="flex items-center justify-between mb-3">
            <span className="text-xs font-medium uppercase tracking-wider text-[#858595] dark:text-[#9496A4]">
              Categories
            </span>
            <button
              onClick={() => setShowCustomCatModal(true)}
              className="inline-flex items-center gap-1 text-xs font-medium text-[#7257E8] hover:text-[#6045D5] transition-colors"
            >
              <Plus className="w-3.5 h-3.5" />
              <span>New Category</span>
            </button>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-2.5">
            {/* Everything card */}
            <button
              onClick={() => setSelectedCategorySlug('all')}
              onDoubleClick={() => handleStartGame('all')}
              className={`text-left rounded-xl p-3.5 border transition-all ${
                selectedCategorySlug === 'all'
                  ? 'bg-white dark:bg-[#16171D] border-[#7257E8] ring-1 ring-[#7257E8]/30'
                  : 'bg-white dark:bg-[#16171D] border-[#ECECF1] dark:border-[#262833] hover:border-[#858595]/40'
              }`}
            >
              <div className="flex items-center justify-between mb-2">
                <Globe
                  className={`w-4 h-4 ${
                    selectedCategorySlug === 'all'
                      ? 'text-[#7257E8]'
                      : 'text-[#858595] dark:text-[#9496A4]'
                  }`}
                />
                <span className="text-[11px] text-[#858595] dark:text-[#9496A4]">
                  {stats ? stats.totalVerifiedCandidates : 108}
                </span>
              </div>
              <div className="text-xs font-semibold text-[#17171D] dark:text-[#F3F4F6] truncate">
                Everything
              </div>
              <div className="text-[11px] text-[#858595] dark:text-[#9496A4] truncate mt-0.5">
                All domains combined
              </div>
            </button>

            {categories.map((cat) => {
              const IconComponent = ICON_MAP[cat.iconName] || Sparkles;
              const isSelected = selectedCategorySlug === cat.slug;
              return (
                <button
                  key={cat.id}
                  onClick={() => setSelectedCategorySlug(cat.slug)}
                  onDoubleClick={() => handleStartGame(cat.slug)}
                  className={`text-left rounded-xl p-3.5 border transition-all ${
                    isSelected
                      ? 'bg-white dark:bg-[#16171D] border-[#7257E8] ring-1 ring-[#7257E8]/30'
                      : 'bg-white dark:bg-[#16171D] border-[#ECECF1] dark:border-[#262833] hover:border-[#858595]/40'
                  }`}
                >
                  <div className="flex items-center justify-between mb-2">
                    <IconComponent
                      className={`w-4 h-4 ${
                        isSelected ? 'text-[#7257E8]' : 'text-[#858595] dark:text-[#9496A4]'
                      }`}
                    />
                    <span className="text-[11px] text-[#858595] dark:text-[#9496A4]">
                      {cat.candidateCount}
                    </span>
                  </div>
                  <div className="text-xs font-semibold text-[#17171D] dark:text-[#F3F4F6] truncate">
                    {cat.name}
                  </div>
                  <div className="text-[11px] text-[#858595] dark:text-[#9496A4] truncate mt-0.5">
                    {cat.description}
                  </div>
                </button>
              );
            })}
          </div>
        </div>

        {/* Small Statistics Section */}
        <div className="mt-10 pt-8 border-t border-[#ECECF1] dark:border-[#262833] grid grid-cols-2 sm:grid-cols-4 gap-4">
          <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
            <div className="text-xs text-[#858595] dark:text-[#9496A4]">Games Played</div>
            <div className="mt-1 text-lg font-semibold text-[#17171D] dark:text-[#F3F4F6]">
              {stats ? stats.totalGamesPlayed.toLocaleString() : '0'}
            </div>
          </div>

          <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
            <div className="text-xs text-[#858595] dark:text-[#9496A4]">Prediction Accuracy</div>
            <div className="mt-1 text-lg font-semibold text-[#17171D] dark:text-[#F3F4F6]">
              {stats && stats.totalGamesPlayed > 0 ? `${stats.accuracyRate}%` : 'Ready'}
            </div>
          </div>

          <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
            <div className="text-xs text-[#858595] dark:text-[#9496A4]">Verified Entities</div>
            <div className="mt-1 text-lg font-semibold text-[#17171D] dark:text-[#F3F4F6]">
              {stats ? stats.totalVerifiedCandidates.toLocaleString() : '108'}
            </div>
          </div>

          <div className="rounded-xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-4">
            <div className="text-xs text-[#858595] dark:text-[#9496A4]">Active Traits</div>
            <div className="mt-1 text-lg font-semibold text-[#17171D] dark:text-[#F3F4F6]">
              {stats ? stats.totalAttributes : '60'}
            </div>
          </div>
        </div>

        {/* Custom Category Modal */}
        {showCustomCatModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-[2px] p-4">
            <div className="w-full max-w-md rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-6 shadow-xl">
              <h3 className="text-base font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                New Category
              </h3>
              <p className="text-xs text-[#858595] dark:text-[#9496A4] mt-1">
                Create a custom domain for specialized characters or objects.
              </p>
              <form onSubmit={handleCreateCustomCategory} className="mt-4 space-y-3.5">
                <div>
                  <label className="block text-xs font-medium text-[#17171D] dark:text-[#F3F4F6] mb-1">
                    Name
                  </label>
                  <input
                    type="text"
                    required
                    minLength={2}
                    maxLength={100}
                    value={customCatName}
                    onChange={(e) => setCustomCatName(e.target.value)}
                    placeholder="e.g., Board Games"
                    className="w-full rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs text-[#17171D] dark:text-[#F3F4F6] focus:border-[#7257E8] focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-[#17171D] dark:text-[#F3F4F6] mb-1">
                    Description
                  </label>
                  <textarea
                    required
                    minLength={5}
                    maxLength={500}
                    rows={3}
                    value={customCatDesc}
                    onChange={(e) => setCustomCatDesc(e.target.value)}
                    placeholder="Describe this category..."
                    className="w-full rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs text-[#17171D] dark:text-[#F3F4F6] focus:border-[#7257E8] focus:outline-none"
                  />
                </div>
                <div className="flex justify-end gap-2 pt-2">
                  <button
                    type="button"
                    onClick={() => setShowCustomCatModal(false)}
                    className="rounded-lg px-3.5 py-2 text-xs font-medium text-[#858595] hover:text-[#17171D] dark:hover:text-white"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    disabled={creatingCat}
                    className="rounded-lg bg-[#7257E8] hover:bg-[#6045D5] px-4 py-2 text-xs font-medium text-white disabled:opacity-50"
                  >
                    {creatingCat ? 'Creating...' : 'Create'}
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}
      </div>
    );
  }

  // ============================================================================
  // 2. VICTORY SCREEN (AFTER USER CONFIRMS GUESS)
  // ============================================================================
  if (gameState.status === 'WON' && gameState.topPrediction) {
    const winner = gameState.topPrediction;
    return (
      <div className="flex-1 flex items-center justify-center px-4 py-12">
        <motion.div
          initial={{ opacity: 0, y: 8 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.2 }}
          className="w-full max-w-md rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-8 text-center shadow-sm"
        >
          <div className="mx-auto w-9 h-9 rounded-full bg-[#16A36A]/10 text-[#16A36A] flex items-center justify-center mb-4">
            <Check className="w-5 h-5" />
          </div>

          <div className="text-xs font-medium text-[#16A36A] mb-1">
            Identified in {gameState.questionCount} questions
          </div>

          <h2 className="text-2xl font-semibold text-[#17171D] dark:text-[#F3F4F6]">
            {winner.name}
          </h2>
          <p className="text-xs text-[#858595] dark:text-[#9496A4] mt-0.5">{winner.categoryName}</p>

          <div className="my-6 flex justify-center">
            <CandidateAvatar
              name={winner.name}
              imageUrl={winner.imageUrl}
              className="w-28 h-28"
            />
          </div>

          <p className="text-xs sm:text-sm text-[#858595] dark:text-[#9496A4] leading-relaxed">
            {winner.description}
          </p>

          <div className="mt-7">
            <button
              onClick={handleResetToHome}
              className="w-full inline-flex items-center justify-center gap-2 rounded-xl bg-[#7257E8] hover:bg-[#6045D5] py-2.5 text-xs font-medium text-white transition-colors"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              <span>Play Again</span>
            </button>
          </div>
        </motion.div>
      </div>
    );
  }

  // ============================================================================
  // 3. GUESS SCREEN (SMOOTH REVEAL)
  // ============================================================================
  if (gameState.readyToGuess && gameState.topPrediction && !gameState.fallbackRequired) {
    const guess = gameState.topPrediction;
    const confidencePct = Math.round(guess.probability * 1000) / 10;

    return (
      <div className="flex-1 flex items-center justify-center px-4 py-12">
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.22 }}
          className="w-full max-w-lg rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-6 sm:p-8 shadow-sm"
        >
          <div className="flex items-center justify-between pb-4 border-b border-[#ECECF1] dark:border-[#262833]">
            <div className="flex items-center gap-2.5">
              <AstralGenie mood="reveal" size="sm" />
              <div>
                <div className="text-[11px] font-medium text-[#858595] dark:text-[#9496A4]">
                  Prediction Ready • Question {gameState.questionCount}
                </div>
                <div className="text-xs font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                  Top Match Identified
                </div>
              </div>
            </div>

            <span className="inline-flex items-center rounded-full bg-[#16A36A]/10 px-2.5 py-1 text-xs font-medium text-[#16A36A]">
              {confidencePct}% confidence
            </span>
          </div>

          <div className="my-6 flex flex-col sm:flex-row items-center gap-5">
            <CandidateAvatar
              name={guess.name}
              imageUrl={guess.imageUrl}
              className="w-28 h-28 shrink-0"
            />
            <div className="text-center sm:text-left space-y-1.5">
              <span className="inline-block text-[11px] font-medium text-[#7257E8] bg-[#7257E8]/10 px-2.5 py-0.5 rounded-md">
                {guess.categoryName}
              </span>
              <h3 className="text-xl sm:text-2xl font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                {guess.name}
              </h3>
              <p className="text-xs sm:text-sm text-[#858595] dark:text-[#9496A4] leading-relaxed">
                {guess.description}
              </p>
            </div>
          </div>

          {/* Confidence Bar */}
          <div className="mb-6">
            <div className="w-full h-1.5 rounded-full bg-[#ECECF1] dark:bg-[#262833] overflow-hidden">
              <div
                className="h-full bg-[#16A36A] transition-all duration-300"
                style={{ width: `${Math.min(100, Math.max(5, confidencePct))}%` }}
              />
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
            <button
              onClick={handleConfirmGuess}
              disabled={loading}
              className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#7257E8] hover:bg-[#6045D5] py-3 px-4 text-xs font-medium text-white transition-colors disabled:opacity-50"
            >
              <Check className="w-4 h-4" />
              <span>Yes, that&apos;s correct</span>
            </button>

            <button
              onClick={handleRejectGuess}
              disabled={loading}
              className="inline-flex items-center justify-center gap-2 rounded-xl bg-white dark:bg-[#1E2028] hover:bg-[#FAFAFC] dark:hover:bg-[#262833] border border-[#ECECF1] dark:border-[#262833] py-3 px-4 text-xs font-medium text-[#17171D] dark:text-[#F3F4F6] transition-colors disabled:opacity-50"
            >
              <X className="w-4 h-4 text-[#DC5555]" />
              <span>No, try again</span>
            </button>
          </div>
        </motion.div>
      </div>
    );
  }

  // ============================================================================
  // 4. ADAPTIVE LEARNING & ONLINE DISCOVERY SCREEN
  // ============================================================================
  if (gameState.fallbackRequired || gameState.status === 'LOST') {
    return (
      <div className="flex-1 flex items-center justify-center px-4 py-10">
        <div className="w-full max-w-2xl rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-6 sm:p-8 shadow-sm">
          <div className="flex items-center gap-3 pb-5 border-b border-[#ECECF1] dark:border-[#262833]">
            <AstralGenie mood="learning" size="sm" />
            <div>
              <h2 className="text-lg font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                What were you thinking of?
              </h2>
              <p className="text-xs text-[#858595] dark:text-[#9496A4]">
                Discover it from online knowledge bases or submit it for moderation.
              </p>
            </div>
          </div>

          {error && (
            <div className="mt-4 rounded-lg bg-[#DC5555]/10 border border-[#DC5555]/30 px-3.5 py-2.5 text-xs text-[#DC5555]">
              {error}
            </div>
          )}

          {learningFeedbackResult ? (
            <div className="py-8 text-center space-y-4">
              <div className="mx-auto w-10 h-10 rounded-full bg-[#16A36A]/10 text-[#16A36A] flex items-center justify-center">
                <Check className="w-5 h-5" />
              </div>
              <h3 className="text-base font-semibold text-[#17171D] dark:text-[#F3F4F6]">
                Knowledge Base Updated
              </h3>
              <p className="text-xs text-[#858595] dark:text-[#9496A4] max-w-md mx-auto">
                {learningFeedbackResult}
              </p>
              <button
                onClick={handleResetToHome}
                className="inline-flex items-center gap-2 rounded-xl bg-[#7257E8] hover:bg-[#6045D5] px-5 py-2.5 text-xs font-medium text-white"
              >
                <RotateCcw className="w-3.5 h-3.5" />
                <span>Play Again</span>
              </button>
            </div>
          ) : (
            <div className="mt-5 space-y-5">
              <div className="inline-flex rounded-lg bg-[#FAFAFC] dark:bg-[#0F1014] p-1 border border-[#ECECF1] dark:border-[#262833]">
                {[
                  { id: 'online', label: 'Online Discovery' },
                  { id: 'search', label: 'Existing Entity' },
                  { id: 'create', label: 'New Submission' },
                ].map((tab) => (
                  <button
                    key={tab.id}
                    type="button"
                    onClick={() => setLearningMode(tab.id as 'online' | 'search' | 'create')}
                    className={`px-3 py-1.5 rounded-md text-xs font-medium transition-colors ${
                      learningMode === tab.id
                        ? 'bg-white dark:bg-[#1E2028] text-[#17171D] dark:text-[#F3F4F6] shadow-sm'
                        : 'text-[#858595] dark:text-[#9496A4]'
                    }`}
                  >
                    {tab.label}
                  </button>
                ))}
              </div>

              {learningMode === 'online' ? (
                <div className="space-y-3">
                  <p className="text-xs text-[#858595] dark:text-[#9496A4]">
                    Search Wikidata, Wikipedia, GBIF, TVMaze, and Open Library to automatically
                    verify and import the entity into the game.
                  </p>
                  <div className="flex flex-col sm:flex-row gap-2.5">
                    <input
                      type="text"
                      value={onlineDiscoverQuery}
                      onChange={(e) => setOnlineDiscoverQuery(e.target.value)}
                      placeholder="Enter name (e.g., Virat Kohli, Mohanlal, Taj Mahal)..."
                      className="flex-1 rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3.5 py-2.5 text-xs text-[#17171D] dark:text-[#F3F4F6] focus:border-[#7257E8] focus:outline-none"
                    />
                    <button
                      type="button"
                      disabled={onlineDiscovering || !onlineDiscoverQuery.trim()}
                      onClick={async () => {
                        setOnlineDiscovering(true);
                        setError(null);
                        try {
                          const res = await api.discoverOnlineAndIngest({
                            query: onlineDiscoverQuery.trim(),
                            categorySlug:
                              gameState.categorySlug !== 'all' ? gameState.categorySlug : undefined,
                            limit: 3,
                            sessionId: gameState.sessionId,
                          });
                          setLearningFeedbackResult(res.message);
                          onRefreshStats();
                        } catch (err: any) {
                          setError(err.message || 'Online discovery failed.');
                        } finally {
                          setOnlineDiscovering(false);
                        }
                      }}
                      className="rounded-xl bg-[#7257E8] hover:bg-[#6045D5] px-5 py-2.5 text-xs font-medium text-white disabled:opacity-50"
                    >
                      {onlineDiscovering ? 'Searching...' : 'Discover & Import'}
                    </button>
                  </div>
                </div>
              ) : (
                <form onSubmit={handleSubmitLearning} className="space-y-4">
                  {learningMode === 'search' ? (
                    <div className="space-y-3">
                      <div className="relative">
                        <Search className="w-3.5 h-3.5 text-[#858595] absolute left-3 top-3" />
                        <input
                          type="text"
                          value={searchQuery}
                          onChange={(e) => handleCandidateSearch(e.target.value)}
                          placeholder="Search existing entities..."
                          className="w-full rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] pl-9 pr-3 py-2 text-xs text-[#17171D] dark:text-[#F3F4F6] focus:border-[#7257E8] focus:outline-none"
                        />
                      </div>

                      <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 max-h-52 overflow-y-auto">
                        {searching ? (
                          <div className="text-xs text-[#858595] py-3">Searching...</div>
                        ) : (
                          searchResults.map((cand) => (
                            <button
                              type="button"
                              key={cand.id}
                              onClick={() => setSelectedExistingId(cand.id)}
                              className={`flex items-center gap-2.5 rounded-xl p-2.5 border text-left transition-colors ${
                                selectedExistingId === cand.id
                                  ? 'border-[#7257E8] bg-[#7257E8]/[0.05]'
                                  : 'border-[#ECECF1] dark:border-[#262833]'
                              }`}
                            >
                              <CandidateAvatar
                                name={cand.name}
                                imageUrl={cand.imageUrl}
                                className="w-8 h-8 shrink-0"
                              />
                              <div className="min-w-0">
                                <div className="text-xs font-medium text-[#17171D] dark:text-[#F3F4F6] truncate">
                                  {cand.name}
                                </div>
                                <div className="text-[10px] text-[#858595] truncate">
                                  {cand.categoryName}
                                </div>
                              </div>
                            </button>
                          ))
                        )}
                      </div>
                    </div>
                  ) : (
                    <div className="space-y-3">
                      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                        <input
                          type="text"
                          required
                          value={newCandName}
                          onChange={(e) => setNewCandName(e.target.value)}
                          placeholder="Entity name *"
                          className="rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                        />
                        <select
                          value={newCandCategoryId}
                          onChange={(e) => setNewCandCategoryId(Number(e.target.value))}
                          className="rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                        >
                          {categories.map((c) => (
                            <option key={c.id} value={c.id}>
                              {c.name}
                            </option>
                          ))}
                        </select>
                      </div>
                      <textarea
                        required
                        minLength={10}
                        rows={2}
                        value={newCandDesc}
                        onChange={(e) => setNewCandDesc(e.target.value)}
                        placeholder="Short description (min 10 chars) *"
                        className="w-full rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                      />
                      <input
                        type="url"
                        value={newCandImage}
                        onChange={(e) => setNewCandImage(e.target.value)}
                        placeholder="Optional image URL (https://...)"
                        className="w-full rounded-xl bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833] px-3 py-2 text-xs"
                      />
                    </div>
                  )}

                  <div className="flex justify-end gap-2 pt-2">
                    <button
                      type="submit"
                      disabled={loading}
                      className="rounded-xl bg-[#7257E8] hover:bg-[#6045D5] px-5 py-2 text-xs font-medium text-white"
                    >
                      Submit
                    </button>
                  </div>
                </form>
              )}

              <div className="pt-3 border-t border-[#ECECF1] dark:border-[#262833] flex justify-between">
                <button
                  type="button"
                  onClick={handleResetToHome}
                  className="text-xs text-[#858595] hover:text-[#17171D] dark:hover:text-white"
                >
                  Return to Home
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    );
  }

  // ============================================================================
  // 5. CENTERED MINIMALIST GAMEPLAY SCREEN
  // ============================================================================
  const currentQuestion = gameState.nextQuestion;
  const progressPct = Math.min(
    100,
    Math.round((gameState.questionCount / gameState.maxQuestions) * 100)
  );

  return (
    <div className="flex-1 flex flex-col justify-center max-w-xl w-full mx-auto px-4 py-8">
      {/* Top Controls: Back, Domain Pill, Restart */}
      <div className="flex items-center justify-between mb-6">
        <button
          onClick={handleBackStep}
          className="inline-flex items-center gap-1.5 text-xs font-medium text-[#858595] dark:text-[#9496A4] hover:text-[#17171D] dark:hover:text-[#F3F4F6] transition-colors"
        >
          <ArrowLeft className="w-3.5 h-3.5" />
          <span>Back</span>
        </button>

        <div className="flex items-center gap-2">
          <AstralGenie mood={genieMood} size="sm" />
          <span className="text-xs font-medium text-[#858595] dark:text-[#9496A4]">
            {gameState.categoryName}
          </span>
        </div>

        <button
          onClick={handleResetToHome}
          className="inline-flex items-center gap-1.5 text-xs font-medium text-[#858595] dark:text-[#9496A4] hover:text-[#17171D] dark:hover:text-[#F3F4F6] transition-colors"
        >
          <RotateCcw className="w-3.5 h-3.5" />
          <span>Restart</span>
        </button>
      </div>

      {error && (
        <div className="mb-4 rounded-xl bg-[#DC5555]/10 border border-[#DC5555]/30 px-4 py-2.5 text-xs text-[#DC5555]">
          {error}
        </div>
      )}

      {/* Main Question Card */}
      <div className="rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-6 sm:p-8 shadow-sm">
        {/* Progress Header */}
        <div className="flex items-center justify-between text-xs text-[#858595] dark:text-[#9496A4] mb-2.5">
          <span className="font-medium text-[#17171D] dark:text-[#F3F4F6]">
            Question {currentQuestion ? currentQuestion.stepNumber : gameState.questionCount} of{' '}
            {gameState.maxQuestions}
          </span>
          <span>{gameState.remainingCandidatesCount} viable candidates</span>
        </div>

        {/* Clean Progress Track */}
        <div className="w-full h-1.5 rounded-full bg-[#ECECF1] dark:bg-[#262833] overflow-hidden mb-7">
          <motion.div
            className="h-full bg-[#7257E8]"
            initial={{ width: 0 }}
            animate={{ width: `${Math.max(5, progressPct)}%` }}
            transition={{ duration: 0.25 }}
          />
        </div>

        {/* Centered Question Typography */}
        <div className="min-h-[84px] flex items-center justify-center text-center my-2">
          {currentQuestion ? (
            <AnimatePresence mode="wait">
              <motion.h2
                key={currentQuestion.questionId}
                initial={{ opacity: 0, y: 6 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -6 }}
                transition={{ duration: 0.16 }}
                className="text-lg sm:text-2xl font-semibold text-[#17171D] dark:text-[#F3F4F6] leading-snug"
              >
                {currentQuestion.questionText}
              </motion.h2>
            </AnimatePresence>
          ) : (
            <div className="text-sm text-[#858595]">Calculating optimal question...</div>
          )}
        </div>

        {/* Five Clean, Consistent Answer Buttons */}
        <div className="mt-7 space-y-2.5">
          {ANSWER_OPTIONS.map((opt) => (
            <button
              key={opt.type}
              onClick={() => handleAnswer(opt.type)}
              disabled={loading || !currentQuestion}
              className="group w-full h-11 px-4 rounded-xl bg-white dark:bg-[#1E2028] hover:bg-[#7257E8]/[0.04] dark:hover:bg-[#7257E8]/15 border border-[#ECECF1] dark:border-[#262833] hover:border-[#7257E8] flex items-center justify-between text-xs sm:text-sm font-medium text-[#17171D] dark:text-[#F3F4F6] transition-all active:scale-[0.995] disabled:opacity-50"
            >
              <span className="group-hover:text-[#7257E8] dark:group-hover:text-[#A594F9] transition-colors">
                {opt.label}
              </span>
              <kbd className="text-[11px] font-mono text-[#858595] dark:text-[#9496A4] px-2 py-0.5 rounded bg-[#FAFAFC] dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833]">
                {opt.keyHint}
              </kbd>
            </button>
          ))}
        </div>

        {/* Minimal Telemetry Footer */}
        {gameState.topPrediction && (
          <div className="mt-6 pt-4 border-t border-[#ECECF1] dark:border-[#262833] flex items-center justify-between text-[11px] text-[#858595] dark:text-[#9496A4]">
            <span>
              Top confidence: {(gameState.topPrediction.probability * 100).toFixed(1)}%
            </span>
            <span>Entropy: {gameState.entropy.toFixed(2)} bits</span>
          </div>
        )}
      </div>

      {/* Live Top Contenders & Answer Trail */}
      {gameState.questionCount > 0 && gameState.topContenders.length > 0 && (
        <div className="mt-4 rounded-2xl bg-white dark:bg-[#16171D] border border-[#ECECF1] dark:border-[#262833] p-5 shadow-sm space-y-4">
          <div className="flex items-center justify-between text-xs">
            <span className="font-semibold text-[#17171D] dark:text-[#F3F4F6]">
              Live Bayesian Contenders
            </span>
            <span className="text-[11px] text-[#858595]">
              {gameState.remainingCandidatesCount} viable in pool
            </span>
          </div>

          <div className="space-y-2.5">
            {gameState.topContenders.slice(0, 3).map((cand, idx) => {
              const pct = Math.round(cand.probability * 1000) / 10;
              const conceal = gameState.questionCount < 2 && pct < 15;
              return (
                <div key={cand.id} className="space-y-1">
                  <div className="flex items-center justify-between text-xs">
                    <span className="font-medium text-[#17171D] dark:text-[#F3F4F6] truncate">
                      {idx + 1}. {conceal ? 'Analyzing candidate...' : cand.name}
                      {!conceal && (
                        <span className="ml-1.5 text-[11px] font-normal text-[#858595]">
                          ({cand.categoryName})
                        </span>
                      )}
                    </span>
                    <span className="font-mono text-xs font-medium text-[#7257E8]">{pct}%</span>
                  </div>
                  <div className="w-full h-1.5 rounded-full bg-[#ECECF1] dark:bg-[#262833] overflow-hidden">
                    <div
                      className="h-full bg-[#7257E8] transition-all duration-300"
                      style={{ width: `${Math.min(100, Math.max(3, pct))}%` }}
                    />
                  </div>
                </div>
              );
            })}
          </div>

          {gameState.answerHistory.length > 0 && (
            <div className="pt-3 border-t border-[#ECECF1] dark:border-[#262833]">
              <div className="text-[11px] font-medium text-[#858595] mb-2">Recent Answers</div>
              <div className="space-y-1.5 max-h-28 overflow-y-auto pr-1">
                {[...gameState.answerHistory].reverse().slice(0, 4).map((ans) => (
                  <div
                    key={ans.stepNumber}
                    className="flex items-center justify-between text-[11px] text-[#858595] gap-2"
                  >
                    <span className="truncate">
                      {ans.stepNumber}. {ans.questionText}
                    </span>
                    <span className="shrink-0 font-medium text-[#17171D] dark:text-[#F3F4F6] px-2 py-0.5 rounded bg-[#FAFAFC] dark:bg-[#0F1014] border border-[#ECECF1] dark:border-[#262833]">
                      {ans.answerType.replace('_', ' ')}
                    </span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
};
