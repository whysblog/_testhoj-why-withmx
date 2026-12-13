<template>
  <div class="mx-wrap" v-if="course">
    <el-row :gutter="16">
      <el-col :xs="24" :md="5" v-show="showChapters || !isMobile">
        <el-card>
          <h4>{{ course.title }}</h4>
          <el-collapse :value="[0, 1, 2]">
            <el-collapse-item v-for="(ch, ci) in course.chapters" :key="ci" :name="ci" :title="ch.name">
              <div v-for="(l, li) in ch.lessons" :key="li"
                :class="['mx-lesson', { active: `${ci}-${li}` === $route.params.lessonId }]">
                <router-link :to="`/mx-course/${course.id}/learning/${ci}-${li}`">{{ l }}</router-link>
              </div>
            </el-collapse-item>
          </el-collapse>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="14">
        <div class="mx-video">视频播放器占位</div>
        <el-tabs v-model="tab" style="margin-top:12px">
          <el-tab-pane label="课程内容" name="a">课程内容占位:{{ lessonName }}</el-tab-pane>
          <el-tab-pane label="学习资源" name="b">学习资源占位</el-tab-pane>
        </el-tabs>
      </el-col>
      <el-col :xs="24" :md="5">
        <el-card class="mx-pl">
          <div class="mx-pl-head"><h4>题单</h4><span class="mx-muted">练习题目</span></div>
          <div v-if="!problems.length" class="mx-empty">暂无题单</div>
          <a v-for="p in problems" :key="p.code" :class="['mx-prob', p.status]" :href="p.href" target="_blank">
            <div><span class="mx-id">{{ p.code }}</span> {{ p.title }}</div>
            <div class="mx-meta">
              <span :class="['mx-diff', p.diff]">{{ diffText[p.diff] }}</span>
              <span :class="['mx-st', p.status]">{{ statusText[p.status] }}</span>
            </div>
          </a>
        </el-card>
      </el-col>
    </el-row>
    <el-button class="mx-fab" type="primary" round size="small" @click="showChapters = !showChapters">章节</el-button>
  </div>
</template>

<script>
import { getCourse } from './mockData'
export default {
  name: 'MxCourseLearning',
  data() {
    return {
      tab: 'a', showChapters: false, isMobile: window.innerWidth < 768,
      diffText: { easy: '难度普通', mid: '难度中等', hard: '难度困难', none: '未设置难度' },
      statusText: { todo: '○ 未做', pass: '✓ 已通过', fail: '✗ 未通过' }
    }
  },
  computed: {
    course() { return getCourse(this.$route.params.id) },
    // 占位题单:后续替换为按课时加载的真实接口;点击在新标签页打开训练页
    problems() {
      const d = ['easy', 'mid', 'hard', 'none'], s = ['todo', 'pass', 'fail']
      return Array.from({ length: 4 }, (_, i) => ({
        code: `P${1000 + i}`, title: `占位题目 ${i + 1}`, diff: d[i % 4], status: s[i % 3],
        href: `/training`
      }))
    },
    lessonName() {
      const [ci, li] = (this.$route.params.lessonId || '0-0').split('-')
      const ch = this.course && this.course.chapters[ci]
      return ch ? ch.lessons[li] : ''
    }
  },
  mounted() { window.addEventListener('resize', this.onResize) },
  beforeDestroy() { window.removeEventListener('resize', this.onResize) },
  methods: { onResize() { this.isMobile = window.innerWidth < 768 } }
}
</script>

<style scoped>
.mx-wrap { max-width: 1400px; margin: auto; padding: 24px 16px; }
.mx-video { aspect-ratio: 16/9; background: #111827; border-radius: 14px; display: flex; align-items: center; justify-content: center; color: #9ca3af; }
.mx-muted { color: #6b7280; font-size: 14px; }
.mx-lesson { padding: 6px 8px; border-radius: 6px; }
.mx-lesson.active { background: #e6f1fb; }
.mx-pl-head { display: flex; justify-content: space-between; align-items: center; }
.mx-empty { text-align: center; color: #9ca3af; padding: 20px 0; }
.mx-prob { display: block; padding: 10px; margin-top: 10px; border: 1px solid #e5e7eb; border-radius: 10px; color: inherit; background: #fff; }
.mx-prob.pass { background: #f0fdf4; border-color: #86efac; }
.mx-prob.fail { background: #fef2f2; border-color: #fca5a5; }
.mx-id { background: #e0f2fe; color: #0369a1; border-radius: 9999px; padding: 0 8px; font-size: 12px; }
.mx-meta { margin-top: 6px; display: flex; gap: 6px; font-size: 12px; }
.mx-diff, .mx-st { border-radius: 9999px; padding: 0 8px; background: #f3f4f6; color: #6b7280; }
.mx-diff.easy { background: #dcfce7; color: #15803d; }
.mx-diff.mid { background: #ffedd5; color: #c2410c; }
.mx-diff.hard { background: #fee2e2; color: #b91c1c; }
.mx-diff.none { background: none; }
.mx-st.pass { background: #dcfce7; color: #15803d; }
.mx-st.fail { background: #fee2e2; color: #b91c1c; }
.mx-fab { display: none; position: fixed; left: 12px; bottom: 16px; z-index: 15; }
@media (max-width: 767px) { .mx-pl-head { display: flex; justify-content: space-between; align-items: center; }
.mx-empty { text-align: center; color: #9ca3af; padding: 20px 0; }
.mx-prob { display: block; padding: 10px; margin-top: 10px; border: 1px solid #e5e7eb; border-radius: 10px; color: inherit; background: #fff; }
.mx-prob.pass { background: #f0fdf4; border-color: #86efac; }
.mx-prob.fail { background: #fef2f2; border-color: #fca5a5; }
.mx-id { background: #e0f2fe; color: #0369a1; border-radius: 9999px; padding: 0 8px; font-size: 12px; }
.mx-meta { margin-top: 6px; display: flex; gap: 6px; font-size: 12px; }
.mx-diff, .mx-st { border-radius: 9999px; padding: 0 8px; background: #f3f4f6; color: #6b7280; }
.mx-diff.easy { background: #dcfce7; color: #15803d; }
.mx-diff.mid { background: #ffedd5; color: #c2410c; }
.mx-diff.hard { background: #fee2e2; color: #b91c1c; }
.mx-diff.none { background: none; }
.mx-st.pass { background: #dcfce7; color: #15803d; }
.mx-st.fail { background: #fee2e2; color: #b91c1c; }
.mx-fab { display: inline-block; } }
</style>
