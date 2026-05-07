import { useState, useEffect } from 'react'
import { Table, Button, Group, Modal, TextInput, NumberInput, Select, Textarea, Image, Badge, ActionIcon, Switch, Stack } from '@mantine/core'
import { IconEdit, IconTrash, IconPlus, IconPhoto } from '@tabler/icons-react'
import { fetchTours, addTour, updateTour, deleteTour, TourResponse, TourRequest, fetchTourImages, addTourImage, updateTourImage, deleteTourImage, TourImageResponse, TourImageRequest } from './api'

const emptyForm: TourRequest = {
  tourCode: '', title: '', country: '', departureDate: '', days: 1,
  price: 0, seatsTotal: 0, seatsAvailable: 0, status: 'AVAILABLE', coverImageUrl: ''
}

export default function TourManagement() {
  const [tours, setTours] = useState<TourResponse[]>([])
  const [opened, setOpened] = useState(false)
  const [form, setForm] = useState<TourRequest>(emptyForm)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [error, setError] = useState('')

  const load = async () => {
    try {
      const res = await fetchTours()
      if (res.success && res.data) setTours(res.data)
      else setError(res.message)
    } catch { setError('載入失敗') }
  }

  useEffect(() => { load() }, [])

  const openAdd = () => { setForm(emptyForm); setEditingId(null); setOpened(true) }
  const openEdit = (t: TourResponse) => {
    setForm({
      tourCode: t.tourCode, title: t.title, subtitle: t.subtitle || undefined,
      country: t.country, city: t.city || undefined, region: t.region || undefined,
      departureDate: t.departureDate, returnDate: t.returnDate || undefined,
      days: t.days, nights: t.nights || undefined,
      price: t.price, originalPrice: t.originalPrice || undefined,
      seatsTotal: t.seatsTotal, seatsAvailable: t.seatsAvailable,
      status: t.status, coverImageUrl: t.coverImageUrl,
      description: t.description || undefined, highlights: t.highlights || undefined, tags: t.tags || undefined
    })
    setEditingId(t.id); setOpened(true)
  }

  const handleSave = async () => {
    try {
      const res = editingId ? await updateTour(editingId, form) : await addTour(form)
      if (res.success) { setOpened(false); load() }
      else setError(res.message)
    } catch { setError('儲存失敗') }
  }

  const handleDelete = async (id: number) => {
    if (!confirm('確定刪除？')) return
    try {
      const res = await deleteTour(id)
      if (res.success) load()
      else setError(res.message)
    } catch { setError('刪除失敗') }
  }

  const statusColor = (s: string) => s === 'AVAILABLE' ? 'green' : s === 'SOLD_OUT' ? 'red' : 'gray'

  // ===== 圖片管理 =====
  const [imgOpened, setImgOpened] = useState(false)
  const [imgTourId, setImgTourId] = useState<number | null>(null)
  const [imgTourTitle, setImgTourTitle] = useState('')
  const [images, setImages] = useState<TourImageResponse[]>([])
  const [imgForm, setImgForm] = useState<TourImageRequest>({ imageUrl: '', sort: 0, isCover: false })
  const [editingImgId, setEditingImgId] = useState<number | null>(null)
  const [imgFormOpened, setImgFormOpened] = useState(false)

  const openImages = async (t: TourResponse) => {
    setImgTourId(t.id); setImgTourTitle(t.title); setImgOpened(true)
    try {
      const res = await fetchTourImages(t.id)
      if (res.success && res.data) setImages(res.data)
    } catch { setError('圖片載入失敗') }
  }

  const openAddImg = () => { setImgForm({ imageUrl: '', sort: images.length + 1, isCover: false }); setEditingImgId(null); setImgFormOpened(true) }
  const openEditImg = (img: TourImageResponse) => { setImgForm({ imageUrl: img.imageUrl, altText: img.altText, sort: img.sort, isCover: img.isCover }); setEditingImgId(img.id); setImgFormOpened(true) }

  const handleSaveImg = async () => {
    if (!imgTourId) return
    try {
      const res = editingImgId ? await updateTourImage(editingImgId, imgForm) : await addTourImage(imgTourId, imgForm)
      if (res.success) { setImgFormOpened(false); openImages({ id: imgTourId, title: imgTourTitle } as TourResponse) }
      else setError(res.message)
    } catch { setError('圖片儲存失敗') }
  }

  const handleDeleteImg = async (id: number) => {
    if (!confirm('確定刪除圖片？') || !imgTourId) return
    try {
      const res = await deleteTourImage(id)
      if (res.success) openImages({ id: imgTourId, title: imgTourTitle } as TourResponse)
    } catch { setError('刪除失敗') }
  }

  return (
    <>
      {error && <div style={{ color: 'red', marginBottom: 8 }}>{error}</div>}
      <Group justify="flex-end" mb="md">
        <Button leftSection={<IconPlus size={16} />} onClick={openAdd}>新增行程</Button>
      </Group>

      <Table striped highlightOnHover>
        <Table.Thead>
          <Table.Tr>
            <Table.Th>封面</Table.Th>
            <Table.Th>編號</Table.Th>
            <Table.Th>行程名稱</Table.Th>
            <Table.Th>國家/城市</Table.Th>
            <Table.Th>出發日</Table.Th>
            <Table.Th>天數</Table.Th>
            <Table.Th>價格</Table.Th>
            <Table.Th>餘位</Table.Th>
            <Table.Th>狀態</Table.Th>
            <Table.Th>操作</Table.Th>
          </Table.Tr>
        </Table.Thead>
        <Table.Tbody>
          {tours.map(t => (
            <Table.Tr key={t.id}>
              <Table.Td><Image src={t.coverImageUrl} w={60} h={40} radius="sm" fit="cover" /></Table.Td>
              <Table.Td>{t.tourCode}</Table.Td>
              <Table.Td>{t.title}</Table.Td>
              <Table.Td>{t.country}{t.city ? ` / ${t.city}` : ''}</Table.Td>
              <Table.Td>{t.departureDate}</Table.Td>
              <Table.Td>{t.days}天{t.nights ? `${t.nights}夜` : ''}</Table.Td>
              <Table.Td>${t.price.toLocaleString()}{t.originalPrice ? <s style={{ color: '#999', marginLeft: 4 }}>${t.originalPrice.toLocaleString()}</s> : ''}</Table.Td>
              <Table.Td>{t.seatsAvailable}/{t.seatsTotal}</Table.Td>
              <Table.Td><Badge color={statusColor(t.status)}>{t.status}</Badge></Table.Td>
              <Table.Td>
                <Group gap="xs">
                  <ActionIcon variant="subtle" onClick={() => openImages(t)} title="管理圖片"><IconPhoto size={16} /></ActionIcon>
                  <ActionIcon variant="subtle" onClick={() => openEdit(t)}><IconEdit size={16} /></ActionIcon>
                  <ActionIcon variant="subtle" color="red" onClick={() => handleDelete(t.id)}><IconTrash size={16} /></ActionIcon>
                </Group>
              </Table.Td>
            </Table.Tr>
          ))}
        </Table.Tbody>
      </Table>

      <Modal opened={opened} onClose={() => setOpened(false)} title={editingId ? '編輯行程' : '新增行程'} size="lg">
        <Group grow mb="sm">
          <TextInput label="行程編號" value={form.tourCode} onChange={e => setForm({ ...form, tourCode: e.target.value })} required />
          <TextInput label="行程名稱" value={form.title} onChange={e => setForm({ ...form, title: e.target.value })} required />
        </Group>
        <TextInput label="副標題" value={form.subtitle || ''} onChange={e => setForm({ ...form, subtitle: e.target.value })} mb="sm" />
        <Group grow mb="sm">
          <TextInput label="國家" value={form.country} onChange={e => setForm({ ...form, country: e.target.value })} required />
          <TextInput label="城市" value={form.city || ''} onChange={e => setForm({ ...form, city: e.target.value })} />
          <TextInput label="地區" value={form.region || ''} onChange={e => setForm({ ...form, region: e.target.value })} />
        </Group>
        <Group grow mb="sm">
          <TextInput label="出發日" type="date" value={form.departureDate} onChange={e => setForm({ ...form, departureDate: e.target.value })} required />
          <TextInput label="回程日" type="date" value={form.returnDate || ''} onChange={e => setForm({ ...form, returnDate: e.target.value })} />
        </Group>
        <Group grow mb="sm">
          <NumberInput label="天數" value={form.days} onChange={v => setForm({ ...form, days: Number(v) })} min={1} required />
          <NumberInput label="夜數" value={form.nights || ''} onChange={v => setForm({ ...form, nights: v ? Number(v) : undefined })} />
        </Group>
        <Group grow mb="sm">
          <NumberInput label="售價" value={form.price} onChange={v => setForm({ ...form, price: Number(v) })} min={0} required />
          <NumberInput label="原價" value={form.originalPrice || ''} onChange={v => setForm({ ...form, originalPrice: v ? Number(v) : undefined })} />
        </Group>
        <Group grow mb="sm">
          <NumberInput label="總座位" value={form.seatsTotal} onChange={v => setForm({ ...form, seatsTotal: Number(v) })} min={0} required />
          <NumberInput label="剩餘座位" value={form.seatsAvailable} onChange={v => setForm({ ...form, seatsAvailable: Number(v) })} min={0} required />
        </Group>
        <Select label="狀態" value={form.status} onChange={v => setForm({ ...form, status: v || 'AVAILABLE' })}
          data={[{ value: 'AVAILABLE', label: '可報名' }, { value: 'SOLD_OUT', label: '已售完' }, { value: 'CLOSED', label: '已結團' }]} mb="sm" />
        <TextInput label="封面圖片 URL" value={form.coverImageUrl} onChange={e => setForm({ ...form, coverImageUrl: e.target.value })} mb="sm" required />
        {form.coverImageUrl && <Image src={form.coverImageUrl} h={120} fit="contain" mb="sm" />}
        <Textarea label="描述" value={form.description || ''} onChange={e => setForm({ ...form, description: e.target.value })} mb="sm" autosize minRows={2} />
        <TextInput label="亮點 (逗號分隔)" value={(form.highlights || []).join(', ')} onChange={e => setForm({ ...form, highlights: e.target.value ? e.target.value.split(',').map(s => s.trim()) : undefined })} mb="sm" />
        <TextInput label="標籤 (逗號分隔)" value={(form.tags || []).join(', ')} onChange={e => setForm({ ...form, tags: e.target.value ? e.target.value.split(',').map(s => s.trim()) : undefined })} mb="sm" />
        <Group justify="flex-end" mt="md">
          <Button variant="outline" onClick={() => setOpened(false)}>取消</Button>
          <Button onClick={handleSave}>儲存</Button>
        </Group>
      </Modal>

      {/* 圖片管理 Modal */}
      <Modal opened={imgOpened} onClose={() => setImgOpened(false)} title={`圖片管理 — ${imgTourTitle}`} size="lg">
        <Group justify="flex-end" mb="sm">
          <Button size="xs" leftSection={<IconPlus size={14} />} onClick={openAddImg}>新增圖片</Button>
        </Group>
        {images.length === 0 && <div style={{ color: '#888', textAlign: 'center', padding: 20 }}>尚無圖片</div>}
        <Stack gap="sm">
          {images.map(img => (
            <Group key={img.id} align="center" style={{ border: '1px solid #eee', borderRadius: 8, padding: 8 }}>
              <Image src={img.imageUrl} w={120} h={80} radius="sm" fit="cover" />
              <div style={{ flex: 1 }}>
                <div><strong>{img.altText || '(無說明)'}</strong></div>
                <div style={{ color: '#888', fontSize: 12 }}>排序: {img.sort} {img.isCover && <Badge size="xs" color="blue" ml={4}>封面</Badge>}</div>
              </div>
              <Group gap="xs">
                <ActionIcon variant="subtle" onClick={() => openEditImg(img)}><IconEdit size={16} /></ActionIcon>
                <ActionIcon variant="subtle" color="red" onClick={() => handleDeleteImg(img.id)}><IconTrash size={16} /></ActionIcon>
              </Group>
            </Group>
          ))}
        </Stack>
      </Modal>

      {/* 新增/編輯圖片 Modal */}
      <Modal opened={imgFormOpened} onClose={() => setImgFormOpened(false)} title={editingImgId ? '編輯圖片' : '新增圖片'}>
        <TextInput label="圖片 URL" value={imgForm.imageUrl} onChange={e => setImgForm({ ...imgForm, imageUrl: e.target.value })} mb="sm" required />
        {imgForm.imageUrl && <Image src={imgForm.imageUrl} h={120} fit="contain" mb="sm" />}
        <TextInput label="圖片說明" value={imgForm.altText || ''} onChange={e => setImgForm({ ...imgForm, altText: e.target.value || undefined })} mb="sm" />
        <Group grow mb="sm">
          <NumberInput label="排序" value={imgForm.sort} onChange={v => setImgForm({ ...imgForm, sort: Number(v) })} min={0} />
          <Switch label="設為封面" checked={imgForm.isCover} onChange={e => setImgForm({ ...imgForm, isCover: e.currentTarget.checked })} mt="md" />
        </Group>
        <Group justify="flex-end" mt="md">
          <Button variant="outline" onClick={() => setImgFormOpened(false)}>取消</Button>
          <Button onClick={handleSaveImg}>儲存</Button>
        </Group>
      </Modal>
    </>
  )
}


