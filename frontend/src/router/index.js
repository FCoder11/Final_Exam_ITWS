import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import TanksView from '../views/TanksView.vue'
import FishView from '../views/FishView.vue'
import CoralsView from '../views/CoralsView.vue'

const routes = [
  { path: '/', component: HomeView },
  { path: '/tanks', component: TanksView },
  { path: '/fish', component: FishView },
  { path: '/corals', component: CoralsView }
]

export default createRouter({
  history: createWebHistory(),
  routes
})
