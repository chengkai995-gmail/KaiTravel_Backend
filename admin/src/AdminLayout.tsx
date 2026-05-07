import { ReactNode } from 'react'
import { Container, Title, Button, Group, SegmentedControl } from '@mantine/core'

interface Props {
  currentPage: string
  onPageChange: (page: string) => void
  onLogout: () => void
  children: ReactNode
}

export default function AdminLayout({ currentPage, onPageChange, onLogout, children }: Props) {
  return (
    <Container size="xl" mt={30}>
      <Group justify="space-between" mb="lg">
        <Title order={2}>後台管理</Title>
        <Button variant="outline" color="gray" onClick={onLogout}>登出</Button>
      </Group>

      <SegmentedControl
        value={currentPage}
        onChange={onPageChange}
        data={[
          { label: '會員管理', value: 'users' },
          { label: '行程管理', value: 'tours' },
          { label: '訂單管理', value: 'orders' },
          { label: '首頁管理', value: 'homeSections' },
          { label: '異動紀錄', value: 'auditLogs' },
        ]}
        mb="lg"
        fullWidth
      />

      {children}
    </Container>
  )
}
