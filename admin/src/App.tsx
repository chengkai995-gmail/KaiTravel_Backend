import { useState } from 'react'
import LoginPage from './LoginPage'
import AdminLayout from './AdminLayout'
import UserManagement from './UserManagement'
import TourManagement from './TourManagement'
import HomeSectionManagement from './HomeSectionManagement'
import AuditLogPage from './AuditLogPage'
import OrderManagement from './OrderManagement'

export default function App() {
  const [loggedIn, setLoggedIn] = useState(() => !!localStorage.getItem('token'))
  const [page, setPage] = useState('users')

  const handleLogout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    setLoggedIn(false)
  }

  if (!loggedIn) {
    return <LoginPage onSuccess={() => setLoggedIn(true)} />
  }

  return (
    <AdminLayout currentPage={page} onPageChange={setPage} onLogout={handleLogout}>
      {page === 'users' && <UserManagement />}
      {page === 'tours' && <TourManagement />}
      {page === 'orders' && <OrderManagement />}
      {page === 'homeSections' && <HomeSectionManagement />}
      {page === 'auditLogs' && <AuditLogPage />}
    </AdminLayout>
  )
}
