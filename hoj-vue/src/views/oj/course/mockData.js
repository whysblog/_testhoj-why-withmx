// 占位数据,仅用于界面开发;后续替换为后端接口
export const CATEGORIES = ['全部', '入门', '基础', '提高', '进阶']

export const COURSES = Array.from({ length: 12 }, (_, i) => ({
  id: i + 1,
  title: `示例课程 ${i + 1}`,
  level: CATEGORIES[(i % 4) + 1],
  teacher: `讲师 ${(i % 4) + 1}`,
  price: i % 3 === 0 ? 0 : 99 + i * 10,
  lessons: 12 + i,
  learners: 100 + i * 37,
  chapters: [
    { name: '第 1 章 占位章节', lessons: ['课时 1.1', '课时 1.2', '课时 1.3'] },
    { name: '第 2 章 占位章节', lessons: ['课时 2.1', '课时 2.2'] },
    { name: '第 3 章 占位章节', lessons: ['课时 3.1', '课时 3.2'] }
  ]
}))

export const getCourse = id => COURSES.find(c => c.id === Number(id))
