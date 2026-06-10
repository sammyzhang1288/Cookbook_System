export const routes = [
  {
    path: '/',
    redirect: '/weekly-plan'
  },
  {
    path: '/weekly-plan',
    name: 'WeeklyPlan',
    component: () => import('./views/WeeklyPlanView.vue')
  },
  {
    path: '/dishes',
    name: 'DishManager',
    component: () => import('./views/DishManagerView.vue')
  },
  {
    path: '/nutrition',
    name: 'NutritionOverview',
    component: () => import('./views/NutritionView.vue')
  },
  {
    path: '/special-dates',
    name: 'SpecialDates',
    component: () => import('./views/SpecialDatesView.vue')
  }
]
