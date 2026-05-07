import { useEffect, useState } from 'react'
import {
  Table, Select, Button, Group, Text, Notification, LoadingOverlay, Badge, Paper,
} from '@mantine/core'
import { fetchAllUsers, updateRole, UserResponse } from './api'

const ROLE_OPTIONS = ['USER', 'ADMIN']

export default function UserManagement() {
  const [users, setUsers] = useState<UserResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [editingEmail, setEditingEmail] = useState<string | null>(null)
  const [selectedRole, setSelectedRole] = useState<string | null>(null)
  const [saving, setSaving] = useState(false)
  const [msg, setMsg] = useState<{ text: string; ok: boolean } | null>(null)

  const load = async () => {
    setLoading(true)
    try {
      const res = await fetchAllUsers()
      if (res.success && res.data) setUsers(res.data)
    } catch {
      setMsg({ text: '載入失敗，請重新登入', ok: false })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const handleSave = async (email: string) => {
    if (!selectedRole) return
    setSaving(true)
    try {
      const res = await updateRole(email, selectedRole)
      if (res.success) {
        setMsg({ text: `${email} 角色已更新為 ${selectedRole}`, ok: true })
        setEditingEmail(null)
        await load()
      } else {
        setMsg({ text: res.message, ok: false })
      }
    } catch (e: any) {
      setMsg({ text: e.response?.data?.message || '更新失敗', ok: false })
    } finally {
      setSaving(false)
    }
  }

  const roleBadgeColor = (r: string) => {
    switch (r) {
      case 'ADMIN': return 'red'
      case 'USER': return 'blue'
      default: return 'gray'
    }
  }

  return (
    <>
      {msg && (
        <Notification color={msg.ok ? 'green' : 'red'} onClose={() => setMsg(null)} mb="md">
          {msg.text}
        </Notification>
      )}

      <Paper withBorder shadow="sm" radius="md" pos="relative" p="md">
        <LoadingOverlay visible={loading} />
        <Table striped highlightOnHover>
          <Table.Thead>
            <Table.Tr>
              <Table.Th>姓名</Table.Th>
              <Table.Th>Email</Table.Th>
              <Table.Th>電話</Table.Th>
              <Table.Th>性別</Table.Th>
              <Table.Th>城市</Table.Th>
              <Table.Th>角色</Table.Th>
              <Table.Th>操作</Table.Th>
            </Table.Tr>
          </Table.Thead>
          <Table.Tbody>
            {users.map((u) => (
              <Table.Tr key={u.email}>
                <Table.Td>{u.name}</Table.Td>
                <Table.Td>{u.email}</Table.Td>
                <Table.Td>{u.phone || '-'}</Table.Td>
                <Table.Td>{u.gender || '-'}</Table.Td>
                <Table.Td>{u.city || '-'}</Table.Td>
                <Table.Td>
                  {editingEmail === u.email ? (
                    <Select data={ROLE_OPTIONS} value={selectedRole} onChange={setSelectedRole} size="xs" w={120} />
                  ) : (
                    <Badge color={roleBadgeColor(u.roleType)}>{u.roleType}</Badge>
                  )}
                </Table.Td>
                <Table.Td>
                  {editingEmail === u.email ? (
                    <Group gap="xs">
                      <Button size="xs" loading={saving} onClick={() => handleSave(u.email)}>儲存</Button>
                      <Button size="xs" variant="outline" onClick={() => setEditingEmail(null)}>取消</Button>
                    </Group>
                  ) : (
                    <Button size="xs" variant="light" onClick={() => { setEditingEmail(u.email); setSelectedRole(u.roleType) }}>
                      編輯角色
                    </Button>
                  )}
                </Table.Td>
              </Table.Tr>
            ))}
            {!loading && users.length === 0 && (
              <Table.Tr>
                <Table.Td colSpan={7}><Text ta="center" c="dimmed">尚無會員資料</Text></Table.Td>
              </Table.Tr>
            )}
          </Table.Tbody>
        </Table>
      </Paper>
    </>
  )
}
