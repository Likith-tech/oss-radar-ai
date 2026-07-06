import axios from "axios";

export const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

const http = axios.create({
  baseURL: `${API_BASE_URL}/api/v1`,
  timeout: 15_000,
});

const root = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10_000,
});

// ---- Shared envelope -------------------------------------------------

export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message: string | null;
  timestamp: string;
}

// ---- Repository -------------------------------------------------------

export interface OrganizationResponse {
  id: string;
  name: string;
  login: string;
  avatarUrl: string | null;
  url: string | null;
}

export interface SourceResponse {
  id: string;
  name: string;
  type: string;
  baseUrl: string;
  apiBaseUrl: string;
  active: boolean;
  lastSyncedAt: string | null;
}

export interface LanguageResponse {
  id: string;
  name: string;
  colorHex: string | null;
}

export interface RepositoryResponse {
  id: string;
  name: string;
  fullName: string;
  url: string;
  description: string | null;
  stars: number;
  forks: number;
  organization: OrganizationResponse | null;
  source: SourceResponse;
  primaryLanguage: LanguageResponse | null;
}

// ---- Metrics ------------------------------------------------------------

export interface MetricsSummaryResponse {
  totalRepositoriesAnalyzed: number;
  averageHealthScore: number;
  generatedAt: string;
}

export interface RepositoryMetricsResponse {
  id: string;
  popularityScore: number | null;
  communityScore: number | null;
  maintenanceScore: number | null;
  contributionScore: number | null;
  velocityScore: number | null;
  beginnerFriendlinessScore: number | null;
  healthScore: number | null;
  contributorsCount: number;
  releasesCount: number;
  latestCommitAt: string | null;
  computedAt: string;
  modelVersion: string;
  repositoryId: string;
}

// ---- Issues / recommendations -------------------------------------------

export type IssueStatus = "OPEN" | "CLOSED";
export type Difficulty = "BEGINNER" | "INTERMEDIATE" | "ADVANCED" | "EXPERT";

export interface LabelResponse {
  id: string;
  name: string;
  color: string | null;
  description: string | null;
}

export interface IssueResponse {
  id: string;
  number: number;
  title: string;
  body: string | null;
  url: string | null;
  htmlUrl: string;
  status: IssueStatus;
  difficulty: Difficulty | null;
  closedAt: string | null;
  repository: RepositoryResponse;
  labels: LabelResponse[];
}

export interface ScoreBreakdown {
  repoHealthScore: number;
  activityScore: number;
  languageMatchScore: number;
  difficultyMatchScore: number;
  beginnerFriendlinessScore: number;
  recencyScore: number;
  bountyAmountScore: number;
  finalScore: number;
}

export interface IssueRecommendationResponse {
  issue: IssueResponse;
  score: ScoreBreakdown;
}

export interface RecommendationParams {
  userId: string;
  beginnerFriendly?: boolean;
  highBountyPotential?: boolean;
  lowCompetition?: boolean;
  limit?: number;
}

// ---- Users (dummy pre-auth selection) ------------------------------------

export interface UserResponse {
  id: string;
  email: string;
  username: string;
  displayName: string;
  avatarUrl: string | null;
  active: boolean;
  createdAt: string;
}

// ---- Health ---------------------------------------------------------------

export interface ActuatorHealthResponse {
  status: string;
}

export interface GithubHealthResponse {
  status: string;
  remaining: number;
  limit: number;
  resetEpochSeconds: number;
}

// ---- Spring Data Page envelope (used by /api/v1/issues) -------------------

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

// ---- API calls --------------------------------------------------------

export async function getBackendHealth(): Promise<ActuatorHealthResponse> {
  const { data } = await root.get<ActuatorHealthResponse>("/actuator/health");
  return data;
}

export async function getGithubHealth(): Promise<GithubHealthResponse> {
  const { data } = await http.get<ApiResponse<GithubHealthResponse>>(
    "/health/github",
  );
  return data.data;
}

export async function getRepositories(): Promise<RepositoryResponse[]> {
  const { data } = await http.get<ApiResponse<RepositoryResponse[]>>(
    "/repositories",
  );
  return data.data;
}

export async function getMetricsSummary(): Promise<MetricsSummaryResponse> {
  const { data } =
    await http.get<ApiResponse<MetricsSummaryResponse>>("/metrics");
  return data.data;
}

export async function getRepositoryMetrics(
  repositoryId: string,
): Promise<RepositoryMetricsResponse | null> {
  try {
    const { data } = await http.get<ApiResponse<RepositoryMetricsResponse>>(
      `/metrics/repositories/${repositoryId}`,
    );
    return data.data;
  } catch {
    return null;
  }
}

export async function getIssueCount(): Promise<number> {
  const { data } = await http.get<ApiResponse<PageResponse<IssueResponse>>>(
    "/issues",
    { params: { size: 1 } },
  );
  return data.data.totalElements;
}

export async function getUsers(): Promise<UserResponse[]> {
  const { data } = await http.get<ApiResponse<UserResponse[]>>("/users");
  return data.data;
}

export async function getIssueRecommendations(
  params: RecommendationParams,
): Promise<IssueRecommendationResponse[]> {
  const { data } = await http.get<ApiResponse<IssueRecommendationResponse[]>>(
    "/recommendations/issues",
    {
      params: {
        userId: params.userId,
        beginnerFriendly: params.beginnerFriendly ?? false,
        highBountyPotential: params.highBountyPotential ?? false,
        lowCompetition: params.lowCompetition ?? false,
        limit: params.limit ?? 20,
      },
    },
  );
  return data.data;
}

export async function scanRepository(
  owner: string,
  repo: string,
): Promise<string> {
  const { data } = await http.post<ApiResponse<string>>(
    "/scan/repository",
    null,
    { params: { owner, repo } },
  );
  return data.data;
}
