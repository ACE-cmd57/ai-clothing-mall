import { getToken } from '@/utils/auth'

// const BASE_URL = 'http://localhost:8081'
const BASE_URL = 'http://localhost:8080'

// 获取请求头（包含token）
function getHeaders() {
    const headers = {
        'Content-Type': 'application/json'
    }
    const token = getToken()
    if (token) {
        headers['Authorization'] = 'Bearer ' + token
    }
    return headers
}

export const chatAPI = {
    async sendMessage(data) {
        const headers = getHeaders()
        // 移除Content-Type，因为GET请求不需要
        delete headers['Content-Type']
        
        const response = await fetch(`${BASE_URL}/ai/chat?message=` + encodeURIComponent(data), {
            method: 'get',
            headers: headers
        })
        if(!response.ok){
            if (response.status === 401) {
                const error = new Error('认证失败，请重新登录')
                error.status = 401
                throw error
            }
            throw new Error(`Error while sending message: ${response.status}`)
        }
        return response.body.getReader()
    },
    trycloth(cloth){
        return fetch(`${BASE_URL}/ai/trycloth`, {
            method: 'post',
            headers: getHeaders(),
            body: JSON.stringify(cloth) // 将数据转换为JSON字符串并作为请求体发送
        })
    },
    getcloth(taskId){
        const headers = getHeaders()
        // 移除Content-Type，因为GET请求不需要
        delete headers['Content-Type']
        
        return fetch(`${BASE_URL}/ai/getcloth?taskId=` + encodeURIComponent(taskId), {
            method: 'get',
            headers: headers
        })
    }
}

