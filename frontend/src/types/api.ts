export type AnswerType = 'YES' | 'PROBABLY' | 'DONT_KNOW' | 'PROBABLY_NOT' | 'NO';

export type SessionStatus = 'IN_PROGRESS' | 'GUESSED_WAITING' | 'WON' | 'LOST' | 'ABANDONED';

export type ModerationStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

export interface CategoryDto {
  id: number;
  slug: string;
  name: string;
  description: string;
  iconName: string;
  isCustom: boolean;
  displayOrder: number;
  candidateCount: number;
}

export interface QuestionDto {
  questionId: number;
  attributeId: number;
  attributeCode: string;
  attributeName: string;
  questionText: string;
  informationGain: number;
  entropy: number;
  stepNumber: number;
  maxQuestions: number;
}

export interface CandidatePredictionDto {
  id: number;
  name: string;
  slug: string;
  categoryName: string;
  categorySlug: string;
  description: string;
  imageUrl: string;
  probability: number;
  popularityScore: number;
}

export interface AnswerHistoryDto {
  stepNumber: number;
  questionId: number;
  attributeCode: string;
  questionText: string;
  answerType: AnswerType;
  answerWeight: number;
}

export interface GameStateResponse {
  sessionId: string;
  status: SessionStatus;
  categorySlug: string;
  categoryName: string;
  questionCount: number;
  maxQuestions: number;
  remainingCandidatesCount: number;
  entropy: number;
  readyToGuess: boolean;
  fallbackRequired: boolean;
  guessTier: string;
  nextQuestion: QuestionDto | null;
  topPrediction: CandidatePredictionDto | null;
  topContenders: CandidatePredictionDto[];
  answerHistory: AnswerHistoryDto[];
  expiresAt: string;
}

export interface CandidateSummaryDto {
  id: number;
  name: string;
  slug: string;
  categoryId: number;
  categoryName: string;
  categorySlug: string;
  description: string;
  imageUrl: string;
  popularityScore: number;
  timesGuessed: number;
  timesCorrect: number;
  verified: boolean;
}

export interface AttributeValueDto {
  attributeId: number;
  attributeCode: string;
  attributeName: string;
  value: number;
  confidence: number;
}

export interface CandidateDetailDto extends CandidateSummaryDto {
  attributes: AttributeValueDto[];
  createdAt: string;
}

export interface AttributeDto {
  id: number;
  code: string;
  name: string;
  categoryHint: string | null;
  weight: number;
  questionId: number | null;
  questionText: string;
}

export interface PublicStatsDto {
  totalGamesPlayed: number;
  gamesWon: number;
  gamesLost: number;
  accuracyRate: number;
  totalVerifiedCandidates: number;
  totalCategories: number;
  totalAttributes: number;
  averageQuestionsToGuess: number;
  mostGuessedCandidates: CandidateSummaryDto[];
}

export interface SubmissionDto {
  id: number;
  sessionId: string | null;
  name: string;
  categoryId: number;
  categoryName: string;
  description: string;
  imageUrl: string;
  proposedAttributes: Record<string, number>;
  status: ModerationStatus;
  adminNotes: string | null;
  createdAt: string;
  reviewedAt: string | null;
}

export interface QuestionAnalyticsDto {
  questionId: number;
  attributeId: number;
  attributeCode: string;
  attributeName: string;
  questionText: string;
  weight: number;
  timesAsked: number;
  active: boolean;
}

export interface LowConfidenceGuessDto {
  guessId: number;
  sessionId: string;
  candidateId: number;
  candidateName: string;
  categoryName: string;
  confidence: number;
  questionNumber: number;
  isCorrect: boolean | null;
  createdAt: string;
}

export interface AdminDashboardDto {
  publicStats: PublicStatsDto;
  pendingSubmissionsCount: number;
  pendingFeedbackCount: number;
  activeSessionsCount: number;
  topQuestions: QuestionAnalyticsDto[];
  lowConfidenceGuesses: LowConfidenceGuessDto[];
  recentSubmissions: SubmissionDto[];
}

export interface CsvImportResponse {
  processedRows: number;
  createdCandidates: number;
  updatedCandidates: number;
  updatedAttributes: number;
  warnings: string[];
}

// ============================================================================
// GLOBAL KNOWLEDGE ENGINE (GKE) TYPES
// ============================================================================

export interface DataSourceDto {
  id: number;
  code: string;
  name: string;
  sourceType: string;
  baseUrl: string;
  enabled: boolean;
  rateLimitRpm: number;
  dailyQuota: number;
  requestsToday: number;
  totalRequests: number;
  failedRequests: number;
  requiresApiKey: boolean;
  apiKeyConfigured: boolean;
  licensePolicy: string;
  lastSyncAt: string | null;
}

export interface KnowledgeEntitySummaryDto {
  id: number;
  canonicalSlug: string;
  primaryName: string;
  categorySlug: string;
  categoryName: string;
  subcategoryName: string | null;
  candidateId: number | null;
  shortDescription: string;
  inceptionOrBirthDate: string | null;
  nationalityOrOrigin: string | null;
  occupationOrType: string | null;
  associatedFranchise: string | null;
  primaryImageUrl: string | null;
  qualityStatus: string;
  dataQualityScore: number;
  lastVerifiedAt: string | null;
}

export interface EntityAttributeDetailDto {
  id: number;
  attributeCode: string;
  attributeName: string;
  triStateValue: string;
  numericValue: number | null;
  confidenceScore: number;
  evidenceText: string | null;
  sourceCode: string;
  extractionMethod: string;
  verificationStatus: string;
}

export interface ExternalIdDto {
  sourceCode: string;
  externalId: string;
  externalUrl: string | null;
}

export interface ProvenanceDto {
  id: number;
  fieldName: string;
  fieldValue: string;
  sourceCode: string;
  sourceUrl: string | null;
  confidence: number;
  conflicting: boolean;
  recordedAt: string;
}

export interface ImageAssetDto {
  id: number;
  originalUrl: string;
  thumbnailUrl: string | null;
  sourceCode: string;
  creatorName: string | null;
  licenseType: string;
  attributionText: string;
  usagePermissionStatus: string;
  broken: boolean;
}

export interface RelationshipDto {
  id: number;
  targetExternalId: string | null;
  targetName: string;
  relationType: string;
  sourceCode: string;
}

export interface KnowledgeEntityDossierDto {
  entity: KnowledgeEntitySummaryDto;
  aliases: string[];
  externalIdentifiers: ExternalIdDto[];
  attributes: EntityAttributeDetailDto[];
  relationships: RelationshipDto[];
  provenanceTrail: ProvenanceDto[];
  images: ImageAssetDto[];
}

export interface IngestionJobDto {
  id: number;
  jobType: string;
  sourceCode: string;
  targetCategorySlug: string | null;
  queryText: string | null;
  status: string;
  totalRecords: number;
  processedRecords: number;
  importedRecords: number;
  skippedRecords: number;
  failedRecords: number;
  cursorToken: string | null;
  startedAt: string;
  completedAt: string | null;
}

export interface JobLogDto {
  id: number;
  jobId: number;
  logLevel: string;
  entityReference: string | null;
  message: string;
  createdAt: string;
}

export interface DuplicateSuspectDto {
  id: number;
  entityAId: number;
  entityAName: string;
  entityACategory: string;
  entityBId: number;
  entityBName: string;
  entityBCategory: string;
  similarityScore: number;
  matchReason: string;
  status: string;
}

export interface VerificationQueueDto {
  id: number;
  entityId: number;
  entityName: string;
  issueType: string;
  fieldOrAttribute: string;
  detailsJson: string | null;
  status: string;
  createdAt: string;
}

export interface DataQualityReportDto {
  id: number;
  totalEntities: number;
  verifiedEntities: number;
  enrichedEntities: number;
  needsReviewEntities: number;
  duplicateSuspectsCount: number;
  conflictingAttributesCount: number;
  brokenImagesCount: number;
  incompleteAttributesCount: number;
  averageQualityScore: number;
  generatedAt: string;
}

export interface GkeAdminOverviewDto {
  totalEntities: number;
  totalCategories: number;
  totalSubcategories: number;
  totalAttributes: number;
  totalImages: number;
  verifiedRecords: number;
  enrichedRecords: number;
  pendingVerification: number;
  failedImportsCount: number;
  duplicateRecordsCount: number;
  incompleteRecordsCount: number;
  discoveryQueuePending: number;
  sourceEntityDistribution: Record<string, number>;
  dataSources: DataSourceDto[];
  recentJobs: IngestionJobDto[];
  recentLogs: JobLogDto[];
  duplicates: DuplicateSuspectDto[];
  verificationItems: VerificationQueueDto[];
  latestQualityReport: DataQualityReportDto;
}
