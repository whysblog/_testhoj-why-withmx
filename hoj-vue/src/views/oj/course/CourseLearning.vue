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
        <el-card><h4>题单</h4><p class="mx-muted">练习题目占位</p></el-card>
      </el-col>
    </el-row>
    <el-button class="mx-fab" type="primary" round size="small" @click="showChapters = !showChapters">章节</el-button>
  </div>
</template>

<script>
import { getCourse } from './mockData'
export default {
  name: 'MxCourseLearning',
  data() { return { tab: 'a', showChapters: false, isMobile: window.innerWidth < 768 } },
  computed: {
    course() { return getCourse(this.$route.params.id) },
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
.mx-fab { display: none; position: fixed; left: 12px; bottom: 16px; z-index: 15; }
@media (max-width: 767px) { .mx-fab { display: inline-block; } }
</style>
