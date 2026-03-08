import axios from 'axios'

const request = axios.create({
  baseURL: '/',
  timeout: 30000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('satoken')
  if (token) {
    config.headers['satoken'] = token
  }
  return config
})

request.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response?.status === 401 || error.response?.data?.code === 40100) {
      localStorage.removeItem('satoken')
      window.location.href = '/'
    }
    return Promise.reject(error.response?.data || error)
  }
)

export interface ApiResponse<T = unknown> {
  code: number
  data: T
  message: string
}

export interface PageResult<T> {
  total: number
  list: T[]
}

export interface UserVO {
  id: number
  githubId: number
  username: string
  avatarUrl: string
  openrouterApiKey: string
  defaultModel: string
  createTime: string
}

export interface RepoVO {
  id: number
  repoFullName: string
  repoUrl: string
  description: string
  sourceLanguage: string
  targetLanguages: string[]
  ignorePaths: string[]
  aiModel: string
  lastCommitSha: string
  lastTranslateTime: string
  status: number
  createTime: string
}

export interface FileTreeItem {
  path: string
  type: 'file' | 'dir'
  size: number
}

export interface TaskVO {
  id: number
  repoId: number
  repoFullName: string
  taskType: number
  status: number
  totalFiles: number
  translatedFiles: number
  targetLanguages: string[]
  errorMessage: string | null
  startedAt: string
  finishedAt: string | null
  createTime: string
}

export interface SseProgressEvent {
  step: 'translating' | 'committing' | 'done' | 'error'
  file: string | null
  lang: string | null
  progress: number
  message: string
}

// Auth APIs
export const authApi = {
  getLoginUrl: () =>
    request.get<ApiResponse<{ redirectUrl: string }>, ApiResponse<{ redirectUrl: string }>>('/auth/github/login'),

  getMe: () =>
    request.get<ApiResponse<UserVO>, ApiResponse<UserVO>>('/auth/me'),

  updateSettings: (data: { openrouterApiKey?: string; defaultModel?: string }) =>
    request.put<ApiResponse<boolean>, ApiResponse<boolean>>('/auth/settings', data),

  logout: () =>
    request.post<ApiResponse<string>, ApiResponse<string>>('/auth/logout')
}

// Repo APIs
export const repoApi = {
  importRepo: (repoUrl: string) =>
    request.post<ApiResponse<RepoVO>, ApiResponse<RepoVO>>('/repo/import', { repoUrl }),

  getList: (current = 1, pageSize = 10) =>
    request.get<ApiResponse<PageResult<RepoVO>>, ApiResponse<PageResult<RepoVO>>>('/repo/list', {
      params: { current, pageSize }
    }),

  getDetail: (id: number) =>
    request.get<ApiResponse<RepoVO>, ApiResponse<RepoVO>>(`/repo/${id}`),

  updateConfig: (
    id: number,
    data: {
      sourceLanguage?: string
      targetLanguages?: string[]
      ignorePaths?: string[]
      aiModel?: string
    }
  ) =>
    request.put<ApiResponse<boolean>, ApiResponse<boolean>>(`/repo/${id}/config`, data),

  getFileTree: (id: number) =>
    request.get<ApiResponse<FileTreeItem[]>, ApiResponse<FileTreeItem[]>>(`/repo/${id}/file-tree`),

  deleteRepo: (id: number) =>
    request.delete<ApiResponse<boolean>, ApiResponse<boolean>>(`/repo/${id}`)
}

// Task APIs
export const taskApi = {
  startTask: (repoId: number, taskType: 0 | 1) =>
    request.post<ApiResponse<{ taskId: number }>, ApiResponse<{ taskId: number }>>('/task/start', {
      repoId,
      taskType
    }),

  getDetail: (taskId: number) =>
    request.get<ApiResponse<TaskVO>, ApiResponse<TaskVO>>(`/task/${taskId}`),

  getList: (repoId: number, current = 1, pageSize = 10) =>
    request.get<ApiResponse<PageResult<TaskVO>>, ApiResponse<PageResult<TaskVO>>>('/task/list', {
      params: { repoId, current, pageSize }
    })
}

export default request
