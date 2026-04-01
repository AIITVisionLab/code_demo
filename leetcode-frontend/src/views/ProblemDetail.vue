<template>
  <div v-if="problem" class="h-[calc(100vh-98px)] flex gap-3">
    <section class="w-1/2 min-w-0 bg-white border border-nowcoder-border rounded-sm flex flex-col overflow-hidden">
      <div class="px-5 py-4 border-b border-nowcoder-border">
        <div class="flex items-center justify-between gap-3">
          <h1 class="text-[22px] font-semibold text-nowcoder-text-primary truncate">{{ problem.title }}</h1>
          <span class="text-xs text-nowcoder-text-secondary">题号：NC{{ problem.id + 315400 }}</span>
        </div>
        <div class="mt-3 text-[13px] leading-6 text-[#666]">
          <div>时间限制：C/C++/Rust/Pascal {{ problem.timeLimitMs || 1000 }}MS，其他语言 {{ (problem.timeLimitMs || 1000) * 2 }}MS</div>
          <div>空间限制：C/C++/Rust/Pascal {{ problem.memoryLimitKb || 262144 }}K，其他语言 {{ (problem.memoryLimitKb || 262144) * 2 }}K</div>
          <div>64bit IO Format: %lld</div>
        </div>
      </div>

      <div class="flex-1 overflow-y-auto px-6 py-5">
        <div class="space-y-5 text-[14px] leading-7 text-nowcoder-text-primary">
          <div v-for="(section, index) in parsedSections" :key="index" class="space-y-2">
            <h2 v-if="section.title" class="text-[16px] font-semibold text-black">{{ section.title }}</h2>
            <div class="whitespace-pre-wrap nc-content-html" v-html="section.content"></div>
          </div>
        </div>

        <div v-if="parsedExamples.length > 0 && !hasExampleSection" class="mt-7 space-y-4">
          <div v-for="(example, index) in parsedExamples" :key="'fallback-ex-' + index">
            <h3 class="font-semibold text-[16px] mb-2">示例{{ parsedExamples.length > 1 ? index + 1 : '' }}</h3>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
              <div class="nc-example-box">
                <div class="nc-example-title">输入</div>
                <pre class="nc-example-pre">{{ example.input }}</pre>
              </div>
              <div class="nc-example-box">
                <div class="nc-example-title">输出</div>
                <pre class="nc-example-pre">{{ example.output }}</pre>
              </div>
            </div>
            <div v-if="example.explanation" class="mt-2">
              <div class="nc-example-title">说明</div>
              <div class="whitespace-pre-wrap">{{ example.explanation }}</div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="w-1/2 min-w-0 bg-white border border-nowcoder-border rounded-sm flex flex-col overflow-hidden">
      <div class="h-11 border-b border-nowcoder-border bg-[#fbfbfb] px-4 flex items-center justify-between">
        <div class="flex items-center gap-3 text-sm">
          <select v-model="languageId" class="h-8 px-2 border border-nowcoder-border rounded bg-white outline-none focus:border-nowcoder-blue">
            <option v-for="item in languageOptions" :key="item.id" :value="item.id">
              {{ item.label }}
            </option>
          </select>
          <button @click="resetCode" class="text-nowcoder-text-secondary hover:text-nowcoder-blue">重置</button>
        </div>
        <div class="text-xs text-nowcoder-text-secondary">C++ (clang++18)</div>
      </div>

      <div class="flex-1 min-h-0">
        <MonacoCodeEditor v-model="currentCode" :language="monacoLanguage" />
      </div>

      <div class="border-t border-nowcoder-border">
        <div v-if="showConsole" class="h-48 border-b border-nowcoder-border bg-[#fcfcfc] flex flex-col">
          <div class="h-10 border-b border-nowcoder-border px-3 flex items-center gap-4 text-sm">
            <button @click="consoleTab = '运行结果'" :class="consoleTab === '运行结果' ? 'nc-console-tab active' : 'nc-console-tab'">运行结果</button>
            <button @click="consoleTab = '自测输入'" :class="consoleTab === '自测输入' ? 'nc-console-tab active' : 'nc-console-tab'">自测输入</button>
          </div>
          <div class="flex-1 p-3 overflow-auto">
            <textarea
              v-if="consoleTab === '自测输入'"
              v-model="customInput"
              class="w-full h-full resize-none border border-nowcoder-border rounded p-2 font-mono text-xs outline-none"
              placeholder="输入自定义测试数据"
            />
            <div
              v-else
              class="font-mono text-xs whitespace-pre-wrap"
              :class="runResult?.status === 'Accepted' ? 'text-[#31a354]' : 'text-[#d4380d]'"
            >
              {{ runResult ? (runResult.output || runResult.status) : '暂无运行结果' }}
            </div>
          </div>
        </div>

        <div class="h-12 px-3 flex items-center justify-between bg-white">
          <button @click="showConsole = !showConsole" class="text-sm text-nowcoder-text-secondary hover:text-nowcoder-text-primary">
            {{ showConsole ? '收起控制台' : '展开控制台' }}
          </button>
          <div class="flex items-center gap-2">
            <button
              @click="runSample"
              :disabled="running"
              class="h-8 px-4 rounded border border-nowcoder-border text-sm hover:border-nowcoder-blue hover:text-nowcoder-blue disabled:opacity-50"
            >
              {{ running ? '执行中...' : '自测运行' }}
            </button>
            <button
              @click="submitCode"
              :disabled="submitting"
              class="h-8 px-4 rounded text-sm bg-nowcoder-blue text-white hover:bg-nowcoder-blue-hover disabled:opacity-50"
            >
              {{ submitting ? '提交中...' : '保存并提交' }}
            </button>
          </div>
        </div>
      </div>
    </section>
  </div>
  <div v-else class="flex h-screen items-center justify-center text-nowcoder-text-secondary">
    加载中...
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'
import MonacoCodeEditor from '../components/MonacoCodeEditor.vue'

const route = useRoute()
const problem = ref(null)

const languageId = ref(71)
const languageOptions = [
  { id: 71, key: 'python', label: 'Python 3', monaco: 'python' },
  { id: 62, key: 'java', label: 'Java 17', monaco: 'java' },
  { id: 54, key: 'cpp', label: 'C++17', monaco: 'cpp' },
]

const defaultTemplates = {
  python: 'import sys\n\n\ndef solve():\n    data = sys.stdin.read()\n    print(data.strip())\n\n\nif __name__ == "__main__":\n    solve()\n',
  java: 'import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner scanner = new Scanner(System.in);\n    }\n}\n',
  cpp: '#include <bits/stdc++.h>\nusing namespace std;\n\nint main() {\n    ios::sync_with_stdio(false);\n    cin.tie(nullptr);\n    return 0;\n}\n',
}

const normalizeTemplate = (code) => {
  if (typeof code !== 'string') return ''

  return code
    .replace(/\\r\\n/g, '\n')
    .replace(/\\n/g, '\n')
    .replace(/\r\n/g, '\n')
}

const codeStore = ref({})
const showConsole = ref(false)
const consoleTab = ref('自测输入')
const customInput = ref('')
const running = ref(false)
const submitting = ref(false)
const runResult = ref(null)

const selectedLanguage = computed(() => languageOptions.find(item => item.id === languageId.value) || languageOptions[0])
const currentLanguageKey = computed(() => selectedLanguage.value.key)
const monacoLanguage = computed(() => selectedLanguage.value.monaco)

const currentCode = computed({
  get() {
    return codeStore.value[currentLanguageKey.value] || defaultTemplates[currentLanguageKey.value]
  },
  set(value) {
    codeStore.value = {
      ...codeStore.value,
      [currentLanguageKey.value]: value
    }
  }
})

const parsedExamples = computed(() => {
  if (!problem.value?.examples) return []
  try {
    return JSON.parse(problem.value.examples)
  } catch {
    return []
  }
})

// 将描述按段落切分，模仿牛客题面结构
const parsedSections = computed(() => {
  const desc = problem.value?.description || ''
  if (!desc.trim()) return []

  const titles = ['题目描述', '输入描述', '输出描述', '说明', '提示', '数据范围', '约束条件', '示例']
  const headingRegex = new RegExp(`(^|\\n)\\s*(${titles.join('|')})\\s*[:：]?\\s*(?=\\n|$)`, 'g')

  const matches = []
  let match
  while ((match = headingRegex.exec(desc)) !== null) {
    matches.push({
      title: match[2],
      startIndex: headingRegex.lastIndex,
      headingIndex: match.index + match[1].length
    })
  }

  if (matches.length === 0) {
    return [{ title: '', content: desc }]
  }

  const sections = []
  const preamble = desc.slice(0, matches[0].headingIndex - matches[0].title.length).trim()
  if (preamble) {
    sections.push({ title: '', content: preamble })
  }

  for (let i = 0; i < matches.length; i++) {
    const current = matches[i]
    const next = matches[i + 1]
    const endIndex = next ? next.headingIndex - next.title.length : desc.length
    let content = desc.slice(current.startIndex, endIndex).trim()
    
    // 如果是带格式的约束条件，单独追加
    if (current.title === '题目描述' && problem.value?.constraintsText && !desc.includes('约束条件')) {
      content += '\n\n**约束条件**\n' + problem.value.constraintsText
    }

    sections.push({ title: current.title, content })
  }

  return sections
})

const hasExampleSection = computed(() => {
  return parsedSections.value.some(s => s.title.startsWith('示例'))
})

const buildTemplates = (data) => {
  const t = Object.fromEntries(
    Object.entries(defaultTemplates).map(([key, value]) => [key, normalizeTemplate(value)])
  )

  if (data?.templateCode) t.python = normalizeTemplate(data.templateCode)
  if (data?.languageTemplates) {
    try {
      const parsedTemplates = JSON.parse(data.languageTemplates)
      Object.assign(
        t,
        Object.fromEntries(
          Object.entries(parsedTemplates).map(([key, value]) => [key, normalizeTemplate(value)])
        )
      )
    } catch {}
  }
  return t
}

const loadProblem = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/problems/${route.params.id}`)
    problem.value = res.data
    codeStore.value = buildTemplates(res.data)
    customInput.value = parsedExamples.value[0]?.input || ''
  } catch (error) {
    console.error('Failed to load problem:', error)
  }
}

const resetCode = () => {
  const templates = buildTemplates(problem.value)
  currentCode.value = templates[currentLanguageKey.value] || defaultTemplates[currentLanguageKey.value]
}

const runSample = async () => {
  showConsole.value = true
  consoleTab.value = '运行结果'
  running.value = true
  runResult.value = null
  try {
    const res = await axios.post('http://localhost:8080/api/submissions/run', {
      problemId: problem.value.id,
      sourceCode: currentCode.value,
      languageId: languageId.value,
      stdin: customInput.value
    })
    runResult.value = res.data
  } catch (err) {
    runResult.value = {
      status: 'Error',
      output: err.response?.data?.message || err.message
    }
  } finally {
    running.value = false
  }
}

const submitCode = async () => {
  showConsole.value = true
  consoleTab.value = '运行结果'
  submitting.value = true
  runResult.value = null
  try {
    const res = await axios.post('http://localhost:8080/api/submissions', {
      problemId: problem.value.id,
      sourceCode: currentCode.value,
      languageId: languageId.value
    })
    runResult.value = res.data
    if (res.data.status === 'Accepted') {
      alert('恭喜，提交通过！')
    }
  } catch (err) {
    runResult.value = {
      status: 'Error',
      output: err.response?.data?.message || err.message
    }
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadProblem()
})

watch(() => route.params.id, () => {
  loadProblem()
})
</script>

<style scoped>
.nc-content-html :deep(pre) {
  background: #f7f7f7;
  border: 1px solid #ececec;
  border-radius: 4px;
  padding: 10px 12px;
  overflow-x: auto;
  line-height: 1.6;
  font-size: 13px;
}

.nc-example-box {
  border: 1px solid var(--color-nowcoder-border);
  background: #fafafa;
  border-radius: 4px;
  padding: 10px;
}

.nc-example-title {
  color: #666;
  font-size: 13px;
  margin-bottom: 6px;
}

.nc-example-pre {
  white-space: pre-wrap;
  font-size: 13px;
  line-height: 1.6;
  font-family: Consolas, "Courier New", monospace;
}

.nc-console-tab {
  color: var(--color-nowcoder-text-secondary);
  border-bottom: 2px solid transparent;
  height: 40px;
}

.nc-console-tab.active {
  color: var(--color-nowcoder-blue);
  border-bottom-color: var(--color-nowcoder-blue);
}
</style>
