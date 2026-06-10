<template>
  <div class="special-dates-page">
    <div class="page-header">
      <h2>特殊日期</h2>
      <button class="btn-primary" @click="showForm = true">+ 新增</button>
    </div>

    <!-- 加载 -->
    <div v-if="loading" class="loading-state"><div class="spinner"></div></div>

    <!-- 空状态 -->
    <div v-else-if="dates.length === 0" class="empty-state">
      <div class="empty-icon">📅</div>
      <p>还没有特殊日期</p>
      <span class="empty-hint">添加生日、纪念日等，周计划生成时会自动加菜</span>
    </div>

    <!-- 日期列表 -->
    <div v-else class="dates-list">
      <div v-for="date in sortedDates" :key="date.id" class="date-card">
        <div class="date-left">
          <div class="date-calendar">
            <span class="date-month">{{ getMonth(date.specialDate) }}</span>
            <span class="date-day">{{ getDay(date.specialDate) }}</span>
          </div>
        </div>
        <div class="date-info">
          <div class="date-info-header">
            <span class="date-label">{{ date.label }}</span>
            <span :class="['date-type', 'type-' + date.type]">{{ typeLabel(date.type) }}</span>
          </div>
          <div class="date-weekday">{{ getWeekday(date.specialDate) }}</div>
        </div>
        <div class="date-importance">
          <span v-for="i in 5" :key="i" :class="['imp-star', { filled: i <= date.importance }]">★</span>
        </div>
        <button class="btn-delete" @click="deleteDate(date.id)">✕</button>
      </div>
    </div>

    <!-- 新增弹窗 -->
    <div v-if="showForm" class="modal-overlay" @click.self="showForm = false">
      <div class="modal">
        <h3>新增特殊日期</h3>
        <form @submit.prevent="saveDate">
          <div class="form-group">
            <label>日期</label>
            <input v-model="form.specialDate" type="date" required />
          </div>
          <div class="form-group">
            <label>类型</label>
            <select v-model="form.type">
              <option value="birthday">生日</option>
              <option value="anniversary">纪念日</option>
              <option value="other">其他</option>
            </select>
          </div>
          <div class="form-group">
            <label>标签</label>
            <input v-model="form.label" placeholder="如：妈妈生日、结婚纪念日" required />
          </div>
          <div class="form-group">
            <label>重要程度</label>
            <div class="importance-selector">
              <button
                v-for="i in 5"
                :key="i"
                :class="{ active: form.importance >= i }"
                type="button"
                @click="form.importance = i"
              >★</button>
            </div>
          </div>
          <div class="form-actions">
            <button type="button" class="btn-outline" @click="showForm = false">取消</button>
            <button type="submit" class="btn-primary">新增</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { specialDateApi } from '../api/index.js'

const loading = ref(false)
const dates = ref([])
const showForm = ref(false)
const form = ref({
  specialDate: new Date().toISOString().split('T')[0],
  type: 'birthday',
  label: '',
  importance: 3
})

const sortedDates = computed(() => {
  return [...dates.value].sort((a, b) => a.specialDate.localeCompare(b.specialDate))
})

function getMonth(dateStr) {
  const d = new Date(dateStr)
  return `${d.getMonth() + 1}月`
}
function getDay(dateStr) {
  const d = new Date(dateStr)
  return d.getDate()
}
function getWeekday(dateStr) {
  const d = new Date(dateStr)
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[d.getDay()]
}
function typeLabel(type) {
  const labels = { birthday: '生日', anniversary: '纪念日', other: '其他' }
  return labels[type] || type
}

async function loadDates() {
  loading.value = true
  try {
    const res = await specialDateApi.list()
    dates.value = res.data || []
  } catch { dates.value = [] }
  finally { loading.value = false }
}

async function saveDate() {
  try {
    await specialDateApi.create(form.value)
    showForm.value = false
    loadDates()
  } catch (e) {
    alert('保存失败：' + (e.response?.data?.error || e.message))
  }
}

async function deleteDate(id) {
  if (!confirm('确定删除吗？')) return
  try {
    await specialDateApi.delete(id)
    loadDates()
  } catch (e) {
    alert('删除失败')
  }
}

onMounted(loadDates)
</script>

<style scoped>
.special-dates-page {
  font-family: 'Nunito', -apple-system, sans-serif;
  max-width: 700px;
  margin: 0 auto;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.page-header h2 { font-size: 22px; color: #1E293B; }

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
.empty-icon { font-size: 48px; margin-bottom: 12px; }
.empty-hint { display: block; font-size: 13px; color: #94A3B8; margin-top: 6px; }

.dates-list { display: flex; flex-direction: column; gap: 10px; }

.date-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  transition: 150ms ease;
}
.date-card:hover { box-shadow: 0 0 0 1px #2563EB; }

.date-left { flex-shrink: 0; }
.date-calendar {
  width: 60px;
  text-align: center;
  background: #F1F5F9;
  border-radius: 6px;
  overflow: hidden;
}
.date-month {
  display: block;
  font-size: 11px;
  padding: 3px 0;
  background: #2563EB;
  color: #fff;
  font-weight: 600;
}
.date-day {
  display: block;
  font-size: 22px;
  font-weight: 700;
  padding: 4px 0;
  color: #1E293B;
}

.date-info { flex: 1; }
.date-info-header { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.date-label { font-size: 16px; font-weight: 600; color: #1E293B; }
.date-type { font-size: 11px; padding: 2px 8px; border-radius: 4px; font-weight: 600; }
.type-birthday { background: #FDF2F8; color: #BE185D; }
.type-anniversary { background: #FEF3C7; color: #B45309; }
.type-other { background: #F1F5F9; color: #475569; }
.date-weekday { font-size: 13px; color: #94A3B8; }

.date-importance { display: flex; gap: 2px; }
.imp-star { font-size: 14px; color: #E2E8F0; }
.imp-star.filled { color: #F59E0B; }

.btn-delete {
  width: 28px; height: 28px;
  border: none; border-radius: 4px;
  background: transparent;
  cursor: pointer;
  font-size: 14px;
  color: #CBD5E1;
  transition: 150ms ease;
  display: flex; align-items: center; justify-content: center;
}
.btn-delete:hover { background: #FEE2E2; color: #DC2626; }

/* 弹窗 */
.modal-overlay {
  position: fixed; inset: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  align-items: center; justify-content: center;
  z-index: 100;
}
.modal {
  background: #fff;
  border-radius: 10px;
  padding: 28px;
  width: 420px;
  max-width: 90vw;
}
.modal h3 { font-size: 20px; margin-bottom: 20px; color: #1E293B; }
.form-group { margin-bottom: 16px; }
.form-group label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 4px; color: #475569; }
.form-group input, .form-group select {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #E2E8F0;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
}
.form-group input:focus, .form-group select:focus { border-color: #2563EB; box-shadow: 0 0 0 3px rgba(37,99,235,0.1); }
.importance-selector { display: flex; gap: 4px; }
.importance-selector button {
  flex: 1;
  padding: 8px 0;
  border: 1px solid #E2E8F0;
  border-radius: 4px;
  background: #fff;
  cursor: pointer;
  font-size: 18px;
  transition: 150ms ease;
}
.importance-selector button.active { background: #FEF3C7; border-color: #F59E0B; color: #B45309; }
.form-actions { display: flex; justify-content: flex-end; gap: 8px; margin-top: 20px; }
.btn-primary {
  padding: 8px 20px;
  background: #2563EB;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}
.btn-primary:hover { background: #1D4ED8; }
.btn-outline {
  padding: 8px 20px;
  background: #fff;
  color: #2563EB;
  border: 1px solid #2563EB;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}
.btn-outline:hover { background: #EFF6FF; }
</style>
