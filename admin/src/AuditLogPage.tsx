import { useEffect, useState } from 'react'
import {
  Table, Text, Notification, LoadingOverlay, Paper, Badge,
} from '@mantine/core'
import { fetchAuditLogs, AuditLogResponse } from './api'

const ACTION_LABELS: Record<string, string> = {
  UPDATE_ROLE: '更新角色',
  ADD_PRODUCT: '新增商品',
  UPDATE_PRODUCT: '編輯商品',
  DELETE_PRODUCT: '刪除商品',
}

const ACTION_COLORS: Record<string, string> = {
  UPDATE_ROLE: 'blue',
  ADD_PRODUCT: 'green',
  UPDATE_PRODUCT: 'yellow',
  DELETE_PRODUCT: 'red',
}

export default function AuditLogPage() {
  const [logs, setLogs] = useState<AuditLogResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [msg, setMsg] = useState<{ text: string; ok: boolean } | null>(null)

  const load = async () => {
    setLoading(true)
    try {
      const res = await fetchAuditLogs()
      if (res.success && res.data) setLogs(res.data)
    } catch {
      setMsg({ text: '載入失敗', ok: false })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const formatValue = (val: string | null) => {
    if (!val) return '-'
    try {
      const obj = JSON.parse(val)
      return Object.entries(obj).map(([k, v]) => `${k}: ${v}`).join(', ')
    } catch {
      return val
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
              <Table.Th>時間</Table.Th>
              <Table.Th>操作者</Table.Th>
              <Table.Th>操作</Table.Th>
              <Table.Th>對象類型</Table.Th>
              <Table.Th>對象 ID</Table.Th>
              <Table.Th>變更前</Table.Th>
              <Table.Th>變更後</Table.Th>
            </Table.Tr>
          </Table.Thead>
          <Table.Tbody>
            {logs.map((log) => (
              <Table.Tr key={log.id}>
                <Table.Td style={{ whiteSpace: 'nowrap' }}>{log.createdAt.replace('T', ' ').substring(0, 19)}</Table.Td>
                <Table.Td>{log.operatorEmail}</Table.Td>
                <Table.Td>
                  <Badge color={ACTION_COLORS[log.action] || 'gray'}>
                    {ACTION_LABELS[log.action] || log.action}
                  </Badge>
                </Table.Td>
                <Table.Td>{log.targetType}</Table.Td>
                <Table.Td>{log.targetId}</Table.Td>
                <Table.Td style={{ maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis' }}>
                  {formatValue(log.oldValue)}
                </Table.Td>
                <Table.Td style={{ maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis' }}>
                  {formatValue(log.newValue)}
                </Table.Td>
              </Table.Tr>
            ))}
            {!loading && logs.length === 0 && (
              <Table.Tr>
                <Table.Td colSpan={7}><Text ta="center" c="dimmed">尚無異動紀錄</Text></Table.Td>
              </Table.Tr>
            )}
          </Table.Tbody>
        </Table>
      </Paper>
    </>
  )
}
