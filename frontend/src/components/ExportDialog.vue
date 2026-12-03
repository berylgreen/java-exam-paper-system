<template>
  <el-dialog v-model="visible" title="导出选项" width="500px" @closed="onClosed">
    <el-form label-width="95px">
      <el-form-item label="导出格式">
        <el-checkbox-group v-model="exportTypes">
          <el-checkbox label="docx">Word (.docx)</el-checkbox>
          <el-checkbox label="pdf">PDF (.pdf)</el-checkbox>
        </el-checkbox-group>
      </el-form-item>

      <el-form-item label="答案与评分" v-if="showAnswerOption">
        <div class="checkbox-row">
          <el-checkbox v-model="withAnswer">包含答案</el-checkbox>
          <el-tooltip
            :content="rubricTooltip"
            :disabled="!rubricTooltip"
            placement="top"
          >
            <span class="tooltip-wrapper">
              <el-checkbox
                v-model="withRubric"
                :disabled="!canExportRubric"
              >
                评分标准
              </el-checkbox>
            </span>
          </el-tooltip>
        </div>
      </el-form-item>

      <el-form-item label="答题纸选项">
        <el-radio-group v-model="answerSheetType" class="radio-row">
          <el-radio label="generate">按题目生成</el-radio>
          <el-radio label="template">下载空白模板</el-radio>
          <el-radio label="none">不导出答题纸</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="confirm" :disabled="exportTypes.length === 0">确认导出</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch, computed } from 'vue'

const props = defineProps({
  modelValue: Boolean,
  showAnswerOption: { type: Boolean, default: false },
  defaultWithAnswer: { type: Boolean, default: false },
  paperHasRubric: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'confirm'])

const visible = ref(props.modelValue)
const exportTypes = ref(['docx', 'pdf'])
const withAnswer = ref(props.defaultWithAnswer)
const answerSheetType = ref('generate')
const withRubric = ref(false)

const canExportRubric = computed(() => {
  return Boolean(props.paperHasRubric) && Boolean(withAnswer.value)
})

const rubricTooltip = computed(() => {
  if (!props.paperHasRubric) {
    return '该试卷尚未生成评分标准（请先在列表页生成）'
  }
  if (!withAnswer.value) {
    return '只有导出答案时才能导出评分标准'
  }
  return ''
})

watch(withAnswer, (val) => {
  if (!val) {
    withRubric.value = false
  }
})

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    withAnswer.value = props.defaultWithAnswer
    if (!props.paperHasRubric || !withAnswer.value) {
      withRubric.value = false
    }
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

const confirm = () => {
  const finalWithRubric = canExportRubric.value ? withRubric.value : false
  emit('confirm', {
    types: exportTypes.value,
    withAnswer: withAnswer.value,
    answerSheetType: answerSheetType.value,
    withRubric: finalWithRubric
  })
  visible.value = false
}

const onClosed = () => {
  // reset state if needed
}
</script>

<style scoped>
.checkbox-row {
  display: flex;
  align-items: center;
  gap: 28px;
}

.tooltip-wrapper {
  display: inline-flex;
  align-items: center;
}

.radio-row {
  display: flex;
  align-items: center;
  flex-wrap: nowrap;
  gap: 18px;
}

.radio-row :deep(.el-radio) {
  margin-right: 0;
}
</style>
