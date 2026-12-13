<template>
  <div class="mx-admin">
    <el-card>
      <div slot="header" class="head">
        <span>课程管理</span>
        <el-button type="primary" size="small" @click="edit({})">新建课程</el-button>
      </div>
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="teacher" label="讲师" width="110" />
        <el-table-column label="价格" width="80"><template slot-scope="s">{{ s.row.price || '免费' }}</template></el-table-column>
        <el-table-column label="权限方式" width="110">
          <template slot-scope="s">{{ s.row.accessType === 'FREE' ? '登录即可加入' : '仅分配/购买' }}</template>
        </el-table-column>
        <el-table-column label="上架" width="80">
          <template slot-scope="s"><el-switch v-model="s.row.status" @change="save(s.row)" /></template>
        </el-table-column>
        <el-table-column label="操作" width="320">
          <template slot-scope="s">
            <el-button size="mini" @click="edit(s.row)">编辑</el-button>
            <el-button size="mini" @click="openOutline(s.row)">大纲</el-button>
            <el-button size="mini" type="success" @click="openMembers(s.row)">学员/分配</el-button>
            <el-button size="mini" type="danger" @click="remove(s.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="form.id ? '编辑课程' : '新建课程'" :visible.sync="formVisible" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="讲师"><el-input v-model="form.teacher" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.level" clearable><el-option v-for="l in ['入门','基础','提高','进阶']" :key="l" :label="l" :value="l" /></el-select>
        </el-form-item>
        <el-form-item label="封面URL"><el-input v-model="form.cover" /></el-form-item>
        <el-form-item label="价格(元)"><el-input-number v-model="form.price" :min="0" /></el-form-item>
        <el-form-item label="权限方式">
          <el-radio-group v-model="form.accessType">
            <el-radio label="FREE">登录即可加入(需价格为0)</el-radio>
            <el-radio label="ASSIGN">仅管理员分配/购买</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.rank" /></el-form-item>
        <el-form-item label="上架"><el-switch v-model="form.status" /></el-form-item>
        <el-form-item label="介绍"><el-input type="textarea" :rows="4" v-model="form.description" /></el-form-item>
      </el-form>
      <span slot="footer"><el-button type="primary" @click="save(form, true)">保存</el-button></span>
    </el-dialog>

    <el-dialog :title="'大纲 - ' + (cur && cur.title)" :visible.sync="outlineVisible" width="900px" top="4vh">
      <div v-for="(s, si) in sections" :key="si" class="sec">
        <div class="row">
          <el-input v-model="s.title" placeholder="章节标题" size="small" />
          <el-button size="mini" @click="move(sections, si, -1)">↑</el-button>
          <el-button size="mini" @click="move(sections, si, 1)">↓</el-button>
          <el-button size="mini" type="danger" @click="sections.splice(si, 1)">删章</el-button>
        </div>
        <div v-for="(l, li) in s.lessons" :key="li" class="lesson">
          <div class="row">
            <el-input v-model="l.title" placeholder="课时标题" size="small" />
            <el-input v-model="l.tid" placeholder="题单ID(training.id)" size="small" style="width:170px" />
            <el-checkbox v-model="l.freePreview">试看</el-checkbox>
            <el-button size="mini" @click="move(s.lessons, li, -1)">↑</el-button>
            <el-button size="mini" @click="move(s.lessons, li, 1)">↓</el-button>
            <el-button size="mini" type="danger" @click="s.lessons.splice(li, 1)">删</el-button>
          </div>
          <el-input v-model="l.videoUrl" placeholder="视频URL" size="small" />
          <el-input type="textarea" :rows="2" v-model="l.content" placeholder="课时内容" />
          <el-input type="textarea" :rows="2" v-model="l.resources" placeholder='学习资源JSON,如 [{"name":"课件","url":"https://..."}]' />
        </div>
        <el-button size="mini" @click="s.lessons.push(newLesson())">+ 课时</el-button>
      </div>
      <el-button size="small" @click="sections.push({ title: '', lessons: [] })">+ 章节</el-button>
      <span slot="footer"><el-button type="primary" @click="saveOutline">保存大纲</el-button></span>
    </el-dialog>

    <el-dialog :title="'学员 - ' + (cur && cur.title)" :visible.sync="memberVisible" width="760px">
      <div class="assign">
        <el-input type="textarea" :rows="3" v-model="assign.names" placeholder="输入用户名,每行一个或用逗号分隔" />
        <el-date-picker v-model="assign.expire" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" placeholder="有效期(留空=永久)" size="small" />
        <el-button type="primary" size="small" @click="doAssign">分配课程</el-button>
      </div>
      <el-table :data="members" border size="small" style="margin-top:12px">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="source" label="来源" width="90" />
        <el-table-column prop="expireTime" label="到期" width="160"><template slot-scope="s">{{ s.row.expireTime || '永久' }}</template></el-table-column>
        <el-table-column prop="assignedBy" label="分配人" width="100" />
        <el-table-column label="操作" width="80">
          <template slot-scope="s"><el-button size="mini" type="danger" @click="revoke(s.row)">回收</el-button></template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/common/api'
export default {
  name: 'AdminCourse',
  data() {
    return {
      list: [], loading: false, cur: null,
      form: {}, formVisible: false,
      sections: [], outlineVisible: false,
      members: [], memberVisible: false, assign: { names: '', expire: '' }
    }
  },
  mounted() { this.load() },
  methods: {
    load() {
      this.loading = true
      api.admin_getCourseList().then(res => { this.list = res.data.data || []; this.loading = false }, () => { this.loading = false })
    },
    edit(row) {
      this.form = Object.assign({ price: 0, accessType: 'FREE', status: false, rank: 0 }, row)
      this.formVisible = true
    },
    save(row, close) {
      if (row.accessType === 'FREE' && row.price > 0) return this.$message.error('收费课程请选择"仅管理员分配/购买"')
      api.admin_saveCourse(row).then(() => {
        this.$message.success('已保存')
        if (close) this.formVisible = false
        this.load()
      }, this.load)
    },
    remove(row) {
      this.$confirm('确定删除该课程及其全部大纲/学员/进度?', '提示', { type: 'warning' })
        .then(() => api.admin_deleteCourse(row.id)).then(this.load).catch(() => {})
    },
    newLesson() { return { title: '', videoUrl: '', content: '', resources: '', tid: '', freePreview: false } },
    move(arr, i, d) {
      const j = i + d
      if (j < 0 || j >= arr.length) return
      arr.splice(j, 0, arr.splice(i, 1)[0])
    },
    openOutline(row) {
      this.cur = row
      api.admin_getCourseOutline(row.id).then(res => {
        const d = res.data.data
        this.sections = d.sections.map(s => ({
          id: s.id, title: s.title,
          lessons: d.lessons.filter(l => l.sid === s.id).map(l => Object.assign({}, l, { tid: l.tid == null ? '' : String(l.tid) }))
        }))
        this.outlineVisible = true
      })
    },
    saveOutline() {
      api.admin_saveCourseOutline(this.cur.id, this.sections).then(() => {
        this.$message.success('大纲已保存'); this.outlineVisible = false
      })
    },
    openMembers(row) {
      this.cur = row; this.assign = { names: '', expire: '' }
      this.loadMembers(); this.memberVisible = true
    },
    loadMembers() { api.admin_getCourseMembers(this.cur.id).then(res => { this.members = res.data.data || [] }) },
    doAssign() {
      const names = this.assign.names.split(/[\s,，;；]+/).filter(Boolean)
      api.admin_assignCourse({ cid: this.cur.id, usernames: names, expireTime: this.assign.expire || null }).then(res => {
        const d = res.data.data || {}
        this.$message.success(`已分配 ${(d.assigned || []).length} 人`)
        if ((d.notFound || []).length) this.$message.warning('未找到用户: ' + d.notFound.join(', '))
        this.assign.names = ''; this.loadMembers()
      })
    },
    revoke(m) {
      api.admin_revokeCourse(this.cur.id, m.uid).then(() => { this.$message.success('已回收'); this.loadMembers() })
    }
  }
}
</script>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: center; }
.sec { border: 1px solid #e5e7eb; border-radius: 8px; padding: 10px; margin-bottom: 12px; }
.lesson { background: #f8fafc; border-radius: 6px; padding: 8px; margin: 8px 0; display: grid; gap: 6px; }
.row { display: flex; gap: 8px; align-items: center; }
.assign { display: grid; gap: 8px; }
</style>
