<template>
  <div>
    <h2 class="page-title">🎲 自动组卷</h2>

    <!-- 规则模板工具栏 -->
    <div class="glass-card" style="margin-bottom:18px;padding:16px 20px;">
      <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;">
        <div style="display:flex;align-items:center;gap:12px;flex-wrap:wrap;">
          <span style="font-weight:700;color:var(--text-primary);font-size:15px;">📋 组卷规则模板</span>
          <el-select
            v-model="selectedTemplateId"
            placeholder="选择规则模板快速应用"
            clearable
            style="width:260px;"
            @change="handleTemplateSelect"
          >
            <el-option
              v-for="tpl in templates"
              :key="tpl.id"
              :label="tpl.name"
              :value="tpl.id"
            >
              <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
                <span>{{ tpl.name }}</span>
                <el-tag v-if="tpl.isDefault" type="success" size="small" effect="dark">默认</el-tag>
              </div>
            </el-option>
          </el-select>
          <span v-if="activeTemplate?.description" style="font-size:12px;color:var(--text-secondary);">
            {{ activeTemplate.description }}
          </span>
        </div>

        <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
          <el-button
            v-if="selectedTemplateId"
            type="warning"
            plain
            size="small"
            :loading="templateSaving"
            @click="updateCurrentTemplate"
          >更新当前模板</el-button>
          <el-button type="primary" plain size="small" @click="openSaveTemplateDialog">
            另存为模板
          </el-button>
          <el-button size="small" @click="templateManagerVisible = true">
            管理模板 ({{ templates.length }})
          </el-button>
        </div>
      </div>
    </div>

    <div class="glass-card">
      <el-form :model="form" label-width="100px">
        <el-form-item label="试卷标题">
          <el-input v-model="form.title" placeholder="例：Java期末考试A卷"/>
        </el-form-item>
        <el-form-item label="考试时长(分)">
          <div style="display:flex;align-items:center;gap:20px;">
            <el-input-number v-model="form.durationMinutes" :min="30" :max="300" :step="10"/>
            <span style="color:var(--primary-color);font-size:16px;font-weight:bold;">预计总分：{{ currentTotalScore }} 分</span>
          </div>
        </el-form-item>
      </el-form>

      <h3 style="color:var(--text-primary);margin:20px 0 12px;font-size:16px;font-weight:700;">📝 题型配置</h3>
      <div class="config-grid">
        <div class="config-item">
          <label style="display:flex; align-items:center;">单选题数量 <span style="color:#888;font-size:12px;margin-left:4px;display:flex;align-items:center;">(<el-input-number v-model="form.singleChoiceScore" :min="1" :max="100" size="small" :controls="false" style="width: 45px; margin: 0 4px;"/>分/题)</span></label>
          <el-input-number v-model="form.singleChoiceCount" :min="0" :max="30" size="small"/>
        </div>
        <div class="config-item">
          <label style="display:flex; align-items:center;">多选题数量 <span style="color:#888;font-size:12px;margin-left:4px;display:flex;align-items:center;">(<el-input-number v-model="form.multipleChoiceScore" :min="1" :max="100" size="small" :controls="false" style="width: 45px; margin: 0 4px;"/>分/题)</span></label>
          <el-input-number v-model="form.multipleChoiceCount" :min="0" :max="20" size="small"/>
        </div>
        <div class="config-item">
          <label style="display:flex; align-items:center;">判断题数量 <span style="color:#888;font-size:12px;margin-left:4px;display:flex;align-items:center;">(<el-input-number v-model="form.trueFalseScore" :min="1" :max="100" size="small" :controls="false" style="width: 45px; margin: 0 4px;"/>分/题)</span></label>
          <el-input-number v-model="form.trueFalseCount" :min="0" :max="20" size="small"/>
        </div>
        <div class="config-item">
          <label style="display:flex; align-items:center;">填空题数量 <span style="color:#888;font-size:12px;margin-left:4px;display:flex;align-items:center;">(<el-input-number v-model="form.fillBlankScore" :min="1" :max="100" size="small" :controls="false" style="width: 45px; margin: 0 4px;"/>分/题)</span></label>
          <el-input-number v-model="form.fillBlankCount" :min="0" :max="20" size="small"/>
        </div>
        <div class="config-item">
          <label style="display:flex; align-items:center;">简答题数量 <span style="color:#888;font-size:12px;margin-left:4px;display:flex;align-items:center;">(<el-input-number v-model="form.shortAnswerScore" :min="1" :max="100" size="small" :controls="false" style="width: 45px; margin: 0 4px;"/>分/题)</span></label>
          <el-input-number v-model="form.shortAnswerCount" :min="0" :max="10" size="small"/>
        </div>
        <div class="config-item">
          <label style="display:flex; align-items:center;">程序分析题数量 <span style="color:#888;font-size:12px;margin-left:4px;display:flex;align-items:center;">(<el-input-number v-model="form.codeReadingScore" :min="1" :max="100" size="small" :controls="false" style="width: 45px; margin: 0 4px;"/>分/题)</span></label>
          <el-input-number v-model="form.codeReadingCount" :min="0" :max="5" size="small"/>
        </div>
        <div class="config-item">
          <label style="display:flex; align-items:center;">编程题数量 <span style="color:#888;font-size:12px;margin-left:4px;display:flex;align-items:center;">(<el-input-number v-model="form.programmingScore" :min="1" :max="100" size="small" :controls="false" style="width: 45px; margin: 0 4px;" placeholder="动态"/>分/题)</span></label>
          <el-input-number v-model="form.programmingCount" :min="0" :max="5" size="small"/>
        </div>
      </div>

      <h3 style="color:var(--text-primary);margin:20px 0 12px;font-size:16px;font-weight:700;">⚡ 难度比例</h3>
      <div class="config-grid">
        <div class="config-item"><label>简单 {{ form.easyPercent }}%</label><el-slider v-model="form.easyPercent" :max="100"/></div>
        <div class="config-item"><label>中等 {{ form.mediumPercent }}%</label><el-slider v-model="form.mediumPercent" :max="100"/></div>
        <div class="config-item"><label>困难 {{ form.hardPercent }}%</label><el-slider v-model="form.hardPercent" :max="100"/></div>
      </div>

      <h3 style="color:var(--text-primary);margin:20px 0 12px;font-size:16px;font-weight:700;">📗 来源比例</h3>
      <div class="config-grid">
        <div class="config-item"><label>📖 课后习题原题 {{ form.textbookPercent }}%</label><el-slider v-model="form.textbookPercent" :max="100" @input="onTextbookChange"/></div>
        <div class="config-item"><label>🌐 网络来源 {{ form.networkPercent }}%</label><el-slider v-model="form.networkPercent" :max="100" @input="onNetworkChange"/></div>
      </div>
      <div style="color:var(--text-secondary);font-size:13px;margin-bottom:16px;font-weight:500;">来源比例总和应为100%，当前总和：{{ form.textbookPercent + form.networkPercent }}%</div>

      <h3 style="color:var(--text-primary);margin:20px 0 12px;font-size:16px;font-weight:700;">📖 章节范围</h3>
      <div style="margin-bottom:24px">
        <div style="display:flex;align-items:center;gap:12px;margin-bottom:12px;padding-bottom:10px;border-bottom:1px solid rgba(255,255,255,0.1)">
          <el-checkbox
            v-model="checkAll"
            :indeterminate="isIndeterminate"
            @change="handleCheckAllChange"
            style="color:#bbb"
          >全选</el-checkbox>
          <span style="color:#bbb;margin-left:20px;font-size:14px">
            默认考到第 <el-input-number v-model="form.maxChapter" :min="1" :max="20" size="small" style="width:100px;margin:0 8px" @change="applyMaxChapter"/> 章
          </span>
        </div>
        <el-checkbox-group v-model="form.chapters" @change="handleChapterChange">
          <el-checkbox v-for="c in chapters" :key="c.id" :label="c.name" :value="c.name" style="color:#bbb;margin-bottom:6px"/>
        </el-checkbox-group>
        <div style="margin-top:8px;color:var(--text-secondary);font-size:13px;font-weight:500;">不选则从全部章节抽取</div>
      </div>

      <h3 style="color:var(--text-primary);margin:20px 0 12px;font-size:16px;font-weight:700;">⚙️ 高级设置</h3>
      <div style="margin-bottom:24px;background:var(--primary-light);padding:16px;border-radius:12px;border:1px solid var(--border-color)">
        <div style="margin-bottom:16px">
          <el-switch
            v-model="form.mustIncludeProject"
            active-text="必须包含项目题"
            style="--el-switch-on-color: #6dd49e;"
          />
          <div style="margin-top:8px;color:#999;font-size:12px">开启后，组卷时将强制确保试卷中至少有一道带附加工程项目的题目。</div>
        </div>

        <div>
          <el-switch
            v-model="form.specificProgrammingChapters"
            active-text="分别指定每一道编程题的章节与分值"
            style="--el-switch-on-color: #6dd49e;"
          />
          <div style="margin-top:8px;color:#999;font-size:12px">开启后，可以为每一道编程题单独指定出题章节与分值（输入每题分值时以输入为准，留空则沿用统一或默认分值）。</div>
          
          <div v-if="form.specificProgrammingChapters && form.programmingCount > 0" style="margin-top: 12px; display: flex; flex-direction: column; gap: 8px;">
            <div v-for="i in form.programmingCount" :key="i" style="display: flex; align-items: center; gap: 12px; flex-wrap: wrap;">
              <span style="color:#bbb;font-size:14px;width:70px">第 {{ i }} 题:</span>
              <el-select v-model="form.programmingQuestionChapters[i-1]" placeholder="选择章节" size="small" style="width: 180px">
                <el-option v-for="c in chapters" :key="c.id" :label="c.name" :value="c.name" />
              </el-select>
              <div style="display: flex; align-items: center; gap: 6px;">
                <el-input-number
                  v-model="form.programmingQuestionScores[i-1]"
                  :min="1"
                  :max="100"
                  :precision="0"
                  :controls="false"
                  size="small"
                  placeholder="默认"
                  style="width: 76px;"
                />
                <span style="color:#999;font-size:13px;">分</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div style="text-align:center">
        <el-button type="primary" size="large" :loading="generating" @click="generate" style="padding:12px 48px;font-size:16px">
          <el-icon><MagicStick /></el-icon> 一键组卷
        </el-button>
      </div>
    </div>

    <!-- 预览区域 -->
    <div v-if="previewData" class="glass-card" style="margin-top:24px">
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;position:sticky;top:76px;z-index:900;background:var(--card-bg);padding:16px 20px;border-radius:12px;border:1px solid var(--border-color);box-shadow:0 8px 24px rgba(0,0,0,0.08);backdrop-filter:blur(20px);margin-left:-4px;margin-right:-4px;">
        <h3 style="color:var(--primary-color);margin:0;font-weight:800;font-size:18px;">✅ 组卷完成！以下为预览（尚未保存）</h3>
        <div style="display:flex;gap:8px">
          <el-button type="warning" size="large" @click="generate" :loading="generating">
            <el-icon><RefreshRight /></el-icon> 重新组卷
          </el-button>
          <el-button type="success" size="large" @click="savePaper" :loading="saving">
            <el-icon><FolderChecked /></el-icon> 保存到数据库
          </el-button>
        </div>
      </div>

      <div class="paper-preview" style="padding: 24px;">
        <PaperViewer :paper="previewData" :show-answer="false" allow-replace allow-reorder :allowed-chapters="form.chapters" 
          allow-delete 
          @replace-question="handleReplace" 
          @remove-specific-question="handleRemoveSpecificQuestion" />
      </div>
    </div>

    <!-- 已保存结果 -->
    <div v-if="savedResult" class="glass-card" style="margin-top:24px">
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;position:sticky;top:76px;z-index:900;background:var(--card-bg);padding:16px 20px;border-radius:12px;border:1px solid var(--border-color);box-shadow:0 8px 24px rgba(0,0,0,0.08);backdrop-filter:blur(20px);margin-left:-4px;margin-right:-4px;">
        <h3 style="color:var(--primary-color);margin:0;font-weight:800;font-size:18px;">💾 已保存到数据库！</h3>
        <div>
          <el-button type="primary" size="large" @click="$router.push(`/papers/${savedResult.id}`)">预览试卷</el-button>
          <el-button type="success" size="large" @click="exportPaper">导出试卷</el-button>
        </div>
      </div>
      <p style="color:var(--text-secondary);font-weight:600;font-size:15px;margin-left:8px;">试卷：{{ savedResult.title }} | 总分：{{ savedResult.totalScore }}分 | 共{{ savedResult.questions?.length }}题</p>
    </div>

    <!-- 另存为模板弹窗 -->
    <el-dialog v-model="saveTemplateDialogVisible" title="另存为组卷规则模板" width="460px">
      <el-form :model="saveTemplateForm" label-width="90px">
        <el-form-item label="模板名称" required>
          <el-input v-model="saveTemplateForm.name" maxlength="100" show-word-limit placeholder="例：期中考试模板 / 随堂测验" />
        </el-form-item>
        <el-form-item label="模板说明">
          <el-input v-model="saveTemplateForm.description" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="可选：记录适用专业、题量特点等" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="saveTemplateForm.isDefault" active-text="打开自动组卷页时自动加载" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="saveTemplateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="templateSaving" @click="submitSaveTemplate">保存模板</el-button>
      </template>
    </el-dialog>

    <!-- 模板管理弹窗 -->
    <TemplateManagerDialog
      v-model="templateManagerVisible"
      :templates="templates"
      :active-template-id="selectedTemplateId"
      @apply="applyTemplate"
      @refresh="loadTemplates"
      @deleted="handleTemplateDeleted"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch, nextTick } from 'vue'
import { paperApi, questionApi, paperTemplateApi } from '../api'
import { ElMessage } from 'element-plus'
import PaperViewer from '../components/PaperViewer.vue'
import TemplateManagerDialog from '../components/TemplateManagerDialog.vue'
import { calcPaperTotalScore } from '../utils/paperScore'

const chapters = ref([])
const templates = ref([])
const selectedTemplateId = ref(null)
const templateManagerVisible = ref(false)
const saveTemplateDialogVisible = ref(false)
const templateSaving = ref(false)
const isApplyingTemplate = ref(false)

const saveTemplateForm = reactive({
  name: '',
  description: '',
  isDefault: false
})

const activeTemplate = computed(() => templates.value.find(t => t.id === selectedTemplateId.value) || null)

const generating = ref(false)
const saving = ref(false)
const previewData = ref(null)
const savedResult = ref(null)

const generateDefaultTitle = () => {
  const d = new Date()
  const pad = (n) => n.toString().padStart(2, '0')
  return `组卷-${d.getFullYear()}${pad(d.getMonth() + 1)}${pad(d.getDate())}${pad(d.getHours())}${pad(d.getMinutes())}`
}

const form = reactive({
  title: generateDefaultTitle(), durationMinutes: 120,
  singleChoiceCount: 15, multipleChoiceCount: 0, trueFalseCount: 0,
  fillBlankCount: 5, shortAnswerCount: 0, codeReadingCount: 2, programmingCount: 3,
  singleChoiceScore: 2, multipleChoiceScore: 4, trueFalseScore: 2,
  fillBlankScore: 2, shortAnswerScore: 10, codeReadingScore: 5, programmingScore: undefined,
  chapters: [], maxChapter: 7, easyPercent: 30, mediumPercent: 50, hardPercent: 20,
  textbookPercent: 80, networkPercent: 20, mustIncludeProject: true,
  specificProgrammingChapters: true, programmingQuestionChapters: [], programmingQuestionScores: []
})

watch(() => form.programmingCount, (newVal) => {
  if (isApplyingTemplate.value) return;
  if (newVal === null || newVal === undefined) return;
  const currentLength = form.programmingQuestionChapters.length;
  if (newVal > currentLength) {
    for (let i = currentLength; i < newVal; i++) {
      let defaultChapter = chapters.value.length > 0 ? chapters.value[0].name : '';
      if (i === 0) defaultChapter = chapters.value.find(c => c.name.startsWith('第2章'))?.name || defaultChapter;
      else if (i === 1) defaultChapter = chapters.value.find(c => c.name.startsWith('第3章'))?.name || defaultChapter;
      else if (i === 2) defaultChapter = chapters.value.find(c => c.name.startsWith(newVal >= 4 ? '第4章' : '第7章'))?.name || defaultChapter;
      else if (i === 3) defaultChapter = chapters.value.find(c => c.name.startsWith('第7章'))?.name || defaultChapter;
      form.programmingQuestionChapters.push(defaultChapter);
    }
  } else if (newVal < currentLength) {
    form.programmingQuestionChapters.splice(newVal);
  }

  const currentScoreLength = form.programmingQuestionScores.length;
  if (newVal > currentScoreLength) {
    for (let i = currentScoreLength; i < newVal; i++) {
      form.programmingQuestionScores.push(undefined);
    }
  } else if (newVal < currentScoreLength) {
    form.programmingQuestionScores.splice(newVal);
  }
  
  // 如果从3题切换到4题，且第3题原本是第7章，自动改为第4章
  if (newVal >= 4 && form.programmingQuestionChapters.length >= 3) {
    const ch4 = chapters.value.find(c => c.name.startsWith('第4章'))?.name;
    if (ch4 && form.programmingQuestionChapters[2] && form.programmingQuestionChapters[2].startsWith('第7章')) {
        form.programmingQuestionChapters[2] = ch4;
    }
  } 
  // 如果从4题切换回3题，且第3题是第4章，自动改为第7章
  else if (newVal === 3 && form.programmingQuestionChapters.length >= 3) {
    const ch7 = chapters.value.find(c => c.name.startsWith('第7章'))?.name;
    if (ch7 && form.programmingQuestionChapters[2] && form.programmingQuestionChapters[2].startsWith('第4章')) {
        form.programmingQuestionChapters[2] = ch7;
    }
  }
}, { immediate: true })

const onTextbookChange = (val) => { form.networkPercent = Math.max(0, 100 - val) }
const onNetworkChange = (val) => { form.textbookPercent = Math.max(0, 100 - val) }

const currentTotalScore = computed(() => calcPaperTotalScore(form))

const checkAll = ref(false)
const isIndeterminate = computed(() => {
  const len = form.chapters.length
  return len > 0 && len < chapters.value.length
})
const handleCheckAllChange = (val) => {
  form.chapters = val ? chapters.value.map(c => c.name) : []
}
const handleChapterChange = (val) => {
  checkAll.value = val.length === chapters.value.length
}



const normalizeProgrammingQuestionScores = () => {
  const pCount = form.programmingCount || 0
  return Array.from({ length: pCount }, (_, idx) => {
    const val = form.programmingQuestionScores[idx]
    const num = Number(val)
    return val !== null && val !== undefined && val !== '' && Number.isFinite(num) && num > 0
      ? Math.round(num)
      : null
  })
}

/** 组卷预览 (不保存) */
const generate = async () => {
  if (!form.title) { ElMessage.warning('请输入试卷标题'); return }
  generating.value = true
  savedResult.value = null
  try {
    const normalizedChapters = form.chapters.map(c => (typeof c === 'string' ? c : c?.name)).filter(Boolean)
    const normalizedProgChapters = form.programmingQuestionChapters.map(c => (typeof c === 'string' ? c : c?.name)).filter(Boolean)
    const normalizedProgScores = form.specificProgrammingChapters ? normalizeProgrammingQuestionScores() : null
    const data = {
      ...form,
      chapters: normalizedChapters.length ? normalizedChapters : null,
      programmingQuestionChapters: normalizedProgChapters,
      programmingQuestionScores: normalizedProgScores
    }
    previewData.value = (await paperApi.previewGenerate(data)).data
    ElMessage.success('组卷完成，请预览确认后点击"保存到数据库"')
  } catch (e) {
    ElMessage.error('组卷失败: ' + (e.response?.data?.error || e.response?.data?.message || e.message))
  }
  generating.value = false
}

/** 确认保存到数据库 */
const savePaper = async () => {
  if (!previewData.value) return
  saving.value = true
  try {
    // 从预览数据构建保存请求
    const saveReq = {
      title: previewData.value.title,
      durationMinutes: previewData.value.durationMinutes,
      description: previewData.value.description,
      questions: previewData.value.questions.map(pq => ({
        questionId: pq.question.id,
        questionOrder: pq.questionOrder,
        score: pq.score
      }))
    }
    savedResult.value = (await paperApi.saveGenerated(saveReq)).data
    previewData.value = null
    ElMessage.success('试卷已保存到数据库！')
  } catch (e) {
    ElMessage.error('保存失败: ' + (e.response?.data?.error || e.response?.data?.message || e.message))
  }
  saving.value = false
}

const handleReplace = ({ oldPq, newQuestion }) => {
  const idx = previewData.value.questions.findIndex(pq => pq.question.id === oldPq.question.id)
  if (idx !== -1) {
    previewData.value.questions[idx].question = newQuestion
    ElMessage.success('换题成功')
  }
}

const handleRemoveSpecificQuestion = (pq) => {
  const idx = previewData.value.questions.findIndex(item => item.question.id === pq.question.id)
  if (idx !== -1) {
    const removedScore = previewData.value.questions[idx].score
    previewData.value.questions.splice(idx, 1)
    previewData.value.totalScore -= removedScore
    ElMessage.success('题目已移除')
  }
}

const exportPaper = () => { if (savedResult.value) window.open(paperApi.exportUrl(savedResult.value.id), '_blank') }

const applyMaxChapter = () => {
  if (!chapters.value || chapters.value.length === 0) return;
  form.chapters = chapters.value.filter(c => {
    const match = c.name.match(/^第(\d+)章/);
    return match && parseInt(match[1]) >= 1 && parseInt(match[1]) <= form.maxChapter;
  }).map(c => c.name);
  handleChapterChange(form.chapters);
}

const initProgrammingChapters = () => {
  if (form.programmingQuestionChapters.length >= 1) {
    form.programmingQuestionChapters[0] = chapters.value.find(c => c.name.startsWith('第2章'))?.name || chapters.value[0]?.name || '';
  }
  if (form.programmingQuestionChapters.length >= 2) {
    form.programmingQuestionChapters[1] = chapters.value.find(c => c.name.startsWith('第3章'))?.name || chapters.value[0]?.name || '';
  }
  if (form.programmingQuestionChapters.length >= 3) {
    if (form.programmingCount >= 4) {
      form.programmingQuestionChapters[2] = chapters.value.find(c => c.name.startsWith('第4章'))?.name || chapters.value[0]?.name || '';
    } else {
      form.programmingQuestionChapters[2] = chapters.value.find(c => c.name.startsWith('第7章'))?.name || chapters.value[0]?.name || '';
    }
  }
  if (form.programmingQuestionChapters.length >= 4) {
    form.programmingQuestionChapters[3] = chapters.value.find(c => c.name.startsWith('第7章'))?.name || chapters.value[0]?.name || '';
  }
}

const extractConfigFromForm = () => {
  const normalizedChapters = form.chapters.map(c => (typeof c === 'string' ? c : c?.name)).filter(Boolean)
  const normalizedProgChapters = form.programmingQuestionChapters.map(c => (typeof c === 'string' ? c : c?.name)).filter(Boolean)
  return {
    durationMinutes: form.durationMinutes,
    singleChoiceCount: form.singleChoiceCount,
    multipleChoiceCount: form.multipleChoiceCount,
    trueFalseCount: form.trueFalseCount,
    fillBlankCount: form.fillBlankCount,
    shortAnswerCount: form.shortAnswerCount,
    codeReadingCount: form.codeReadingCount,
    programmingCount: form.programmingCount,
    singleChoiceScore: form.singleChoiceScore,
    multipleChoiceScore: form.multipleChoiceScore,
    trueFalseScore: form.trueFalseScore,
    fillBlankScore: form.fillBlankScore,
    shortAnswerScore: form.shortAnswerScore,
    codeReadingScore: form.codeReadingScore,
    programmingScore: form.programmingScore ?? null,
    maxChapter: form.maxChapter,
    chapters: normalizedChapters,
    easyPercent: form.easyPercent,
    mediumPercent: form.mediumPercent,
    hardPercent: form.hardPercent,
    textbookPercent: form.textbookPercent,
    networkPercent: form.networkPercent,
    mustIncludeProject: form.mustIncludeProject,
    specificProgrammingChapters: form.specificProgrammingChapters,
    programmingQuestionChapters: normalizedProgChapters,
    programmingQuestionScores: normalizeProgrammingQuestionScores()
  }
}

const applyTemplate = async (template, silent = false) => {
  if (!template?.config) return
  const cfg = template.config
  isApplyingTemplate.value = true
  try {
    selectedTemplateId.value = template.id
    form.durationMinutes = cfg.durationMinutes ?? 120
    form.singleChoiceCount = cfg.singleChoiceCount ?? 0
    form.multipleChoiceCount = cfg.multipleChoiceCount ?? 0
    form.trueFalseCount = cfg.trueFalseCount ?? 0
    form.fillBlankCount = cfg.fillBlankCount ?? 0
    form.shortAnswerCount = cfg.shortAnswerCount ?? 0
    form.codeReadingCount = cfg.codeReadingCount ?? 0
    form.programmingCount = cfg.programmingCount ?? 0

    form.singleChoiceScore = cfg.singleChoiceScore ?? 2
    form.multipleChoiceScore = cfg.multipleChoiceScore ?? 4
    form.trueFalseScore = cfg.trueFalseScore ?? 2
    form.fillBlankScore = cfg.fillBlankScore ?? 2
    form.shortAnswerScore = cfg.shortAnswerScore ?? 10
    form.codeReadingScore = cfg.codeReadingScore ?? 5
    form.programmingScore = cfg.programmingScore ?? undefined

    form.maxChapter = cfg.maxChapter ?? 7
    const validChapterNames = new Set(chapters.value.map(c => c.name))
    const incomingChapters = Array.isArray(cfg.chapters) ? cfg.chapters : []
    form.chapters = validChapterNames.size > 0
      ? incomingChapters.filter(name => validChapterNames.has(name))
      : [...incomingChapters]
    handleChapterChange(form.chapters)

    form.easyPercent = cfg.easyPercent ?? 30
    form.mediumPercent = cfg.mediumPercent ?? 50
    form.hardPercent = cfg.hardPercent ?? 20
    form.textbookPercent = cfg.textbookPercent ?? 80
    form.networkPercent = cfg.networkPercent ?? 20
    form.mustIncludeProject = cfg.mustIncludeProject ?? true
    form.specificProgrammingChapters = cfg.specificProgrammingChapters ?? false

    const incomingProgChapters = Array.isArray(cfg.programmingQuestionChapters) ? [...cfg.programmingQuestionChapters] : []
    const pCount = form.programmingCount || 0
    while (incomingProgChapters.length < pCount) {
      incomingProgChapters.push(chapters.value[0]?.name || '')
    }
    form.programmingQuestionChapters = incomingProgChapters.slice(0, pCount)

    const incomingProgScores = Array.isArray(cfg.programmingQuestionScores) ? cfg.programmingQuestionScores : []
    form.programmingQuestionScores = Array.from({ length: pCount }, (_, idx) => {
      const val = incomingProgScores[idx]
      const num = Number(val)
      return val !== null && val !== undefined && val !== '' && Number.isFinite(num) && num > 0 ? num : undefined
    })

    await nextTick()
    if (!silent) {
      ElMessage.success(`已应用模板「${template.name}」`)
    }
  } finally {
    isApplyingTemplate.value = false
  }
}

const handleTemplateSelect = (id) => {
  if (!id) return
  const target = templates.value.find(t => t.id === id)
  if (target) {
    applyTemplate(target)
  }
}

const loadTemplates = async () => {
  try {
    templates.value = (await paperTemplateApi.list()).data || []
  } catch {
    templates.value = []
  }
}

const openSaveTemplateDialog = () => {
  saveTemplateForm.name = ''
  saveTemplateForm.description = ''
  saveTemplateForm.isDefault = false
  saveTemplateDialogVisible.value = true
}

const submitSaveTemplate = async () => {
  if (!saveTemplateForm.name.trim()) {
    ElMessage.warning('请输入模板名称')
    return
  }
  templateSaving.value = true
  try {
    const res = await paperTemplateApi.create({
      name: saveTemplateForm.name.trim(),
      description: saveTemplateForm.description.trim(),
      isDefault: saveTemplateForm.isDefault,
      config: extractConfigFromForm()
    })
    saveTemplateDialogVisible.value = false
    await loadTemplates()
    selectedTemplateId.value = res.data.id
    ElMessage.success(`模板「${res.data.name}」已保存`)
  } catch (e) {
    ElMessage.error('保存模板失败: ' + (e.response?.data?.message || e.message))
  } finally {
    templateSaving.value = false
  }
}

const updateCurrentTemplate = async () => {
  const current = activeTemplate.value
  if (!current) return
  templateSaving.value = true
  try {
    await paperTemplateApi.update(current.id, {
      name: current.name,
      description: current.description || '',
      isDefault: !!current.isDefault,
      config: extractConfigFromForm()
    })
    await loadTemplates()
    ElMessage.success(`模板「${current.name}」规则已更新`)
  } catch (e) {
    ElMessage.error('更新模板失败: ' + (e.response?.data?.message || e.message))
  } finally {
    templateSaving.value = false
  }
}

const handleTemplateDeleted = (deletedId) => {
  if (selectedTemplateId.value === deletedId) {
    selectedTemplateId.value = null
  }
}

onMounted(async () => {
  try {
    const [chapterRes, templateRes] = await Promise.all([
      questionApi.chapters(),
      paperTemplateApi.list().catch(() => ({ data: [] }))
    ])
    chapters.value = chapterRes.data || []
    templates.value = templateRes.data || []

    const defaultTpl = templates.value.find(t => t.isDefault)
    if (defaultTpl) {
      await applyTemplate(defaultTpl, true)
    } else {
      applyMaxChapter()
      initProgrammingChapters()
    }
  } catch {}
})
</script>
