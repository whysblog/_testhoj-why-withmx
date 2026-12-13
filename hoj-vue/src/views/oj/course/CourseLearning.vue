<template>
  <div class="mx-wrap" v-loading="loading">
    <el-row :gutter="16" v-if="course">
      <el-col :xs="24" :md="5" v-show="showChapters || !isMobile">
        <el-card>
          <h4>{{ course.title }}</h4>
          <el-collapse :value="course.sections.map(s => s.id)">
            <el-collapse-item v-for="s in course.sections" :key="s.id" :name="s.id" :title="s.title">
              <div v-for="l in s.lessons" :key="l.id"
                :class="['mx-lesson', { active: l.id === lid }]">
                <a @click="go(l)">{{ l.locked ? '🔒 ' : (l.done ? '✓ ' : '') }}{{ l.title }}</a>
              </div>
            </el-collapse-item>
          </el-collapse>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="14">
        <template v-if="lesson">
          <video v-if="lesson.videoUrl" class="mx-video" :src="lesson.videoUrl" controls @ended="finish"></video>
          <div v-else class="mx-video mx-novideo">本课时暂无视频</div>
          <div class="mx-bar">
            <h3>{{ lesson.title }}</h3>
            <el-button size="small" type="primary" plain @click="finish">标记已学完</el-button>
          </div>
          <el-tabs v-model="tab">
            <el-tab-pane label="课程内容" name="a">
              <div style="white-space:pre-wrap">{{ lesson.content || '暂无内容' }}</div>
            </el-tab-pane>
            <el-tab-pane label="学习资源" name="b">
              <div v-if="!resources.length" class="mx-muted">暂无学习资源</div>
              <div v-for="(r, i) in resources" :key="i" class="mx-res">
                <a :href="r.url" target="_blank" rel="noopener">{{ r.name || r.url }}</a>
              </div>
            </el-tab-pane>
          </el-tabs>
        </template>
      </el-col>
      <el-col :xs="24" :md="5">
        <el-card class="mx-pl">
          <div class="mx-pl-head"><h4>题单</h4><span class="mx-muted">练习题目</span></div>
          <div v-if="!problems.length" class="mx-empty">暂无题单</div>
          <a v-for="p in problems" :key="p.pid" :class="['mx-prob', stCls(p)]" @click="openProblem(p)">
            <div><span class="mx-id">{{ p.problemId }}</span> {{ p.title }}</div>
            <div class="mx-meta">
              <span :class="['mx-diff', 'd' + p.difficulty]">{{ diffText(p.difficulty) }}</span>
              <span :class="['mx-st', stCls(p)]">{{ stText(p) }}</span>
            </div>
          </a>
        </el-card>
      </el-col>
    </el-row>
    <el-button class="mx-fab" type="primary" round size="small" @click="showChapters = !showChapters">章节</el-button>
  </div>
</template>

<script>
import api from '@/common/api'
export default {
  name: 'MxCourseLearning',
  data() {
    return { course: null, lesson: null, problems: [], tab: 'a', loading: false, showChapters: false, isMobile: window.innerWidth < 768 }
  },
  computed: {
    cid() { return Number(this.$route.params.id) },
    lid() { return Number(this.$route.params.lessonId) },
    tid() { return this.lesson && this.lesson.tid },
    resources() {
      try { return JSON.parse((this.lesson && this.lesson.resources) || '[]') } catch (e) { return [] }
    }
  },
  watch: { '$route.params.lessonId'() { this.loadLesson() } },
  mounted() {
    window.addEventListener('resize', this.onResize)
    this.loadCourse().then(this.loadLesson)
  },
  beforeDestroy() { window.removeEventListener('resize', this.onResize) },
  methods: {
    onResize() { this.isMobile = window.innerWidth < 768 },
    loadCourse() {
      return api.getCourseDetail(this.cid).then(res => { this.course = res.data.data })
    },
    loadLesson() {
      this.loading = true
      this.lesson = null; this.problems = []
      api.getCourseLesson(this.lid).then(res => {
        this.lesson = res.data.data
        this.loading = false
        return api.getCourseLessonProblems(this.lid)
      }).then(res => { this.problems = res.data.data || [] }).catch(() => { this.loading = false })
    },
    go(l) {
      if (l.locked) return this.$message.warning('请先获得课程学习权限')
      this.$router.push(`/mx-course/${this.cid}/learning/${l.id}`)
    },
    finish() {
      api.finishCourseLesson(this.lid).then(() => { this.$message.success('已记录'); this.loadCourse() })
    },
    // 题单状态沿用原有 ProblemVO.status: 0 AC / -1 未AC / 其余未做(与训练题单一致)
    stCls(p) { return p.status === 0 ? 'pass' : (p.status === -1 ? 'fail' : 'todo') },
    stText(p) { return p.status === 0 ? '✓ 已通过' : (p.status === -1 ? '✗ 未通过' : '○ 未做') },
    diffText(d) { return ({ 0: '难度普通', 1: '难度中等', 2: '难度困难' })[d] || '未设置难度' },
    openProblem(p) {
      const route = this.tid
        ? this.$router.resolve({ path: `/course/${this.tid}/problem/${p.problemId}` })
        : this.$router.resolve({ path: `/problem/${p.problemId}` })
      window.open(route.href, '_blank')
    }
  }
}
</script>

<style scoped>
.mx-wrap { max-width: 1400px; margin: auto; padding: 24px 16px; }
.mx-video { width: 100%; aspect-ratio: 16/9; background: #111827; border-radius: 14px; display: block; }
.mx-novideo { display: flex; align-items: center; justify-content: center; color: #9ca3af; }
.mx-bar { display: flex; justify-content: space-between; align-items: center; margin-top: 12px; }
.mx-muted { color: #6b7280; font-size: 14px; }
.mx-lesson { padding: 6px 8px; border-radius: 6px; cursor: pointer; }
.mx-lesson.active { background: #e6f1fb; }
.mx-res { padding: 6px 0; }
.mx-pl-head { display: flex; justify-content: space-between; align-items: center; }
.mx-empty { text-align: center; color: #9ca3af; padding: 20px 0; }
.mx-prob { display: block; padding: 10px; margin-top: 10px; border: 1px solid #e5e7eb; border-radius: 10px; cursor: pointer; background: #fff; }
.mx-prob.pass { background: #f0fdf4; border-color: #86efac; }
.mx-prob.fail { background: #fef2f2; border-color: #fca5a5; }
.mx-id { background: #e0f2fe; color: #0369a1; border-radius: 9999px; padding: 0 8px; font-size: 12px; }
.mx-meta { margin-top: 6px; display: flex; gap: 6px; font-size: 12px; }
.mx-diff, .mx-st { border-radius: 9999px; padding: 0 8px; background: #f3f4f6; color: #6b7280; }
.mx-diff.d0 { background: #dcfce7; color: #15803d; }
.mx-diff.d1 { background: #ffedd5; color: #c2410c; }
.mx-diff.d2 { background: #fee2e2; color: #b91c1c; }
.mx-st.pass { background: #dcfce7; color: #15803d; }
.mx-st.fail { background: #fee2e2; color: #b91c1c; }
.mx-fab { display: none; position: fixed; left: 12px; bottom: 16px; z-index: 15; }
@media (max-width: 767px) { .mx-fab { display: inline-block; } }
</style>
