<template>
  <!-- ===== 黑金主题登录页 ===== -->
  <div class="login-page" id="scene-bg">
    <!-- 金色网格线背景（与主页同源） -->
    <div class="bg-grid"></div>
    <!-- v3 流动极光光斑（纯 CSS，四色呼应小人） -->
    <div class="bg-aurora" aria-hidden="true">
      <div class="aurora aurora-1"></div>
      <div class="aurora aurora-2"></div>
      <div class="aurora aurora-3"></div>
      <div class="aurora aurora-4"></div>
    </div>
    <!-- v3 星光闪烁（40 个随机金色星点） -->
    <div class="stars" aria-hidden="true">
      <span v-for="(s, i) in stars" :key="i" class="star"
        :style="{ left: s.left, top: s.top, width: s.size + 'px', height: s.size + 'px', animationDelay: s.delay + 's', animationDuration: s.duration + 's' }"></span>
    </div>
    <!-- 顶部金色光晕 -->
    <div class="bg-glow"></div>
    <!-- 背景遮罩 -->
    <div class="bg-mask"></div>

    <!-- 右上角控制按钮（仅保留管理员入口） -->
    <div class="controls">
      <div class="relative">
        <!-- 管理员入口（钉子对齐到右上角，不影响四小人） -->
        <router-link to="/admin/login" class="ctl-btn ctl-admin" title="管理员入口" type="button">
          <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="18" height="11" x="3" y="11" rx="2" ry="2"></rect><path d="M7 11V7a5 5 0 0 1 10 0v4"></path></svg>
        </router-link>
      </div>
    </div>

    <!-- 中央卡片 1000×600 -->
    <div class="login-card" id="login-card">
      <!-- v3 四角金色角标 -->
      <div class="corner corner-tl" aria-hidden="true"></div>
      <div class="corner corner-tr" aria-hidden="true"></div>
      <div class="corner corner-bl" aria-hidden="true"></div>
      <div class="corner corner-br" aria-hidden="true"></div>

      <!-- 左半：角色场景 -->
      <div class="scene-panel">
        <div class="scene-stage">
          <div class="stage-box" ref="stageBox">

            <!-- ===== 紫色角色（胶囊形 path） ===== -->
            <div class="char-float float-p">
            <div class="char purple" ref="charPurple" data-char="purple">
              <svg viewBox="0 0 130 340" class="char-svg">
                <path fill="#6a35ff" :d="dPurple"></path>
              </svg>
              <div class="face face-outer" ref="purpleOuter">
                <div class="face-inner" ref="purpleInner">
                  <div class="eyes space-3">
                    <div class="eye-shell purple-eye" v-for="i in 2" :key="i" :style="{ height: purpleEyeH }">
                      <div class="pupil" data-pupil></div>
                    </div>
                  </div>
                  <div class="mouth-wrap">
                    <svg v-if="showPurpleMouthSvg" width="16" height="8" viewBox="0 0 16 8"><path d="M 2 6 Q 8 0 14 6" fill="none" stroke="black" stroke-width="3" stroke-linecap="round"></path></svg>
                    <div v-else class="mouth" :style="purpleMouthStyle"></div>
                  </div>
                </div>
              </div>
            </div>
            </div>

            <!-- ===== 黑色角色（胶囊形 path） ===== -->
            <div class="char-float float-b">
              <div class="char black" ref="charBlack" data-char="black">
                <svg viewBox="0 0 80 280" class="char-svg">
                  <path fill="#222222" :d="dBlack"></path>
                </svg>
                <div class="face face-outer black-outer" ref="blackOuter">
                  <div class="face-inner black-inner" ref="blackInner">
                    <div class="eyes space-2-5 black-row">
                      <div class="eye-shell black-eye" v-for="i in 2" :key="i" :style="{ height: blackEyeH }">
                        <div class="pupil" data-pupil></div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- ===== 黄色角色（div 半圆 + 眼 + 横条嘴） ===== -->
            <div class="char-float float-y">
              <div class="char yellow" ref="charYellow" data-char="yellow" :style="yellowStyle">
                <div class="face yellow-face" ref="yellowFace">
                  <div>
                    <div class="eye-shell yellow-eye" :style="{ height: yellowEyeH }">
                      <div class="pupil" data-pupil></div>
                    </div>
                    <div class="yellow-mouth" ref="yellowMouth" :style="yellowMouthStyle"></div>
                  </div>
                </div>
              </div>
            </div>

            <!-- ===== 橙色角色（div 大圆角 + SVG 微笑嘴） ===== -->
            <div class="char-float float-o">
              <div class="char orange" ref="charOrange" data-char="orange" :style="orangeStyle">
                <div class="face orange-face" ref="orangeFace">
                  <div class="eyes space-6 orange-eyes">
                    <div class="eye-shell orange-eye" v-for="i in 2" :key="i" :style="{ height: orangeEyeH }">
                      <div class="pupil-full" data-pupil></div>
                    </div>
                  </div>
                  <div class="orange-smile">
                    <svg width="22" height="12" viewBox="0 0 20 12" style="margin-top:2px;">
                      <path :d="dOrangeMouth" fill="none" stroke="black" stroke-width="4" stroke-linecap="round"></path>
                    </svg>
                  </div>
                </div>
              </div>
            </div>

          </div>
        </div>
      </div>

      <!-- 右半：表单 -->
      <div class="form-panel">
        <div class="form-inner">

          <!-- Logo -->
          <div class="logo-row">
            <svg viewBox="0 0 100 100" class="logo-svg">
              <defs>
                <linearGradient id="gold-gradient" x1="0" y1="0" x2="1" y2="1">
                  <stop offset="0%" stop-color="#e3b84c" />
                  <stop offset="45%" stop-color="#f5d78e" />
                  <stop offset="100%" stop-color="#c9a227" />
                </linearGradient>
              </defs>
              <path d="M50 0 Q50 50 100 50 Q50 50 50 100 Q50 50 0 50 Q50 50 50 0 Z"></path>
            </svg>
          </div>

          <!-- 标题（v3 打字机效果） -->
          <div class="headings">
            <h1 class="title">
              <span class="title-type">{{ typedTitle }}</span><span class="title-cursor" aria-hidden="true"></span>
            </h1>
            <p class="subtitle">准备好探索winter的博客了吗？</p>
          </div>

          <form class="login-form" @submit.prevent="handleLogin">
            <button type="submit" id="login-btn" class="btn-login" :class="btnClass">
              <span>{{ loginBtnText }}</span>
              <div>
                <svg class="btn-arrow" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M13 7l5 5m0 0l-5 5m5-5H6"></path></svg>
              </div>
            </button>
          </form>

          <div class="tagline">专属数字身份</div>

          <!-- v3 金色分隔线（左右渐隐） -->
          <div class="gold-divider" aria-hidden="true"></div>

        </div>
      </div>

    </div>

    <!-- v3 鼠标光晕（复用主页 MouseGlow 组件，zIndex 抬高到卡片之上） -->
    <MouseGlow :z-index="60" />

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { anonymousEnter } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import MouseGlow from '@/components/common/MouseGlow.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// ===== v3 星光（40 个随机位置/大小/延迟，纯 CSS 闪烁） =====
interface Star { left: string; top: string; size: number; delay: number; duration: number }
function makeStars(n: number): Star[] {
  return Array.from({ length: n }, () => ({
    left: (Math.random() * 100).toFixed(2) + '%',
    top: (Math.random() * 100).toFixed(2) + '%',
    size: 1.5 + Math.random() * 2,
    delay: Math.random() * 4,
    duration: 2.5 + Math.random() * 3.5,
  }))
}
const stars = makeStars(40)

// ===== v3 标题打字机（复用主页 HeroSection 打字机模式，单句欢迎语） =====
const TITLE_TEXT = '欢迎来访！'
const typedTitle = ref('')
let titleTimer: ReturnType<typeof setTimeout> | null = null
function clearTitleTimer() {
  if (titleTimer) { clearTimeout(titleTimer); titleTimer = null }
}
function titleTick() {
  const target = TITLE_TEXT
  if (typedTitle.value.length < target.length) {
    typedTitle.value = target.slice(0, typedTitle.value.length + 1)
    titleTimer = setTimeout(titleTick, 90)
  }
}

// ===== 吉祥物状态机 =====
// i=passwordFocus, e=emailFocus, t=showPassword, n=nodding, s=typing, r=loginState
const state = reactive({ i:false, e:false, t:false, n:false, s:false, r:'idle' })

// ===== 真实 framer-motion 运动系统（严格转译 index.js Jj 组件） =====
// o/u=motionValue(500) 存鼠标 clientX/Y ; p=transform(o,[0,宽],[-1,1]) ; y=transform(u,[0,高],[-1,1])
// 三组弹簧同吃 p/y：x=spring(p,40/25/2) v=spring(p,100/20/1) _=spring(p,250/15/0.5)（Y 轴 T/E）
function makeSpring(stiff: number, damp: number, mass: number) {
  return { p: 0, v: 0, stiff, damp, mass, target: 0 }
}
// X/Y 独立弹簧
const SX_slow = makeSpring(40, 25, 2), SY_slow = makeSpring(40, 25, 2)   // 身体
const SX_mid  = makeSpring(100, 20, 1), SY_mid  = makeSpring(100, 20, 1)  // 脸/眼球
const SX_fast = makeSpring(250, 15, .5), SY_fast = makeSpring(250, 15, .5) // 瞳孔
// motion value 存鼠标 clientX/Y（初始 500）
const MV = { x: 500, y: 500 }

// transform(value, [0,dim], [-1,1]) —— framer-motion 线性插值（不 clamp）
function norm(v: number, dim: number) { return (v / dim) * 2 - 1 }
// transform(value, [-1,1], [a,b]) —— 输出范围映射
function map(v: number, a: number, b: number) { return a + (v + 1) / 2 * (b - a) }

// mousemove：仅当【未聚焦密码 && 未聚焦邮箱 && 非error】才更新 MV（真实 useEffect）
function onMouseMove(e: MouseEvent) {
  if (!state.i && !state.e && state.r !== 'error') {
    MV.x = e.clientX; MV.y = e.clientY
  }
}
// 状态变化：聚焦时把 MV 强制钉到固定点（真实第二个 useEffect）
//   error → (50%宽,80%高) ; i(密码) → (75%宽,55%高) ; e(邮箱/昵称) → (75%宽,45%高)
function pinMouse() {
  const W = window.innerWidth, H = window.innerHeight
  if (state.r === 'error') { MV.x = W * .5; MV.y = H * .8 }
  else if (state.i) { MV.x = W * .75; MV.y = H * .55 }
  else if (state.e) { MV.x = W * .75; MV.y = H * .45 }
}

let rafId: number | null = null, lastT = 0
function step(spr: any, dt: number) {
  const a = (spr.target - spr.p) * spr.stiff / spr.mass - spr.damp * spr.v / spr.mass
  spr.v += a * dt; spr.p += spr.v * dt
}
function loop(t: number) {
  const dt = Math.min(0.05, (t - lastT) / 1000); lastT = t
  const W = window.innerWidth, H = window.innerHeight
  const p = norm(MV.x, W), y = norm(MV.y, H)
  SX_slow.target = p; SY_slow.target = y
  SX_mid.target = p;  SY_mid.target = y
  SX_fast.target = p; SY_fast.target = y
  step(SX_slow, dt); step(SY_slow, dt)
  step(SX_mid, dt);  step(SY_mid, dt)
  step(SX_fast, dt); step(SY_fast, dt)
  renderMotion()
  rafId = requestAnimationFrame(loop)
}

// 瞳孔 DOM 引用（rAF 直写）
let pupilEls: { el: HTMLElement, kind: number }[] = []
function collectPupils() {
  pupilEls = []
  document.querySelectorAll('[data-pupil]').forEach((el, i) => {
    let kind
    if (i < 2) kind = 0; else if (i < 4) kind = 1; else if (i < 5) kind = 2; else kind = 3
    pupilEls.push({ el: el as HTMLElement, kind })
  })
}

// ===== 运动渲染（鼠标跟随 style.x + 聚焦 animate 合并，严格按真实） =====
// 慢速(身体X): 紫[-10,10] 黑[-8,8] 黄[-4,12] 橙[-12,12]
// 中速(脸): 紫[-14,14]/[-8,8] 黑[-12,12]/[-6,6] 黄[-20,20]/[-5,5] 橙[-25,25]/[-10,10]
// 快速(瞳): 紫黑±3.5 黄±1 橙X±2/Y±3 —— 左右瞳孔同值同向！
function renderMotion() {
  const sx = SX_slow.p, sy = SY_slow.p, mx = SX_mid.p, my = SY_mid.p, fx = SX_fast.p, fy = SY_fast.p
  const err = state.r === 'error'

  // ---- 紫色 ----
  // 身体：鼠标 x:M(slow) + animate y:s?20:e?-12:0, rotateZ:e?5:0, scaleY:n?.95:i?.9:1, scaleX:n?1.05:1
  const pBodyY = state.s ? 20 : (state.e ? -12 : 0)
  const pRotZ  = state.e ? 5 : 0
  const pScaleY = state.n ? 0.95 : (state.i ? 0.9 : 1)
  const pScaleX = state.n ? 1.05 : 1
  if (charPurple.value) charPurple.value.style.transform = `translateX(${map(sx, -10, 10).toFixed(2)}px) translateY(${pBodyY}px) rotate(${pRotZ}deg) scaleX(${pScaleX}) scaleY(${pScaleY})`
  // 脸 outer=聚焦位姿 animate x:i?-35:0,y:i?35:10,rotate:i?-20:0 ; inner=鼠标 C/I(mid)
  const pFaceX = err ? -95 : (state.i ? -35 : 0)
  const pFaceY = err ? 50 : (state.i ? 35 : 10)
  const pFaceR = err ? -40 : (state.i ? -20 : 0)
  if (purpleOuter.value) purpleOuter.value.style.transform = `translate(${pFaceX}px, ${pFaceY}px) rotate(${pFaceR}deg)`
  if (purpleInner.value) purpleInner.value.style.transform = `translate(${map(mx, -14, 14).toFixed(2)}px, ${map(my, -8, 8).toFixed(2)}px)`

  // ---- 黑色 ----
  // 身体：animate x:i?15:0(否则鼠标F slow), rotateZ:e?10:error?-8:0, scaleY:n?.94:1, scaleX:n?1.05:1
  const bBodyX = state.i ? 15 : map(sx, -8, 8)
  const bRotZ  = state.e ? 10 : (err ? -8 : 0)
  const bScaleY = state.n ? 0.94 : 1
  const bScaleX = state.n ? 1.05 : 1
  if (charBlack.value) charBlack.value.style.transform = `translateX(${bBodyX.toFixed(2)}px) rotate(${bRotZ}deg) scaleX(${bScaleX}) scaleY(${bScaleY})`
  // 脸 outer=聚焦位姿 x:i?-35:0,y:i?80:20,rotate:i?-29:0 ; inner=鼠标 k/B(mid)
  const bFaceX = state.i ? -35 : 0
  const bFaceY = state.i ? 80 : 20
  const bFaceR = state.i ? -29 : 0
  if (blackOuter.value) blackOuter.value.style.transform = `translate(${bFaceX}px, ${bFaceY}px) rotate(${bFaceR}deg)`
  if (blackInner.value) blackInner.value.style.transform = `translate(${map(mx, -12, 12).toFixed(2)}px, ${map(my, -6, 6).toFixed(2)}px)`

  // ---- 黄色 ----
  // 身体：animate y:s?20:e?-12:0, rotate:e?5:error?12:i?-10:0, scaleX:n?1.05:1 + 鼠标 q(slow)
  const yBodyY = state.s ? 20 : (state.e ? -12 : 0)
  const yRot   = state.e ? 5 : (err ? 12 : (state.i ? -10 : 0))
  const yScaleX = state.n ? 1.05 : 1
  if (charYellow.value) charYellow.value.style.transform = `translateX(${map(sx, -4, 12).toFixed(2)}px) translateY(${yBodyY}px) rotate(${yRot}deg) scaleX(${yScaleX})`
  // 脸容器 animate y:e?-25:0, rotate:e?-5:0 ; 内层鼠标 Q/J(mid)
  if (yellowFace.value) {
    yellowFace.value.style.transform = `translateY(${state.e ? -25 : 0}px) rotate(${state.e ? -5 : 0}deg)`
    const yInner = yellowFace.value.firstElementChild as HTMLElement | null
    if (yInner) yInner.style.transform = `translate(${map(mx, -20, 20).toFixed(2)}px, ${map(my, -5, 5).toFixed(2)}px)`
  }

  // ---- 橙色 ----
  // 身体：animate y:s?20:e?-6:0, scaleY:n?.95:i?.8:1, scaleX:n?1.08:i?1.05:1 + 鼠标 ie(slow)
  const oBodyY = state.s ? 20 : (state.e ? -6 : 0)
  const oScaleY = state.n ? 0.95 : (state.i ? 0.8 : 1)
  const oScaleX = state.n ? 1.08 : (state.i ? 1.05 : 1)
  if (charOrange.value) charOrange.value.style.transform = `translateX(${map(sx, -12, 12).toFixed(2)}px) translateY(${oBodyY}px) scaleX(${oScaleX}) scaleY(${oScaleY})`
  // 脸：鼠标 oe/ae(mid)
  if (orangeFace.value) orangeFace.value.style.transform = `translate(${map(mx, -25, 25).toFixed(2)}px, ${map(my, -10, 10).toFixed(2)}px)`

  // ---- 瞳孔（同向同值，各角色范围不同，全部用 fast） ----
  for (const pu of pupilEls) {
    let tx = 0, ty = 0
    if (pu.kind === 0) { tx = map(fx, -3.5, 3.5); ty = map(fy, -3.5, 3.5) }       // 紫
    else if (pu.kind === 1) { tx = map(fx, -3.5, 3.5); ty = map(fy, -3.5, 3.5) }  // 黑
    else if (pu.kind === 2) { tx = map(fx, -1, 1); ty = map(fy, -1, 1) }          // 黄
    else { tx = map(fx, -2, 2); ty = map(fy, -3, 3) }                             // 橙
    pu.el.style.transform = `translate(${tx.toFixed(2)}px, ${ty.toFixed(2)}px)`
  }
}

// ===== 眼睛高度（聚焦眯眼，真实） =====
const purpleEyeH = computed(() => state.i ? '5px' : '14px')
const blackEyeH  = computed(() => state.i ? '4px' : '14px')
const yellowEyeH = computed(() => state.i ? '3px' : '10px')
const orangeEyeH = computed(() => state.i ? '3px' : '12px')

// ===== path d（真实：仅 error 或 i(password) 变形；email聚焦/typing 不变形，保持 idle 胶囊） =====
const dPurple = computed(() => {
  if (state.r === 'error') return 'M 0 340 C -80 200, -120 150, -120 100 L -60 50 C 0 120, 100 200, 130 340 Z'
  if (state.i) return 'M 0 340 C 0 200, -20 150, -100 80 L 10 30 C 70 100, 130 200, 130 340 Z'
  return 'M 0 340 C 0 220, 0 110, 0 0 L 130 0 C 130 110, 130 220, 130 340 Z'  // ← 胶囊，非矩形
})
const dBlack = computed(() => {
  if (state.r === 'error') return 'M 0 280 C -30 180, -40 140, -60 100 L 10 60 C 50 120, 80 180, 80 280 Z'
  if (state.i) return 'M 0 280 C 0 180, -10 140, -60 100 L 10 60 C 50 120, 80 180, 80 280 Z'
  return 'M 0 280 C 0 180, 0 90, 0 0 L 80 0 C 80 90, 80 180, 80 280 Z'
})

// ===== 黄/橙角色容器 & 嘴 =====
const yellowStyle = computed(() => ({
  height: state.r === 'error' ? '40%' : state.i ? '45%' : '50%',
}))
const yellowMouthStyle = computed(() => ({
  width: (state.r === 'error' ? 30 : state.i ? 20 : 85) + 'px',
  transform: `rotate(${state.r === 'error' ? 15 : state.i ? 0 : -8}deg)`,
}))
const orangeStyle = computed(() => ({
  height: state.r === 'error' ? '85px' : '95px',
  borderRadius: '120px 120px 0px 0px',
}))
// 橙嘴（真实：t(showPassword)||error → 张嘴；i(password) → 横条；否则微笑）
const dOrangeMouth = computed(() => (state.t || state.r === 'error')
  ? 'M 2 8 Q 10 0 18 8'
  : 'M 2 2 Q 10 12 18 2')

// ===== 紫色嘴（真实：t(showPassword)||error → SVG 微笑；否则方块圆嘴，i(password) 变圆点） =====
const showPurpleMouthSvg = computed(() => state.t || state.r === 'error')
const purpleMouthStyle = computed(() => showPurpleMouthSvg.value
  ? null
  : { width: (state.i ? 8 : 12) + 'px', height: (state.i ? 8 : 4) + 'px', borderRadius: state.i ? '50%' : '2px' })

// ===== 按钮状态（黑金：默认金色渐变 / loading 置灰 / error 微红提示） =====
const btnClass = computed(() => ({
  'btn-login--loading': state.r === 'loading',
  'btn-login--error': state.r === 'error',
}))

// ===== 登录按钮文字 =====
const loginBtnText = computed(() => {
  if (state.r === 'loading') return '登录中...'
  if (state.r === 'success') return '登录成功'
  if (state.r === 'error') return '重试'
  return '进入winter的博客'
})

// ===== 交互 =====
function jumpChars() {
  for (const el of [charPurple, charBlack, charYellow, charOrange]) {
    if (!el.value) continue
    el.value.style.transition = 'transform 0.18s cubic-bezier(.34,1.56,.64,1)'
    el.value.style.transform = 'translateY(-16px)'
    setTimeout(() => { if (el.value) el.value.style.transform = 'translateY(0px)' }, 180)
  }
}
// ===== 登录（匿名进入博客） =====
async function handleLogin() {
  if (state.r === 'loading') return
  if (!charPurple.value) return
  // 角色庆祝跳跃
  for (const [i, el] of [charPurple, charBlack, charYellow, charOrange].entries()) {
    const element = el.value
    if (!element) continue
    setTimeout(() => {
      element.style.transition = 'transform 0.2s cubic-bezier(.34,1.56,.64,1)'
      element.style.transform = 'translateY(-28px)'
      setTimeout(() => {
        element.style.transition = 'transform 0.2s'
        element.style.transform = 'translateY(0px)'
      }, 200)
    }, i * 100)
  }
  state.r = 'loading'
  try {
    const res = await anonymousEnter()
    userStore.setLogin(res.token, {
      id: res.user.id || 0,
      username: '',
      nickname: '',
      role: res.user.role,
      type: 'anonymous',
      visitCount: res.user.visitCount,
      lastLoginAt: res.user.lastLoginAt,
    })
    state.r = 'success'
    const redirect = (route.query.redirect as string) || '/'
    setTimeout(() => router.replace(redirect), 1200)
  } catch (e) {
    state.r = 'error'
    setTimeout(() => { state.r = 'idle' }, 2500)
  }
}

// refs（用于跳跃动画）
const charPurple = ref<HTMLElement | null>(null), charBlack = ref<HTMLElement | null>(null)
const charYellow = ref<HTMLElement | null>(null), charOrange = ref<HTMLElement | null>(null)
const purpleOuter = ref<HTMLElement | null>(null), purpleInner = ref<HTMLElement | null>(null)
const blackOuter = ref<HTMLElement | null>(null), blackInner = ref<HTMLElement | null>(null)
const yellowFace = ref<HTMLElement | null>(null), orangeFace = ref<HTMLElement | null>(null)
const stageBox = ref<HTMLElement | null>(null)
const yellowMouth = ref<HTMLElement | null>(null)

onMounted(() => {
  window.addEventListener('mousemove', onMouseMove)
  lastT = performance.now()
  collectPupils()
  rafId = requestAnimationFrame(loop)
  titleTimer = setTimeout(titleTick, 400)
})
onBeforeUnmount(() => {
  window.removeEventListener('mousemove', onMouseMove)
  if (rafId) cancelAnimationFrame(rafId)
  clearTitleTimer()
})
</script>

<style scoped>
/* ===== 黑金主题登录页（固定深色，不随主题切换） ===== */
.login-page {
  position: relative; min-height: 100vh; width: 100%;
  display: flex; align-items: center; justify-content: center;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  overflow: hidden; transition: background-color 1s;
  background: #07070a;
}
/* 金色网格线（与主页 bg-grid 同源） */
.bg-grid {
  position: absolute; inset: 0; z-index: 0; pointer-events: none;
  background-image:
    linear-gradient(rgba(201,162,39,.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(201,162,39,.05) 1px, transparent 1px);
  background-size: 42px 42px;
}
/* ===== v3 流动极光（纯 CSS，四色呼应四小人） ===== */
.bg-aurora { position:absolute; inset:0; z-index:0; pointer-events:none; overflow:hidden; filter:blur(46px) saturate(1.4); opacity:.55; }
.aurora {
  position:absolute; border-radius:50%;
  will-change:transform,opacity;
  animation: aurora-drift 14s ease-in-out infinite alternate;
}
.aurora-1 { width:520px; height:520px; left:-120px; top:-80px;
  background:radial-gradient(circle, rgba(106,53,255,.5) 0%, transparent 62%); }
.aurora-2 { width:460px; height:460px; right:-100px; top:-40px;
  background:radial-gradient(circle, rgba(227,184,76,.42) 0%, transparent 62%);
  animation-delay:-4s; }
.aurora-3 { width:520px; height:520px; left:18%; bottom:-180px;
  background:radial-gradient(circle, rgba(236,216,66,.3) 0%, transparent 60%);
  animation-delay:-8s; }
.aurora-4 { width:480px; height:480px; right:12%; bottom:-160px;
  background:radial-gradient(circle, rgba(251,139,70,.32) 0%, transparent 60%);
  animation-delay:-11s; }
@keyframes aurora-drift {
  0%   { transform:translate3d(0,0,0) scale(1); opacity:.5; }
  50%  { transform:translate3d(46px,-28px,0) scale(1.14); opacity:.9; }
  100% { transform:translate3d(-34px,22px,0) scale(.94); opacity:.6; }
}

/* ===== v3 星光闪烁 ===== */
.stars { position:absolute; inset:0; z-index:1; pointer-events:none; }
.star {
  position:absolute; border-radius:50%;
  background:#f5d78e;
  box-shadow:0 0 6px rgba(227,184,76,.8);
  animation: star-twinkle ease-in-out infinite;
}
@keyframes star-twinkle {
  0%,100% { opacity:.12; transform:scale(.7); }
  50% { opacity:.95; transform:scale(1.25); }
}

/* 顶部金色光晕 */
.bg-glow {
  position: absolute; top: -220px; left: 50%; transform: translateX(-50%);
  width: 900px; height: 480px; z-index: 0; pointer-events: none;
  background: radial-gradient(ellipse at center, rgba(227,184,76,.14) 0%, transparent 65%);
}
.bg-mask {
  position: absolute; inset: 0; background: rgba(0,0,0,.25);
  z-index: 0; pointer-events: none;
}

/* ===== 右上角控制（黑金化） ===== */
.controls {
  position: absolute; top:24px; right:24px; z-index:50;
  display: flex; flex-direction: column; align-items: center; gap:16px;
}
.ctl-btn {
  padding:12px; border-radius:9999px; background:rgba(20,20,28,.6);
  backdrop-filter:blur(12px); border:1px solid rgba(201,162,39,.3);
  color:#e3b84c; cursor:pointer; transition:all .2s; box-shadow:0 10px 15px -3px rgba(0,0,0,.3);
}
.ctl-btn:hover { background:rgba(227,184,76,.15); border-color:rgba(227,184,76,.6); color:#f5d78e; transform:scale(1.05); box-shadow:0 0 18px rgba(227,184,76,.2); }
.ctl-btn:active { transform:scale(.95); }
.ctl-admin {
  display:flex; align-items:center; justify-content:center;
  text-decoration:none; line-height:0;
}
.ctl-admin svg { display:block; }

/* ===== 中央卡片（黑金玻璃拟态） ===== */
.login-card {
  position:relative; z-index:10; width:100%; max-width:1000px; height:600px;
  background: rgba(20,20,28,.72);
  backdrop-filter: blur(24px) saturate(160%);
  border: 1px solid rgba(201,162,39,.22);
  border-radius:24px; overflow:hidden;
  display:flex; flex-direction:row; margin:16px;
  box-shadow:0 30px 60px rgba(0,0,0,.55), 0 0 0 1px rgba(201,162,39,.06), 0 0 60px rgba(227,184,76,.06);
}
/* v3 四角金色角标 */
.corner {
  position:absolute; width:22px; height:22px; z-index:6; pointer-events:none;
  border:0 solid #e3b84c;
}
.corner-tl { top:10px; left:10px; border-top-width:2px; border-left-width:2px; border-top-left-radius:12px; }
.corner-tr { top:10px; right:10px; border-top-width:2px; border-right-width:2px; border-top-right-radius:12px; }
.corner-bl { bottom:10px; left:10px; border-bottom-width:2px; border-left-width:2px; border-bottom-left-radius:12px; }
.corner-br { bottom:10px; right:10px; border-bottom-width:2px; border-right-width:2px; border-bottom-right-radius:12px; }

/* ===== 左半：角色场景（黑金化） ===== */
.scene-panel { display:block; width:50%; height:100%; background:rgba(12,12,18,.6); overflow:hidden; }
.scene-stage {
  position:relative; width:100%; height:100%; min-height:500px;
  display:flex; align-items:flex-end; justify-content:center; overflow:hidden;
  background:
    radial-gradient(ellipse at 50% 100%, rgba(227,184,76,.1) 0%, transparent 60%),
    linear-gradient(180deg, rgba(12,12,18,.85) 0%, rgba(7,7,10,.95) 100%);
}
.stage-box { position:relative; width:340px; height:340px; bottom:0; transform-origin:bottom; transform:scale(1); z-index:2; }

/* ===== v3 角色呼吸浮动（wrapper 动画，不影响鼠标跟随 transform） ===== */
.char-float { position:absolute; bottom:0; transform-origin:bottom center; animation:char-breathe 5.5s ease-in-out infinite; }
.float-p { left:55px; width:130px; height:260px; animation-delay:0s; }
.float-b { left:135px; width:80px; height:210px; animation-delay:-1.2s; }
.float-y { left:205px; width:95px; height:340px; animation-delay:-2.4s; }
.float-o { left:-90px; width:240px; height:95px; animation-delay:-3.6s; }
@keyframes char-breathe {
  0%,100% { transform:translateY(0); }
  50% { transform:translateY(-7px); }
}

/* 角色通用 */
.char { position:absolute; bottom:0; left:0; transform-origin:bottom; }
.char-svg { width:100%; height:100%; position:absolute; bottom:0; left:0; overflow:visible; display:block; }
.char .char-svg path { transition: d .5s cubic-bezier(.22,1,.36,1); }

/* 紫 */
.purple { width:130px; height:260px; z-index:10; box-shadow:0 1px 3px rgba(0,0,0,.1); }
/* 黑 */
.black { width:80px; height:210px; background:#2a2a33; z-index:30; box-shadow:0 0 0 1px rgba(201,162,39,.28), 0 8px 24px rgba(0,0,0,.45); }
/* 黄 */
.yellow { width:95px; background:#ecd842; border-radius:47.5px 47.5px 0 0; z-index:40; overflow:hidden; transition:height .4s cubic-bezier(.34,1.56,.64,1); }
/* 橙 */
.orange { width:240px; height:95px; background:#fb8b46; z-index:50; display:flex; justify-content:center; overflow:hidden; transition:height .4s cubic-bezier(.34,1.56,.64,1), border-radius .3s; }

/* ===== 脸部 ===== */
.face { position:absolute; display:flex; flex-direction:column; align-items:center; width:100%; }
.face-outer { transition:transform .4s cubic-bezier(.34,1.56,.64,1); }
.face-inner { display:flex; flex-direction:column; align-items:center; width:100%; }
.eyes { display:flex; }
.space-3 { gap:12px; }
.space-2-5 { gap:10px; }
.space-6 { gap:24px; }

/* 紫眼 */
.purple .eyes { margin-top:0; }
.eye-shell { background:#fff; border-radius:9999px; display:flex; align-items:center; justify-content:center; position:relative; overflow:hidden; transition:height .3s; }
.purple-eye { width:14px; }
.pupil { width:6px; height:6px; background:#000; border-radius:9999px; position:absolute; }

/* 黑眼 */
.black-row { padding-top:16px; padding-left:12px; }
.black-eye { width:14px; }

/* 黄眼 */
.yellow-face { display:flex; flex-direction:column; align-items:flex-start; padding-top:40px; padding-left:24px; }
.yellow-eye { width:10px; margin-left:8px; background:#000; border-radius:9999px; }
.yellow-mouth { height:4px; background:#000; border-radius:4px; margin-top:12px; transform-origin:left; transition:all .3s; }

/* 橙脸 */
.orange-face { display:flex; flex-direction:column; align-items:center; margin-top:30px; margin-left:60px; }
.orange-eyes { padding-right:16px; }
.orange-eye { width:12px; background:#000; border-radius:9999px; }
.pupil-full { width:100%; height:100%; background:#000; border-radius:9999px; position:absolute; }
.orange-smile { margin-top:6px; margin-right:16px; width:20px; display:flex; justify-content:center; align-items:center; }

/* 紫嘴 */
.mouth-wrap { margin-top:8px; margin-left:-4px; transition:all .3s; }
.mouth-wrap .mouth { background:#1c1b16; border-radius:2px; transition:all .3s; box-shadow:0 1px 2px rgba(0,0,0,.3); }

/* ===== 右半：表单（黑金化） ===== */
.form-panel { width:50%; height:100%; display:flex; flex-direction:column; justify-content:center; background:transparent; position:relative; }
.form-inner { width:100%; max-width:448px; margin:0 auto; padding:40px 32px; display:flex; flex-direction:column; justify-content:center; }

.logo-row { display:flex; justify-content:center; margin-bottom:24px; min-height:32px; }
.logo-svg { width:32px; height:32px; fill:url(#gold-gradient); filter: drop-shadow(0 0 8px rgba(227,184,76,.4)); }

.headings { text-align:center; margin-bottom:32px; }
.title {
  font-size:30px; font-weight:900; color:#f5f2ea; margin:0 0 8px;
  min-height:38px; display:inline-flex; align-items:center; gap:2px;
}
.title-type {
  background: linear-gradient(135deg, #e3b84c, #f5d78e 45%, #c9a227);
  -webkit-background-clip: text; background-clip: text; -webkit-text-fill-color: transparent;
}
/* v3 打字机光标 */
.title-cursor {
  display:inline-block; width:2px; height:22px;
  background:#f5d78e;
  animation:title-cursor-blink .9s steps(2,start) infinite;
}
@keyframes title-cursor-blink { 0%,100% { opacity:1; } 50% { opacity:0; } }
.subtitle { font-size:14px; color:#b3ac9c; margin:0; }

.login-form { display:flex; flex-direction:column; gap:24px; }

.btn-login {
  width:100%; padding:16px; font-size:18px; font-weight:900; border-radius:20px;
  display:flex; align-items:center; justify-content:center; gap:8px;
  transition:all .25s cubic-bezier(.16,1,.3,1); cursor:pointer; box-sizing:border-box; border:none;
  background: linear-gradient(135deg, #e3b84c 0%, #f5d78e 45%, #c9a227 100%);
  color:#0c0c12;
  box-shadow:0 8px 24px rgba(227,184,76,.22);
  position:relative; overflow:hidden;
}
/* v3 按钮流光扫光 */
.btn-login::after {
  content:''; position:absolute; top:0; left:-160%; width:60%; height:100%;
  background:linear-gradient(105deg, transparent 0%, rgba(255,255,255,.55) 50%, transparent 100%);
  transform:skewX(-18deg);
  animation:btn-shine 3.2s ease-in-out infinite;
  pointer-events:none;
}
@keyframes btn-shine {
  0%,55% { left:-160%; }
  85%,100% { left:220%; }
}
.btn-login:hover { transform:translateY(-2px) scale(1.02); box-shadow:0 12px 32px rgba(227,184,76,.32); }
.btn-login:active { transform:translateY(0) scale(.98); }
.btn-login:disabled { background:#1a1a22; color:#7a7568; cursor:not-allowed; box-shadow:none; }
.btn-login--loading { background:#1a1a22 !important; color:#7a7568 !important; cursor:wait !important; box-shadow:none !important; }
.btn-login--loading::after, .btn-login:disabled::after { display:none; }
.btn-login--error { background:linear-gradient(135deg, #b8b0a0 0%, #c9c0ae 45%, #a89f8c 100%) !important; }
.btn-arrow { width:24px; height:24px; }

.tagline {
  text-align:center; margin-top:48px; font-size:12px; color:#c9a227; font-weight:700;
  text-transform:uppercase; letter-spacing:3px; opacity:.85;
}

/* v3 金色分隔线（左右渐隐） */
.gold-divider {
  width:100%; height:1px; margin-top:24px;
  background:linear-gradient(90deg, transparent 0%, rgba(227,184,76,.5) 50%, transparent 100%);
  opacity:.6;
}

@media (max-width:768px){ .scene-panel{display:none} .form-panel{width:100%} .login-card{max-width:94vw;height:auto;min-height:480px;margin:16px auto} }
</style>
