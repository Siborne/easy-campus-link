import { BASE_URL } from './request'
import { useAuthStore } from '@/stores/auth'

export function chooseImages(count = 3): Promise<string[]> {
  return new Promise((resolve, reject) => {
    uni.chooseImage({
      count,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (result) => resolve(result.tempFilePaths as string[]),
      fail: reject
    })
  })
}

export function uploadImage(filePath: string): Promise<string> {
  const auth = useAuthStore()
  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: `${BASE_URL}/files`,
      filePath,
      name: 'file',
      header: auth.token ? { Authorization: `Bearer ${auth.token}` } : {},
      success: (response) => {
        try {
          const body = JSON.parse(response.data)
          if (body.code === 0) {
            resolve(body.data.url)
            return
          }
          uni.showToast({ title: body.message || '上传失败', icon: 'none' })
          reject(body)
        } catch (error) {
          reject(error)
        }
      },
      fail: reject
    })
  })
}

export async function pickAndUpload(count = 3): Promise<string[]> {
  const paths = await chooseImages(count)
  const urls: string[] = []
  for (const path of paths) {
    urls.push(await uploadImage(path))
  }
  return urls
}
