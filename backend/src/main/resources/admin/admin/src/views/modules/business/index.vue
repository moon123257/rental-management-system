<template>
  <div class="business-page">
    <div class="page-head">
      <div>
        <h2>租赁流程管理</h2>
        <p>统一处理预约看房、租赁合同、评价审核和业务数据。</p>
      </div>
      <el-button type="primary" @click="loadAll">刷新数据</el-button>
    </div>

    <el-tabs v-model="activeTab" @tab-click="handleTab">
      <el-tab-pane label="数据概览" name="dashboard" v-if="role === '管理员'">
        <div class="metric-grid">
          <div class="metric" v-for="item in metrics" :key="item.label">
            <span>{{ item.label }}</span>
            <strong>{{ item.value }}</strong>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="预约看房" name="appointments">
        <el-table :data="appointments" stripe>
          <el-table-column prop="fangyuanmingcheng" label="房源" min-width="180" />
          <el-table-column prop="gerenzhanghao" label="租客" width="110" />
          <el-table-column prop="fangdongzhanghao" label="房东" width="110" />
          <el-table-column prop="yuyueriqi" label="预约时间" width="170" />
          <el-table-column prop="status" label="状态" width="100" />
          <el-table-column prop="shhf" label="回复" min-width="150" />
          <el-table-column label="操作" width="230">
            <template #default="{ row }">
              <el-button v-if="role === '房东' && row.status === '待确认'" size="small" type="success" @click="auditAppointment(row, true)">确认</el-button>
              <el-button v-if="role === '房东' && row.status === '待确认'" size="small" type="danger" @click="auditAppointment(row, false)">拒绝</el-button>
              <el-button v-if="role === '房东' && row.status === '已确认'" size="small" @click="completeAppointment(row)">完成看房</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="租赁合同" name="contracts">
        <el-table :data="contracts" stripe>
          <el-table-column prop="hetongbianhao" label="合同编号" width="180" />
          <el-table-column prop="fangyuanmingcheng" label="房源" min-width="180" />
          <el-table-column prop="zujin" label="租金" width="90" />
          <el-table-column prop="yajin" label="押金" width="90" />
          <el-table-column label="租期" width="210">
            <template #default="{ row }">{{ row.start_date }} 至 {{ row.end_date }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="110" />
          <el-table-column label="确认状态" width="160">
            <template #default="{ row }">租客 {{ row.zukeconfirm }} / 房东 {{ row.fangdongconfirm }}</template>
          </el-table-column>
          <el-table-column label="操作" width="230">
            <template #default="{ row }">
              <el-button v-if="row.status === '待双方确认'" size="small" type="primary" @click="confirmContract(row)">确认</el-button>
              <el-button v-if="role === '用户' && row.status === '待支付'" size="small" type="success" @click="payContract(row)">支付</el-button>
              <el-button v-if="role === '房东' && row.status === '已生效'" size="small" @click="completeContract(row)">完成租赁</el-button>
              <el-button v-if="role === '房东' && ['待双方确认','待支付','已生效'].includes(row.status)" size="small" type="danger" @click="terminateContract(row)">终止</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="评价审核" name="reviews">
        <el-table :data="reviews" stripe>
          <el-table-column prop="fangyuanmingcheng" label="房源" min-width="180" />
          <el-table-column prop="gerenzhanghao" label="租客" width="110" />
          <el-table-column prop="score" label="评分" width="70" />
          <el-table-column prop="content" label="评价内容" min-width="220" />
          <el-table-column prop="landlordreply" label="房东回复" min-width="180" />
          <el-table-column prop="status" label="状态" width="100" />
          <el-table-column label="操作" width="210" fixed="right">
            <template #default="{ row }">
              <el-button v-if="role === '管理员' && row.status !== '已发布'" size="small" type="success" @click="auditReview(row, '已发布')">发布</el-button>
              <el-button v-if="role === '管理员' && row.status !== '已隐藏'" size="small" type="danger" @click="auditReview(row, '已隐藏')">隐藏</el-button>
              <el-button v-if="role === '房东' && !row.landlordreply" size="small" type="primary" @click="replyReview(row)">回复</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import http from '@/utils/http'

export default {
  data() {
    return {
      role: '',
      activeTab: 'dashboard',
      dashboard: {},
      appointments: [],
      contracts: [],
      reviews: []
    }
  },
  computed: {
    metrics() {
      return [
        { label: '房源总数', value: this.dashboard.listingTotal || 0 },
        { label: '已租房源', value: this.dashboard.rentedTotal || 0 },
        { label: '预约总数', value: this.dashboard.appointmentTotal || 0 },
        { label: '订单总数', value: this.dashboard.orderTotal || 0 },
        { label: '生效合同', value: this.dashboard.contractActive || 0 },
        { label: '已完成合同', value: this.dashboard.contractCompleted || 0 },
        { label: '公开评价', value: this.dashboard.reviewPublished || 0 },
        { label: 'AI查询次数', value: this.dashboard.aiTotal || 0 }
      ]
    }
  },
  mounted() {
    const role = this.$storage.get('role') || ''
    this.role = role
    this.activeTab = role === '管理员' ? 'dashboard' : 'appointments'
    this.loadAll()
  },
  methods: {
    loadAll() {
      if (this.role === '管理员') this.loadDashboard()
      this.loadAppointments()
      this.loadContracts()
      this.loadReviews()
    },
    handleTab(tab) {
      if (tab.name === 'dashboard') this.loadDashboard()
    },
    loadDashboard() {
      http.get('business/dashboard').then(res => { this.dashboard = res.data.data || {} })
    },
    loadAppointments() {
      http.get('yuyuekanfang/list', { params: { page: 1, limit: 50 } }).then(res => {
        this.appointments = (res.data.data && res.data.data.list) || []
      })
    },
    loadContracts() {
      http.get('hetongxinxi/list', { params: { page: 1, limit: 50 } }).then(res => {
        this.contracts = (res.data.data && res.data.data.list) || []
      })
    },
    loadReviews() {
      http.get('pingjia/list', { params: { page: 1, limit: 50 } }).then(res => {
        this.reviews = (res.data.data && res.data.data.list) || []
      })
    },
    auditAppointment(row, approved) {
      const reply = approved ? '预约已确认' : window.prompt('请输入拒绝原因')
      if (!approved && !reply) return
      http.post('yuyuekanfang/audit', { id: row.id, approved, shhf: reply }).then(() => this.loadAppointments())
    },
    completeAppointment(row) {
      http.post('yuyuekanfang/complete', { id: row.id }).then(() => this.loadAppointments())
    },
    confirmContract(row) {
      http.post('hetongxinxi/confirm', { id: row.id }).then(() => this.loadContracts())
    },
    payContract(row) {
      http.post('dingdanxinxi/pay', { id: row.dingdan_id }).then(() => this.loadContracts())
    },
    completeContract(row) {
      http.post('hetongxinxi/complete', { id: row.id }).then(() => this.loadContracts())
    },
    terminateContract(row) {
      const reason = window.prompt('请输入终止原因')
      if (!reason) return
      http.post('hetongxinxi/terminate', { id: row.id, reason }).then(() => this.loadContracts())
    },
    auditReview(row, status) {
      http.post('pingjia/audit', { id: row.id, status }).then(() => this.loadReviews())
    },
    replyReview(row) {
      const reply = window.prompt('请输入回复内容')
      if (!reply) return
      http.post('pingjia/reply', { id: row.id, reply }).then(() => this.loadReviews())
    }
  }
}
</script>

<style scoped>
.business-page { padding: 24px; background: #f4f7fa; min-height: 100%; }
.page-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px; }
.page-head h2 { margin: 0 0 6px; color: #183b56; }
.page-head p { margin: 0; color: #6b7b88; }
.metric-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 14px; }
.metric { padding: 18px; background: #fff; border: 1px solid #dce5ec; border-radius: 8px; }
.metric span { display: block; color: #6b7b88; margin-bottom: 8px; }
.metric strong { color: #1f4e79; font-size: 28px; }
@media (max-width: 960px) { .metric-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
</style>
