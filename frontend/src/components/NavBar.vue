<template>
  <nav class="navbar">
    <RouterLink to="/" class="brand">
      <svg class="brand-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M20 12C20 12 17 8 12 8C7 8 4 12 4 12C4 12 7 16 12 16C17 16 20 12 20 12Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        <circle cx="14" cy="12" r="1.5" fill="currentColor"/>
        <path d="M20 12L22 10M20 12L22 14" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
      </svg>
      <span>Marine Tank Manager</span>
    </RouterLink>
    <div class="nav-links">
      <RouterLink to="/" class="nav-link" exact-active-class="active">Home</RouterLink>
      <RouterLink to="/tanks" class="nav-link" active-class="active">Tanks</RouterLink>
      <RouterLink to="/fish" class="nav-link" active-class="active">Fish</RouterLink>
      <RouterLink to="/corals" class="nav-link" active-class="active">Corals</RouterLink>
    </div>
  </nav>
</template>

<style scoped>
.navbar {
  background: linear-gradient(135deg, #03045e, #0077b6);
  padding: 0 2rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  box-shadow: 0 2px 16px rgba(3, 4, 94, 0.3);
  position: sticky;
  top: 0;
  z-index: 100;
}

.brand {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  color: white;
  text-decoration: none;
  font-size: 1.15rem;
  font-weight: 700;
  letter-spacing: -0.02em;
}

.brand-icon {
  width: 28px;
  height: 28px;
  color: #90e0ef;
}

.nav-links {
  display: flex;
  gap: 0.5rem;
}

.nav-link {
  color: rgba(255, 255, 255, 0.75);
  text-decoration: none;
  padding: 0.45rem 1rem;
  border-radius: 8px;
  font-size: 0.9rem;
  font-weight: 500;
  transition: all 0.2s;
}

.nav-link:hover,
.nav-link.active {
  color: white;
  background: rgba(255, 255, 255, 0.15);
}
</style>
