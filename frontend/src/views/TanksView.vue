<template>
  <div>
    <div class="view-header">
      <div>
        <h1>Marine Tanks</h1>
        <p>Manage your aquarium systems</p>
      </div>
      <button class="btn btn-primary" @click="openAddModal">+ Add Tank</button>
    </div>

    <div class="search-bar">
      <input v-model="search" type="text" placeholder="Search tanks by name..." />
    </div>

    <div v-if="error" class="error-alert">{{ error }}</div>

    <div v-if="loading" class="loading-state">Loading tanks...</div>

    <div v-else class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>Name</th>
            <th>Type</th>
            <th>Volume (L)</th>
            <th>Temperature</th>
            <th>Salinity</th>
            <th>Setup Date</th>
            <th>Description</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="tank in filteredTanks" :key="tank.id">
            <td><strong>{{ tank.name }}</strong></td>
            <td>
              <span v-if="tank.tankType" class="badge" :class="tankBadgeClass(tank.tankType)">
                {{ formatTankType(tank.tankType) }}
              </span>
              <span v-else>—</span>
            </td>
            <td>{{ tank.volumeLiters ?? '—' }}</td>
            <td>{{ tank.waterTemperature != null ? tank.waterTemperature + ' °C' : '—' }}</td>
            <td>{{ tank.salinity != null ? tank.salinity + ' ppt' : '—' }}</td>
            <td>{{ tank.setupDate ?? '—' }}</td>
            <td class="desc-cell">{{ tank.description ?? '—' }}</td>
            <td class="actions">
              <button class="btn btn-sm btn-secondary" @click="openEditModal(tank)">Edit</button>
              <button class="btn btn-sm btn-danger" @click="deleteTank(tank.id)">Delete</button>
            </td>
          </tr>
          <tr v-if="filteredTanks.length === 0">
            <td colspan="8" class="empty-state">
              {{ tanks.length === 0 ? 'No tanks yet. Add your first marine aquarium!' : 'No tanks match your search.' }}
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">
          <h2>{{ editingTank ? 'Edit Tank' : 'Add New Tank' }}</h2>
          <button class="close-btn" @click="closeModal">&times;</button>
        </div>
        <form @submit.prevent="saveTank" class="form">
          <div class="form-group">
            <label>Name *</label>
            <input v-model="form.name" type="text" required placeholder="e.g. Red Sea Nano Reef" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>Tank Type</label>
              <select v-model="form.tankType">
                <option value="">Select type...</option>
                <option value="REEF">Reef</option>
                <option value="FOWLR">FOWLR</option>
                <option value="FISH_ONLY">Fish Only</option>
              </select>
            </div>
            <div class="form-group">
              <label>Volume (Liters)</label>
              <input v-model.number="form.volumeLiters" type="number" step="0.1" min="0" placeholder="e.g. 200" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>Temperature (°C)</label>
              <input v-model.number="form.waterTemperature" type="number" step="0.1" placeholder="e.g. 26.5" />
            </div>
            <div class="form-group">
              <label>Salinity (ppt)</label>
              <input v-model.number="form.salinity" type="number" step="0.1" placeholder="e.g. 35.0" />
            </div>
          </div>
          <div class="form-group">
            <label>Setup Date</label>
            <input v-model="form.setupDate" type="date" />
          </div>
          <div class="form-group">
            <label>Description</label>
            <textarea v-model="form.description" rows="3" placeholder="Describe your tank setup..."></textarea>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeModal">Cancel</button>
            <button type="submit" class="btn btn-primary">{{ editingTank ? 'Save Changes' : 'Create Tank' }}</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { tankApi } from '../api/index.js'

const tanks = ref([])
const loading = ref(false)
const error = ref(null)
const search = ref('')
const showModal = ref(false)
const editingTank = ref(null)

const form = reactive({
  name: '',
  tankType: '',
  volumeLiters: null,
  waterTemperature: null,
  salinity: null,
  setupDate: '',
  description: ''
})

const filteredTanks = computed(() =>
  tanks.value.filter(t => t.name.toLowerCase().includes(search.value.toLowerCase()))
)

const tankBadgeClass = (type) => ({ REEF: 'badge-reef', FOWLR: 'badge-fowlr', FISH_ONLY: 'badge-fish' }[type] || '')
const formatTankType = (type) => ({ REEF: 'Reef', FOWLR: 'FOWLR', FISH_ONLY: 'Fish Only' }[type] || type)

const fetchTanks = async () => {
  loading.value = true
  error.value = null
  try {
    const res = await tankApi.getAll()
    tanks.value = res.data
  } catch {
    error.value = 'Failed to load tanks. Is the backend running on port 8080?'
  } finally {
    loading.value = false
  }
}

const resetForm = () => Object.assign(form, {
  name: '', tankType: '', volumeLiters: null,
  waterTemperature: null, salinity: null, setupDate: '', description: ''
})

const openAddModal = () => {
  editingTank.value = null
  resetForm()
  showModal.value = true
}

const openEditModal = (tank) => {
  editingTank.value = tank
  Object.assign(form, {
    name: tank.name,
    tankType: tank.tankType ?? '',
    volumeLiters: tank.volumeLiters,
    waterTemperature: tank.waterTemperature,
    salinity: tank.salinity,
    setupDate: tank.setupDate ?? '',
    description: tank.description ?? ''
  })
  showModal.value = true
}

const closeModal = () => { showModal.value = false; editingTank.value = null }

const saveTank = async () => {
  const payload = {
    name: form.name,
    tankType: form.tankType || null,
    volumeLiters: form.volumeLiters || null,
    waterTemperature: form.waterTemperature || null,
    salinity: form.salinity || null,
    setupDate: form.setupDate || null,
    description: form.description || null
  }
  try {
    if (editingTank.value) {
      await tankApi.update(editingTank.value.id, payload)
    } else {
      await tankApi.create(payload)
    }
    closeModal()
    fetchTanks()
  } catch {
    error.value = 'Failed to save tank. Please try again.'
  }
}

const deleteTank = async (id) => {
  if (!confirm('Delete this tank? All fish and corals assigned to it will also be deleted.')) return
  try {
    await tankApi.delete(id)
    fetchTanks()
  } catch {
    error.value = 'Failed to delete tank.'
  }
}

onMounted(fetchTanks)
</script>

<style scoped>
.desc-cell {
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: var(--text-muted);
  font-size: 0.83rem;
}
</style>
