import { computed, ref } from 'vue'

const accessToken = ref('')

export const isAuthenticated = computed(() => Boolean(accessToken.value))

const errorMessages = {
    400: 'Thông tin gửi lên không hợp lệ.',
    401: 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
    403: 'Bạn không có quyền thực hiện thao tác này.',
    404: 'Không tìm thấy dữ liệu.',
    409: 'Tên đăng nhập đã tồn tại.',
}

export async function api(
    path,
    { method = 'GET', body, authenticated = true } = {},
) {
    const headers = new Headers({ Accept: 'application/json' })

    if (body !== undefined) {
        headers.set('Content-Type', 'application/json')
    }

    if (authenticated) {
        if (!accessToken.value) {
            throw new Error('Vui lòng đăng nhập trước.')
        }

        headers.set('Authorization', `Bearer ${accessToken.value}`)
    }

    const response = await fetch(`/api${path}`, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
    })

    if (!response.ok) {
        if (response.status === 401 && authenticated) {
            logout()
        }

        if (response.status === 401 && !authenticated) {
            throw new Error('Tên đăng nhập hoặc mật khẩu không đúng.')
        }

        throw new Error(
            errorMessages[response.status] ?? `Yêu cầu thất bại (HTTP ${response.status}).`,
        )
    }

    return response.status === 204 ? null : response.json()
}

export function register(credentials) {
    return api('/auth/register', {
        method: 'POST',
        body: credentials,
        authenticated: false,
    })
}

export async function login(credentials) {
    const result = await api('/auth/login', {
        method: 'POST',
        body: credentials,
        authenticated: false,
    })

    accessToken.value = result.accessToken
}

export function logout() {
    accessToken.value = ''
}