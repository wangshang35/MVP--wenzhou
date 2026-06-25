<template>
  <div class="page-container">
    <main class="main-content">
      <header class="header">
        <h1>客户智能辨识</h1>
      </header>
      <div class="identify-section">
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="输入企业名称/统一社会信用代码/法人手机号"
            size="large"
            clearable
            @keyup.enter="identifyCustomer"
          >
            <template #append>
              <el-button type="primary" @click="identifyCustomer" :loading="searching">
                <el-icon><component :is="Search" /></el-icon>
                辨识查询
              </el-button>
            </template>
          </el-input>
        </div>

        <div v-if="identifyResult" class="result-section">
          <div v-if="identifyResult.found" class="found-result">
            <el-result icon="success" title="存量客户" sub-title="该客户已在我行系统中，无需建档">
              <template #extra>
                <el-button type="primary" @click="goToDetail(identifyResult.customer.id)">
                  查看客户360视图
                </el-button>
              </template>
            </el-result>
            <div class="customer-brief">
              <el-descriptions :column="3" border>
                <el-descriptions-item label="客户名称">{{ identifyResult.customer.customerName }}</el-descriptions-item>
                <el-descriptions-item label="统一信用代码">{{ identifyResult.customer.unifiedCreditCode || '-' }}</el-descriptions-item>
                <el-descriptions-item label="客户类型">{{ identifyResult.customer.customerType === 'bank' ? '本行客户' : '外部客户' }}</el-descriptions-item>
                <el-descriptions-item label="联系人">{{ identifyResult.customer.contactName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="联系电话">{{ identifyResult.customer.contactPhone || '-' }}</el-descriptions-item>
                <el-descriptions-item label="地址">{{ identifyResult.customer.address || '-' }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </div>
          <div v-else class="not-found-result">
            <el-result icon="info" title="新客户" sub-title="该客户未在我行系统中，可通过移动端进行轻量建档">
              <template #extra>
                <el-tag type="info" size="large">请使用移动端进行建档操作</el-tag>
              </template>
            </el-result>
          </div>
        </div>

        <div v-if="!identifyResult" class="empty-hint">
          <el-icon :size="48" color="#dcdfe6"><component :is="Search" /></el-icon>
          <p>输入企业名称、统一社会信用代码或法人手机号进行辨识查询</p>
        </div>
      </div>

      <div class="my-customers-section">
        <div class="section-header">
          <h2>我的客户</h2>
          <el-input v-model="listKeyword" placeholder="搜索客户" style="width: 250px;" clearable @clear="loadMyCustomers" @keyup.enter="loadMyCustomers">
            <template #append>
              <el-button @click="loadMyCustomers">
                <el-icon><component :is="Search" /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>
        <el-table :data="myCustomers" stripe style="width: 100%">
          <el-table-column prop="customerName" label="客户名称" min-width="180" />
          <el-table-column prop="unifiedCreditCode" label="统一信用代码" width="200" />
          <el-table-column prop="contactName" label="联系人" width="120" />
          <el-table-column prop="contactPhone" label="联系电话" width="140" />
          <el-table-column prop="industry" label="行业" width="120" />
          <el-table-column prop="customerType" label="类型" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.customerType === 'bank' ? 'success' : 'info'" size="small">
                {{ scope.row.customerType === 'bank' ? '本行' : '外部' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="scope">
              <el-button type="primary" link @click="goToDetail(scope.row.id)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import api from '../utils/api.js'

const router = useRouter()
const searchKeyword = ref('')
const searching = ref(false)
const identifyResult = ref(null)
const listKeyword = ref('')
const myCustomers = ref([])

const identifyCustomer = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入查询关键词')
    return
  }
  searching.value = true
  try {
    const res = await api.get('/customers/identify', { params: { keyword: searchKeyword.value } })
    identifyResult.value = res.data || res
  } catch (e) {
    ElMessage.error('查询失败')
  } finally {
    searching.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/customer/${id}`)
}

const loadMyCustomers = async () => {
  try {
    const manager = localStorage.getItem('manager')
    let managerId = ''
    if (manager) {
      try { managerId = JSON.parse(manager).userId || '' } catch (e) {}
    }
    const params = { page: 1, pageSize: 50 }
    if (listKeyword.value) params.keyword = listKeyword.value
    if (managerId) params.managerId = managerId
    const res = await api.get('/customers', { params })
    if (res.data && res.data.items) {
      myCustomers.value = res.data.items
    }
  } catch (e) {
    myCustomers.value = []
  }
}

onMounted(() => {
  loadMyCustomers()
})
</script>

<style scoped>
.main-content { flex: 1; display: flex; flex-direction: column; overflow-y: auto; }
.header { background: white; padding: 20px 30px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); position: sticky; top: 0; z-index: 20; }
.header h1 { font-size: 24px; color: #333; }
.identify-section { padding: 30px; }
.search-box { max-width: 700px; margin: 0 auto; }
.result-section { max-width: 800px; margin: 20px auto 0; }
.found-result { background: white; border-radius: 12px; padding: 20px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); }
.not-found-result { background: white; border-radius: 12px; padding: 20px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); }
.customer-brief { margin-top: 16px; }
.empty-hint { text-align: center; padding: 60px 20px; color: #999; }
.empty-hint p { margin-top: 16px; font-size: 14px; }
.my-customers-section { padding: 0 30px 30px; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.section-header h2 { font-size: 18px; color: #333; }
</style>
