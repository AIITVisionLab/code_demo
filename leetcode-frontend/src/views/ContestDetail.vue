<template>
  <div v-if="contest" class="max-w-3xl mx-auto">
    <div class="nowcoder-card p-6 mb-4">
      <h2 class="text-2xl font-bold text-nowcoder-text-primary mb-4">{{ contest.title }}</h2>
      <div class="bg-nowcoder-gray-bg rounded p-5 mb-5">
        <h3 class="font-semibold text-base mb-3 text-nowcoder-text-primary">考试须知</h3>
        <ul class="text-sm text-nowcoder-text-secondary space-y-2 list-disc pl-5">
          <li>考试时长：<b>{{ contest.durationMinutes }}</b> 分钟，开始后倒计时，时间结束自动提交</li>
          <li v-if="contest.fullscreenRequired">本场考试要求全屏作答，退出全屏将收到警告</li>
          <li v-if="contest.tabSwitchDetection">本场考试开启切屏检测，切换标签页将被记录</li>
          <li>答题过程中答案实时保存，请放心作答</li>
          <li>编程题通过在线评测系统判定，请确保代码正确</li>
        </ul>
      </div>
      <div v-if="contest.description" class="text-sm text-nowcoder-text-secondary mb-5 whitespace-pre-wrap">
        {{ contest.description }}
      </div>

      <div class="border-t border-nowcoder-border pt-4">
        <label class="block text-sm font-medium text-nowcoder-text-primary mb-2">请输入您的姓名</label>
        <input
          v-model="participantName"
          type="text"
          placeholder="输入姓名以开始考试"
          class="h-10 w-64 rounded border border-nowcoder-border px-3 text-sm outline-none focus:border-nowcoder-blue"
        />
        <button
          @click="startExam"
          :disabled="!participantName.trim()"
          class="nowcoder-btn ml-3 px-6 py-2 rounded text-sm disabled:opacity-50"
        >
          开始考试
        </button>
        <p v-if="error" class="text-red-500 text-sm mt-2">{{ error }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'

const route = useRoute()
const router = useRouter()
const contest = ref(null)
const participantName = ref('')
const error = ref('')

onMounted(async () => {
  const { data } = await axios.get(`http://localhost:8080/api/contests/${route.params.id}`)
  contest.value = data
})

const startExam = async () => {
  try {
    error.value = ''
    const { data } = await axios.post(
      `http://localhost:8080/api/contests/${route.params.id}/start`,
      { participantName: participantName.value.trim() }
    )
    router.push(`/contest/${route.params.id}/exam?pid=${data.participationId}`)
  } catch (e) {
    error.value = e.response?.data?.message || e.message || '开始考试失败'
  }
}
</script>
