import { useState, useEffect } from 'react'
import { Table, Badge, Group, Select, TextInput, Button, Modal, Stack, Text } from '@mantine/core'
import { IconSearch, IconRefresh, IconCurrencyDollar } from '@tabler/icons-react'
import { fetchOrders, adminRefundOrder, AdminOrderResponse } from './api'

const STATUS_OPTIONS = [
  { value: '', label: '全部狀態' },
  { value: 'PENDING', label: '待付款' },
  { value: 'PAID', label: '已付款' },
  { value: 'CANCELLED', label: '已取消' },
  { value: 'REFUNDED', label: '已退款' },
  { value: 'EXPIRED', label: '已逾期' },
  { value: 'FAILED', label: '付款失敗' },
]

const statusColor: Record<string, string> = {
  PENDING: 'yellow',
  PAID: 'green',
  CANCELLED: 'gray',
  REFUNDED: 'blue',
  EXPIRED: 'orange',
  FAILED: 'red',
}

const statusLabel: Record<string, string> = {
  PENDING: '待付款',
  PAID: '已付款',
  CANCELLED: '已取消',
  REFUNDED: '已退款',
  EXPIRED: '已逾期',
  FAILED: '付款失敗',
}

export default function OrderManagement() {
  const [orders, setOrders] = useState<AdminOrderResponse[]>([])
  const [filterStatus, setFilterStatus] = useState('')
  const [searchOrderNo, setSearchOrderNo] = useState('')
  const [error, setError] = useState('')
  const [detailOrder, setDetailOrder] = useState<AdminOrderResponse | null>(null)
  const [refundingOrderNo, setRefundingOrderNo] = useState<string | null>(null)

  const load = async (status?: string, orderNo?: string) => {
    try {
      setError('')
      const res = await fetchOrders(status || undefined, orderNo || undefined)
      if (res.success && res.data) setOrders(res.data)
      else setError(res.message)
    } catch { setError('載入失敗') }
  }

  useEffect(() => { load() }, [])

  const handleFilter = () => {
    load(filterStatus, searchOrderNo)
  }

  const handleRefund = async (orderNo: string) => {
    try {
      const res = await adminRefundOrder(orderNo)
      if (res.success) {
        setRefundingOrderNo(null)
        setDetailOrder(null)
        load(filterStatus, searchOrderNo)
      } else {
        setError(res.message)
      }
    } catch { setError('退款失敗') }
  }

  return (
    <>
      {error && <Text c="red" mb="sm">{error}</Text>}

      <Group mb="md">
        <Select
          placeholder="篩選狀態"
          data={STATUS_OPTIONS}
          value={filterStatus}
          onChange={(v) => setFilterStatus(v || '')}
          clearable
          w={150}
        />
        <TextInput
          placeholder="搜尋訂單編號"
          value={searchOrderNo}
          onChange={(e) => setSearchOrderNo(e.currentTarget.value)}
          w={250}
        />
        <Button leftSection={<IconSearch size={16} />} onClick={handleFilter}>搜尋</Button>
        <Button variant="light" leftSection={<IconRefresh size={16} />} onClick={() => { setFilterStatus(''); setSearchOrderNo(''); load() }}>重置</Button>
      </Group>

      <Table striped highlightOnHover>
        <Table.Thead>
          <Table.Tr>
            <Table.Th>訂單編號</Table.Th>
            <Table.Th>行程</Table.Th>
            <Table.Th>數量</Table.Th>
            <Table.Th>總金額</Table.Th>
            <Table.Th>狀態</Table.Th>
            <Table.Th>建立時間</Table.Th>
            <Table.Th>操作</Table.Th>
          </Table.Tr>
        </Table.Thead>
        <Table.Tbody>
          {orders.map((order) => (
            <Table.Tr key={order.id}>
              <Table.Td style={{ cursor: 'pointer', color: '#228be6' }} onClick={() => setDetailOrder(order)}>
                {order.orderNo}
              </Table.Td>
              <Table.Td>{order.tourTitle}</Table.Td>
              <Table.Td>{order.quantity}</Table.Td>
              <Table.Td>${order.totalAmount.toLocaleString()}</Table.Td>
              <Table.Td>
                <Badge color={statusColor[order.status] || 'gray'}>
                  {statusLabel[order.status] || order.status}
                </Badge>
              </Table.Td>
              <Table.Td>{new Date(order.createdAt).toLocaleString('zh-TW')}</Table.Td>
              <Table.Td>
                {order.status === 'PAID' && (
                  <Button size="xs" color="red" variant="light" leftSection={<IconCurrencyDollar size={14} />}
                    onClick={() => setRefundingOrderNo(order.orderNo)}>
                    退款
                  </Button>
                )}
              </Table.Td>
            </Table.Tr>
          ))}
          {orders.length === 0 && (
            <Table.Tr><Table.Td colSpan={7}><Text ta="center" c="dimmed">無訂單資料</Text></Table.Td></Table.Tr>
          )}
        </Table.Tbody>
      </Table>

      {/* 訂單詳情 Modal */}
      <Modal opened={!!detailOrder} onClose={() => setDetailOrder(null)} title="訂單詳情" size="lg">
        {detailOrder && (
          <Stack gap="xs">
            <Text><b>訂單編號：</b>{detailOrder.orderNo}</Text>
            <Text><b>用戶 ID：</b>{detailOrder.userId}</Text>
            <Text><b>行程代碼：</b>{detailOrder.tourCode}</Text>
            <Text><b>行程名稱：</b>{detailOrder.tourTitle}</Text>
            <Text><b>數量：</b>{detailOrder.quantity}</Text>
            <Text><b>單價：</b>${detailOrder.unitPrice.toLocaleString()}</Text>
            <Text><b>總金額：</b>${detailOrder.totalAmount.toLocaleString()}</Text>
            <Text><b>狀態：</b><Badge color={statusColor[detailOrder.status]}>{statusLabel[detailOrder.status]}</Badge></Text>
            <Text><b>付款時間：</b>{detailOrder.paidAt ? new Date(detailOrder.paidAt).toLocaleString('zh-TW') : '-'}</Text>
            <Text><b>付款編號：</b>{detailOrder.paymentId || '-'}</Text>
            <Text><b>取消時間：</b>{detailOrder.cancelledAt ? new Date(detailOrder.cancelledAt).toLocaleString('zh-TW') : '-'}</Text>
            <Text><b>取消原因：</b>{detailOrder.cancelReason || '-'}</Text>
            <Text><b>付款期限：</b>{new Date(detailOrder.expireAt).toLocaleString('zh-TW')}</Text>
            <Text><b>建立時間：</b>{new Date(detailOrder.createdAt).toLocaleString('zh-TW')}</Text>
            {detailOrder.status === 'PAID' && (
              <Button color="red" mt="md" onClick={() => { setRefundingOrderNo(detailOrder.orderNo) }}>
                執行退款
              </Button>
            )}
          </Stack>
        )}
      </Modal>

      {/* 退款確認 Modal */}
      <Modal opened={!!refundingOrderNo} onClose={() => setRefundingOrderNo(null)} title="確認退款">
        <Text mb="md">確定要對訂單 <b>{refundingOrderNo}</b> 執行退款嗎？此操作無法復原。</Text>
        <Group justify="flex-end">
          <Button variant="default" onClick={() => setRefundingOrderNo(null)}>取消</Button>
          <Button color="red" onClick={() => refundingOrderNo && handleRefund(refundingOrderNo)}>確認退款</Button>
        </Group>
      </Modal>
    </>
  )
}

