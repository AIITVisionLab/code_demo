<template>
  <div class="space-y-4">
    <!-- 面包屑和标题 -->
    <div class="text-sm text-nowcoder-text-secondary mb-2">
      <span class="hover:text-nowcoder-blue cursor-pointer">首页</span> &gt; 
      <span class="text-nowcoder-text-primary">题库</span>
    </div>

    <!-- 顶部大标题栏 -->
    <div class="nowcoder-card p-6 flex flex-col gap-4">
      <h1 class="text-2xl font-semibold text-nowcoder-text-primary">竞赛题库</h1>
      
      <!-- 标签页 -->
      <div class="flex gap-8 border-b border-nowcoder-border mt-2">
        <button 
          v-for="tab in ['全部题目', '牛客系列赛', '校招', '模板题']" 
          :key="tab"
          class="pb-3 text-[15px] font-medium transition-colors border-b-2"
          :class="activeTab === tab ? 'text-nowcoder-blue border-nowcoder-blue' : 'text-nowcoder-text-primary border-transparent hover:text-nowcoder-blue'"
          @click="activeTab = tab"
        >
          {{ tab }}
        </button>
      </div>

      <!-- 搜索和筛选栏 -->
      <div class="flex flex-wrap gap-4 items-center justify-between mt-2">
        <div class="flex items-center gap-4">
          <div class="flex items-center gap-2">
            <span class="text-sm text-nowcoder-text-secondary">难度:</span>
            <select v-model="difficultyFilter" class="border border-nowcoder-border rounded px-3 py-1.5 text-sm outline-none focus:border-nowcoder-blue w-32 bg-white">
              <option value="全部">全部</option>
              <option value="Easy">入门</option>
              <option value="Medium">简单/中等</option>
              <option value="Hard">困难</option>
            </select>
          </div>
          
          <div class="flex items-center gap-2">
            <span class="text-sm text-nowcoder-text-secondary">知识点:</span>
            <select v-model="tagFilter" class="border border-nowcoder-border rounded px-3 py-1.5 text-sm outline-none focus:border-nowcoder-blue w-40 bg-white">
              <option value="全部">全部</option>
              <option v-for="tag in allTags" :key="tag" :value="tag">{{ tag }}</option>
            </select>
          </div>
        </div>

        <div class="flex items-center gap-2">
          <div class="relative">
            <input 
              v-model="searchQuery"
              type="text" 
              placeholder="请输入题目名称" 
              class="border border-nowcoder-border rounded-l px-3 py-1.5 text-sm outline-none focus:border-nowcoder-blue w-48"
            />
            <button class="bg-nowcoder-blue text-white px-4 py-1.5 text-sm rounded-r hover:bg-nowcoder-blue-hover transition-colors absolute -right-12 top-0 bottom-0">
              搜索
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 题目列表表格 -->
    <div class="nowcoder-card overflow-hidden">
      <table class="w-full text-sm text-left">
        <thead class="bg-[#fafafa] text-nowcoder-text-secondary border-b border-nowcoder-border">
          <tr>
            <th class="px-6 py-4 font-normal w-[15%]">题号</th>
            <th class="px-6 py-4 font-normal w-[35%]">标题</th>
            <th class="px-6 py-4 font-normal w-[20%]">显示知识点</th>
            <th class="px-6 py-4 font-normal w-[10%]">难度</th>
            <th class="px-6 py-4 font-normal w-[10%] text-center">通过人数</th>
            <th class="px-6 py-4 font-normal w-[10%] text-center">操作</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-nowcoder-border">
          <tr 
            v-for="problem in filteredProblems" 
            :key="problem.id"
            class="hover:bg-[#fafafa] transition-colors"
          >
            <td class="px-6 py-4">
              <router-link :to="'/problem/' + problem.id" class="text-nowcoder-blue hover:underline">
                NC{{ problem.id + 315400 }}
              </router-link>
            </td>
            <td class="px-6 py-4">
              <router-link :to="'/problem/' + problem.id" class="text-nowcoder-text-primary hover:text-nowcoder-blue hover:underline font-medium">
                {{ problem.title }}
              </router-link>
            </td>
            <td class="px-6 py-4">
              <div class="flex flex-wrap gap-1">
                <span v-for="tag in splitTags(problem.tags).slice(0, 3)" :key="tag" class="text-xs text-nowcoder-text-secondary border border-nowcoder-border rounded px-1.5 py-0.5 bg-[#fcfcfc]">
                  {{ tag }}
                </span>
                <span v-if="splitTags(problem.tags).length === 0" class="text-xs text-nowcoder-text-secondary">-</span>
              </div>
            </td>
            <td class="px-6 py-4">
              <span :class="difficultyColor(problem.difficulty)">{{ mapDifficulty(problem.difficulty) }}</span>
            </td>
            <td class="px-6 py-4 text-center text-nowcoder-text-secondary">
              {{ Math.floor(Math.random() * 2000) + 100 }}
            </td>
            <td class="px-6 py-4 text-center">
              <router-link :to="'/problem/' + problem.id" class="text-nowcoder-blue hover:underline">
                去作答
              </router-link>
            </td>
          </tr>
          <tr v-if="filteredProblems.length === 0">
            <td colspan="6" class="px-6 py-12 text-center text-nowcoder-text-secondary">
              没有找到符合条件的题目
            </td>
          </tr>
        </tbody>
      </table>
      
      <!-- 假的分页器 -->
      <div class="p-4 border-t border-nowcoder-border flex justify-end">
        <div class="flex gap-1 items-center text-sm">
          <button class="px-3 py-1 border border-nowcoder-border rounded text-nowcoder-text-secondary hover:border-nowcoder-blue hover:text-nowcoder-blue">&lt;</button>
          <button class="px-3 py-1 border border-nowcoder-blue bg-nowcoder-blue text-white rounded">1</button>
          <button class="px-3 py-1 border border-nowcoder-border rounded text-nowcoder-text-primary hover:border-nowcoder-blue hover:text-nowcoder-blue">2</button>
          <button class="px-3 py-1 border border-nowcoder-border rounded text-nowcoder-text-primary hover:border-nowcoder-blue hover:text-nowcoder-blue">3</button>
          <span class="px-2 text-nowcoder-text-secondary">...</span>
          <button class="px-3 py-1 border border-nowcoder-border rounded text-nowcoder-text-secondary hover:border-nowcoder-blue hover:text-nowcoder-blue">&gt;</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'

const activeTab = ref('全部题目')
const problems = ref([])
const searchQuery = ref('')
const difficultyFilter = ref('全部')
const tagFilter = ref('全部')

const loadProblems = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/problems')
    problems.value = response.data
  } catch (error) {
    console.error('Failed to load problems:', error)
  }
}

const splitTags = (tagsStr) => {
  if (!tagsStr) return []
  return tagsStr.split(',').map(t => t.trim()).filter(Boolean)
}

const allTags = computed(() => {
  const tags = new Set()
  problems.value.forEach(p => {
    splitTags(p.tags).forEach(t => tags.add(t))
  })
  return Array.from(tags)
})

const filteredProblems = computed(() => {
  return problems.value.filter(p => {
    const matchSearch = p.title.toLowerCase().includes(searchQuery.value.toLowerCase())
    const matchDiff = difficultyFilter.value === '全部' || p.difficulty === difficultyFilter.value
    const matchTag = tagFilter.value === '全部' || splitTags(p.tags).includes(tagFilter.value)
    return matchSearch && matchDiff && matchTag
  })
})

const mapDifficulty = (diff) => {
  if (diff === 'Easy') return '入门'
  if (diff === 'Medium') return '简单'
  if (diff === 'Hard') return '困难'
  return diff
}

const difficultyColor = (diff) => {
  if (diff === 'Easy') return 'text-[#52c41a]' // 绿色
  if (diff === 'Medium') return 'text-[#fa8c16]' // 黄色
  if (diff === 'Hard') return 'text-[#f5222d]' // 红色
  return 'text-nowcoder-text-primary'
}

onMounted(() => {
  loadProblems()
})
</script>
