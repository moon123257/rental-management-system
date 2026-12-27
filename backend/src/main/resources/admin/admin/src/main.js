import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from '@/App.vue'
import '@/assets/css/style.scss'

import router from '@/router/router-static'
import BreadCrumbs from '@/components/common/BreadCrumbs'
import FileUpload from '@/components/common/FileUpload'
import Editor from '@/components/common/Editor'

import http from '@/utils/http.js'
import base from '@/utils/base'
import storage from '@/utils/storage'
import api from '@/utils/api'
import * as validate from '@/utils/validate.js'
import { isAuth, getCurDate, getCurDateTime } from '@/utils/utils'
import * as echarts from 'echarts'
import md5 from 'js-md5'

import {
  ElMessage,
  ElMessageBox,
  ElNotification,
  ElLoading
} from 'element-plus'

const app = createApp(App)

app.use(router)
app.use(ElementPlus, {
  size: 'medium',
  locale: zhCn
})

// 全局注册 Element Plus 图标（模板中可直接使用 <Search />、<Plus /> 等）
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 全局组件
app.component('bread-crumbs', BreadCrumbs)
app.component('file-upload', FileUpload)
app.component('editor', Editor)

// 全局属性（保持 Vue 2 时代 this.$xxx 的调用方式，业务代码无需逐处改动）
app.config.globalProperties.$validate = validate
app.config.globalProperties.$http = http
app.config.globalProperties.$echarts = echarts
app.config.globalProperties.$base = base.get()
app.config.globalProperties.$project = base.getProjectName()
app.config.globalProperties.$storage = storage
app.config.globalProperties.$api = api
app.config.globalProperties.isAuth = isAuth
app.config.globalProperties.getCurDateTime = getCurDateTime
app.config.globalProperties.getCurDate = getCurDate
app.config.globalProperties.$md5 = md5

app.config.globalProperties.$message = ElMessage
app.config.globalProperties.$notify = ElNotification
app.config.globalProperties.$msgbox = ElMessageBox
app.config.globalProperties.$alert = ElMessageBox.alert
app.config.globalProperties.$confirm = ElMessageBox.confirm
app.config.globalProperties.$prompt = ElMessageBox.prompt
app.config.globalProperties.$loading = ElLoading.service

// 供模板 :icon / :prefix-icon 等属性绑定图标组件使用
app.config.globalProperties.$icons = ElementPlusIconsVue

app.mount('#app')
