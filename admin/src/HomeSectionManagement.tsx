import { useState, useEffect } from 'react'
import { Table, Button, Group, Modal, TextInput, NumberInput, Select, Textarea, Switch, Badge, ActionIcon, Accordion, Image } from '@mantine/core'
import { IconEdit, IconTrash, IconPlus } from '@tabler/icons-react'
import { fetchSections, addSectionItem, updateSectionItem, deleteSectionItem, AdminSectionResponse, AdminSectionItemResponse, AdminSectionItemRequest } from './api'

const emptyForm: AdminSectionItemRequest = {
  sectionId: 0, itemKey: '', title: '', imageUrl: '',
  targetType: 'NONE', sort: 0, highRecommend: false, isNew: false,
  onlineAt: '2026-01-01T00:00:00+08:00', offlineAt: '2031-12-31T23:59:59+08:00', enabled: true
}

export default function HomeSectionManagement() {
  const [sections, setSections] = useState<AdminSectionResponse[]>([])
  const [opened, setOpened] = useState(false)
  const [form, setForm] = useState<AdminSectionItemRequest>(emptyForm)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [error, setError] = useState('')

  const load = async () => {
    try {
      const res = await fetchSections()
      if (res.success && res.data) setSections(res.data)
      else setError(res.message)
    } catch { setError('載入失敗') }
  }

  useEffect(() => { load() }, [])

  const openAdd = (sectionId: number) => {
    setForm({ ...emptyForm, sectionId })
    setEditingId(null)
    setOpened(true)
  }

  const openEdit = (sectionId: number, item: AdminSectionItemResponse) => {
    setForm({
      sectionId,
      itemKey: item.itemKey, title: item.title, subtitle: item.subtitle,
      label: item.label, description: item.description, imageUrl: item.imageUrl,
      targetType: item.targetType, targetUrl: item.targetUrl,
      targetTourId: item.targetTourId,
      targetQuery: item.targetQuery,
      price: item.price, discountPrice: item.discountPrice,
      sort: item.sort, highRecommend: item.highRecommend, isNew: item.isNew,
      onlineAt: item.onlineAt, offlineAt: item.offlineAt, enabled: item.enabled
    })
    setEditingId(item.id)
    setOpened(true)
  }

  const handleSave = async () => {
    try {
      const res = editingId ? await updateSectionItem(editingId, form) : await addSectionItem(form)
      if (res.success) { setOpened(false); load() }
      else setError(res.message)
    } catch { setError('儲存失敗') }
  }

  const handleDelete = async (id: number) => {
    if (!confirm('確定刪除？')) return
    try {
      const res = await deleteSectionItem(id)
      if (res.success) load()
      else setError(res.message)
    } catch { setError('刪除失敗') }
  }

  const targetTypeOptions = [
    { value: 'NONE', label: 'NONE — 純展示，不跳轉' },
    { value: 'TOUR_DETAIL', label: 'TOUR_DETAIL — 跳轉行程詳情（需填行程 ID）' },
    { value: 'TOUR_LIST', label: 'TOUR_LIST — 跳轉搜尋列表（需填搜尋條件 JSON）' },
    { value: 'WEB_URL', label: 'WEB_URL — 開啟外部網頁（需填網址）' },
  ]

  const targetTypeLabel: Record<string, string> = {
    'NONE': '不跳轉',
    'TOUR_DETAIL': '行程詳情',
    'TOUR_LIST': '搜尋列表',
    'WEB_URL': '外部網頁',
  }

  return (
    <>
      {error && <div style={{ color: 'red', marginBottom: 8 }}>{error}</div>}

      <Accordion variant="separated">
        {sections.map(s => (
          <Accordion.Item key={s.id} value={s.sectionKey}>
            <Accordion.Control>
              <Group>
                <Badge variant="light">{s.sectionType}</Badge>
                <strong>{s.title}</strong>
                {s.subtitle && <span style={{ color: '#888' }}>— {s.subtitle}</span>}
                <Badge size="sm" color="gray">排序 {s.sort}</Badge>
                <Badge size="sm" color={s.enabled ? 'green' : 'red'}>{s.enabled ? '啟用' : '停用'}</Badge>
                <Badge size="sm" color="blue">{s.items.length} 項</Badge>
              </Group>
            </Accordion.Control>
            <Accordion.Panel>
              <Group justify="flex-end" mb="sm">
                <Button size="xs" leftSection={<IconPlus size={14} />} onClick={() => openAdd(s.id)}>新增內容</Button>
              </Group>
              <Table striped highlightOnHover>
                <Table.Thead>
                  <Table.Tr>
                    <Table.Th>圖片</Table.Th>
                    <Table.Th>Key</Table.Th>
                    <Table.Th>標題</Table.Th>
                    <Table.Th>標籤</Table.Th>
                    <Table.Th>目標類型</Table.Th>
                    <Table.Th>目標</Table.Th>
                    <Table.Th>價格</Table.Th>
                    <Table.Th>排序</Table.Th>
                    <Table.Th>狀態</Table.Th>
                    <Table.Th>操作</Table.Th>
                  </Table.Tr>
                </Table.Thead>
                <Table.Tbody>
                  {s.items.map(item => (
                    <Table.Tr key={item.id}>
                      <Table.Td><Image src={item.imageUrl} w={60} h={40} radius="sm" fit="cover" /></Table.Td>
                      <Table.Td><code>{item.itemKey}</code></Table.Td>
                      <Table.Td>{item.title}</Table.Td>
                      <Table.Td>{item.label && <Badge size="sm">{item.label}</Badge>}</Table.Td>
                      <Table.Td><Badge variant="outline" size="sm">{targetTypeLabel[item.targetType] || item.targetType}</Badge></Table.Td>
                      <Table.Td style={{ maxWidth: 150, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                        {item.targetType === 'WEB_URL' ? item.targetUrl : item.targetType === 'TOUR_DETAIL' ? `Tour #${item.targetTourId}` : item.targetQuery ? JSON.stringify(item.targetQuery) : '—'}
                      </Table.Td>
                      <Table.Td>{item.price ? `$${item.price.toLocaleString()}` : '—'}{item.discountPrice ? <span style={{ color: 'red', marginLeft: 4 }}>${item.discountPrice.toLocaleString()}</span> : ''}</Table.Td>
                      <Table.Td>{item.sort}</Table.Td>
                      <Table.Td><Badge size="sm" color={item.enabled ? 'green' : 'red'}>{item.enabled ? '啟用' : '停用'}</Badge></Table.Td>
                      <Table.Td>
                        <Group gap="xs">
                          <ActionIcon variant="subtle" onClick={() => openEdit(s.id, item)}><IconEdit size={16} /></ActionIcon>
                          <ActionIcon variant="subtle" color="red" onClick={() => handleDelete(item.id)}><IconTrash size={16} /></ActionIcon>
                        </Group>
                      </Table.Td>
                    </Table.Tr>
                  ))}
                </Table.Tbody>
              </Table>
            </Accordion.Panel>
          </Accordion.Item>
        ))}
      </Accordion>

      <Modal opened={opened} onClose={() => setOpened(false)} title={editingId ? '編輯區塊內容' : '新增區塊內容'} size="lg">
        <Group grow mb="sm">
          <TextInput label="Item Key" value={form.itemKey} onChange={e => setForm({ ...form, itemKey: e.target.value })} required />
          <TextInput label="標題" value={form.title} onChange={e => setForm({ ...form, title: e.target.value })} required />
        </Group>
        <Group grow mb="sm">
          <TextInput label="副標題" value={form.subtitle || ''} onChange={e => setForm({ ...form, subtitle: e.target.value || undefined })} />
          <TextInput label="標籤" value={form.label || ''} onChange={e => setForm({ ...form, label: e.target.value || undefined })} />
        </Group>
        <Textarea label="描述" value={form.description || ''} onChange={e => setForm({ ...form, description: e.target.value || undefined })} mb="sm" autosize minRows={2} />
        <TextInput label="圖片 URL" value={form.imageUrl} onChange={e => setForm({ ...form, imageUrl: e.target.value })} mb="sm" required />
        {form.imageUrl && <Image src={form.imageUrl} h={100} fit="contain" mb="sm" />}

        <Select label="目標類型" value={form.targetType} onChange={v => setForm({ ...form, targetType: v || 'NONE' })} data={targetTypeOptions} mb="sm" />

        {form.targetType === 'WEB_URL' && (
          <TextInput label="網頁連結 URL" value={form.targetUrl || ''} onChange={e => setForm({ ...form, targetUrl: e.target.value || undefined })} mb="sm" placeholder="https://..." />
        )}
        {form.targetType === 'TOUR_DETAIL' && (
          <NumberInput label="行程 ID" value={form.targetTourId || ''} onChange={v => setForm({ ...form, targetTourId: v ? Number(v) : undefined })} mb="sm" />
        )}
        {form.targetType === 'TOUR_LIST' && (
          <TextInput label="搜尋條件 (JSON)" value={form.targetQuery ? JSON.stringify(form.targetQuery) : ''} onChange={e => {
            try { setForm({ ...form, targetQuery: e.target.value ? JSON.parse(e.target.value) : undefined }) } catch {}
          }} mb="sm" placeholder='{"country":"日本","keyword":"賞櫻"}' />
        )}

        <Group grow mb="sm">
          <NumberInput label="價格" value={form.price || ''} onChange={v => setForm({ ...form, price: v ? Number(v) : undefined })} />
          <NumberInput label="折扣價" value={form.discountPrice || ''} onChange={v => setForm({ ...form, discountPrice: v ? Number(v) : undefined })} />
        </Group>
        <Group grow mb="sm">
          <NumberInput label="排序" value={form.sort} onChange={v => setForm({ ...form, sort: Number(v) })} />
          <Switch label="推薦" checked={form.highRecommend} onChange={e => setForm({ ...form, highRecommend: e.currentTarget.checked })} mt="md" />
          <Switch label="新品" checked={form.isNew} onChange={e => setForm({ ...form, isNew: e.currentTarget.checked })} mt="md" />
          <Switch label="啟用" checked={form.enabled} onChange={e => setForm({ ...form, enabled: e.currentTarget.checked })} mt="md" />
        </Group>
        <Group grow mb="sm">
          <TextInput label="上線時間" value={form.onlineAt} onChange={e => setForm({ ...form, onlineAt: e.target.value })} />
          <TextInput label="下線時間" value={form.offlineAt} onChange={e => setForm({ ...form, offlineAt: e.target.value })} />
        </Group>
        <Group justify="flex-end" mt="md">
          <Button variant="outline" onClick={() => setOpened(false)}>取消</Button>
          <Button onClick={handleSave}>儲存</Button>
        </Group>
      </Modal>
    </>
  )
}

