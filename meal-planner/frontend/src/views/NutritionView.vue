<template>
  <div class="nutrition-page">
    <div class="page-header">
      <h2>营养概览</h2>
      <div class="week-selector">
        <button class="btn-icon" @click="prevWeek">‹</button>
        <span class="week-label">{{ weekLabel }}</span>
        <button class="btn-icon" @click="nextWeek">›</button>
      </div>
    </div>

    <!-- 加载 -->
    <div v-if="loading" class="loading-state"><div class="spinner"></div></div>

    <!-- 无数据 -->
    <div v-else-if="!summary" class="empty-state">
      <p>本周暂无食谱数据，请先到周食谱页面生成本周计划</p>
    </div>

    <!-- 营养概览卡片 -->
    <div v-else class="nutrition-content">
      <!-- 总体评分 -->
      <div class="summary-hero">
        <div class="hero-score">
          <div class="score-ring">
            <svg width="100" height="100" viewBox="0 0 100 100">
              <circle cx="50" cy="50" r="42" fill="none" stroke="#E2E8F0" stroke-width="8"/>
              <circle cx="50" cy="50" r="42" fill="none" :stroke="scoreColor" stroke-width="8"
                :stroke-dasharray="circumference" :stroke-dashoffset="scoreOffset"
                stroke-linecap="round" transform="rotate(-90 50 50)"/>
            </svg>
            <span class="score-text">{{ summary.averageHealthScore }}</span>
          </div>
          <div class="hero-info">
            <h3>本周平均健康评分</h3>
            <span :class="['grade', gradeClass]">{{ gradeText }}</span>
          </div>
        </div>
      </div>

      <!-- 统计指标 -->
      <div class="stats-grid">
        <div class="stat-card high">
          <div class="stat-value">{{ summary.highHealthMeals }}</div>
          <div class="stat-label">健康餐 (4-5分)</div>
        </div>
        <div class="stat-card low">
          <div class="stat-value">{{ summary.lowHealthMeals }}</div>
          <div class="stat-label">低健康餐 (1-2分)</div>
        </div>
        <div class="stat-card total">
          <div class="stat-value">{{ summary.highHealthMeals + summary.lowHealthMeals }}</div>
          <div class="stat-label">总餐数</div>
        </div>
      </div>

      <!-- 出现最多的菜品 -->
      <div class="top-dishes" v-if="summary.topDishes && summary.topDishes.length">
        <h4>本周高频菜品</h4>
        <div class="frequency-list">
          <div v-for="(item, i) in summary.topDishes" :key="i" class="freq-item">
            <span class="freq-rank">{{ i + 1 }}</span>
            <span class="freq-name">{{ item.dishName }}</span>
            <div class="freq-bar-bg">
              <div class="freq-bar" :style="{ width: freqPercent(item.count) + '%' }"></div>
            </div>
            <span class="freq-count">{{ item.count }}次</span>
          </div>
        </div>
      </div>

      <!-- 建议 -->
      <div class="suggestion-card">
        <div class="suggestion-icon">💡</div>
        <div class="suggestion-text">{{ summary.suggestion }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { planApi, nutritionApi } from '../api/index.js'

const loading = ref(false)
const summary = ref(null)

const today = new Date()
const currentMonday = ref(getMonday(today))

function getMonday(date) {
  const d = new Date(date)
  const day = d.getDay()
  const diff = d.getDate() - day + (day === 0 ? -6 : 1)
  d.setDate(diff)
  return d
}

function formatDate(date) {
  return `${date.getMonth() + 1}/${date.getDate()}`
}

const weekLabel = computed(() => {
  const start = new Date(currentMonday.value)
  const end = new Date(start)
  end.setDate(end.getDate() + 6)
  return `${formatDate(start)} - ${formatDate(end)}`
})

function toDateStr(date) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function prevWeek() {
  const d = new Date(currentMonday.value)
  d.setDate(d.getDate() - 7)
  currentMonday.value = d
  loadNutrition()
}

function nextWeek() {
  const d = new Date(currentMonday.value)
  d.setDate(d.getDate() + 7)
  currentMonday.value = d
  loadNutrition()
}

const circumference = 2 * Math.PI * 42

const scoreOffset = computed(() => {
  const max = 5
  const pct = (summary.value?.averageHealthScore || 0) / max
  return circumference * (1 - pct)
})

const scoreColor = computed(() => {
  const s = summary.value?.averageHealthScore || 0
  if (s >= 4) return '#22C55E'
  if (s >= 3) return '#EAB308'
  return '#EF4444'
})

const gradeClass = computed(() => {
  const s = summary.value?.averageHealthScore || 0
  if (s >= 4) return 'grade-excellent'
  if (s >= 3) return 'grade-good'
  if (s >= 2) return 'grade-fair'
  return 'grade-poor'
})

const gradeText = computed(() => {
  const s = summary.value?.averageHealthScore || 0
  if (s >= 4) return '非常健康'
  if (s >= 3) return '基本健康'
  if (s >= 2) return '需要改善'
  return '需要重视'
})

function freqPercent(count) {
  const max = summary.value?.topDishes?.[0]?.count || 1
  return (count / max) * 100
}

async function loadNutrition() {
  loading.value = true
  try {
    const planRes = await planApi.getByWeek(toDateStr(currentMonday.value))
    if (planRes.data) {
      const nutRes = await nutritionApi.getSummary(planRes.data.id)
      summary.value = nutRes.data
    } else {
      summary.value = null
    }
  } catch {
    summary.value = null
  } finally {
    loading.value = false
  }
}

onMounted(loadNutrition)
</script>

<style scoped>
.nutrition-page {
  font-family: 'Nunito', -apple-system, sans-serif;
  max-width: 800px;
  margin: 0 auto;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.page-header h2 { font-size: 22px; color: #1E293B; }
.week-selector { display: flex; align-items: center; gap: 8px; }
.week-label { font-size: 15px; font-weight: 600; color: #1E293B; min-width: 160px; text-align: center; }
.btn-icon {
  width: 34px; height: 34px;
  border: 1px solid #E2E8F0; border-radius: 6px;
  background: #fff; font-size: 18px;
  cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  transition: 150ms ease;
}
.btn-icon:hover { background: #F1F5F9; }
.btn-icon:active { transform: scale(0.95); }

.loading-state { text-align: center; padding: 60px 0; }
.spinner {
  width: 28px; height: 28px;
  border: 3px solid #E2E8F0;
  border-top-color: #2563EB;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto;
}
@keyframes spin { to { transform: rotate(360deg); } }
.empty-state { text-align: center; padding: 60px 20px; color: #64748B; }

.summary-hero {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 16px;
}
.hero-score {
  display: flex;
  align-items: center;
  gap: 24px;
}
.score-ring { position: relative; width: 100px; height: 100px; flex-shrink: 0; }
.score-text {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
  color: #1E293B;
}
.hero-info h3 { font-size: 16px; color: #1E293B; margin-bottom: 6px; }
.grade { font-size: 14px; font-weight: 600; padding: 4px 12px; border-radius: 16px; }
.grade-excellent { background: #DCFCE7; color: #16A34A; }
.grade-good { background: #FEF3C7; color: #D97706; }
.grade-fair { background: #FFF7ED; color: #C2410C; }
.grade-poor { background: #FEE2E2; color: #DC2626; }

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}
.stat-value { font-size: 28px; font-weight: 700; margin-bottom: 4px; }
.stat-label { font-size: 13px; color: #64748B; }
.stat-card.high .stat-value { color: #22C55E; }
.stat-card.low .stat-value { color: #EF4444; }
.stat-card.total .stat-value { color: #2563EB; }

.top-dishes {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;
}
.top-dishes h4 { font-size: 15px; color: #1E293B; margin-bottom: 12px; }
.frequency-list { display: flex; flex-direction: column; gap: 8px; }
.freq-item { display: flex; align-items: center; gap: 10px; }
.freq-rank {
  width: 22px; height: 22px;
  background: #F1F5F9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  color: #475569;
}
.freq-name { font-size: 14px; color: #1E293B; min-width: 100px; }
.freq-bar-bg { flex: 1; height: 8px; background: #F1F5F9; border-radius: 4px; overflow: hidden; }
.freq-bar { height: 100%; background: #2563EB; border-radius: 4px; transition: width 300ms ease; }
.freq-count { font-size: 12px; color: #64748B; min-width: 30px; text-align: right; }

.suggestion-card {
  background: #FFF7ED;
  border: 1px solid #FED7AA;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  gap: 12px;
  align-items: flex-start;
}
.suggestion-icon { font-size: 18px; }
.suggestion-text { font-size: 14px; color: #9A3412; line-height: 1.6; }

@media (max-width: 600px) {
  .stats-grid { grid-template-columns: 1fr; }
  .hero-score { flex-direction: column; text-align: center; }
}
</style>
