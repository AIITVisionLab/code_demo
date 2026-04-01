<template>
  <div>
    <div class="nowcoder-card p-5 mb-4 flex items-center justify-between">
      <h2 class="text-xl font-bold text-nowcoder-text-primary">竞赛管理</h2>
      <button @click="showForm = true; editingContest = null; resetForm()" class="nowcoder-btn px-4 py-1.5 rounded text-sm">
        创建竞赛
      </button>
    </div>

    <!-- Contest List -->
    <div v-for="c in contests" :key="c.id" class="nowcoder-card p-4 mb-3">
      <div class="flex items-center justify-between">
        <div>
          <span class="font-semibold">{{ c.title }}</span>
          <span :class="c.status === 'PUBLISHED' ? 'text-green-600' : 'text-gray-500'" class="text-xs ml-2">{{ c.status }}</span>
        </div>
        <div class="flex gap-2">
          <button @click="manageQuestions(c)" class="text-nowcoder-blue text-sm hover:underline">题目管理</button>
          <router-link :to="`/admin/contest/${c.id}/results`" class="text-nowcoder-blue text-sm hover:underline">成绩</router-link>
          <button @click="editContest(c)" class="text-nowcoder-blue text-sm hover:underline">编辑</button>
          <button @click="deleteContest(c.id)" class="text-red-500 text-sm hover:underline">删除</button>
        </div>
      </div>
      <div class="text-xs text-nowcoder-text-secondary mt-1">
        时长 {{ c.durationMinutes }}分钟 | 全屏{{ c.fullscreenRequired ? '✓' : '✗' }} | 切屏检测{{ c.tabSwitchDetection ? '✓' : '✗' }}
      </div>
    </div>

    <!-- Contest Form Modal -->
    <div v-if="showForm" class="fixed inset-0 bg-black/40 z-50 flex items-center justify-center" @click.self="showForm = false">
      <div class="bg-white rounded-lg p-6 w-[560px] max-h-[80vh] overflow-y-auto">
        <h3 class="text-lg font-bold mb-4">{{ editingContest ? '编辑竞赛' : '创建竞赛' }}</h3>
        <div class="space-y-3">
          <div>
            <label class="block text-sm font-medium mb-1">标题</label>
            <input v-model="form.title" class="w-full h-9 border border-nowcoder-border rounded px-3 text-sm outline-none focus:border-nowcoder-blue" />
          </div>
          <div>
            <label class="block text-sm font-medium mb-1">描述</label>
            <textarea v-model="form.description" rows="3" class="w-full border border-nowcoder-border rounded px-3 py-2 text-sm outline-none focus:border-nowcoder-blue"></textarea>
          </div>
          <div class="grid grid-cols-2 gap-3">
            <div>
              <label class="block text-sm font-medium mb-1">开始时间</label>
              <input v-model="form.startTime" type="datetime-local" class="w-full h-9 border border-nowcoder-border rounded px-3 text-sm" />
            </div>
            <!-- PLACEHOLDER_FORM_REST -->
            <div>
              <label class="block text-sm font-medium mb-1">结束时间</label>
              <input v-model="form.endTime" type="datetime-local" class="w-full h-9 border border-nowcoder-border rounded px-3 text-sm" />
            </div>
          </div>
          <div class="grid grid-cols-3 gap-3">
            <div>
              <label class="block text-sm font-medium mb-1">时长(分钟)</label>
              <input v-model.number="form.durationMinutes" type="number" class="w-full h-9 border border-nowcoder-border rounded px-3 text-sm" />
            </div>
            <div class="flex items-end gap-2">
              <label class="flex items-center gap-1 text-sm"><input type="checkbox" v-model="form.fullscreenRequired" /> 全屏要求</label>
            </div>
            <div class="flex items-end gap-2">
              <label class="flex items-center gap-1 text-sm"><input type="checkbox" v-model="form.tabSwitchDetection" /> 切屏检测</label>
            </div>
          </div>
          <div>
            <label class="block text-sm font-medium mb-1">状态</label>
            <select v-model="form.status" class="w-full h-9 border border-nowcoder-border rounded px-3 text-sm">
              <option value="DRAFT">草稿</option>
              <option value="PUBLISHED">已发布</option>
              <option value="ENDED">已结束</option>
            </select>
          </div>
        </div>
        <div class="flex justify-end gap-2 mt-5">
          <button @click="showForm = false" class="px-4 py-1.5 rounded border border-nowcoder-border text-sm">取消</button>
          <button @click="saveContest" class="nowcoder-btn px-4 py-1.5 rounded text-sm">保存</button>
        </div>
      </div>
    </div>

    <!-- Question Management Modal -->
    <div v-if="showQuestions" class="fixed inset-0 bg-black/40 z-50 flex items-center justify-center" @click.self="showQuestions = false">
      <div class="bg-white rounded-lg p-6 w-[700px] max-h-[85vh] overflow-y-auto">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-lg font-bold">题目管理 - {{ currentContest?.title }}</h3>
          <button @click="showQuestions = false" class="text-gray-400 hover:text-gray-600 text-xl">&times;</button>
        </div>

        <!-- Existing questions -->
        <div v-for="(q, i) in questions" :key="q.id" class="border border-nowcoder-border rounded p-3 mb-2">
          <div class="flex items-center justify-between">
            <span class="text-sm font-medium">
              #{{ i + 1 }} [{{ typeLabel(q.type) }}] {{ q.type === 'PROGRAMMING' ? `编程题 #${q.problemId}` : q.questionText?.substring(0, 40) }}
              <span class="text-nowcoder-text-secondary">({{ q.points }}分)</span>
            </span>
            <button @click="removeQuestion(q.id)" class="text-red-500 text-xs hover:underline">删除</button>
          </div>
        </div>

        <!-- Add question form -->
        <div class="border-t border-nowcoder-border pt-4 mt-4">
          <h4 class="font-semibold text-sm mb-3">添加题目</h4>
          <div class="space-y-3">
            <div class="grid grid-cols-2 gap-3">
              <div>
                <label class="block text-xs font-medium mb-1">题目类型</label>
                <select v-model="qForm.type" class="w-full h-9 border border-nowcoder-border rounded px-3 text-sm">
                  <option value="SINGLE_CHOICE">单选题</option>
                  <option value="FILL_BLANK">填空题</option>
                  <option value="PROGRAMMING">编程题</option>
                </select>
              </div>
              <div>
                <label class="block text-xs font-medium mb-1">分值</label>
                <input v-model.number="qForm.points" type="number" class="w-full h-9 border border-nowcoder-border rounded px-3 text-sm" />
              </div>
            </div>
            <!-- PLACEHOLDER_QFORM -->
            <template v-if="qForm.type !== 'PROGRAMMING'">
              <div>
                <label class="block text-xs font-medium mb-1">题目内容</label>
                <textarea v-model="qForm.questionText" rows="2" class="w-full border border-nowcoder-border rounded px-3 py-2 text-sm"></textarea>
              </div>
            </template>
            <template v-if="qForm.type === 'SINGLE_CHOICE'">
              <div class="grid grid-cols-2 gap-2">
                <input v-for="(_, idx) in 4" :key="idx" v-model="qForm.optionList[idx]"
                  :placeholder="'选项 ' + 'ABCD'[idx]"
                  class="h-9 border border-nowcoder-border rounded px-3 text-sm" />
              </div>
              <div>
                <label class="block text-xs font-medium mb-1">正确答案</label>
                <select v-model="qForm.correctAnswer" class="w-32 h-9 border border-nowcoder-border rounded px-3 text-sm">
                  <option v-for="l in ['A','B','C','D']" :key="l" :value="l">{{ l }}</option>
                </select>
              </div>
            </template>
            <template v-if="qForm.type === 'FILL_BLANK'">
              <div>
                <label class="block text-xs font-medium mb-1">正确答案</label>
                <input v-model="qForm.correctAnswer" class="w-full h-9 border border-nowcoder-border rounded px-3 text-sm" />
              </div>
            </template>
            <template v-if="qForm.type === 'PROGRAMMING'">
              <div>
                <label class="block text-xs font-medium mb-1">选择编程题</label>
                <select v-model="qForm.problemId" class="w-full h-9 border border-nowcoder-border rounded px-3 text-sm">
                  <option v-for="p in problems" :key="p.id" :value="p.id">{{ p.id }}. {{ p.title }}</option>
                </select>
              </div>
            </template>
            <button @click="addQuestion" class="nowcoder-btn px-4 py-1.5 rounded text-sm">添加</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const API = 'http://localhost:8080/api'
const contests = ref([])
const showForm = ref(false)
const editingContest = ref(null)
const form = ref({})
const showQuestions = ref(false)
const currentContest = ref(null)
const questions = ref([])
const problems = ref([])
const qForm = ref({ type: 'SINGLE_CHOICE', points: 10, optionList: ['', '', '', ''], correctAnswer: '', questionText: '', problemId: null })

const resetForm = () => {
  form.value = { title: '', description: '', startTime: '', endTime: '', durationMinutes: 120, fullscreenRequired: false, tabSwitchDetection: false, status: 'DRAFT' }
}

const loadContests = async () => {
  const { data } = await axios.get(`${API}/contests`)
  contests.value = data
}

onMounted(() => { loadContests(); loadProblems() })

const loadProblems = async () => {
  const { data } = await axios.get(`${API}/problems`)
  problems.value = data
}

const editContest = (c) => {
  editingContest.value = c
  form.value = { ...c, startTime: c.startTime?.substring(0, 16), endTime: c.endTime?.substring(0, 16) }
  showForm.value = true
}

const saveContest = async () => {
  if (editingContest.value) {
    await axios.put(`${API}/contests/${editingContest.value.id}`, form.value)
  } else {
    await axios.post(`${API}/contests`, form.value)
  }
  showForm.value = false
  loadContests()
}

const deleteContest = async (id) => {
  if (confirm('确定删除？')) {
    await axios.delete(`${API}/contests/${id}`)
    loadContests()
  }
}

const manageQuestions = async (c) => {
  currentContest.value = c
  const { data } = await axios.get(`${API}/contests/${c.id}/questions`)
  questions.value = data
  showQuestions.value = true
}

const addQuestion = async () => {
  const q = { ...qForm.value, sortOrder: questions.value.length + 1 }
  if (q.type === 'SINGLE_CHOICE') {
    q.options = JSON.stringify(q.optionList)
  }
  delete q.optionList
  await axios.post(`${API}/contests/${currentContest.value.id}/questions`, q)
  const { data } = await axios.get(`${API}/contests/${currentContest.value.id}/questions`)
  questions.value = data
  qForm.value = { type: 'SINGLE_CHOICE', points: 10, optionList: ['', '', '', ''], correctAnswer: '', questionText: '', problemId: null }
}

const removeQuestion = async (id) => {
  await axios.delete(`${API}/contests/questions/${id}`)
  questions.value = questions.value.filter(q => q.id !== id)
}

const typeLabel = (t) => ({ SINGLE_CHOICE: '单选', FILL_BLANK: '填空', PROGRAMMING: '编程' }[t] || t)
</script>
