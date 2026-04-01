<template>
  <div v-if="data">
    <div class="nowcoder-card p-5 mb-4">
      <div class="flex items-center justify-between">
        <div>
          <h2 class="text-xl font-bold text-nowcoder-text-primary">{{ data.contest.title }} - 成绩</h2>
          <p class="text-sm text-nowcoder-text-secondary mt-1">共 {{ data.participants.length }} 人参加</p>
        </div>
        <router-link to="/admin/contest" class="text-nowcoder-blue text-sm hover:underline">返回管理</router-link>
      </div>
    </div>

    <!-- Questions header -->
    <div class="nowcoder-card p-4 mb-3">
      <div class="text-sm font-medium text-nowcoder-text-secondary">
        题目：
        <span v-for="(q, i) in data.questions" :key="q.id" class="mr-3">
          #{{ i + 1 }} {{ typeLabel(q.type) }}({{ q.points }}分)
        </span>
        | 总分：{{ totalPoints }}
      </div>
    </div>

    <!-- Participants table -->
    <div class="nowcoder-card overflow-hidden">
      <table class="w-full text-sm">
        <thead class="bg-nowcoder-gray-bg">
          <tr>
            <th class="text-left px-4 py-3 font-medium">排名</th>
            <th class="text-left px-4 py-3 font-medium">姓名</th>
            <th class="text-left px-4 py-3 font-medium">总分</th>
            <th class="text-left px-4 py-3 font-medium">状态</th>
            <th class="text-left px-4 py-3 font-medium">提交时间</th>
            <th class="text-left px-4 py-3 font-medium">详情</th>
          </tr>
        </thead>
        <tbody>
          <template v-for="(p, i) in sortedParticipants" :key="p.participationId">
            <tr class="border-t border-nowcoder-border hover:bg-nowcoder-gray-bg">
              <td class="px-4 py-3">{{ i + 1 }}</td>
              <td class="px-4 py-3 font-medium">{{ p.participantName }}</td>
              <td class="px-4 py-3">
                <span class="font-bold" :class="p.totalScore === totalPoints ? 'text-green-600' : ''">{{ p.totalScore ?? '-' }}</span>
                / {{ totalPoints }}
              </td>
              <td class="px-4 py-3">
                <span :class="p.status === 'SUBMITTED' ? 'text-green-600' : 'text-orange-500'" class="text-xs">
                  {{ p.status === 'SUBMITTED' ? '已提交' : '答题中' }}
                </span>
              </td>
              <td class="px-4 py-3 text-nowcoder-text-secondary">{{ p.submittedAt ? new Date(p.submittedAt).toLocaleString('zh-CN') : '-' }}</td>
              <td class="px-4 py-3">
                <button @click="expanded === p.participationId ? expanded = null : expanded = p.participationId"
                  class="text-nowcoder-blue text-xs hover:underline">
                  {{ expanded === p.participationId ? '收起' : '展开' }}
                </button>
              </td>
            </tr>
            <tr v-if="expanded === p.participationId" class="bg-gray-50">
              <td colspan="6" class="px-4 py-3">
                <div class="grid grid-cols-2 gap-2">
                  <div v-for="(q, qi) in data.questions" :key="q.id"
                    class="border border-nowcoder-border rounded p-2 text-xs">
                    <div class="font-medium mb-1">#{{ qi + 1 }} {{ typeLabel(q.type) }} ({{ q.points }}分)</div>
                    <div v-if="getAnswer(p, q.id)">
                      <span :class="getAnswer(p, q.id).correct ? 'text-green-600' : 'text-red-500'">
                        {{ getAnswer(p, q.id).correct ? '✓ 正确' : '✗ 错误' }}
                      </span>
                      <span class="ml-2">得分: {{ getAnswer(p, q.id).earnedPoints ?? 0 }}</span>
                      <div v-if="q.type !== 'PROGRAMMING'" class="text-nowcoder-text-secondary mt-1">
                        答案: {{ getAnswer(p, q.id).answerContent || '未作答' }}
                      </div>
                    </div>
                    <div v-else class="text-nowcoder-text-secondary">未作答</div>
                  </div>
                </div>
              </td>
            </tr>
          </template>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'

const route = useRoute()
const data = ref(null)
const expanded = ref(null)

onMounted(async () => {
  const { data: d } = await axios.get(`http://localhost:8080/api/contests/${route.params.id}/results`)
  data.value = d
})

const totalPoints = computed(() => data.value?.questions.reduce((s, q) => s + q.points, 0) || 0)
const sortedParticipants = computed(() =>
  [...(data.value?.participants || [])].sort((a, b) => (b.totalScore || 0) - (a.totalScore || 0))
)

const getAnswer = (participant, questionId) =>
  participant.answers?.find(a => a.questionId === questionId)

const typeLabel = (t) => ({ SINGLE_CHOICE: '单选', FILL_BLANK: '填空', PROGRAMMING: '编程' }[t] || t)
</script>
