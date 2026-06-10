<template>
<div id="app" class="app-container">
<main class="app-content"><router-view /></main>
<nav class="bottom-nav">
<router-link v-for="tab in tabs" :key="tab.path" :to="tab.path" class="nav-tab">
<span class="tab-icon" v-html="tab.icon"></span>
<span class="tab-label">{{ tab.label }}</span>
</router-link>
</nav>
</div>
</template>

<script setup>
const tabs = [
{path:"/weekly-plan",label:"周食谱",icon:`<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/><path d="M8 14h.01"/><path d="M12 14h.01"/><path d="M16 14h.01"/><path d="M8 18h.01"/><path d="M12 18h.01"/><path d="M16 18h.01"/></svg>`},
{path:"/dishes",label:"菜品库",icon:`<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"/><line x1="3" y1="6" x2="21" y2="6"/><path d="M16 10a4 4 0 0 1-8 0"/></svg>`},
{path:"/nutrition",label:"营养",icon:`<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 20V10"/><path d="M12 20V4"/><path d="M6 20v-6"/></svg>`},
{path:"/special-dates",label:"纪念日",icon:`<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>`},
]
</script>

<style>
*{margin:0;padding:0;box-sizing:border-box}
html,body{height:100%;overflow:hidden}
body{font-family:-apple-system,BlinkMacSystemFont,"Segoe UI",Roboto,sans-serif;background:#F8FAFC;color:#1E293B}
.app-container{height:100dvh;display:flex;flex-direction:column;max-width:480px;margin:0 auto}
.app-content{flex:1;overflow-y:auto;-webkit-overflow-scrolling:touch}
.app-content::-webkit-scrollbar{display:none}
.bottom-nav{display:flex;background:#fff;border-top:1px solid #E2E8F0;padding:4px 0 8px;padding-bottom:max(8px,env(safe-area-inset-bottom,8px))}
.nav-tab{flex:1;display:flex;flex-direction:column;align-items:center;justify-content:center;padding:4px 0;text-decoration:none;color:#94A3B8;min-height:52px}
.nav-tab:active{opacity:0.5}
.nav-tab.router-link-active{color:#2563EB}
.nav-tab .tab-icon{display:flex}
.nav-tab .tab-label{font-size:11px;font-weight:500;margin-top:2px}
</style>