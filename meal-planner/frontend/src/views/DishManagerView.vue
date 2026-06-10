<template>
  <div class="dish-manager-page">
    <div class="page-header">
      <h2>菜品管理</h2>
      <div class="header-actions">
        <div class="search-bar">
          <input v-model="searchKeyword" placeholder="搜索菜品..." @input="onSearch" />
        </div>
        <button class="btn-primary" @click="showForm = true; editingDish = null; form = createEmptyForm()">+ 新增菜品</button>
      </div>
    </div>

    <!-- 分类筛选 -->
    <div class="category-tabs">
      <button
        v-for="cat in categories"
        :key="cat.value"
        :class="['tab-btn', { active: selectedCategory === cat.value }]"
        @click="selectedCategory = cat.value; loadDishes()"
      >{{ cat.label }}</button>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state"><div class="spinner"></div></div>

    <!-- 空状态 -->
    <div v-else-if="dishes.length === 0" class="empty-state">
      <p>还没有菜品，点击右上角「新增菜品」开始添加</p>
    </div>

    <!-- 菜品网格 -->
    <div v-else class="dish-grid">
      <div v-for="dish in dishes" :key="dish.id" class="dish-card">
        <div class="dish-card-header">
          <span class="dish-card-category" :class="'cat-' + dish.category">{{ categoryLabel(dish.category) }}</span>
          <div class="dish-card-actions">
            <button class="btn-action" @click="editDish(dish)" title="编辑">&#9998;</button>
            <button class="btn-action danger" @click="deleteDish(dish.id)" title="删除">&#10005;</button>
          </div>
        </div>
        <h3 class="dish-card-name">{{ dish.name }}</h3>
        <div class="dish-card-meta">
          <div class="meta-item">
            <span class="meta-label">熟练度</span>
            <div class="stars">
              <span v-for="i in 5" :key="i" :class="i <= dish.skillLevel ? 'star-filled' : 'star-empty'">&#9733;</span>
            </div>
            <span class="meta-value">{{ dish.skillLevel }}/5</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">好吃度</span>
            <div class="stars">
              <span v-for="i in 5" :key="i" :class="i <= dish.tasteScore ? 'star-filled' : 'star-empty'">&#9733;</span>
            </div>
            <span class="meta-value">{{ dish.tasteScore }}/5</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">健康</span>
            <span :class="['health-badge', healthClass(dish.healthScore)]">{{ healthLabel(dish.healthScore) }}</span>
          </div>
          <div class="meta-item" v-if="dish.cookingTime">
            <span class="meta-label">烹饪</span>
            <span class="meta-value">{{ dish.cookingTime }}min</span>
          </div>
        </div>
        <div class="dish-card-tags" v-if="dish.tags">
          <span v-for="tag in dish.tags.split(',')" :key="tag" class="tag">{{ tag.trim() }}</span>
        </div>
        <div class="dish-card-source">
          <span :class="['source-badge', dish.source]">{{ dish.source === "private" ? "私房菜" : "通用菜谱" }}</span>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="total > pageSize" class="pagination">
      <button :disabled="current === 1" @click="changePage(current - 1)">上一页</button>
      <span class="page-info">{{ current }} / {{ totalPages }}</span>
      <button :disabled="current === totalPages" @click="changePage(current + 1)">下一页</button>
    </div>

    <!-- 新增/编辑弹窗 -->
    <div v-if="showForm" class="modal-overlay" @click.self="showForm = false">
      <div class="modal">
        <h3>{{ editingDish ? "编辑菜品" : "新增菜品" }}</h3>
        <form @submit.prevent="saveDish">
          <div class="form-group">
            <label>菜品名称</label>
            <input v-model="form.name" required placeholder="如：番茄炒蛋" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>分类</label>
              <select v-model="form.category">
                <option value="breakfast">早餐</option>
                <option value="meat">荤菜</option>
                <option value="vegetable">素菜</option>
                <option value="soup">汤</option>
                <option value="staple">主食</option>
              </select>
            </div>
            <div class="form-group">
              <label>烹饪时间(分钟)</label>
              <input v-model.number="form.cookingTime" type="number" placeholder="30" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>熟练度 (1-5)</label>
              <div class="score-selector">
                <button v-for="i in 5" :key="i" :class="{ active: form.skillLevel >= i }" type="button" @click="form.skillLevel = i">{{ i }}</button>
              </div>
            </div>
            <div class="form-group">
              <label>好吃度 (1-5)</label>
              <div class="score-selector">
                <button v-for="i in 5" :key="i" :class="{ active: form.tasteScore >= i }" type="button" @click="form.tasteScore = i">{{ i }}</button>
              </div>
            </div>
            <div class="form-group">
              <label>健康评分 (1-5)</label>
              <div class="score-selector">
                <button v-for="i in 5" :key="i" :class="{ active: form.healthScore >= i }" type="button" @click="form.healthScore = i">{{ i }}</button>
              </div>
            </div>
          </div>
          <div class="form-group">
            <label>标签（逗号分隔）</label>
            <input v-model="form.tags" placeholder="如：清淡, 高蛋白, 快手菜" />
          </div>
          <div class="form-group">
            <label>来源</label>
            <select v-model="form.source">
              <option value="private">私房菜</option>
              <option value="general">通用菜谱</option>
            </select>
          </div>
          <div class="form-actions">
            <button type="button" class="btn-outline" @click="showForm = false">取消</button>
            <button type="submit" class="btn-primary">{{ editingDish ? "保存" : "新增" }}</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { dishApi } from '../api/index.js'

const dishes = ref([])
const loading = ref(false)
const current = ref(1)
const total = ref(0)
const pageSize = ref(20)
const searchKeyword = ref('')
const selectedCategory = ref('')

const categories = [
  { value: '', label: '全部' },
  { value: 'breakfast', label: '早餐' },
  { value: 'meat', label: '荤菜' },
  { value: 'vegetable', label: '素菜' },
  { value: 'soup', label: '汤' },
  { value: 'staple', label: '主食' }
]

const showForm = ref(false)
const editingDish = ref(null)
const form = ref(createEmptyForm())

function createEmptyForm() {
  return {
    name: '',
    category: 'meat',
    healthScore: 3,
    skillLevel: 3,
    tasteScore: 3,
    cookingTime: 30,
    tags: '',
    source: 'private'
  }
}

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

let searchTimer = null
function onSearch() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => { current.value = 1; loadDishes() }, 300)
}

async function loadDishes() {
  loading.value = true
  try {
    const res = await dishApi.page({
      current: current.value,
      size: pageSize.value,
      category: selectedCategory.value || undefined,
      keyword: searchKeyword.value || undefined
    })
    dishes.value = res.data.records || []
    total.value = res.data.total || 0
    current.value = res.data.current || 1
  } catch { dishes.value = []; total.value = 0 }
  finally { loading.value = false }
}

function changePage(page) {
  current.value = page
  loadDishes()
}

function editDish(dish) {
  editingDish.value = dish
  form.value = { ...dish }
  showForm.value = true
}

async function saveDish() {
  try {
    if (editingDish.value) {
      await dishApi.update(editingDish.value.id, form.value)
    } else {
      await dishApi.create(form.value)
    }
    showForm.value = false
    loadDishes()
  } catch (e) {
    alert('保存失败：' + (e.response?.data?.error || e.message))
  }
}

async function deleteDish(id) {
  if (!confirm('确定删除这道菜吗？')) return
  try {
    await dishApi.delete(id)
    loadDishes()
  } catch (e) {
    alert('删除失败：' + (e.response?.data?.error || e.message))
  }
}

function categoryLabel(cat) {
  const labels = { breakfast: '早餐', meat: '荤菜', vegetable: '素菜', soup: '汤', staple: '主食' }
  return labels[cat] || cat
}

function healthClass(score) {
  if (score >= 4) return 'health-high'
  if (score >= 3) return 'health-mid'
  return 'health-low'
}

function healthLabel(score) {
  if (score >= 4) return '健康'
  if (score >= 3) return '一般'
  return '欠佳'
}

onMounted(loadDishes)
</script>

<style scoped>
.dish-manager-page {
  font-family: 'Nunito', -apple-system, sans-serif;
  max-width: 1200px;
  margin: 0 auto;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}
.page-header h2 { font-size: 22px; color: #1E293B; }
.header-actions { display: flex; gap: 12px; align-items: center; }
.search-bar input {
  padding: 8px 14px;
  border: 1px solid #E2E8F0;
  border-radius: 6px;
  font-size: 14px;
  width: 200px;
  outline: none;
  transition: 150ms ease;
}
.search-bar input:focus { border-color: #2563EB; box-shadow: 0 0 0 3px rgba(37,99,235,0.1); }

.category-tabs {
  display: flex;
  gap: 6px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.tab-btn {
  padding: 6px 16px;
  border: 1px solid #E2E8F0;
  border-radius: 16px;
  background: #fff;
  font-size: 13px;
  cursor: pointer;
  transition: 150ms ease;
}
.tab-btn:hover { border-color: #2563EB; color: #2563EB; }
.tab-btn.active { background: #2563EB; color: #fff; border-color: #2563EB; }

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

.dish-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 12px;
}
.dish-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  transition: 150ms ease;
}
.dish-card:hover { box-shadow: 0 0 0 1px #2563EB; }
.dish-card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.dish-card-category {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 600;
}
.cat-breakfast { background: #FFF7ED; color: #C2410C; }
.cat-meat { background: #FEE2E2; color: #991B1B; }
.cat-vegetable { background: #DCFCE7; color: #166534; }
.cat-soup { background: #DBEAFE; color: #1E3A5F; }
.cat-staple { background: #FEF3C7; color: #92400E; }

.dish-card-actions { display: flex; gap: 4px; }
.btn-action {
  width: 28px; height: 28px;
  border: none;
  border-radius: 4px;
  background: #F1F5F9;
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: 150ms ease;
}
.btn-action:hover { background: #DBEAFE; color: #2563EB; }
.btn-action.danger:hover { background: #FEE2E2; color: #DC2626; }

.dish-card-name { font-size: 17px; font-weight: 600; color: #1E293B; margin-bottom: 10px; }
.dish-card-meta { display: grid; grid-template-columns: 1fr 1fr; gap: 6px; margin-bottom: 10px; }
.meta-item { display: flex; align-items: center; gap: 4px; font-size: 12px; }
.meta-label { color: #94A3B8; }
.meta-value { font-weight: 600; color: #1E293B; }
.stars { display: inline-flex; gap: 1px; }
.star-filled { color: #F59E0B; font-size: 14px; }
.star-empty { color: #D1D5DB; font-size: 14px; }
.health-badge { font-size: 11px; padding: 1px 6px; border-radius: 4px; font-weight: 600; }
.health-high { background: #DCFCE7; color: #16A34A; }
.health-mid { background: #FEF3C7; color: #D97706; }
.health-low { background: #FEE2E2; color: #DC2626; }

.dish-card-tags { display: flex; gap: 4px; flex-wrap: wrap; margin-bottom: 8px; }
.tag { font-size: 11px; padding: 2px 8px; background: #F1F5F9; border-radius: 4px; color: #475569; }
.dish-card-source { margin-top: 4px; }
.source-badge { font-size: 11px; padding: 2px 8px; border-radius: 4px; background: #EFF6FF; color: #2563EB; }

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  margin-top: 24px;
}
.pagination button {
  padding: 6px 16px;
  border: 1px solid #E2E8F0;
  border-radius: 6px;
  background: #fff;
  cursor: pointer;
  transition: 150ms ease;
}
.pagination button:hover:not(:disabled) { border-color: #2563EB; color: #2563EB; }
.pagination button:disabled { opacity: 0.4; cursor: default; }
.page-info { font-size: 14px; color: #64748B; }

/* 弹窗 */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}
.modal {
  background: #fff;
  border-radius: 10px;
  padding: 28px;
  width: 520px;
  max-width: 90vw;
  max-height: 85vh;
  overflow-y: auto;
}
.modal h3 { font-size: 20px; margin-bottom: 20px; color: #1E293B; }
.form-group { margin-bottom: 14px; }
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
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.score-selector { display: flex; gap: 4px; }
.score-selector button {
  flex: 1;
  padding: 6px 0;
  border: 1px solid #E2E8F0;
  border-radius: 4px;
  background: #fff;
  cursor: pointer;
  font-size: 13px;
  transition: 150ms ease;
}
.score-selector button.active { background: #2563EB; color: #fff; border-color: #2563EB; }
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

@media (max-width: 600px) {
  .dish-grid { grid-template-columns: 1fr; }
  .page-header { flex-direction: column; align-items: stretch; }
  .header-actions { flex-direction: column; }
  .search-bar input { width: 100%; }
  .form-row { grid-template-columns: 1fr; }
}
</style>