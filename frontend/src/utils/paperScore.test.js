import { describe, expect, it } from 'vitest'
import {
  calcPaperTotalScore,
  calcProgrammingTotalScore,
  getDefaultProgrammingSlotScores
} from './paperScore'

describe('paperScore utils', () => {
  it('computes default programming slot scores dynamically when uniform score is empty', () => {
    expect(getDefaultProgrammingSlotScores(0, null)).toEqual([])
    expect(getDefaultProgrammingSlotScores(1, undefined)).toEqual([20])
    expect(getDefaultProgrammingSlotScores(2, null)).toEqual([10, 20])
    expect(getDefaultProgrammingSlotScores(3, null)).toEqual([10, 20, 20])
    expect(getDefaultProgrammingSlotScores(4, undefined)).toEqual([10, 10, 20, 20])
  })

  it('uses uniform programmingScore when provided and no per-question scores set', () => {
    expect(calcProgrammingTotalScore({
      programmingCount: 3,
      programmingScore: 15,
      specificProgrammingChapters: true,
      programmingQuestionScores: [null, null, null]
    })).toBe(45)
  })

  it('prioritizes per-question custom scores over uniform and default scores', () => {
    expect(calcProgrammingTotalScore({
      programmingCount: 3,
      programmingScore: 15,
      specificProgrammingChapters: true,
      programmingQuestionScores: [12, 18, 25]
    })).toBe(55)
  })

  it('falls back per slot when only some programming scores are provided', () => {
    expect(calcProgrammingTotalScore({
      programmingCount: 3,
      programmingScore: null,
      specificProgrammingChapters: true,
      programmingQuestionScores: [15, null, 25]
    })).toBe(60) // 15 + 20(默认第2槽位) + 25

    expect(calcProgrammingTotalScore({
      programmingCount: 3,
      programmingScore: 12,
      specificProgrammingChapters: true,
      programmingQuestionScores: [15, undefined, 25]
    })).toBe(52) // 15 + 12(统一分值) + 25
  })

  it('ignores per-question scores when specificProgrammingChapters is false', () => {
    expect(calcProgrammingTotalScore({
      programmingCount: 3,
      programmingScore: null,
      specificProgrammingChapters: false,
      programmingQuestionScores: [30, 30, 30]
    })).toBe(50)
  })

  it('calculates total paper score across all question types', () => {
    const total = calcPaperTotalScore({
      singleChoiceCount: 15,
      singleChoiceScore: 2,
      multipleChoiceCount: 0,
      multipleChoiceScore: 4,
      trueFalseCount: 0,
      trueFalseScore: 2,
      fillBlankCount: 5,
      fillBlankScore: 2,
      shortAnswerCount: 0,
      shortAnswerScore: 10,
      codeReadingCount: 2,
      codeReadingScore: 5,
      programmingCount: 3,
      programmingScore: null,
      specificProgrammingChapters: true,
      programmingQuestionScores: [10, 15, 25]
    })
    expect(total).toBe(100) // 30 + 10 + 10 + (10 + 15 + 25)
  })
})
