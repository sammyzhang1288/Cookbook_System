import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// ===== 菜品 API =====
export const dishApi = {
  page(params) { return api.get('/dishes', { params }) },
  getById(id) { return api.get(`/dishes/${id}`) },
  create(data) { return api.post('/dishes', data) },
  update(id, data) { return api.put(`/dishes/${id}`, data) },
  delete(id) { return api.delete(`/dishes/${id}`) }
}

// ===== 周计划 API =====
export const planApi = {
  generate(data) { return api.post('/plans/generate', data) },
  getById(id) { return api.get(`/plans/${id}`) },
  getByWeek(weekStart) { return api.get('/plans/by-week', { params: { weekStart } }) },
  refreshMeal(planId, dayOfWeek, mealType, mood) {
    return api.post(`/plans/${planId}/refresh`, null, { params: { dayOfWeek, mealType, mood } })
  },
  confirm(planId) { return api.post(`/plans/${planId}/confirm`) }
}

// ===== 营养 API =====
export const nutritionApi = {
  getSummary(planId) { return api.get(`/nutrition/${planId}`) }
}

// ===== 特殊日期 API =====
export const specialDateApi = {
  list() { return api.get('/special-dates') },
  create(data) { return api.post('/special-dates', data) },
  delete(id) { return api.delete(`/special-dates/${id}`) }
}
