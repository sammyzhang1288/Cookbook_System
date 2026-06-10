<template>
  <div class="weekly-plan-page">
    <!-- 顶部：周选择 + 心情 + 操作 -->
    <div class="plan-toolbar">
      <div class="toolbar-left">
        <button class="btn-icon" @click="prevWeek">‹</button>
        <h2 class="week-label">{{ weekLabel }}</h2>
        <button class="btn-icon" @click="nextWeek">›</button>
        <button v-if="!currentPlan" class="btn-primary" @click="generatePlan">生成本周食谱</button>
        <button v-else class="btn-outline" @click="regeneratePlan">重新生成</button>
      </div>
      <div class="toolbar-right">
        <div class="mood-selector">
          <span class="mood-label">心情：</span>
          <button
            v-for="m in moodOptions"
            :key="m.value"
            :class="['mood-btn', { active: selectedMood === m.value }]"
            @click="selectedMood = m.value"
          >{{ m.label }}</button>
        </div>
        <button v-if="currentPlan && currentPlan.status === 'draft'" class="btn-cta" @click="confirmPlan">确认本周菜单</button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <p>正在生成食谱...</p>
    </div>

    <!-- 空状态 -->
    <div v-else-if="!currentPlan" class="empty-state">
      <div class="empty-icon">
        <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="#2563EB" stroke-width="1.5"><path d="M12 3v18M3 12h18"/><circle cx="12" cy="12" r="9"/></svg>
      </div>
      <h3>本周还没有食谱计划</h3>
      <p>选择心情后点击「生成本周食谱」开始</p>
    </div>

    <!-- 周食谱网格 -->
    <div v-else class="week-grid">
      <div
        v-for="day in days"
        :key="day.dayOfWeek"
        :class="['day-column', {
          'is-weekend': day.dayType === 'weekend',
          'is-special': day.dayType === 'special'
        }]"
      >
        <div class="day-header">
          <span class="day-name">{{ dayNames[day.dayOfWeek - 1] }}</span>
          <span class="day-date">{{ formatDate(day.date) }}</span>
          <span v-if="day.dayType === 'special'" class="day-badge special-badge">🎉</span>
          <span v-else-if="day.dayType === 'weekend'" class="day-badge weekend-badge">休</span>
        </div>

        <!-- 早餐 -->
        <div class="meal-card breakfast" v-if="day.breakfast">
          <div class="meal-header">
            <span class="meal-label">🌅 早餐</span>
            <button class="btn-refresh" @click="refreshMeal(day.dayOfWeek, 'breakfast')">换</button>
          </div>
          <div class="meal-dishes">
            <div v-for="dish in day.breakfast.dishes" :key="dish.id" class="dish-item">
              <span class="dish-name">{{ dish.name }}</span>
              <span :class="['health-dot', healthClass(dish.healthScore)]" :title="'健康评分：' + dish.healthScore"></span>
            </div>
            <div v-if="day.breakfast.eatOut" class="eat-out-badge">外出就餐</div>
          </div>
        </div>

        <!-- 午餐 -->
        <div class="meal-card lunch" v-if="day.lunch">
          <div class="meal-header">
            <span class="meal-label">☀️ 午餐</span>
            <button class="btn-refresh" @click="refreshMeal(day.dayOfWeek, 'lunch')">换</button>
          </div>
          <div class="meal-dishes">
            <div v-for="dish in day.lunch.dishes" :key="dish.id" class="dish-item" :class="dishCategoryClass(dish.category)">
              <span class="dish-category-tag">{{ categoryLabel(dish.category) }}</span>
              <span class="dish-name">{{ dish.name }}</span>
              <span :class="['health-dot', healthClass(dish.healthScore)]"></span>
            </div>
            <div v-if="day.lunch.eatOut" class="eat-out-badge">外出就餐</div>
          </div>
        </div>

        <!-- 晚餐 -->
        <div class="meal-card dinner" v-if="day.dinner">
          <div class="meal-header">
            <span class="meal-label">🌙 晚餐</span>
            <button class="btn-refresh" @click="refreshMeal(day.dayOfWeek, 'dinner')">换</button>
          </div>
          <div class="meal-dishes">
            <div v-for="dish in day.dinner.dishes" :key="dish.id" class="dish-item" :class="dishCategoryClass(dish.category)">
              <span class="dish-category-tag">{{ categoryLabel(dish.category) }}</span>
              <span class="dish-name">{{ dish.name }}</span>
              <span :class="['health-dot', healthClass(dish.healthScore)]"></span>
            </div>
            <div v-if="day.dinner.eatOut" class="eat-out-badge">外出就餐</div>
          </div>
        </div>

        <!-- 无安排 -->
        <div v-if="!day.breakfast && !day.lunch && !day.dinner" class="empty-meal">
          <span>暂无安排</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { planApi, nutritionApi } from '../api/index.js'

const loading = ref(false)
const currentPlan = ref(null)
const selectedMood = ref('normal')
const days = ref([])

const moodOptions = [
  { value: 'casual', label: '随便吃吃' },
  { value: 'normal', label: '正常' },
  { value: 'serious', label: '好好做一顿' }
]

const dayNames = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

const today = new Date()
const currentMonday = ref(getMonday(today))

function getMonday(date) {
  const d = new Date(date)
  const day = d.getDay()
  const diff = d.getDate() - day + (day === 0 ? -6 : 1)
  d.setDate(diff)
  return d
}

function formatDate(dateStr) {
  const d = new Date(dateStr)
  return `${d.getMonth() + 1}/${d.getDate()}`
}

const weekLabel = computed(() => {
  const start = new Date(currentMonday.value)
  const end = new Date(start)
  end.setDate(end.getDate() + 6)
  return `${start.getMonth() + 1}月${start.getDate()}日 - ${end.getMonth() + 1}月${end.getDate()}日`
})

function prevWeek() {
  const d = new Date(currentMonday.value)
  d.setDate(d.getDate() - 7)
  currentMonday.value = d
  loadPlan()
}

function nextWeek() {
  const d = new Date(currentMonday.value)
  d.setDate(d.getDate() + 7)
  currentMonday.value = d
  loadPlan()
}

function toDateStr(date) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

async function loadPlan() {
  try {
    const res = await planApi.getByWeek(toDateStr(currentMonday.value))
    if (res.data) {
      currentPlan.value = res.data
      days.value = Object.values(res.data.days || {})
    } else {
      currentPlan.value = null
      days.value = []
    }
  } catch {
    currentPlan.value = null
    days.value = []
  }
}

async function generatePlan() {
  loading.value = true
  try {
    const res = await planApi.generate({
      weekStart: toDateStr(currentMonday.value),
      mood: selectedMood.value
    })
    currentPlan.value = res.data
    days.value = Object.values(res.data.days || {})
  } catch (e) {
    alert('生成失败：' + (e.response?.data?.error || e.message))
  } finally {
    loading.value = false
  }
}

async function regeneratePlan() {
  if (!confirm('重新生成将覆盖当前安排，确定吗？')) return
  await generatePlan()
}

async function refreshMeal(dayOfWeek, mealType) {
  try {
    const res = await planApi.refreshMeal(currentPlan.value.id, dayOfWeek, mealType, selectedMood.value)
    // 更新本地数据
    const day = days.value.find(d => d.dayOfWeek === dayOfWeek)
    if (day) {
      if (mealType === 'breakfast') day.breakfast = res.data
      else if (mealType === 'lunch') day.lunch = res.data
      else if (mealType === 'dinner') day.dinner = res.data
    }
  } catch (e) {
    alert('刷新失败：' + (e.response?.data?.error || e.message))
  }
}

async function confirmPlan() {
  try {
    await planApi.confirm(currentPlan.value.id)
    currentPlan.value.status = 'confirmed'
  } catch (e) {
    alert('确认失败：' + (e.response?.data?.error || e.message))
  }
}

function healthClass(score) {
  if (score >= 4) return 'health-high'
  if (score >= 3) return 'health-mid'
  return 'health-low'
}

function dishCategoryClass(category) {
  return category === 'meat' ? 'is-meat' : category === 'vegetable' ? 'is-veg' : category === 'soup' ? 'is-soup' : ''
}

function categoryLabel(category) {
  const labels = { meat: '荤', vegetable: '素', soup: '汤', staple: '主食', breakfast: '早餐' }
  return labels[category] || category
}

onMounted(() => {
  loadPlan()
})
</script>

<style scoped>
.weekly-plan-page {
  font-family: 'Nunito', -apple-system, sans-serif;
  max-width: 1200px;
  margin: 0 auto;
}

/* 工具栏 */
.plan-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: #FFFFFF;
  border-radius: 8px;
}
.toolbar-left {
  display: flex;
  align-items: center;
  gap: 8px;
}
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.week-label {
  font-size: 18px;
  font-weight: 600;
  color: #1E293B;
  min-width: 200px;
  text-align: center;
}

/* 按钮 */
.btn-icon {
  width: 36px;
  height: 36px;
  border: 1px solid #E2E8F0;
  border-radius: 6px;
  background: #fff;
  font-size: 20px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: 150ms ease;
}
.btn-icon:hover { background: #F1F5F9; }
.btn-icon:active { transform: scale(0.95); }

.btn-primary {
  padding: 8px 20px;
  background: #2563EB;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: 150ms ease;
}
.btn-primary:hover { background: #1D4ED8; }
.btn-primary:active { transform: scale(0.97); }

.btn-outline {
  padding: 8px 20px;
  background: #fff;
  color: #2563EB;
  border: 1px solid #2563EB;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: 150ms ease;
}
.btn-outline:hover { background: #EFF6FF; }
.btn-outline:active { transform: scale(0.97); }

.btn-cta {
  padding: 8px 24px;
  background: #F97316;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: 150ms ease;
}
.btn-cta:hover { background: #EA580C; }
.btn-cta:active { transform: scale(0.97); }

/* 心情选择 */
.mood-selector {
  display: flex;
  align-items: center;
  gap: 6px;
}
.mood-label {
  font-size: 13px;
  color: #64748B;
}
.mood-btn {
  padding: 6px 14px;
  border: 1px solid #E2E8F0;
  border-radius: 16px;
  background: #fff;
  font-size: 13px;
  cursor: pointer;
  transition: 150ms ease;
}
.mood-btn:hover { border-color: #2563EB; color: #2563EB; }
.mood-btn.active {
  background: #2563EB;
  color: #fff;
  border-color: #2563EB;
}

/* 加载 & 空状态 */
.loading-state, .empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #64748B;
}
.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #E2E8F0;
  border-top-color: #2563EB;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 16px;
}
@keyframes spin { to { transform: rotate(360deg); } }
.empty-icon { margin-bottom: 12px; }
.empty-state h3 {
  font-size: 18px;
  color: #1E293B;
  margin-bottom: 8px;
}

/* 周食谱网格 */
.week-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}
.day-column {
  background: #FFFFFF;
  border-radius: 8px;
  padding: 12px;
  min-height: 300px;
}
.day-column.is-weekend { background: #FFFBEB; }
.day-column.is-special { background: #FDF2F8; }

.day-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
  padding-bottom: 8px;
  border-bottom: 2px solid #E2E8F0;
}
.day-name { font-weight: 700; font-size: 15px; color: #1E293B; }
.day-date { font-size: 12px; color: #94A3B8; }
.day-badge {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 4px;
  margin-left: auto;
}
.special-badge { font-size: 14px; }
.weekend-badge { background: #FEF3C7; color: #92400E; }

/* 餐卡 */
.meal-card {
  margin-bottom: 8px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #E2E8F0;
}
.meal-card.breakfast { border-left: 3px solid #F97316; }
.meal-card.lunch { border-left: 3px solid #2563EB; }
.meal-card.dinner { border-left: 3px solid #64748B; }

.meal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 8px;
  background: #F8FAFC;
}
.meal-label { font-size: 12px; font-weight: 600; color: #1E293B; }
.btn-refresh {
  font-size: 12px;
  padding: 2px 10px;
  border: 1px solid #E2E8F0;
  border-radius: 4px;
  background: #fff;
  cursor: pointer;
  color: #64748B;
  transition: 150ms ease;
}
.btn-refresh:hover { border-color: #2563EB; color: #2563EB; }
.btn-refresh:active { transform: scale(0.95); }

.meal-dishes { padding: 6px 8px; }

.dish-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 3px 0;
  font-size: 13px;
}
.dish-item.is-meat .dish-name { color: #991B1B; }
.dish-item.is-veg .dish-name { color: #166534; }
.dish-item.is-soup .dish-name { color: #1E3A5F; }

.dish-category-tag {
  font-size: 10px;
  padding: 1px 5px;
  border-radius: 3px;
  font-weight: 600;
  min-width: 16px;
  text-align: center;
}
.is-meat .dish-category-tag { background: #FEE2E2; color: #991B1B; }
.is-veg .dish-category-tag { background: #DCFCE7; color: #166534; }
.is-soup .dish-category-tag { background: #DBEAFE; color: #1E3A5F; }

.dish-name { flex: 1; }

.health-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}
.health-high { background: #22C55E; }
.health-mid { background: #EAB308; }
.health-low { background: #EF4444; }

.eat-out-badge {
  font-size: 12px;
  color: #16A34A;
  font-weight: 600;
  padding: 2px 0;
}

.empty-meal {
  text-align: center;
  padding: 20px 0;
  color: #CBD5E1;
  font-size: 13px;
}

/* 响应式 */
@media (max-width: 900px) {
  .week-grid { grid-template-columns: repeat(3, 1fr); }
  .plan-toolbar { flex-direction: column; align-items: stretch; }
  .toolbar-left, .toolbar-right { justify-content: center; flex-wrap: wrap; }
}
@media (max-width: 600px) {
  .week-grid { grid-template-columns: repeat(1, 1fr); }
}
</style>
