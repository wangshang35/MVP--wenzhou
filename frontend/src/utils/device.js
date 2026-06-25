import { ref, onMounted, onUnmounted } from 'vue'

const MOBILE_BREAKPOINT = 768

const isMobile = ref(window.innerWidth < MOBILE_BREAKPOINT)

const updateIsMobile = () => {
  isMobile.value = window.innerWidth < MOBILE_BREAKPOINT
}

let listeners = 0

export function useDevice() {
  onMounted(() => {
    listeners++
    if (listeners === 1) {
      window.addEventListener('resize', updateIsMobile)
    }
  })

  onUnmounted(() => {
    listeners--
    if (listeners === 0) {
      window.removeEventListener('resize', updateIsMobile)
    }
  })

  return { isMobile }
}

export function getGeolocation() {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error('浏览器不支持定位功能'))
      return
    }
    navigator.geolocation.getCurrentPosition(
      (position) => {
        resolve({
          lat: position.coords.latitude,
          lng: position.coords.longitude,
          accuracy: position.coords.accuracy
        })
      },
      (error) => {
        switch (error.code) {
          case error.PERMISSION_DENIED:
            reject(new Error('用户拒绝了定位请求'))
            break
          case error.POSITION_UNAVAILABLE:
            reject(new Error('无法获取位置信息'))
            break
          case error.TIMEOUT:
            reject(new Error('定位请求超时'))
            break
          default:
            reject(new Error('未知定位错误'))
        }
      },
      {
        enableHighAccuracy: false,  // 降低精度要求，加快响应速度
        timeout: 3000,              // 缩短超时时间到3秒
        maximumAge: 300000          // 允许使用5分钟内的缓存位置
      }
    )
  })
}

export function openNavigation(lat, lng, name) {
  const url = `https://uri.amap.com/navigation?to=${lng},${lat},${encodeURIComponent(name)}&mode=bus&src=wenzhou_bank&coordinate=gaode&callnative=1`
  window.open(url, '_blank')
}

export { isMobile }
