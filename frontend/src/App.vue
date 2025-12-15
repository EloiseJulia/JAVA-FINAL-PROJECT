<template>
  <router-view />
</template>

<script setup>
// App.vue is now just a router outlet
// All logic has been moved to components, views, and composables
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  background: #f5f5f5;
  color: #1f2933;
}

#app {
  min-height: 100vh;
}

.muted {
  color: #6b7280;
  font-size: 14px;
}
</style>
