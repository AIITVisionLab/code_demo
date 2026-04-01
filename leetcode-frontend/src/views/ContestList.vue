<template>
  <div>
    <div class="nowcoder-card p-5 mb-4">
      <h2 class="text-xl font-bold text-nowcoder-text-primary mb-1">竞赛列表</h2>
      <p class="text-sm text-nowcoder-text-secondary">选择一场竞赛参加</p>
    </div>

    <div v-if="contests.length === 0" class="nowcoder-card p-8 text-center text-nowcoder-text-secondary">
      暂无竞赛
    </div>

    <div v-for="c in contests" :key="c.id" class="nowcoder-card p-5 mb-3 hover:shadow-md transition-shadow">
      <div class="flex items-center justify-between">
        <div>
          <h3 class="text-lg font-semibold text-nowcoder-text-primary">{{ c.title }}</h3>
          <div class="flex gap-4 mt-2 text-sm text-nowcoder-text-secondary">
            <span>考试时长：{{ c.durationMinutes }} 分钟</span>
            <span v-if="c.startTime">开始：{{ formatTime(c.startTime) }}</span>
            <span v-if="c.endTime">结束：{{ formatTime(c.endTime) }}</span>
          </div>
        </div>
        <div class="flex items-center gap-3">
          <span :class="statusClass(c.status)" class="px-2 py-0.5 rounded text-xs font-medium">
            {{ statusText(c.status) }}
          </span>
          <router-link
            :to="`/contest/${c.id}`"
            class="nowcoder-btn text-sm px-4 py-1.5 rounded"
          >
            进入
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const contests = ref([])

onMounted(async () => {
  const { data } = await axios.get('http://localhost:8080/api/contests')
  contests.value = data
})

const formatTime = (t) => {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN')
}

const statusText = (s) => ({ DRAFT: '草稿', PUBLISHED: '进行中', ENDED: '已结束' }[s] || s)
const statusClass = (s) => ({
  DRAFT: 'bg-gray-100 text-gray-600',
  PUBLISHED: 'bg-green-100 text-green-700',
  ENDED: 'bg-red-100 text-red-600'
}[s] || 'bg-gray-100 text-gray-600')
</script>
