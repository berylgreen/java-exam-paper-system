<template>
  <div>
    <div v-if="paper" class="paper-header">
      <h1 v-if="!isEditingTitle" @dblclick="startEditTitle" :style="allowEdit ? 'cursor: pointer;' : ''" :title="allowEdit ? '双击修改试卷名' : ''">{{ paper.title }}</h1>
      <el-input 
        v-else
        v-model="editTitleValue"
        class="title-edit-input"
        @blur="finishEditTitle"
        @keyup.enter="finishEditTitle"
        ref="titleInputRef"
      />
      <p>
        <span>
          考试科目:
          <span
            v-if="!isEditingSubject"
            @dblclick="startEditSubject"
            @click="allowEdit && !paper.subjectName ? startEditSubject() : null"
            :style="allowEdit ? 'cursor: pointer; border-bottom: 1px dashed #999; padding-bottom: 1px;' : ''"
            :title="allowEdit ? '双击修改考试科目（用于答题纸）' : ''"
          >{{ paper.subjectName || '未设置（双击填写）' }}</span>
          <el-input
            v-else
            v-model="editSubjectValue"
            size="small"
            style="width: 220px; display: inline-flex;"
            placeholder="输入考试科目名称"
            @blur="finishEditSubject"
            @keyup.enter="finishEditSubject"
            ref="subjectInputRef"
          />
        </span>
        &nbsp;|&nbsp; 总分: {{ paper.totalScore }}分 &nbsp;|&nbsp; 时间: {{ paper.durationMinutes }}分钟 &nbsp;|&nbsp; 共{{ paper.questions ? paper.questions.length : 0 }}题
      </p>
    </div>

    <template v-if="paper">
      <div v-for="(section, idx) in sections" :key="idx">
        <div class="section-title">
          {{ sectionNum(idx) }}、{{ section.typeLabel }}
          <span v-if="allowAdjustCount" style="display:inline-block; margin-left: 8px;">
            (共 <el-input-number size="small" :model-value="section.questions.length" @change="(newVal) => handleCountChange(section.type, section.questions.length, newVal)" :min="0" :max="100" style="width: 100px;"></el-input-number> 题，共{{ section.totalScore }}分)
          </span>
          <span v-else>
            (共{{ section.questions.length }}题，共{{ section.totalScore }}分)
          </span>
        </div>
        <div v-for="(pq, qi) in section.questions" :key="pq.question.id || qi" class="question-item"
             :draggable="allowReorder"
             @dragstart="onDragStart($event, pq, section.type, qi)"
             @dragenter="onDragEnter($event, section.type, qi)"
             @dragend="onDragEnd"
             @dragover.prevent
             @drop="onDrop($event, section.type, qi)"
             :class="{ 'dragging': dragState.dragging && dragState.type === section.type && dragState.fromIndex === qi, 'drag-over': dragState.dragging && dragState.type === section.type && dragState.toIndex === qi && dragState.fromIndex !== qi }">
          <div class="question-content" style="display:flex;align-items:flex-start;">
            <div v-if="allowReorder" class="drag-handle" style="cursor: grab; margin-right: 8px; color: #909399;">
              <el-icon><Rank /></el-icon>
            </div>
            <span style="margin-right: 4px;">{{ qi + 1 }}. ({{ pq.score }}分) </span>
            <div class="markdown-body" style="display:inline-block;flex:1;" v-html="renderMarkdown(pq.question.content)"></div>
            <div style="display: flex; gap: 8px; margin-left: 8px;">
              <el-button v-if="allowEdit" size="small" type="warning" plain @click="emit('edit-question', pq.question)">
                <el-icon><Edit /></el-icon> 编辑
              </el-button>
              <el-button v-if="allowReplace" size="small" type="primary" plain @click="openReplaceDialog(pq)">
                <el-icon><Refresh /></el-icon> 换题
              </el-button>
              <el-button v-if="allowReplace" size="small" type="success" plain @click="autoReplace(pq)">
                <el-icon><MagicStick /></el-icon> 自动换题
              </el-button>
              <el-button v-if="allowDelete" size="small" type="danger" plain @click="emit('remove-specific-question', pq)">
                <el-icon><Delete /></el-icon> 删除
              </el-button>
            </div>
          </div>
          <div v-if="pq.question.projectPath" style="margin-top:8px; padding:8px; background:#f5f7fa; border-radius:4px; font-size: 13px; color: #409EFF; border: 1px solid #d9ecff;">
            <div style="display: flex; align-items: center;">
              <b>📁 题目工程:</b> <a href="javascript:void(0)" @click="downloadProject(pq.question.id, 'project')" style="text-decoration:none; color:inherit; cursor:pointer; margin-left: 4px;" title="点击下载工程">{{ pq.question.projectPath }}</a>
              <el-button type="primary" link size="small" @click="toggleProjectCode(pq.question)" style="margin-left: 10px;">{{ pq.question.showCode ? '隐藏代码' : '查看代码' }}</el-button>
            </div>
          </div>

          <!-- 代码展示区 -->
          <div v-if="pq.question.showCode" style="margin-top: 12px;">
            <div v-if="!pq.question.projectCodes" style="color: #909399; font-size: 12px;">正在加载代码...</div>
            <div v-else-if="Object.keys(pq.question.projectCodes).length === 0" style="color: #909399; font-size: 12px;">工程中没有代码文件</div>
            <div v-else>
              <div v-for="(code, path) in pq.question.projectCodes" :key="path" style="margin-bottom: 12px;">
                <div style="background: #e6f0fa; padding: 4px 12px; font-size: 13px; font-weight: bold; border-top-left-radius: 4px; border-top-right-radius: 4px; color: #333; border: 1px solid #d9ecff; border-bottom: none;">📄 {{ path }}</div>
                <pre style="margin: 0; padding: 12px; background: #fcfcfc; border: 1px solid #d9ecff; border-bottom-left-radius: 4px; border-bottom-right-radius: 4px; font-size: 13px; overflow-x: auto;"><code>{{ code }}</code></pre>
              </div>
            </div>
          </div>

          <div v-if="showAnswer && pq.question.answerProjectPath" style="margin-top:8px; padding:8px; background:#f0f9eb; border-radius:4px; font-size: 13px; color: #67C23A; border: 1px solid #e1f3d8;">
            <div style="display: flex; align-items: center;">
              <b>📁 答案工程:</b> <a href="javascript:void(0)" @click="downloadProject(pq.question.id, 'answer')" style="text-decoration:none; color:inherit; cursor:pointer; margin-left: 4px;" title="点击下载答案工程">{{ pq.question.answerProjectPath }}</a>
              <el-button type="success" link size="small" @click="toggleAnswerProjectCode(pq.question)" style="margin-left: 10px;">{{ pq.question.showAnswerCode ? '隐藏代码' : '查看代码' }}</el-button>
            </div>
          </div>

          <!-- 答案代码展示区 -->
          <div v-if="showAnswer && pq.question.showAnswerCode" style="margin-top: 12px;">
            <div v-if="!pq.question.answerProjectCodes" style="color: #909399; font-size: 12px;">正在加载代码...</div>
            <div v-else-if="Object.keys(pq.question.answerProjectCodes).length === 0" style="color: #909399; font-size: 12px;">工程中没有代码文件</div>
            <div v-else>
              <div v-for="(code, path) in pq.question.answerProjectCodes" :key="path" style="margin-bottom: 12px;">
                <div style="background: #f0f9eb; padding: 4px 12px; font-size: 13px; font-weight: bold; border-top-left-radius: 4px; border-top-right-radius: 4px; color: #333; border: 1px solid #e1f3d8; border-bottom: none;">📄 {{ path }}</div>
                <pre style="margin: 0; padding: 12px; background: #fcfcfc; border: 1px solid #e1f3d8; border-bottom-left-radius: 4px; border-bottom-right-radius: 4px; font-size: 13px; overflow-x: auto;"><code>{{ code }}</code></pre>
              </div>
            </div>
          </div>
          <!-- 选项 -->
          <div v-if="pq.question.options" class="question-options">
            <div v-for="opt in parseOpts(pq.question.options)" :key="opt.label" class="option">{{ opt.label }}. {{ opt.text }}</div>
          </div>
          <!-- 答案 -->
          <div v-if="showAnswer" class="answer-block">
            <div style="display:flex;">
              <b style="white-space:nowrap;margin-right:4px;">答案: </b>
              <div class="markdown-body" style="flex:1;" v-html="renderMarkdown(pq.question.answer)"></div>
            </div>
            <div v-if="pq.question.explanation" style="margin-top:4px; display:flex;">
              <b style="white-space:nowrap;margin-right:4px;">解析: </b>
              <div class="markdown-body" style="flex:1;" v-html="renderMarkdown(pq.question.explanation)"></div>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- 替换题目弹窗 -->
    <el-dialog v-model="replaceDialog.visible" title="选择替换题目" width="80%" top="5vh" append-to-body>
      <div style="margin-bottom: 16px; display: flex; gap: 16px; align-items: center;">
        <span style="font-weight:bold;color:#606266;">当前题型：{{ typeLabels[replaceDialog.targetType] }}</span>
        <el-select v-model="replaceDialog.searchForm.chapterId" placeholder="筛选章节" clearable size="small" style="width: 150px" @change="onFilterChange">
          <el-option v-for="c in chapters" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="replaceDialog.searchForm.difficulty" placeholder="筛选难度" clearable size="small" style="width: 120px" @change="onFilterChange">
          <el-option label="简单" value="EASY" />
          <el-option label="中等" value="MEDIUM" />
          <el-option label="困难" value="HARD" />
        </el-select>
        <el-select v-model="replaceDialog.searchForm.favorite" placeholder="筛选收藏" clearable size="small" style="width: 110px" @change="onFilterChange">
          <el-option label="已收藏" :value="true" />
          <el-option label="未收藏" :value="false" />
        </el-select>
      </div>
      
      <el-table :data="replaceDialog.candidates" v-loading="replaceDialog.loading" max-height="500px">
        <el-table-column label="题目内容" min-width="300">
          <template #default="{ row }">
            <div style="display:flex;">
              <el-icon v-if="row.favorite" style="color: #e6a23c; margin-right: 4px; margin-top: 4px;"><StarFilled /></el-icon>
              <div class="markdown-body" style="flex:1;" v-html="renderMarkdown(row.content)"></div>
            </div>
            <div v-if="row.options" style="margin-top: 8px; color: #666; font-size: 13px;">
              <span v-for="opt in parseOpts(row.options)" :key="opt.label" style="margin-right: 12px;">{{ opt.label }}. {{ opt.text }}</span>
            </div>
            <div v-if="row.projectPath" style="margin-top: 4px; color: #409EFF; font-size: 12px;">
              📁 <a href="javascript:void(0)" @click="downloadProject(row.id, 'project')" style="text-decoration:none; color:inherit; cursor:pointer;" title="点击下载工程">{{ row.projectPath }}</a>
            </div>
            <div v-if="row.answerProjectPath" style="margin-top: 4px; color: #67C23A; font-size: 12px;">
              📁 <a href="javascript:void(0)" @click="downloadProject(row.id, 'answer')" style="text-decoration:none; color:inherit; cursor:pointer;" title="点击下载答案工程">{{ row.answerProjectPath }}</a>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="chapterName" label="章节" width="120" />
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="{ row }">
            <el-tag :type="row.difficulty === 'EASY' ? 'success' : row.difficulty === 'MEDIUM' ? 'warning' : 'danger'">
              {{ row.difficulty === 'EASY' ? '简单' : row.difficulty === 'MEDIUM' ? '中等' : '困难' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="confirmReplace(row)" :disabled="row.id === replaceDialog.targetPq?.question?.id">替换</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 16px; text-align: right;">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="replaceDialog.total"
          :page-size="replaceDialog.searchForm.size"
          v-model:current-page="replaceDialog.searchForm.page"
          @current-change="searchAlternatives"
        />
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.question-item {
  transition: all 0.2s;
  border: 1px solid transparent;
}
.question-item.dragging {
  opacity: 0.5;
  background-color: #f5f7fa;
}
.question-item.drag-over {
  border-top: 2px dashed #409eff;
}
.title-edit-input {
  font-size: 2em;
  font-weight: bold;
  text-align: center;
  margin-bottom: 0.67em;
  width: 80%;
  display: block;
  margin-left: auto;
  margin-right: auto;
}
.title-edit-input :deep(.el-input__inner) {
  text-align: center;
}
</style>

<script setup>
import { computed, ref, onMounted, nextTick } from 'vue'
import { marked } from 'marked'
import { questionApi } from '../api'
import { ElMessage } from 'element-plus'

const renderMarkdown = (text) => {
  if (!text) return ''
  return marked.parse(text)
}

const emit = defineEmits(['replace-question', 'edit-question', 'reorder', 'update-title', 'update-subject', 'add-questions', 'remove-questions', 'remove-specific-question'])

const handleCountChange = (type, oldVal, newVal) => {
  if (newVal > oldVal) {
    emit('add-questions', { type, count: newVal - oldVal })
  } else if (newVal < oldVal) {
    emit('remove-questions', { type, count: oldVal - newVal })
  }
}

const downloadProject = (id, type = 'project') => {
  window.open(`/api/questions/${id}/download-project?type=${type}`, '_blank')
}

const isEditingTitle = ref(false)
const editTitleValue = ref('')
const titleInputRef = ref(null)

const isEditingSubject = ref(false)
const editSubjectValue = ref('')
const subjectInputRef = ref(null)

const toggleProjectCode = async (question) => {
  if (question.showCode) {
    question.showCode = false;
  } else {
    question.showCode = true;
    if (!question.projectCodes) {
      try {
        const res = await questionApi.getProjectCode(question.id);
        question.projectCodes = res.data;
      } catch (e) {
        console.error('获取题目工程代码失败', e);
        question.projectCodes = {};
      }
    }
  }
}

const toggleAnswerProjectCode = async (question) => {
  if (question.showAnswerCode) {
    question.showAnswerCode = false;
  } else {
    question.showAnswerCode = true;
    if (!question.answerProjectCodes) {
      try {
        const res = await questionApi.getProjectCode(question.id, 'answer');
        question.answerProjectCodes = res.data;
      } catch (e) {
        console.error('获取答案工程代码失败', e);
        question.answerProjectCodes = {};
      }
    }
  }
}

const startEditTitle = () => {
  if (!props.allowEdit) return
  editTitleValue.value = props.paper.title
  isEditingTitle.value = true
  nextTick(() => {
    titleInputRef.value?.focus()
  })
}

const finishEditTitle = () => {
  if (!isEditingTitle.value) return
  isEditingTitle.value = false
  if (editTitleValue.value && editTitleValue.value.trim() !== props.paper.title) {
    emit('update-title', editTitleValue.value.trim())
  }
}

const startEditSubject = () => {
  if (!props.allowEdit) return
  editSubjectValue.value = props.paper.subjectName || ''
  isEditingSubject.value = true
  nextTick(() => {
    subjectInputRef.value?.focus()
  })
}

const finishEditSubject = () => {
  if (!isEditingSubject.value) return
  isEditingSubject.value = false
  const nextVal = (editSubjectValue.value || '').trim()
  const prevVal = (props.paper.subjectName || '').trim()
  if (nextVal !== prevVal) {
    emit('update-subject', nextVal)
  }
}

const props = defineProps({
  paper: {
    type: Object,
    required: true
  },
  showAnswer: {
    type: Boolean,
    default: false
  },
  allowReplace: {
    type: Boolean,
    default: false
  },
  allowEdit: {
    type: Boolean,
    default: false
  },
  allowReorder: {
    type: Boolean,
    default: false
  },
  allowAdjustCount: {
    type: Boolean,
    default: false
  },
  allowDelete: {
    type: Boolean,
    default: false
  },
  allowedChapters: {
    type: Array,
    default: () => []
  }
})

const typeOrder = ['SINGLE_CHOICE','MULTIPLE_CHOICE','TRUE_FALSE','FILL_BLANK','SHORT_ANSWER','PROGRAMMING']
const typeLabels = { SINGLE_CHOICE:'单选题', MULTIPLE_CHOICE:'多选题', TRUE_FALSE:'判断题', FILL_BLANK:'填空题', SHORT_ANSWER:'简答题', PROGRAMMING:'编程题' }
const sectionNums = ['一','二','三','四','五','六','七']
const sectionNum = (i) => i < sectionNums.length ? sectionNums[i] : String(i + 1)
const parseOpts = (s) => {
  if (!s) return []
  try {
    let parsed = JSON.parse(s)
    if (typeof parsed === 'string') {
      parsed = JSON.parse(parsed)
    }
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

const sections = computed(() => {
  if (!props.paper?.questions) return []
  const grouped = {}
  for (const pq of props.paper.questions) {
    const t = pq.question.type
    if (!grouped[t]) grouped[t] = []
    grouped[t].push(pq)
  }
  return typeOrder.filter(t => grouped[t]).map(t => ({
    type: t,
    typeLabel: typeLabels[t],
    questions: grouped[t],
    totalScore: grouped[t].reduce((s, pq) => s + pq.score, 0)
  }))
})

// === 拖拽排序逻辑 ===
const dragState = ref({
  dragging: false,
  pq: null,
  type: null,
  fromIndex: -1,
  toIndex: -1
})

const onDragStart = (e, pq, type, index) => {
  dragState.value = { dragging: true, pq, type, fromIndex: index, toIndex: index }
  e.dataTransfer.effectAllowed = 'move'
}

const onDragEnter = (e, type, index) => {
  if (!dragState.value.dragging || dragState.value.type !== type) return
  dragState.value.toIndex = index
}

const onDragEnd = (e) => {
  dragState.value.dragging = false
}

const onDrop = (e, type, index) => {
  if (!dragState.value.dragging || dragState.value.type !== type) return
  const from = dragState.value.fromIndex
  const to = index
  if (from !== to && from !== -1) {
    const newQuestions = [...props.paper.questions]
    const typeItems = newQuestions.filter(pq => pq.question.type === type)
    const movedItem = typeItems.splice(from, 1)[0]
    typeItems.splice(to, 0, movedItem)
    
    let typeIndex = 0
    for (let i = 0; i < newQuestions.length; i++) {
      if (newQuestions[i].question.type === type) {
        newQuestions[i] = typeItems[typeIndex++]
      }
    }
    
    newQuestions.forEach((pq, i) => {
      pq.questionOrder = i + 1
    })
    
    props.paper.questions.splice(0, props.paper.questions.length, ...newQuestions)
    emit('reorder', newQuestions)
  }
  dragState.value.dragging = false
}

// === 换题逻辑 ===
const chapters = ref([])
const replaceDialog = ref({
  visible: false,
  targetPq: null,
  targetType: '',
  loading: false,
  candidates: [],
  total: 0,
  searchForm: {
    chapterId: null,
    difficulty: '',
    favorite: null,
    page: 1,
    size: 10
  }
})

const openReplaceDialog = async (pq) => {
  replaceDialog.value.targetPq = pq
  replaceDialog.value.targetType = pq.question.type
  const chapterName = pq.question.chapterName || pq.question.chapter || ''
  const chapterObj = chapters.value.find(c => c.name === chapterName)
  replaceDialog.value.searchForm.chapterId = chapterObj ? chapterObj.id : null
  replaceDialog.value.searchForm.difficulty = pq.question.difficulty || ''
  replaceDialog.value.searchForm.favorite = null
  replaceDialog.value.searchForm.page = 1
  replaceDialog.value.visible = true
  await searchAlternatives()
}

const searchAlternatives = async () => {
  replaceDialog.value.loading = true
  try {
    const res = await questionApi.list({
      type: replaceDialog.value.targetType,
      chapterId: replaceDialog.value.searchForm.chapterId || undefined,
      difficulty: replaceDialog.value.searchForm.difficulty || undefined,
      favorite: replaceDialog.value.searchForm.favorite !== null && replaceDialog.value.searchForm.favorite !== '' ? replaceDialog.value.searchForm.favorite : undefined,
      page: replaceDialog.value.searchForm.page - 1, // 后端分页从0开始
      size: replaceDialog.value.searchForm.size
    })
    replaceDialog.value.candidates = res.data.content || []
    replaceDialog.value.total = res.data.totalElements || 0
  } catch (e) {
    console.error('搜索替换题目失败', e)
  }
  replaceDialog.value.loading = false
}

const onFilterChange = async () => {
  replaceDialog.value.searchForm.page = 1
  await searchAlternatives()
}

const confirmReplace = (newQuestion) => {
  emit('replace-question', { oldPq: replaceDialog.value.targetPq, newQuestion })
  replaceDialog.value.visible = false
}

const autoReplace = async (pq) => {
  const chapterName = pq.question.chapterName || pq.question.chapter || ''
  const chapterObj = chapters.value.find(c => c.name === chapterName)
  const chapterId = chapterObj ? chapterObj.id : undefined
  
  try {
    let res = await questionApi.list({
      type: pq.question.type,
      chapterId: chapterId,
      difficulty: pq.question.difficulty || undefined,
      page: 0,
      size: 100
    })
    
    let candidates = res.data.content || []
    
    // 排除当前题目
    candidates = candidates.filter(q => q.id !== pq.question.id)
    
    // 排除试卷中已有的题目
    if (props.paper && props.paper.questions) {
      const currentIds = props.paper.questions.map(p => p.question.id)
      candidates = candidates.filter(q => !currentIds.includes(q.id))
    }

    let fromOtherChapter = false;
    
    if (candidates.length === 0) {
      // 如果同章节没有多余题目，则放宽章节限制，从其它章节同难度中挑选
      res = await questionApi.list({
        type: pq.question.type,
        difficulty: pq.question.difficulty || undefined,
        page: 0,
        size: 100
      })
      
      candidates = res.data.content || []
      candidates = candidates.filter(q => q.id !== pq.question.id)
      
      if (props.paper && props.paper.questions) {
        const currentIds = props.paper.questions.map(p => p.question.id)
        candidates = candidates.filter(q => !currentIds.includes(q.id))
      }
      
      // 限制只能在初始选定的章节范围内换题
      if (props.allowedChapters && props.allowedChapters.length > 0) {
        candidates = candidates.filter(q => {
          const qChap = q.chapterName || q.chapter || ''
          return props.allowedChapters.includes(qChap)
        })
      }
      
      fromOtherChapter = true;
    }
    
    if (candidates.length === 0) {
      ElMessage.warning('没有找到任何可用的替换题目')
      return
    }
    
    // 随机抽取一题
    const randomIdx = Math.floor(Math.random() * candidates.length)
    const newQuestion = candidates[randomIdx]
    
    if (fromOtherChapter) {
      ElMessage.success('同章节无多余题目，已为您从其它章节中挑选')
    }
    
    emit('replace-question', { oldPq: pq, newQuestion })
  } catch (e) {
    console.error('自动换题失败', e)
    ElMessage.error('自动换题失败')
  }
}

onMounted(async () => {
  try {
    chapters.value = (await questionApi.chapters()).data || []
  } catch (e) {
    console.error('加载章节失败', e)
  }
})
</script>
