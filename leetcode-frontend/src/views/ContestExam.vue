<template>
  <div v-if="loaded" class="fixed inset-0 flex flex-col bg-nowcoder-gray-bg z-40">
    <!-- Top bar -->
    <div class="h-12 bg-white border-b border-nowcoder-border flex items-center justify-between px-4 shrink-0">
      <span class="font-bold text-nowcoder-text-primary">{{ examData.contestTitle }}</span>
      <div class="flex items-center gap-4">
        <span class="text-sm font-mono" :class="remainingSeconds < 300 ? 'text-red-500 font-bold' : 'text-nowcoder-text-secondary'">
          剩余 {{ formatCountdown(remainingSeconds) }}
        </span>
        <button @click="submitExam" class="nowcoder-btn px-4 py-1 rounded text-sm">交卷</button>
      </div>
    </div>

    <div class="flex flex-1 overflow-hidden">
      <!-- Left sidebar: question directory -->
      <div class="w-56 bg-white border-r border-nowcoder-border overflow-y-auto shrink-0 p-3">
        <template v-for="group in groupedQuestions" :key="group.type">
          <div class="text-xs font-bold text-nowcoder-text-secondary mt-3 mb-1">{{ group.label }}</div>
          <div class="flex flex-wrap gap-1.5">
            <button
              v-for="q in group.items" :key="q.id"
              @click="currentIndex = questions.indexOf(q)"
              :class="[
                'w-8 h-8 rounded text-xs font-medium border',
                questions.indexOf(q) === currentIndex ? 'bg-nowcoder-blue text-white border-nowcoder-blue' :
                answers[q.id] ? 'bg-green-100 text-green-700 border-green-300' : 'bg-white text-nowcoder-text-primary border-nowcoder-border'
              ]"
            >
              {{ questions.indexOf(q) + 1 }}
            </button>
          </div>
        </template>
      </div>

      <!-- Main content area -->
      <div class="flex-1 overflow-y-auto p-5">
        <div v-if="currentQ" class="nowcoder-card p-5">
          <div class="flex items-center gap-2 mb-4">
            <span class="text-xs px-2 py-0.5 rounded" :class="typeBadgeClass(currentQ.type)">{{ typeLabel(currentQ.type) }}</span>
            <span class="text-sm text-nowcoder-text-secondary">第 {{ currentIndex + 1 }} 题 ({{ currentQ.points }}分)</span>
          </div>

          <!-- Single Choice -->
          <template v-if="currentQ.type === 'SINGLE_CHOICE'">
            <div class="text-base mb-4 whitespace-pre-wrap">{{ currentQ.questionText }}</div>
            <div class="space-y-2">
              <label v-for="(opt, idx) in parsedOptions(currentQ.options)" :key="idx"
                class="flex items-center gap-3 p-3 rounded border border-nowcoder-border hover:bg-nowcoder-gray-bg cursor-pointer"
                :class="answers[currentQ.id] === 'ABCD'[idx] ? 'border-nowcoder-blue bg-blue-50' : ''">
                <input type="radio" :name="'q'+currentQ.id" :value="'ABCD'[idx]"
                  :checked="answers[currentQ.id] === 'ABCD'[idx]"
                  @change="selectAnswer(currentQ.id, 'ABCD'[idx])" class="accent-nowcoder-blue" />
                <span class="font-medium mr-2">{{ 'ABCD'[idx] }}.</span>
                <span>{{ opt }}</span>
              </label>
            </div>
          </template>

          <!-- Fill Blank -->
          <template v-if="currentQ.type === 'FILL_BLANK'">
            <div class="text-base mb-4 whitespace-pre-wrap">{{ currentQ.questionText }}</div>
            <textarea
              :value="answers[currentQ.id] || ''"
              @blur="selectAnswer(currentQ.id, $event.target.value)"
              rows="4" placeholder="请输入答案"
              class="w-full border border-nowcoder-border rounded px-3 py-2 text-sm outline-none focus:border-nowcoder-blue"
            ></textarea>
          </template>

          <!-- Programming -->
          <template v-if="currentQ.type === 'PROGRAMMING'">
            <div v-if="problem" class="flex gap-4 h-[calc(100vh-220px)]">
              <div class="w-1/2 overflow-y-auto pr-3">
                <h3 class="text-lg font-bold mb-2">{{ problem.title }}</h3>
                <div class="text-sm text-nowcoder-text-secondary mb-2">
                  时间限制：{{ problem.timeLimitMs }}ms | 内存限制：{{ problem.memoryLimitKb / 1024 }}MB
                </div>
                <div v-for="sec in parsedSections" :key="sec.title" class="mb-3">
                  <h4 class="font-semibold text-sm mb-1">{{ sec.title }}</h4>
                  <div class="text-sm whitespace-pre-wrap">{{ sec.content }}</div>
                </div>
              </div>
              <div class="w-1/2 flex flex-col">
                <div class="flex items-center gap-2 mb-2">
                  <select v-model="langId" @change="switchLang" class="h-8 border border-nowcoder-border rounded px-2 text-sm">
                    <option :value="71">Python 3</option>
                    <option :value="62">Java 17</option>
                    <option :value="54">C++17</option>
                  </select>
                </div>
                <div class="flex-1 border border-nowcoder-border rounded overflow-hidden">
                  <MonacoCodeEditor v-model="code" :language="monacoLang" />
                </div>
                <div class="flex gap-2 mt-2">
                  <button @click="runCode" class="px-3 py-1.5 rounded border border-nowcoder-border text-sm hover:bg-gray-50">运行样例</button>
                  <button @click="submitCode" class="nowcoder-btn px-3 py-1.5 rounded text-sm">提交评测</button>
                </div>
                <div v-if="codeResult" class="mt-2 p-3 rounded text-sm font-mono bg-gray-900 text-green-400 max-h-40 overflow-y-auto">
                  <div>状态: {{ codeResult.status }}</div>
                  <pre class="whitespace-pre-wrap">{{ codeResult.output }}</pre>
                </div>
              </div>
            </div>
          </template>

          <!-- Navigation -->
          <div class="flex justify-between mt-6 pt-4 border-t border-nowcoder-border">
            <button v-if="currentIndex > 0" @click="currentIndex--" class="px-4 py-1.5 rounded border border-nowcoder-border text-sm">上一题</button>
            <span v-else></span>
            <button v-if="currentIndex < questions.length - 1" @click="currentIndex++" class="nowcoder-btn px-4 py-1.5 rounded text-sm">下一题</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Anti-cheat warning overlay -->
    <div v-if="showWarning" class="fixed inset-0 bg-black/70 z-50 flex items-center justify-center">
      <div class="bg-white rounded-lg p-8 text-center">
        <div class="text-red-500 text-4xl mb-3">⚠</div>
        <h3 class="text-lg font-bold mb-2">警告</h3>
        <p class="text-sm text-nowcoder-text-secondary mb-4">{{ warningMsg }}</p>
        <button @click="showWarning = false" class="nowcoder-btn px-6 py-1.5 rounded text-sm">我知道了</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import MonacoCodeEditor from '../components/MonacoCodeEditor.vue'

const API = 'http://localhost:8080/api'
const route = useRoute()
const router = useRouter()

const loaded = ref(false)
const examData = ref({})
const questions = ref([])
const answers = ref({})
const currentIndex = ref(0)
const remainingSeconds = ref(0)
const showWarning = ref(false)
const warningMsg = ref('')
let timer = null

// Programming question state
const problem = ref(null)
const code = ref('')
const langId = ref(71)
const codeResult = ref(null)
const codeStore = ref({})

const pid = computed(() => route.query.pid)
const currentQ = computed(() => questions.value[currentIndex.value])

const monacoLang = computed(() => ({ 71: 'python', 62: 'java', 54: 'cpp' }[langId.value] || 'python'))

const groupedQuestions = computed(() => {
  const groups = {}
  const labels = { SINGLE_CHOICE: '单选题', FILL_BLANK: '填空题', PROGRAMMING: '编程题' }
  for (const q of questions.value) {
    if (!groups[q.type]) groups[q.type] = { type: q.type, label: labels[q.type] || q.type, items: [] }
    groups[q.type].items.push(q)
  }
  return Object.values(groups)
})

const parsedSections = computed(() => {
  if (!problem.value?.description) return []
  const parts = problem.value.description.split(/(?=###?\s)/)
  return parts.filter(p => p.trim()).map(p => {
    const lines = p.trim().split('\n')
    return { title: lines[0].replace(/^#+\s*/, ''), content: lines.slice(1).join('\n').trim() }
  })
})

onMounted(async () => {
  const { data } = await axios.get(`${API}/contests/participations/${pid.value}`)
  const participation = data.participation
  if (participation.status === 'SUBMITTED') {
    alert('您已提交过此考试')
    router.push('/contest/list')
    return
  }
  // Load exam data via start endpoint (returns existing if already started)
  const contestId = participation.contestId
  const { data: exam } = await axios.post(`${API}/contests/${contestId}/start`, { participantName: participation.participantName })
  examData.value = exam
  questions.value = exam.questions
  answers.value = exam.answers || {}

  // Calculate remaining time
  const startedAt = new Date(exam.startedAt).getTime()
  const endAt = startedAt + exam.durationMinutes * 60 * 1000
  remainingSeconds.value = Math.max(0, Math.floor((endAt - Date.now()) / 1000))

  timer = setInterval(() => {
    remainingSeconds.value--
    if (remainingSeconds.value <= 0) {
      clearInterval(timer)
      submitExam()
    }
  }, 1000)

  // Anti-cheat
  if (exam.tabSwitchDetection) {
    document.addEventListener('visibilitychange', onVisibilityChange)
  }
  if (exam.fullscreenRequired) {
    document.addEventListener('fullscreenchange', onFullscreenChange)
    if (!document.fullscreenElement) {
      document.documentElement.requestFullscreen?.()
    }
  }
  loaded.value = true
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  document.removeEventListener('visibilitychange', onVisibilityChange)
  document.removeEventListener('fullscreenchange', onFullscreenChange)
})

const onVisibilityChange = () => {
  if (document.hidden) { warningMsg.value = '检测到您切换了标签页，请专注答题！'; showWarning.value = true }
}
const onFullscreenChange = () => {
  if (!document.fullscreenElement) { warningMsg.value = '检测到您退出了全屏模式，请保持全屏答题！'; showWarning.value = true }
}

const formatCountdown = (s) => {
  const h = Math.floor(s / 3600)
  const m = Math.floor((s % 3600) / 60)
  const sec = s % 60
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(sec).padStart(2, '0')}`
}

const parsedOptions = (optStr) => { try { return JSON.parse(optStr) } catch { return [] } }
const typeLabel = (t) => ({ SINGLE_CHOICE: '单选', FILL_BLANK: '填空', PROGRAMMING: '编程' }[t] || t)
const typeBadgeClass = (t) => ({
  SINGLE_CHOICE: 'bg-blue-100 text-blue-700',
  FILL_BLANK: 'bg-orange-100 text-orange-700',
  PROGRAMMING: 'bg-purple-100 text-purple-700'
}[t] || 'bg-gray-100 text-gray-600')

const selectAnswer = async (questionId, value) => {
  answers.value[questionId] = value
  await axios.post(`${API}/contests/participations/${pid.value}/answer`, { questionId, answerContent: value })
}

const submitExam = async () => {
  if (!confirm('确定交卷？提交后不可修改。')) return
  await axios.post(`${API}/contests/participations/${pid.value}/submit`)
  if (document.fullscreenElement) document.exitFullscreen?.()
  alert('考试已提交！')
  router.push('/contest/list')
}

// Programming question logic
const loadProblem = async (problemId) => {
  if (!problemId) return
  const { data } = await axios.get(`${API}/problems/${problemId}`)
  problem.value = data
  // Load template code
  const key = `${problemId}_${langId.value}`
  if (!codeStore.value[key]) {
    try {
      const templates = JSON.parse(data.languageTemplates || '{}')
      const langKey = { 71: 'python', 62: 'java', 54: 'cpp' }[langId.value]
      codeStore.value[key] = templates[langKey] || ''
    } catch { codeStore.value[key] = '' }
  }
  code.value = codeStore.value[key]
  codeResult.value = null
}

const switchLang = () => {
  if (problem.value) {
    const oldKey = `${problem.value.id}_${langId.value}`
    codeStore.value[oldKey] = code.value
    loadProblem(problem.value.id)
  }
}

watch(currentIndex, () => {
  // Save current code before switching
  if (problem.value) {
    codeStore.value[`${problem.value.id}_${langId.value}`] = code.value
  }
  problem.value = null
  codeResult.value = null
  if (currentQ.value?.type === 'PROGRAMMING' && currentQ.value.problemId) {
    loadProblem(currentQ.value.problemId)
  }
}, { immediate: true })

const runCode = async () => {
  codeResult.value = { status: '运行中...', output: '' }
  try {
    const examples = JSON.parse(problem.value.examples || '[]')
    const stdin = examples[0]?.input || ''
    const { data } = await axios.post(`${API}/submissions/run`, {
      sourceCode: code.value, languageId: langId.value, stdin
    })
    codeResult.value = data
  } catch (e) { codeResult.value = { status: 'Error', output: e.message } }
}

const submitCode = async () => {
  codeResult.value = { status: '评测中...', output: '' }
  try {
    const { data } = await axios.post(`${API}/submissions`, {
      problemId: currentQ.value.problemId, sourceCode: code.value, languageId: langId.value
    })
    codeResult.value = data
    // Save submission association
    if (data.id) {
      await axios.post(`${API}/contests/participations/${pid.value}/answer`, {
        questionId: currentQ.value.id, submissionId: data.id
      })
      answers.value[currentQ.value.id] = `submission:${data.id}`
    }
  } catch (e) { codeResult.value = { status: 'Error', output: e.message } }
}
</script>
