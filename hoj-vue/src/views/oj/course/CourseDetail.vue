<template>
  <div class="mx-wrap" v-if="course">
    <el-breadcrumb separator="/" style="margin-bottom:16px">
      <el-breadcrumb-item :to="{ path: '/mx-course' }">课程</el-breadcrumb-item>
      <el-breadcrumb-item>{{ course.title }}</el-breadcrumb-item>
    </el-breadcrumb>
    <el-row :gutter="20">
      <el-col :xs="24" :md="16">
        <el-card>
          <div class="mx-thumb">封面占位</div>
          <h1 class="mx-title">{{ course.title }}</h1>
          <p class="mx-muted">{{ course.teacher }} · {{ course.lessons }} 课时 · {{ course.learners }} 人学习</p>
          <h3>课程介绍</h3>
          <p>课程介绍占位文字。</p>
          <h3>课程目录</h3>
          <el-collapse :value="[0, 1, 2]">
            <el-collapse-item v-for="(ch, ci) in course.chapters" :key="ci" :name="ci" :title="ch.name">
              <div v-for="(l, li) in ch.lessons" :key="li" class="mx-lesson">
                <router-link :to="`/mx-course/${course.id}/learning/${ci}-${li}`">{{ l }}</router-link>
              </div>
            </el-collapse-item>
          </el-collapse>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card class="mx-side">
          <p class="mx-price">{{ course.price ? '¥' + course.price : '免费' }}</p>
          <el-button type="primary" style="width:100%" @click="$router.push(`/mx-course/${course.id}/learning/0-0`)">立即学习</el-button>
        </el-card>
        <el-card class="mx-side" style="text-align:center">
          <h3>{{ course.teacher }}</h3>
          <p class="mx-muted">讲师简介占位</p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getCourse } from './mockData'
export default {
  name: 'MxCourseDetail',
  computed: { course() { return getCourse(this.$route.params.id) } }
}
</script>

<style scoped>
.mx-wrap { max-width: 1200px; margin: auto; padding: 24px 16px; }
.mx-thumb { aspect-ratio: 16/9; background: linear-gradient(135deg, #a7f3d0, #93c5fd); display: flex; align-items: center; justify-content: center; color: #fff; font-weight: 700; border-radius: 12px; }
.mx-title { margin: 14px 0 6px; }
.mx-muted { color: #6b7280; font-size: 14px; }
.mx-price { color: #ef4444; font-size: 24px; font-weight: 700; }
.mx-side { margin-bottom: 16px; }
.mx-lesson { padding: 6px 0 6px 12px; }
</style>
