<template>
  <div>
    <div class="view-header">
      <div>
        <h1>Marine Fish</h1>
        <p>Manage the fish in your aquariums</p>
      </div>
      <button class="btn btn-primary" @click="openAddModal">+ Add Fish</button>
    </div>

    <div class="toolbar">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="Search fish by name or species..." />
      </div>
      <select v-model="filterTank" class="filter-select">
        <option value="">All Tanks</option>
        <option v-for="tank in tanks" :key="tank.id" :value="tank.id">{{ tank.name }}</option>
      </select>
    </div>

    <div v-if="error" class="error-alert">{{ error }}</div>
    <div v-if="loading" class="loading-state">Loading fish...</div>

    <div v-else class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>Name</th>
            <th>Species</th>
            <th>Care Level</th>
            <th>Max Size</th>
            <th>Tank</th>
            <th>Description</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="f in filteredFish" :key="f.id">
            <td><strong>{{ f.name }}</strong></td>
            <td><em>{{ f.species ?? '—' }}</em></td>
            <td>
              <span v-if="f.careLevel" class="badge" :class="careBadgeClass(f.careLevel)">
                {{ formatCareLevel(f.careLevel) }}
              </span>
              <span v-else>—</span>
            </td>
            <td>{{ f.maxSizeCm != null ? f.maxSizeCm + ' cm' : '—' }}</td>
            <td>
              <span v-if="f.tankName" class="tank-chip">{{ f.tankName }}</span>
              <span v-else class="text-muted">Unassigned</span>
            </td>
            <td class="desc-cell">{{ f.description ?? '—' }}</td>
            <td class="actions">
              <button class="btn btn-sm btn-secondary" @click="openEditModal(f)">Edit</button>
              <button class="btn btn-sm btn-danger" @click="deleteFish(f.id)">Delete</button>
            </td>
          </tr>
          <tr v-if="filteredFish.length === 0">
            <td colspan="7" class="empty-state">
              {{ fish.length === 0 ? 'No fish yet. Add your first fish!' : 'No fish match your filters.' }}
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">
          <h2>{{ editingFish ? 'Edit Fish' : 'Add New Fish' }}</h2>
          <button class="close-btn" @click="closeModal">&times;</button>
        </div>
        <form @submit.prevent="saveFish" class="form">
          <div class="form-row">
            <div class="form-group">
              <label>Name *</label>
              <input v-model="form.name" type="text" required placeholder="e.g. Nemo" />
            </div>
            <div class="form-group">
              <label>Species</label>
              <input v-model="form.species" type="text" placeholder="e.g. Amphiprion ocellaris" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>Care Level</label>
              <select v-model="form.careLevel">
                <option value="">Select level...</option>
                <option value="BEGINNER">Beginner</option>
                <option value="INTERMEDIATE">Intermediate</option>
                <option value="EXPERT">Expert</option>
              </select>
            </div>
            <div class="form-group">
              <label>Max Size (cm)</label>
              <input v-model.number="form.maxSizeCm" type="number" step="0.1" min="0" placeholder="e.g. 11" />
            </div>
          </div>
          <div class="form-group">
            <label>Assign to Tank</label>
            <select v-model="form.tankId">
              <option :value="null">— No tank —</option>
              <option v-for="tank in tanks" :key="tank.id" :value="tank.id">{{ tank.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>Description</label>
            <textarea v-model="form.description" rows="3" placeholder="Notes about this fish..."></textarea>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeModal">Cancel</button>
            <button type="submit" class="btn btn-primary">{{ editingFish ? 'Save Changes' : 'Add Fish' }}</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { fishApi, tankApi } from '../api/index.js'

const fish = ref([])
const tanks = ref([])
const loading = ref(false)
const error = ref(null)
const search = ref('')
const filterTank = ref('')
const showModal = ref(false)
const editingFish = ref(null)

const form = reactive({
  name: '',
  species: '',
  careLevel: '',
  maxSizeCm: null,
  tankId: null,
  description: ''
})

const filteredFish = computed(() => fish.value.filter(f => {
  const matchSearch = f.name.toLowerCase().includes(search.value.toLowerCase()) ||
    (f.species ?? '').toLowerCase().includes(search.value.toLowerCase())
  const matchTank = filterTank.value === '' || f.tankId === filterTank.value
  return matchSearch && matchTank
}))

const careBadgeClass = (level) => ({
  BEGINNER: 'badge-beginner',
  INTERMEDIATE: 'badge-intermediate',
  EXPERT: 'badge-expert'
}[level] || '')

const formatCareLevel = (level) => ({
  BEGINNER: 'Beginner',
  INTERMEDIATE: 'Intermediate',
  EXPERT: 'Expert'
}[level] || level)

const fetchAll = async () => {
  loading.value = true
  error.value = null
  try {
    const [fishRes, tanksRes] = await Promise.all([fishApi.getAll(), tankApi.getAll()])
    fish.value = fishRes.data
    tanks.value = tanksRes.data
  } catch {
    error.value = 'Failed to load data. Is the backend running on port 8080?'
  } finally {
    loading.value = false
  }
}

const resetForm = () => Object.assign(form, { name: '', species: '', careLevel: '', maxSizeCm: null, tankId: null, description: '' })

const openAddModal = () => { editingFish.value = null; resetForm(); showModal.value = true }

const openEditModal = (f) => {
  editingFish.value = f
  Object.assign(form, {
    name: f.name,
    species: f.species ?? '',
    careLevel: f.careLevel ?? '',
    maxSizeCm: f.maxSizeCm,
    tankId: f.tankId ?? null,
    description: f.description ?? ''
  })
  showModal.value = true
}

const closeModal = () => { showModal.value = false; editingFish.value = null }

const saveFish = async () => {
  const payload = {
    name: form.name,
    species: form.species || null,
    careLevel: form.careLevel || null,
    maxSizeCm: form.maxSizeCm || null,
    tankId: form.tankId || null,
    description: form.description || null
  }
  try {
    if (editingFish.value) {
      await fishApi.update(editingFish.value.id, payload)
    } else {
      await fishApi.create(payload)
    }
    closeModal()
    fetchAll()
  } catch {
    error.value = 'Failed to save fish. Please try again.'
  }
}

const deleteFish = async (id) => {
  if (!confirm('Delete this fish?')) return
  try {
    await fishApi.delete(id)
    fetchAll()
  } catch {
    error.value = 'Failed to delete fish.'
  }
}

onMounted(fetchAll)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
  align-items: center;
}

.toolbar .search-bar {
  margin: 0;
  flex: 1;
}

.filter-select {
  padding: 0.55rem 1rem;
  border: 1.5px solid var(--border);
  border-radius: 8px;
  font-size: 0.9rem;
  font-family: inherit;
  background: white;
  color: var(--text-dark);
  cursor: pointer;
  min-width: 180px;
}

.filter-select:focus {
  outline: none;
  border-color: var(--primary);
}

.desc-cell {
  max-width: 180px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: var(--text-muted);
  font-size: 0.83rem;
}

.tank-chip {
  background: var(--accent);
  color: var(--primary-dark);
  padding: 0.2rem 0.6rem;
  border-radius: 20px;
  font-size: 0.78rem;
  font-weight: 600;
}

.text-muted {
  color: var(--text-muted);
  font-style: italic;
  font-size: 0.85rem;
}
</style>
