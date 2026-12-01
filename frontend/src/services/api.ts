import {
  AdminDashboardDto,
  AnswerType,
  AttributeDto,
  CandidateDetailDto,
  CandidateSummaryDto,
  CategoryDto,
  CsvImportResponse,
  DataQualityReportDto,
  DataSourceDto,
  GameStateResponse,
  GkeAdminOverviewDto,
  IngestionJobDto,
  KnowledgeEntityDossierDto,
  KnowledgeEntitySummaryDto,
  ModerationStatus,
  PublicStatsDto,
  QuestionDto,
  SubmissionDto,
} from '../types/api';

const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api';

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = localStorage.getItem('oraculum_admin_token');
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string>),
  };

  if (token && path.startsWith('/admin')) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    let errorMessage = `Request failed (${response.status})`;
    try {
      const errBody = await response.json();
      if (errBody.message) {
        errorMessage = errBody.message;
      }
    } catch {
      // ignore json parse error
    }
    throw new Error(errorMessage);
  }

  return response.json();
}

export const api = {
  // Gameplay endpoints
  startGame: (categorySlug?: string, categoryId?: number) =>
    request<GameStateResponse>('/game/start', {
      method: 'POST',
      body: JSON.stringify({ categorySlug, categoryId }),
    }),

  submitAnswer: (sessionId: string, questionId: number, answerType: AnswerType) =>
    request<GameStateResponse>(`/game/${sessionId}/answer`, {
      method: 'POST',
      body: JSON.stringify({ questionId, answerType }),
    }),

  undoAnswer: (sessionId: string) =>
    request<GameStateResponse>(`/game/${sessionId}/undo`, {
      method: 'POST',
    }),

  getQuestion: (sessionId: string) =>
    request<QuestionDto>(`/game/${sessionId}/question`),

  getPrediction: (sessionId: string) =>
    request<GameStateResponse>(`/game/${sessionId}/prediction`),

  confirmGuess: (sessionId: string, candidateId?: number, rating?: number, comment?: string) =>
    request<GameStateResponse>(`/game/${sessionId}/confirm`, {
      method: 'POST',
      body: JSON.stringify({ candidateId, rating, comment }),
    }),

  rejectGuess: (sessionId: string, rejectedCandidateId?: number) =>
    request<GameStateResponse>(`/game/${sessionId}/reject`, {
      method: 'POST',
      body: JSON.stringify({ rejectedCandidateId }),
    }),

  submitLearning: (
    sessionId: string,
    payload: {
      existingCandidateId?: number;
      newCandidateName?: string;
      categoryId?: number;
      description?: string;
      imageUrl?: string;
      customAttributes?: Record<string, number>;
      comment?: string;
    }
  ) =>
    request<{ status: string; message: string; candidateName: string }>(`/game/${sessionId}/learn`, {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  // Catalog & Telemetry endpoints
  getCategories: () => request<CategoryDto[]>('/categories'),

  createCustomCategory: (payload: { name: string; description: string; iconName?: string }) =>
    request<CategoryDto>('/categories', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  searchCandidates: (q: string, categoryId?: number, limit = 15) => {
    const params = new URLSearchParams({ q, limit: String(limit) });
    if (categoryId) params.set('categoryId', String(categoryId));
    return request<CandidateSummaryDto[]>(`/candidates/search?${params.toString()}`);
  },

  submitCandidate: (payload: {
    name: string;
    categoryId: number;
    description: string;
    imageUrl?: string;
    sessionId?: string;
    attributes?: Record<string, number>;
  }) =>
    request<{ submissionId: number; name: string; status: string; message: string }>('/candidates', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  listPublicAttributes: () => request<AttributeDto[]>('/candidates/attributes'),

  getStatistics: () => request<PublicStatsDto>('/statistics'),

  // Auth endpoints
  loginAdmin: (username: string, password: string) =>
    request<{ token: string; username: string; role: string; expiresInMs: number }>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),

  // Admin endpoints
  getAdminDashboard: () => request<AdminDashboardDto>('/admin/dashboard'),

  getAdminCandidates: () => request<CandidateSummaryDto[]>('/admin/candidates'),

  getAdminCandidateDetail: (id: number) => request<CandidateDetailDto>(`/admin/candidates/${id}`),

  createAdminCandidate: (payload: {
    name: string;
    categoryId: number;
    description: string;
    imageUrl?: string;
    popularityScore?: number;
    attributes?: Record<string, number>;
  }) =>
    request<CandidateDetailDto>('/admin/candidates', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  updateAdminCandidate: (
    id: number,
    payload: {
      name: string;
      categoryId: number;
      description: string;
      imageUrl?: string;
      popularityScore?: number;
      attributes?: Record<string, number>;
    }
  ) =>
    request<CandidateDetailDto>(`/admin/candidates/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),

  deleteAdminCandidate: (id: number) =>
    request<{ message: string }>(`/admin/candidates/${id}`, {
      method: 'DELETE',
    }),

  importCandidatesCsv: (csvContent: string) =>
    request<CsvImportResponse>('/admin/candidates/import-csv', {
      method: 'POST',
      body: JSON.stringify({ csvContent }),
    }),

  getAdminAttributes: () => request<AttributeDto[]>('/admin/attributes'),

  createAdminAttribute: (payload: { code: string; name: string; questionText: string; weight: number }) =>
    request<AttributeDto>('/admin/attributes', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  updateAdminAttribute: (id: number, payload: { code: string; name: string; questionText: string; weight: number }) =>
    request<AttributeDto>(`/admin/attributes/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),

  deleteAdminAttribute: (id: number) =>
    request<{ message: string }>(`/admin/attributes/${id}`, {
      method: 'DELETE',
    }),

  getAdminSubmissions: (status?: ModerationStatus) => {
    const query = status ? `?status=${status}` : '';
    return request<SubmissionDto[]>(`/admin/submissions${query}`);
  },

  approveSubmission: (id: number, adminNotes?: string, popularityScore?: number) =>
    request<CandidateDetailDto>(`/admin/submissions/${id}/approve`, {
      method: 'POST',
      body: JSON.stringify({ adminNotes, popularityScore }),
    }),

  rejectSubmission: (id: number, adminNotes?: string) =>
    request<SubmissionDto>(`/admin/submissions/${id}/reject`, {
      method: 'POST',
      body: JSON.stringify({ adminNotes }),
    }),

  // ==========================================================================
  // GLOBAL KNOWLEDGE ENGINE (GKE) ENDPOINTS
  // ==========================================================================

  searchGkeEntities: (q = '', category = '', status = '', page = 0, size = 20) => {
    const params = new URLSearchParams({ q, page: String(page), size: String(size) });
    if (category) params.set('category', category);
    if (status) params.set('status', status);
    return request<{
      items: KnowledgeEntitySummaryDto[];
      totalElements: number;
      totalPages: number;
      page: number;
    }>(`/gke/entities/search?${params.toString()}`);
  },

  getGkeEntityDossier: (id: number) =>
    request<KnowledgeEntityDossierDto>(`/gke/entities/${id}`),

  discoverOnlineAndIngest: (payload: {
    query: string;
    categorySlug?: string;
    sourceCode?: string;
    limit?: number;
    sessionId?: string;
  }) =>
    request<{
      jobId: number;
      status: string;
      importedCount: number;
      discoveredEntities: KnowledgeEntitySummaryDto[];
      message: string;
    }>('/gke/discover/online', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  getGkeAdminOverview: () => request<GkeAdminOverviewDto>('/admin/gke/overview'),

  toggleGkeSource: (code: string) =>
    request<DataSourceDto>(`/admin/gke/sources/${code}/toggle`, {
      method: 'POST',
    }),

  startGkeGlobalDiscovery: (limitPerCategory = 2) =>
    request<{
      jobId: number;
      status: string;
      processedRecords: number;
      importedRecords: number;
      failedRecords: number;
    }>(`/admin/gke/jobs/global-discovery?limitPerCategory=${limitPerCategory}`, {
      method: 'POST',
    }),

  startGkeCategoryDiscovery: (payload: {
    categorySlug: string;
    sourceCode?: string;
    limit?: number;
  }) =>
    request<{
      jobId: number;
      status: string;
      processedRecords: number;
      importedRecords: number;
      failedRecords: number;
    }>('/admin/gke/jobs/category-discovery', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  pauseGkeJob: (jobId: number) =>
    request<IngestionJobDto>(`/admin/gke/jobs/${jobId}/pause`, {
      method: 'POST',
    }),

  resumeGkeJob: (jobId: number) =>
    request<IngestionJobDto>(`/admin/gke/jobs/${jobId}/resume`, {
      method: 'POST',
    }),

  retryGkeJob: (jobId: number) =>
    request<{ jobId: number; importedRecords: number }>(`/admin/gke/jobs/${jobId}/retry`, {
      method: 'POST',
    }),

  rebuildGkeEntityAttributes: (id: number) =>
    request<KnowledgeEntitySummaryDto>(`/admin/gke/entities/${id}/rebuild-attributes`, {
      method: 'POST',
    }),

  expandGkeRelatedEntities: (id: number) =>
    request<{
      jobId: number;
      importedRecords: number;
      entities: KnowledgeEntitySummaryDto[];
    }>(`/admin/gke/entities/${id}/expand-related`, {
      method: 'POST',
    }),

  mergeGkeDuplicate: (id: number) =>
    request<KnowledgeEntitySummaryDto>(`/admin/gke/duplicates/${id}/merge`, {
      method: 'POST',
    }),

  generateGkeQualityReport: () =>
    request<DataQualityReportDto>('/admin/gke/quality-report', {
      method: 'POST',
    }),
};
