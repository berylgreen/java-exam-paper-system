/**
 * 试卷与模板预计总分计算工具
 */

/**
 * 计算每道编程题在未单独指定分值时的默认预估分值列表
 * @param {number} pCount 编程题数量
 * @param {number|null|undefined} uniformScore 编程题统一分值
 * @returns {number[]}
 */
export function getDefaultProgrammingSlotScores(pCount, uniformScore) {
  const count = Number(pCount) || 0
  if (count <= 0) return []

  const parsedUniform = Number(uniformScore)
  if (uniformScore !== null && uniformScore !== undefined && uniformScore !== '' && Number.isFinite(parsedUniform) && parsedUniform > 0) {
    return Array.from({ length: count }, () => parsedUniform)
  }

  if (count === 1) return [20]
  if (count === 2) return [10, 20]
  return [
    ...Array.from({ length: count - 2 }, () => 10),
    20,
    20
  ]
}

/**
 * 计算编程题总分（单题自定义分值优先于统一分值与动态默认分值）
 * @param {object} cfg 组卷表单或模板配置
 * @returns {number}
 */
export function calcProgrammingTotalScore(cfg) {
  if (!cfg) return 0
  const pCount = Number(cfg.programmingCount) || 0
  if (pCount <= 0) return 0

  const defaults = getDefaultProgrammingSlotScores(pCount, cfg.programmingScore)
  const useSpecific = Boolean(cfg.specificProgrammingChapters)
  const customScores = Array.isArray(cfg.programmingQuestionScores) ? cfg.programmingQuestionScores : []

  let total = 0
  for (let i = 0; i < pCount; i++) {
    const rawCustom = useSpecific ? customScores[i] : null
    const parsedCustom = Number(rawCustom)
    if (rawCustom !== null && rawCustom !== undefined && rawCustom !== '' && Number.isFinite(parsedCustom) && parsedCustom > 0) {
      total += parsedCustom
    } else {
      total += defaults[i]
    }
  }
  return total
}

/**
 * 计算试卷预计总分
 * @param {object} cfg 组卷表单或模板配置
 * @returns {number}
 */
export function calcPaperTotalScore(cfg) {
  if (!cfg) return 0
  return (cfg.singleChoiceCount || 0) * (cfg.singleChoiceScore || 0) +
         (cfg.multipleChoiceCount || 0) * (cfg.multipleChoiceScore || 0) +
         (cfg.trueFalseCount || 0) * (cfg.trueFalseScore || 0) +
         (cfg.fillBlankCount || 0) * (cfg.fillBlankScore || 0) +
         (cfg.shortAnswerCount || 0) * (cfg.shortAnswerScore || 0) +
         (cfg.codeReadingCount || 0) * (cfg.codeReadingScore || 0) +
         calcProgrammingTotalScore(cfg)
}
