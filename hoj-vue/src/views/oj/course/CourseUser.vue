<template>
  <div class="mx-wrap">
    <el-row :gutter="20">
      <el-col :xs="24" :md="6">
        <el-card :body-style="{ padding: '8px' }">
          <el-menu :default-active="tab" @select="k => $router.push('/mx-course/user/' + k)">
            <el-menu-item index="courses">我的课程</el-menu-item>
            <el-menu-item index="profile">账户信息</el-menu-item>
            <el-menu-item index="mylive">我的直播</el-menu-item>
          </el-menu>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="18">
        <el-card>
          <template v-if="tab === 'courses'">
            <h2>我的课程</h2>
            <el-row :gutter="12" class="mx-kpis">
              <el-col :xs="12" :sm="6" v-for="k in ['全部', '学习中', '已完成', '已过期']" :key="k">
                <div class="mx-kpi"><b>0</b><br>{{ k }}</div>
              </el-col>
            </el-row>
            <el-empty description="暂无课程">
              <el-button type="primary" @click="$router.push('/mx-course')">去选课</el-button>
            </el-empty>
          </template>
          <template v-else-if="tab === 'profile'">
            <h2>账户信息</h2>
            <div class="mx-kpi" style="text-align:left">余额:0 <el-button size="mini" type="primary" style="float:right">充值</el-button></div>
          </template>
          <el-empty v-else description="暂无直播" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: 'MxCourseUser',
  computed: { tab() { return this.$route.params.tab || 'courses' } }
}
</script>

<style scoped>
.mx-wrap { max-width: 1200px; margin: auto; padding: 24px 16px; }
.mx-kpis { margin: 16px 0; }
.mx-kpi { padding: 14px; border-radius: 12px; background: #f8fafc; text-align: center; margin-bottom: 8px; }
.mx-kpi b { font-size: 22px; }
</style>
