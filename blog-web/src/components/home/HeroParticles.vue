<template>
  <canvas ref="canvasRef" class="hero-particles" />
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'

const canvasRef = ref<HTMLCanvasElement | null>(null)

let renderer: import('three').WebGLRenderer | null = null
let scene: import('three').Scene | null = null
let camera: import('three').PerspectiveCamera | null = null
let points: import('three').Points | null = null
let rafId = 0
let disposed = false

function isMobile() {
  return window.matchMedia('(max-width: 768px)').matches
}

async function initThree() {
  if (!canvasRef.value || disposed) return

  // 移动端降级：不加载 three（减少包体与性能开销），canvas 留空由 CSS 背景兜底
  if (isMobile()) return

  const THREE = await import('three')

  // 组件可能在异步加载期间被卸载（路由切换），此处需重新判空，避免 parentElement 为 null
  if (!canvasRef.value || disposed) return

  const canvas = canvasRef.value
  const parent = canvas.parentElement
  if (!parent) return

  const width = parent.clientWidth
  const height = parent.clientHeight

  renderer = new THREE.WebGLRenderer({ canvas, alpha: true, antialias: true })
  renderer.setSize(width, height)
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))

  scene = new THREE.Scene()
  camera = new THREE.PerspectiveCamera(60, width / height, 0.1, 1000)
  camera.position.z = 8

  // 金色粒子：500 个随机点，沿 Y 轴缓慢上升
  const count = 500
  const positions = new Float32Array(count * 3)
  const speeds: number[] = []
  for (let i = 0; i < count; i++) {
    positions[i * 3] = (Math.random() - 0.5) * 14
    positions[i * 3 + 1] = (Math.random() - 0.5) * 10
    positions[i * 3 + 2] = (Math.random() - 0.5) * 6
    speeds.push(0.004 + Math.random() * 0.01)
  }

  const geometry = new THREE.BufferGeometry()
  geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))

  const material = new THREE.PointsMaterial({
    color: 0xe3b84c,
    size: 0.05,
    transparent: true,
    opacity: 0.85,
    blending: THREE.AdditiveBlending,
    depthWrite: false,
  })

  points = new THREE.Points(geometry, material)
  scene.add(points)

  const posAttr = geometry.getAttribute('position') as import('three').BufferAttribute

  function animate() {
    if (disposed || !points || !scene || !camera || !renderer) return
    const arr = posAttr.array as Float32Array
    for (let i = 0; i < count; i++) {
      arr[i * 3 + 1] += speeds[i]
      if (arr[i * 3 + 1] > 5) arr[i * 3 + 1] = -5
    }
    posAttr.needsUpdate = true
    points.rotation.y += 0.0004
    renderer.render(scene, camera)
    rafId = requestAnimationFrame(animate)
  }

  animate()
}

function handleResize() {
  if (!renderer || !camera || !canvasRef.value) return
  const parent = canvasRef.value.parentElement
  if (!parent) return
  const width = parent.clientWidth
  const height = parent.clientHeight
  renderer.setSize(width, height)
  camera.aspect = width / height
  camera.updateProjectionMatrix()
}

onMounted(() => {
  initThree()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  disposed = true
  cancelAnimationFrame(rafId)
  window.removeEventListener('resize', handleResize)
  points?.geometry.dispose()
  ;(points?.material as import('three').Material | undefined)?.dispose()
  renderer?.dispose()
  renderer = null
  scene = null
  camera = null
  points = null
})
</script>

<style scoped>
.hero-particles {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}
</style>
