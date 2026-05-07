import axios from 'axios'

const API_BASE = 'http://localhost:8080/api'

const api = axios.create({ baseURL: API_BASE })

// 自動帶上 token
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export interface ApiResponse<T> {
  success: boolean
  message: string
  errorCode: string | null
  data: T | null
}

export interface UserResponse {
  roleType: string
  name: string
  email: string
  phone: string
  birthday: string
  gender: string
  address: string
  city: string
  postCode: string
  isApproveAd: boolean
}

export interface LoginResponse {
  token: string
  refreshToken: string
}

export interface AuditLogResponse {
  id: number
  operatorEmail: string
  action: string
  targetType: string
  targetId: string
  oldValue: string | null
  newValue: string | null
  createdAt: string
}

export interface TourResponse {
  id: number
  tourCode: string
  title: string
  subtitle: string | null
  country: string
  city: string | null
  region: string | null
  departureDate: string
  returnDate: string | null
  days: number
  nights: number | null
  price: number
  originalPrice: number | null
  seatsTotal: number
  seatsAvailable: number
  status: string
  coverImageUrl: string
  description: string | null
  highlights: string[] | null
  tags: string[] | null
}

export interface TourRequest {
  tourCode: string
  title: string
  subtitle?: string
  country: string
  city?: string
  region?: string
  departureDate: string
  returnDate?: string
  days: number
  nights?: number
  price: number
  originalPrice?: number
  seatsTotal: number
  seatsAvailable: number
  status: string
  coverImageUrl: string
  description?: string
  highlights?: string[]
  tags?: string[]
}

export async function login(email: string, password: string) {
  const res = await api.post<ApiResponse<LoginResponse>>('/users/adminLogin', { email, password })
  return res.data
}

export async function fetchAllUsers() {
  const res = await api.get<ApiResponse<UserResponse[]>>('/admin/users')
  return res.data
}

export async function updateRole(email: string, roleType: string) {
  const res = await api.put<ApiResponse<null>>('/admin/updateRole', { email, roleType })
  return res.data
}

export async function fetchAuditLogs() {
  const res = await api.get<ApiResponse<AuditLogResponse[]>>('/admin/auditLogs')
  return res.data
}

export async function fetchTours() {
  const res = await api.get<ApiResponse<TourResponse[]>>('/admin/tours')
  return res.data
}

export async function addTour(data: TourRequest) {
  const res = await api.post<ApiResponse<null>>('/admin/tours', data)
  return res.data
}

export async function updateTour(id: number, data: TourRequest) {
  const res = await api.put<ApiResponse<null>>(`/admin/tours/${id}`, data)
  return res.data
}

export async function deleteTour(id: number) {
  const res = await api.delete<ApiResponse<null>>(`/admin/tours/${id}`)
  return res.data
}

// ===== 行程圖片管理 =====

export interface TourImageResponse {
  id: number
  imageUrl: string
  altText?: string
  sort: number
  isCover: boolean
}

export interface TourImageRequest {
  imageUrl: string
  altText?: string
  sort: number
  isCover: boolean
}

export async function fetchTourImages(tourId: number) {
  const res = await api.get<ApiResponse<TourImageResponse[]>>(`/admin/tours/${tourId}/images`)
  return res.data
}

export async function addTourImage(tourId: number, data: TourImageRequest) {
  const res = await api.post<ApiResponse<null>>(`/admin/tours/${tourId}/images`, data)
  return res.data
}

export async function updateTourImage(id: number, data: TourImageRequest) {
  const res = await api.put<ApiResponse<null>>(`/admin/tourImages/${id}`, data)
  return res.data
}

export async function deleteTourImage(id: number) {
  const res = await api.delete<ApiResponse<null>>(`/admin/tourImages/${id}`)
  return res.data
}

// ===== 首頁區塊管理 =====

export interface AdminSectionItemResponse {
  id: number
  itemKey: string
  title: string
  subtitle?: string
  label?: string
  description?: string
  imageUrl: string
  targetType: string
  targetUrl?: string
  targetTourId?: number
  targetQuery?: Record<string, any>
  price?: number
  discountPrice?: number
  sort: number
  highRecommend: boolean
  isNew: boolean
  onlineAt: string
  offlineAt: string
  enabled: boolean
}

export interface AdminSectionResponse {
  id: number
  sectionKey: string
  sectionType: string
  title: string
  subtitle?: string
  displayLimit: number
  sort: number
  enabled: boolean
  items: AdminSectionItemResponse[]
}

export interface AdminSectionItemRequest {
  sectionId: number
  itemKey: string
  title: string
  subtitle?: string
  label?: string
  description?: string
  imageUrl: string
  targetType: string
  targetUrl?: string
  targetTourId?: number
  targetQuery?: Record<string, any>
  price?: number
  discountPrice?: number
  sort: number
  highRecommend: boolean
  isNew: boolean
  onlineAt: string
  offlineAt: string
  enabled: boolean
}

export async function fetchSections() {
  const res = await api.get<ApiResponse<AdminSectionResponse[]>>('/admin/sections')
  return res.data
}

export async function addSectionItem(data: AdminSectionItemRequest) {
  const res = await api.post<ApiResponse<null>>('/admin/sectionItems', data)
  return res.data
}

export async function updateSectionItem(id: number, data: AdminSectionItemRequest) {
  const res = await api.put<ApiResponse<null>>(`/admin/sectionItems/${id}`, data)
  return res.data
}

export async function deleteSectionItem(id: number) {
  const res = await api.delete<ApiResponse<null>>(`/admin/sectionItems/${id}`)
  return res.data
}

// ===== 訂單管理 =====

export interface AdminOrderResponse {
  id: number
  orderNo: string
  userId: number
  tourCode: string
  tourTitle: string
  quantity: number
  unitPrice: number
  totalAmount: number
  status: string
  paidAt: string | null
  cancelledAt: string | null
  cancelReason: string | null
  paymentId: string | null
  expireAt: string
  createdAt: string
  updatedAt: string
}

export async function fetchOrders(status?: string, orderNo?: string) {
  const params = new URLSearchParams()
  if (status) params.append('status', status)
  if (orderNo) params.append('orderNo', orderNo)
  const res = await api.get<ApiResponse<AdminOrderResponse[]>>(`/admin/orders?${params.toString()}`)
  return res.data
}

export async function adminRefundOrder(orderNo: string) {
  const res = await api.post<ApiResponse<AdminOrderResponse>>(`/admin/orders/${orderNo}/refund`)
  return res.data
}
