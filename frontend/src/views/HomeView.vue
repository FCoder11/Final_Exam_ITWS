<template>
  <div>
    <div class="hero">
      <div class="hero-content">
        <h1>Welcome to Marine Tank Manager</h1>
        <p>Track your reef tanks, fish species, and coral collections all in one place.</p>
        <div class="hero-actions">
          <RouterLink to="/tanks" class="btn btn-hero-primary">View Tanks</RouterLink>
          <RouterLink to="/fish" class="btn btn-hero-secondary">Browse Fish</RouterLink>
        </div>
      </div>
    </div>

    <div class="stats-section">
      <h2 class="section-title">Overview</h2>
      <div class="stats-grid">
        <RouterLink to="/tanks" class="stat-card stat-tanks">
          <div class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <rect x="2" y="6" width="20" height="14" rx="2" stroke="currentColor" stroke-width="2"/>
              <path d="M2 10H22" stroke="currentColor" stroke-width="2"/>
              <path d="M6 6V4M18 6V4" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </div>
          <div class="stat-body">
            <span class="stat-number">{{ stats.tanks }}</span>
            <span class="stat-label">Tanks</span>
          </div>
        </RouterLink>

        <RouterLink to="/fish" class="stat-card stat-fish">
          <div class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M20 12C20 12 17 8 12 8C7 8 4 12 4 12C4 12 7 16 12 16C17 16 20 12 20 12Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <circle cx="14" cy="12" r="1.5" fill="currentColor"/>
              <path d="M20 12L23 9M20 12L23 15" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </div>
          <div class="stat-body">
            <span class="stat-number">{{ stats.fish }}</span>
            <span class="stat-label">Fish</span>
          </div>
        </RouterLink>

        <RouterLink to="/corals" class="stat-card stat-corals">
          <div class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 20V12M12 12C12 12 8 10 8 6C8 4 10 3 12 5C14 3 16 4 16 6C16 10 12 12 12 12Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M8 20H16" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              <path d="M7 16C7 16 5 14 5 11M17 16C17 16 19 14 19 11" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </div>
          <div class="stat-body">
            <span class="stat-number">{{ stats.corals }}</span>
            <span class="stat-label">Corals</span>
          </div>
        </RouterLink>
      </div>
    </div>

    <div v-if="tanks.length > 0" class="tanks-overview">
      <h2 class="section-title">Your Tanks</h2>
      <div class="tank-cards">
        <div v-for="tank in tanks" :key="tank.id" class="tank-overview-card">
          <div class="tank-card-header">
            <h3>{{ tank.name }}</h3>
            <span class="badge" :class="tankBadgeClass(tank.tankType)">{{ formatTankType(tank.tankType) }}</span>
          </div>
          <div class="tank-card-stats">
            <div class="tc-stat">
              <span class="tc-val">{{ tank.volumeLiters ?? '—' }}</span>
              <span class="tc-lbl">Liters</span>
            </div>
            <div class="tc-stat">
              <span class="tc-val">{{ tank.waterTemperature != null ? tank.waterTemperature + '°C' : '—' }}</span>
              <span class="tc-lbl">Temp</span>
            </div>
            <div class="tc-stat">
              <span class="tc-val">{{ tank.salinity != null ? tank.salinity + ' ppt' : '—' }}</span>
              <span class="tc-lbl">Salinity</span>
            </div>
            <div class="tc-stat">
              <span class="tc-val">{{ fishCountFor(tank.id) }}</span>
              <span class="tc-lbl">Fish</span>
            </div>
            <div class="tc-stat">
              <span class="tc-val">{{ coralCountFor(tank.id) }}</span>
              <span class="tc-lbl">Corals</span>
            </div>
          </div>
          <p v-if="tank.description" class="tank-desc">{{ tank.description }}</p>
        </div>
      </div>
    </div>

    <div v-if="error" class="error-alert">{{ error }}</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { tankApi, fishApi, coralApi } from '../api/index.js'

const tanks = ref([])
const fish = ref([])
const corals = ref([])
const error = ref(null)

const stats = computed(() => ({
  tanks: tanks.value.length,
  fish: fish.value.length,
  corals: corals.value.length
}))

const fishCountFor = (tankId) => fish.value.filter(f => f.tankId === tankId).length
const coralCountFor = (tankId) => corals.value.filter(c => c.tankId === tankId).length

const tankBadgeClass = (type) => ({
  'REEF': 'badge-reef',
  'FOWLR': 'badge-fowlr',
  'FISH_ONLY': 'badge-fish'
}[type] || '')

const formatTankType = (type) => ({
  'REEF': 'Reef',
  'FOWLR': 'FOWLR',
  'FISH_ONLY': 'Fish Only'
}[type] || type || '—')

onMounted(async () => {
  try {
    const [tanksRes, fishRes, coralsRes] = await Promise.all([
      tankApi.getAll(),
      fishApi.getAll(),
      coralApi.getAll()
    ])
    tanks.value = tanksRes.data
    fish.value = fishRes.data
    corals.value = coralsRes.data
  } catch {
    error.value = 'Could not connect to the backend. Make sure the Spring Boot server is running on port 8080.'
  }
})
</script>

<style scoped>
.hero {
  background: linear-gradient(135deg, #03045e 0%, #0077b6 60%, #00b4d8 100%);
  border-radius: 20px;
  padding: 3.5rem 3rem;
  margin-bottom: 2.5rem;
  position: relative;
  overflow: hidden;
  color: white;
}

.hero-content {
  position: relative;
  z-index: 2;
}

.hero h1 {
  font-size: 2.2rem;
  font-weight: 800;
  line-height: 1.2;
  margin-bottom: 0.75rem;
}

.hero p {
  font-size: 1.05rem;
  opacity: 0.85;
  max-width: 520px;
  line-height: 1.6;
  margin-bottom: 1.75rem;
}

.hero-actions {
  display: flex;
  gap: 0.75rem;
}

.btn-hero-primary {
  background: white;
  color: var(--primary-dark);
  padding: 0.7rem 1.4rem;
  border-radius: 10px;
  font-size: 0.95rem;
  font-weight: 700;
  text-decoration: none;
  transition: all 0.2s;
}

.btn-hero-primary:hover {
  background: var(--accent);
  transform: translateY(-2px);
}

.btn-hero-secondary {
  background: rgba(255, 255, 255, 0.15);
  color: white;
  padding: 0.7rem 1.4rem;
  border-radius: 10px;
  font-size: 0.95rem;
  font-weight: 700;
  text-decoration: none;
  border: 1.5px solid rgba(255, 255, 255, 0.35);
  transition: all 0.2s;
}

.btn-hero-secondary:hover {
  background: rgba(255, 255, 255, 0.25);
}


.section-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--primary-dark);
  margin-bottom: 1rem;
}

.stats-section {
  margin-bottom: 2.5rem;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

.stat-card {
  background: white;
  border-radius: 14px;
  padding: 1.5rem;
  display: flex;
  align-items: center;
  gap: 1.2rem;
  box-shadow: var(--shadow);
  text-decoration: none;
  color: inherit;
  transition: all 0.2s;
  border: 2px solid transparent;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-lg);
}

.stat-tanks:hover { border-color: var(--primary); }
.stat-fish:hover  { border-color: var(--secondary); }
.stat-corals:hover { border-color: #e040fb; }

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon svg {
  width: 28px;
  height: 28px;
}

.stat-tanks .stat-icon { background: #e0f0ff; color: var(--primary); }
.stat-fish .stat-icon  { background: #e0f9ff; color: var(--secondary); }
.stat-corals .stat-icon { background: #fce4ff; color: #ab47bc; }

.stat-body {
  display: flex;
  flex-direction: column;
}

.stat-number {
  font-size: 2.2rem;
  font-weight: 800;
  color: var(--primary-dark);
  line-height: 1;
}

.stat-label {
  font-size: 0.85rem;
  color: var(--text-muted);
  font-weight: 500;
  margin-top: 0.25rem;
}

.tanks-overview { margin-bottom: 2rem; }

.tank-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1rem;
}

.tank-overview-card {
  background: white;
  border-radius: 14px;
  padding: 1.25rem 1.5rem;
  box-shadow: var(--shadow);
  border-left: 4px solid var(--primary);
}

.tank-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.tank-card-header h3 {
  font-size: 1rem;
  font-weight: 700;
  color: var(--primary-dark);
}

.tank-card-stats {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
  margin-bottom: 0.75rem;
}

.tc-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.tc-val {
  font-size: 1.05rem;
  font-weight: 700;
  color: var(--primary-dark);
}

.tc-lbl {
  font-size: 0.72rem;
  color: var(--text-muted);
  font-weight: 500;
}

.tank-desc {
  font-size: 0.83rem;
  color: var(--text-muted);
  line-height: 1.5;
  border-top: 1px solid var(--border);
  padding-top: 0.6rem;
  margin-top: 0.25rem;
}
</style>
