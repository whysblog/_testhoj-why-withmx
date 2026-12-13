<template>
  <div class="mx-course">
    <section class="mx-hero">
      <h1>全部课程</h1>
      <p>共 {{ all.length }} 门课程</p>
      <el-input v-model="keyword" placeholder="搜索课程" class="mx-search" clearable />
    </section>
    <div class="mx-wrap">
      <div class="mx-pills">
        <el-button v-for="c in categories" :key="c" round size="small"
          :type="c === cat ? 'primary' : 'default'" @click="cat = c">{{ c }}</el-button>
      </div>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="c in list" :key="c.id">
          <el-card shadow="hover" :body-style="{ padding: 0 }" class="mx-card"
            @click.native="$router.push('/mx-course/' + c.id)">
            <div class="mx-thumb">封面占位</div>
            <div class="mx-body">
              <el-tag size="mini" type="success">{{ c.level }}</el-tag>
              <h3>{{ c.title }}</h3>
              <p class="mx-muted">{{ c.teacher }} · {{ c.lessons }} 课时</p>
              <p class="mx-price">{{ c.price ? '¥' + c.price : '免费' }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="!list.length" description="暂无课程" />
    </div>
  </div>
</template>

<script>
import { COURSES, CATEGORIES } from './mockData'
export default {
  name: 'MxCourseList',
  data() {
    return { all: COURSES, categories: CATEGORIES, cat: '全部', keyword: '' }
  },
  computed: {
    list() {
      return this.all.filter(c =>
        (this.cat === '全部' || c.level === this.cat) && c.title.includes(this.keyword))
    }
  }
}
</script>

<style scoped>
.mx-hero { background: linear-gradient(120deg, #1e1b4b, #0f766e); color: #fff; padding: 48px 16px; text-align: center; }
.mx-search { margin-top: 16px; width: min(420px, 90%); }
.mx-wrap { max-width: 1200px; margin: auto; padding: 24px 16px; }
.mx-pills { margin-bottom: 20px; }
.mx-card { cursor: pointer; margin-bottom: 20px; border-radius: 14px; overflow: hidden; }
.mx-thumb { aspect-ratio: 16/9; background: linear-gradient(135deg, #a7f3d0, #93c5fd); display: flex; align-items: center; justify-content: center; color: #fff; font-weight: 700; }
.mx-body { padding: 14px 16px; }
.mx-muted { color: #6b7280; font-size: 14px; }
.mx-price { color: #ef4444; font-size: 20px; font-weight: 700; }
</style>
