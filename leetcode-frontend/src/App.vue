<template>
  <div class="min-h-screen bg-nowcoder-gray-bg flex flex-col">
    <header class="bg-white border-b border-nowcoder-border sticky top-0 z-50">
      <div class="w-full max-w-[1440px] mx-auto px-4 h-14 flex items-center justify-between">
        <div class="flex items-center gap-7">
          <router-link to="/" class="text-lg font-bold text-nowcoder-blue tracking-tight">
            牛客竞赛<span class="text-nowcoder-text-primary">模拟站</span>
          </router-link>
          <nav class="hidden md:flex gap-6 text-sm">
            <router-link to="/problem/list" class="nc-top-link">题库</router-link>
            <router-link to="/contest/list" class="nc-top-link">竞赛</router-link>
            <a href="#" class="nc-top-link">面试</a>
            <router-link to="/admin/contest" class="nc-top-link">管理</router-link>
          </nav>
        </div>
        <div class="flex items-center gap-3">
          <input
            type="text"
            placeholder="搜索题目"
            class="hidden sm:block h-8 w-52 rounded border border-nowcoder-border px-3 text-sm outline-none focus:border-nowcoder-blue bg-[#fafafa]"
          />
          <button class="h-8 px-3 rounded bg-nowcoder-blue text-white text-sm hover:bg-nowcoder-blue-hover transition-colors">
            登录
          </button>
        </div>
      </div>
    </header>

    <main class="flex-1 w-full max-w-[1440px] mx-auto px-4 py-3">
      <router-view />
    </main>
  </div>
</template>

<script setup>
</script>

<style>
.nc-top-link {
  color: var(--color-nowcoder-text-primary);
  padding: 18px 0;
  border-bottom: 2px solid transparent;
  font-weight: 500;
}

.nc-top-link:hover {
  color: var(--color-nowcoder-blue);
}

.nc-top-link.router-link-active {
  color: var(--color-nowcoder-blue);
  border-bottom-color: var(--color-nowcoder-blue);
}
</style>
