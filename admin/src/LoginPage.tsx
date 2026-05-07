import { useState } from 'react'
import { Container, TextInput, PasswordInput, Button, Title, Paper, Text } from '@mantine/core'
import { login } from './api'

function parseJwtPayload(token: string): Record<string, any> {
  try {
    return JSON.parse(atob(token.split('.')[1]))
  } catch {
    return {}
  }
}

interface Props {
  onSuccess: () => void
}

export default function LoginPage({ onSuccess }: Props) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleLogin = async () => {
    setError('')
    setLoading(true)
    try {
      const res = await login(email, password)
      if (res.success && res.data) {
        const payload = parseJwtPayload(res.data.token)
        if (payload.role !== 'ADMIN') {
          setError('此帳號不是管理員，無法登入後台')
          return
        }
        localStorage.setItem('token', res.data.token)
        localStorage.setItem('refreshToken', res.data.refreshToken)
        onSuccess()
      } else {
        setError(res.message)
      }
    } catch (e: any) {
      setError(e.response?.data?.message || '登入失敗')
    } finally {
      setLoading(false)
    }
  }

  return (
    <Container size={400} mt={100}>
      <Title ta="center" mb="lg">後台管理登入</Title>
      <Paper withBorder shadow="md" p={30} radius="md">
        <TextInput label="Email" value={email} onChange={(e) => setEmail(e.currentTarget.value)} mb="md" />
        <PasswordInput label="密碼" value={password} onChange={(e) => setPassword(e.currentTarget.value)} mb="md" />
        {error && <Text c="red" size="sm" mb="md">{error}</Text>}
        <Button fullWidth loading={loading} onClick={handleLogin}>登入</Button>
      </Paper>
    </Container>
  )
}



