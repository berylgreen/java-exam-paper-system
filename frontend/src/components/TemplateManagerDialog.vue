<template>
  <el-dialog
    :model-value="modelValue"
    title="📋 组卷规则模板管理"
    width="920px"
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <div style="display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:12px;flex-wrap:wrap;">
      <span style="font-size:12px;color:var(--text-secondary);">
        提示：导出 <code>templates.json</code> 覆盖 <code>backend/src/main/resources/templates.json</code>，重建数据库后会自动恢复。
      </span>
      <div style="display:flex;align-items:center;gap:8px;">
        <el-button size="small" @click="handleExport">导出 templates.json</el-button>
        <el-upload
          :show-file-list="false"
          accept=".json,application/json"
          :before-upload="handleImport"
        >
          <el-button size="small" type="primary" plain :loading="importing">导入 JSON</el-button>
        </el-upload>
      </div>
    </div>

    <el-table :data="templates" stripe style="width: 100%" empty-text="暂无规则模板">
      <el-table-column label="模板名称" min-width="200">
        <template #default="{ row }">
          <div style="display:flex;align-items:center;gap:6px;flex-wrap:wrap;">
            <span style="font-weight:700;color:var(--text-primary);">{{ row.name }}</span>
            <el-tag v-if="row.isDefault" type="success" size="small" effect="dark">默认</el-tag>
            <el-tag v-if="row.id === activeTemplateId" type="primary" size="small" effect="plain">当前使用</el-tag>
          </div>
          <div v-if="row.description" style="font-size:12px;color:var(--text-secondary);margin-top:4px;line-height:1.4;">
            {{ row.description }}
          </div>
        </template>
      </el-table-column>

      <el-table-column label="题量 / 总分" width="150" align="center">
        <template #default="{ row }">
          <div style="font-weight:700;color:var(--primary-color);">{{ calcTotalScore(row.config) }} 分</div>
          <div style="font-size:12px;color:var(--text-secondary);">共 {{ calcTotalCount(row.config) }} 题 · {{ row.config?.durationMinutes || 120 }}分</div>
        </template>
      </el-table-column>

      <el-table-column label="难度 / 来源" width="170" align="center">
        <template #default="{ row }">
          <div style="font-size:12px;">
            难易：{{ row.config?.easyPercent ?? 30 }}/{{ row.config?.mediumPercent ?? 50 }}/{{ row.config?.hardPercent ?? 20 }}%
          </div>
          <div style="font-size:12px;color:var(--text-secondary);margin-top:2px;">
            来源：教材 {{ row.config?.textbookPercent ?? 80 }}% / 网络 {{ row.config?.networkPercent ?? 20 }}%
          </div>
        </template>
      </el-table-column>

      <el-table-column label="章节范围" width="120" align="center">
        <template #default="{ row }">
          <span style="font-size:12px;color:var(--text-secondary);">
            {{ row.config?.chapters?.length ? `已选 ${row.config.chapters.length} 章` : '全部章节' }}
          </span>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="270" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="handleApply(row)">应用</el-button>
          <el-button v-if="!row.isDefault" link type="success" size="small" @click="handleSetDefault(row)">设为默认</el-button>
          <el-button link type="info" size="small" @click="openEditMeta(row)">编辑信息</el-button>
          <el-button link type="warning" size="small" @click="handleDuplicate(row)">复制</el-button>
          <el-popconfirm title="确定删除该模板吗？" confirm-button-text="删除" cancel-button-text="取消" @confirm="handleDelete(row)">
            <template #reference>
              <el-button link type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 编辑模板元信息弹窗 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑模板信息"
      width="460px"
      append-to-body
    >
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="模板名称" required>
          <el-input v-model="editForm.name" maxlength="100" show-word-limit placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="模板说明">
          <el-input v-model="editForm.description" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="可选：描述该模板的适用场景" />
        </el-form-item>
        <el-form-item label="默认模板">
          <el-switch v-model="editForm.isDefault" active-text="打开自动组卷页时自动加载" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEditMeta">保存</el-button>
      </template>
    </el-dialog>
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { paperTemplateApi } from '../api'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  templates: { type: Array, default: () => [] },
  activeTemplateId: { type: Number, default: null }
})

const emit = defineEmits(['update:modelValue', 'apply', 'refresh', 'deleted'])

const editDialogVisible = ref(false)
const submitting = ref(false)
const importing = ref(false)
const editingTemplate = ref(null)
const editForm = reactive({
  name: '',
  description: '',
  isDefault: false
})

const calcTotalScore = (cfg) => {
  if (!cfg) return 0
  const pCount = cfg.programmingCount || 0
  let programmingScore = 0
  if (cfg.programmingScore) {
    programmingScore = pCount * cfg.programmingScore
  } else {
    if (pCount === 1) programmingScore = 20
    else if (pCount === 2) programmingScore = 30
    else if (pCount >= 3) programmingScore = 40 + (pCount - 2) * 10
  }
  return (cfg.singleChoiceCount || 0) * (cfg.singleChoiceScore || 0) +
         (cfg.multipleChoiceCount || 0) * (cfg.multipleChoiceScore || 0) +
         (cfg.trueFalseCount || 0) * (cfg.trueFalseScore || 0) +
         (cfg.fillBlankCount || 0) * (cfg.fillBlankScore || 0) +
         (cfg.shortAnswerCount || 0) * (cfg.shortAnswerScore || 0) +
         (cfg.codeReadingCount || 0) * (cfg.codeReadingScore || 0) +
         programmingScore
}

const calcTotalCount = (cfg) => {
  if (!cfg) return 0
  return (cfg.singleChoiceCount || 0) +
         (cfg.multipleChoiceCount || 0) +
         (cfg.trueFalseCount || 0) +
         (cfg.fillBlankCount || 0) +
         (cfg.shortAnswerCount || 0) +
         (cfg.codeReadingCount || 0) +
         (cfg.programmingCount || 0)
}

const handleApply = (row) => {
  emit('apply', row)
  emit('update:modelValue', false)
}

const handleSetDefault = async (row) => {
  try {
    await paperTemplateApi.setDefault(row.id)
    ElMessage.success(`已将「${row.name}」设为默认模板`)
    emit('refresh')
  } catch (e) {
    ElMessage.error('设置失败: ' + (e.response?.data?.message || e.message))
  }
}

const openEditMeta = (row) => {
  editingTemplate.value = row
  editForm.name = row.name
  editForm.description = row.description || ''
  editForm.isDefault = !!row.isDefault
  editDialogVisible.value = true
}

const submitEditMeta = async () => {
  if (!editForm.name.trim()) {
    ElMessage.warning('请输入模板名称')
    return
  }
  submitting.value = true
  try {
    await paperTemplateApi.update(editingTemplate.value.id, {
      name: editForm.name.trim(),
      description: editForm.description.trim(),
      isDefault: editForm.isDefault,
      config: editingTemplate.value.config
    })
    ElMessage.success('模板信息已更新')
    editDialogVisible.value = false
    emit('refresh')
  } catch (e) {
    ElMessage.error('更新失败: ' + (e.response?.data?.message || e.message))
  } finally {
    submitting.value = false
  }
}

const handleDuplicate = async (row) => {
  const existingNames = new Set(props.templates.map(t => t.name))
  let copyName = `${row.name} - 副本`
  let index = 2
  while (existingNames.has(copyName)) {
    copyName = `${row.name} - 副本${index++}`
  }
  try {
    await paperTemplateApi.create({
      name: copyName,
      description: row.description || '',
      isDefault: false,
      config: row.config
    })
    ElMessage.success(`已复制为「${copyName}」`)
    emit('refresh')
  } catch (e) {
    ElMessage.error('复制失败: ' + (e.response?.data?.message || e.message))
  }
}

const handleDelete = async (row) => {
  try {
    await paperTemplateApi.delete(row.id)
    ElMessage.success(`模板「${row.name}」已删除`)
    emit('deleted', row.id)
    emit('refresh')
  } catch (e) {
    ElMessage.error('删除失败: ' + (e.response?.data?.message || e.message))
  }
}

const handleExport = () => {
  const link = document.createElement('a')
  link.href = paperTemplateApi.exportUrl
  link.download = 'templates.json'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

const handleImport = async (file) => {
  importing.value = true
  try {
    const res = await paperTemplateApi.importFile(file, false)
    ElMessage.success(res.data?.message || '模板导入成功')
    emit('refresh')
  } catch (e) {
    ElMessage.error('导入失败: ' + (e.response?.data?.message || e.message))
  } finally {
    importing.value = false
  }
  return false
}
</script>
