import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/problem/list'
  },
  {
    path: '/problem/list',
    name: 'ProblemList',
    component: () => import('../views/ProblemList.vue')
  },
  {
    path: '/problem/:id',
    name: 'ProblemDetail',
    component: () => import('../views/ProblemDetail.vue')
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/Admin.vue')
  },
  {
    path: '/contest/list',
    name: 'ContestList',
    component: () => import('../views/ContestList.vue')
  },
  {
    path: '/contest/:id',
    name: 'ContestDetail',
    component: () => import('../views/ContestDetail.vue')
  },
  {
    path: '/contest/:id/exam',
    name: 'ContestExam',
    component: () => import('../views/ContestExam.vue')
  },
  {
    path: '/admin/contest',
    name: 'AdminContest',
    component: () => import('../views/AdminContest.vue')
  },
  {
    path: '/admin/contest/:id/results',
    name: 'AdminContestResults',
    component: () => import('../views/AdminContestResults.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
