<template>
  <div>
    <div class="view-header">
      <div>
        <h1>Corals</h1>
        <p>Manage the corals in your reef aquariums</p>
      </div>
      <button class="btn btn-primary" @click="openAddModal">+ Add Coral</button>
    </div>

    <div class="toolbar">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="Search corals by name or species..." />
      </div>
      <select v-model="filterTank" class="filter-select">
        <option value="">All Tanks</option>
        <option v-for="tank in tanks" :key="tank.id" :value="tank.id">{{ tank.name }}</option>
      </select>
      <select v-model="filterType" class="filter-select">
        <option value="">All Types</option>
        <option value="SPS">SPS</option>
        <option value="LPS">LPS</option>
        <option value="SOFT">Soft</option>
      </select>
    </div>

    <div v-if="error" class="error-alert">{{ error }}</div>
    <div v-if="loading" class="loading-state">Loading corals...</div>

    <div v-else class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>Name</th>
            <th>Species</th>
            <th>Type</th>
            <th>Lighting</th>
            <th>Care Level</th>
            <th>Tank</th>
            <th>Description</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="coral in filteredCorals" :key="coral.id">
            <td><strong>{{ coral.name }}</strong></td>
            <td><em>{{ coral.species ?? '—' }}</em></td>
            <td>
              <span v-if="coral.coralType" class="badge" :class="typeBadgeClass(coral.coralType)">
                {{ coral.coralType }}
              </span>
              <span v-else>—</span>
            </td>
            <td>
              <span v-if="coral.lightingNeeds" class="badge" :class="lightingBadgeClass(coral.lightingNeeds)">
                {{ formatLighting(coral.lightingNeeds) }}
              </span>
              <span v-else>—</span>
            </td>
            <td>
              <span v-if="coral.careLevel" class="badge" :class="careBadgeClass(coral.careLevel)">
                {{ formatCareLevel(coral.careLevel) }}
              </span>
              <span v-else>—</span>
            </td>
            <td>
              <span v-if="coral.tankName" class="tank-chip">{{ coral.tankName }}</span>
              <span v-else class="text-muted">Unassigned</span>
            </td>
            <td class="desc-cell">{{ coral.description ?? '—' }}</td>
            <td class="actions">
              <button class="btn btn-sm btn-secondary" @click="openEditModal(coral)">Edit</button>
              <button class="btn btn-sm btn-danger" @click="deleteCoral(coral.id)">Delete</button>
            </td>
          </tr>
          <tr v-if="filteredCorals.length === 0">
            <td colspan="8" class="empty-state">
              {{ corals.length === 0 ? 'No corals yet. Add your first coral!' : 'No corals match your filters.' }}
            </td>
          </tr>
        </tbody>
      </table>
    </div>

   
    <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">
          <h2>{{ editingCoral ? 'Edit Coral' : 'Add New Coral' }}</h2>
          <button class="close-btn" @click="closeModal">&times;</button>
        </div>
        <form @submit.prevent="saveCoral" class="form">
          <div class="form-row">
            <div class="form-group">
              <label>Name *</label>
              <input v-model="form.name" type="text" required placeholder="e.g. Hammer Coral" />
            </div>
            <div class="form-group">
              <label>Species</label>
              <input v-model="form.species" type="text" placeholder="e.g. Euphyllia ancora" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>Coral Type</label>
              <select v-model="form.coralType">
                <option value="">Select type...</option>
                <option value="SPS">SPS (Small Polyp Stony)</option>
                <option value="LPS">LPS (Large Polyp Stony)</option>
                <option value="SOFT">Soft Coral</option>
              </select>
            </div>
            <div class="form-group">
              <label>Lighting Needs</label>
              <select v-model="form.lightingNeeds">
                <option value="">Select lighting...</option>
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
              </select>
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
              <label>Assign to Tank</label>
              <select v-model="form.tankId">
                <option :value="null">— No tank —</option>
                <option v-for="tank in tanks" :key="tank.id" :value="tank.id">{{ tank.name }}</option>
              </select>
            </div>
          </div>
          <div class="form-group">
            <label>Description</label>
            <textarea v-model="form.description" rows="3" placeholder="Notes about this coral..."></textarea>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeModal">Cancel</button>
            <button type="submit" class="btn btn-primary">{{ editingCoral ? 'Save Changes' : 'Add Coral' }}</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { coralApi, tankApi } from '../api/index.js'

const corals = ref([])
const tanks = ref([])
const loading = ref(false)
const error = ref(null)
const search = ref('')
const filterTank = ref('')
const filterType = ref('')
const showModal = ref(false)
const editingCoral = ref(null)

const form = reactive({
  name: '',
  species: '',
  coralType: '',
  lightingNeeds: '',
  careLevel: '',
  tankId: null,
  description: ''
})

const filteredCorals = computed(() => corals.value.filter(c => {
  const matchSearch = c.name.toLowerCase().includes(search.value.toLowerCase()) ||
    (c.species ?? '').toLowerCase().includes(search.value.toLowerCase())
  const matchTank = filterTank.value === '' || c.tankId === filterTank.value
  const matchType = filterType.value === '' || c.coralType === filterType.value
  return matchSearch && matchTank && matchType
}))

const typeBadgeClass = (type) => ({ SPS: 'badge-sps', LPS: 'badge-lps', SOFT: 'badge-soft' }[type] || '')
const lightingBadgeClass = (l) => ({ LOW: 'badge-low', MEDIUM: 'badge-medium', HIGH: 'badge-high' }[l] || '')
const careBadgeClass = (level) => ({ BEGINNER: 'badge-beginner', INTERMEDIATE: 'badge-intermediate', EXPERT: 'badge-expert' }[level] || '')
const formatCareLevel = (level) => ({ BEGINNER: 'Beginner', INTERMEDIATE: 'Intermediate', EXPERT: 'Expert' }[level] || level)
const formatLighting = (l) => ({ LOW: 'Low', MEDIUM: 'Medium', HIGH: 'High' }[l] || l)

const fetchAll = async () => {
  loading.value = true
  error.value = null
  try {
    const [coralsRes, tanksRes] = await Promise.all([coralApi.getAll(), tankApi.getAll()])
    corals.value = coralsRes.data
    tanks.value = tanksRes.data
  } catch {
    error.value = 'Failed to load data. Is the backend running on port 8080?'
  } finally {
    loading.value = false
  }
}

const resetForm = () => Object.assign(form, { name: '', species: '', coralType: '', lightingNeeds: '', careLevel: '', tankId: null, description: '' })

const openAddModal = () => { editingCoral.value = null; resetForm(); showModal.value = true }

const openEditModal = (c) => {
  editingCoral.value = c
  Object.assign(form, {
    name: c.name,
    species: c.species ?? '',
    coralType: c.coralType ?? '',
    lightingNeeds: c.lightingNeeds ?? '',
    careLevel: c.careLevel ?? '',
    tankId: c.tankId ?? null,
    description: c.description ?? ''
  })
  showModal.value = true
}

const closeModal = () => { showModal.value = false; editingCoral.value = null }

const saveCoral = async () => {
  const payload = {
    name: form.name,
    species: form.species || null,
    coralType: form.coralType || null,
    lightingNeeds: form.lightingNeeds || null,
    careLevel: form.careLevel || null,
    tankId: form.tankId || null,
    description: form.description || null
  }
  try {
    if (editingCoral.value) {
      await coralApi.update(editingCoral.value.id, payload)
    } else {
      await coralApi.create(payload)
    }
    closeModal()
    fetchAll()
  } catch {
    error.value = 'Failed to save coral. Please try again.'
  }
}

const deleteCoral = async (id) => {
  if (!confirm('Delete this coral?')) return
  try {
    await coralApi.delete(id)
    fetchAll()
  } catch {
    error.value = 'Failed to delete coral.'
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
  flex-wrap: wrap;
}

.toolbar .search-bar {
  margin: 0;
  flex: 1;
  min-width: 200px;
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
  min-width: 150px;
}

.filter-select:focus {
  outline: none;
  border-color: var(--primary);
}

.desc-cell {
  max-width: 160px;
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
