import expressCover from './tasks/express.jpg'
import booksCover from './tasks/books.jpg'
import studyCover from './tasks/study.jpg'
import lifeCover from './tasks/life.jpg'

const categoryCovers: Record<number, string> = {
  1: expressCover,
  5: expressCover,
  6: expressCover,
  11: expressCover,
  2: studyCover,
  7: studyCover,
  8: studyCover,
  3: booksCover,
  9: booksCover,
  10: booksCover,
  4: lifeCover,
  12: lifeCover
}

const keywordCovers: Array<[RegExp, string]> = [
  [/快递|取件|驿站|代取|代拿|外卖|早餐|奶茶|咖啡/, expressCover],
  [/教材|二手|书|笔记|资料|借书|课本/, booksCover],
  [/辅导|课程|作业|Java|编程|学习|复习|考试|答疑/, studyCover],
  [/搬|宿舍|拼车|同行|陪伴|跑步|运动|生活|帮忙/, lifeCover]
]

export function taskCover(task: { categoryId: number; title: string; content?: string; taskType: string }): string {
  const byCategory = categoryCovers[task.categoryId]
  if (byCategory) return byCategory
  const text = `${task.title} ${task.content ?? ''}`
  for (const [pattern, cover] of keywordCovers) {
    if (pattern.test(text)) return cover
  }
  return task.taskType === 'OFFER' ? studyCover : lifeCover
}
