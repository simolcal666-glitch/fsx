<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;overflow:auto;">
      <Navbar />
      <div class="page-container">
        <div class="flex-between mb-20">
          <h2>数据统计</h2>
          <div class="export-actions">
            <el-button type="success" @click="exportExcel">
              <el-icon><Download /></el-icon> 导出 Excel
            </el-button>
            <el-button type="danger" @click="exportPDF">
              <el-icon><Document /></el-icon> 导出 PDF
            </el-button>
          </div>
        </div>

        <!-- 顶部统计卡片 -->
        <div class="stat-cards">
          <div class="stat-card">
            <div class="stat-value price">&yen;{{ sales.totalSales || sales.totalAmount || 0 }}</div>
            <div class="stat-label">总销售额</div>
          </div>
          <div class="stat-card">
            <div class="stat-value">{{ sales.orderCount || 0 }}</div>
            <div class="stat-label">已完成订单</div>
          </div>
          <div class="stat-card">
            <div class="stat-value">{{ sales.userCount || 0 }}</div>
            <div class="stat-label">用户数</div>
          </div>
          <div class="stat-card">
            <div class="stat-value">{{ sales.leaderCount || 0 }}</div>
            <div class="stat-label">团长数</div>
          </div>
        </div>

        <!-- 销售趋势图 -->
        <div class="card" style="margin-bottom:20px;">
          <div class="flex-between mb-20">
            <h3>销售趋势</h3>
            <el-radio-group v-model="trendDays" @change="loadTrend">
              <el-radio-button :value="7">近7天</el-radio-button>
              <el-radio-button :value="14">近14天</el-radio-button>
              <el-radio-button :value="30">近30天</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>

        <el-row :gutter="20">
          <!-- 用户增长趋势 -->
          <el-col :span="12">
            <div class="card" style="margin-bottom:20px;">
              <h3>用户增长趋势（近30天）</h3>
              <div ref="userGrowthChartRef" class="chart-container"></div>
            </div>
          </el-col>
          <!-- 社区维度分析 -->
          <el-col :span="12">
            <div class="card" style="margin-bottom:20px;">
              <h3>社区订单量分析</h3>
              <div ref="communityChartRef" class="chart-container"></div>
            </div>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <!-- 商品销量柱状图 -->
          <el-col :span="12">
            <div class="card" style="margin-bottom:20px;">
              <h3>热销商品 Top 10</h3>
              <div ref="productChartRef" class="chart-container"></div>
            </div>
          </el-col>
          <!-- 团长业绩柱状图 -->
          <el-col :span="12">
            <div class="card" style="margin-bottom:20px;">
              <h3>团长业绩 Top 10</h3>
              <div ref="leaderChartRef" class="chart-container"></div>
            </div>
          </el-col>
        </el-row>

        <!-- 明细表格 -->
        <div class="card" style="margin-bottom:20px;">
          <div class="flex-between mb-20">
            <h3>销售明细</h3>
            <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" @change="loadSalesDetail" />
          </div>
          <el-table :data="salesDetail" stripe style="width:100%;" id="sales-table">
            <el-table-column label="日期" prop="date" width="140" />
            <el-table-column label="销售额" width="130">
              <template #default="{row}"><span class="price">&yen;{{ row.amount }}</span></template>
            </el-table-column>
            <el-table-column label="订单数" prop="orderCount" width="100" />
            <el-table-column label="客单价" width="120">
              <template #default="{row}"><span class="price">&yen;{{ row.avgPrice || (row.orderCount > 0 ? (row.amount / row.orderCount).toFixed(2) : '0.00') }}</span></template>
            </el-table-column>
          </el-table>
          <div v-if="salesDetail.length === 0" style="text-align:center;color:#999;padding:24px 0;">暂无数据</div>
        </div>

        <el-row :gutter="20">
          <el-col :span="12">
            <div class="card">
              <h3>热销商品排行</h3>
              <el-table :data="topProducts" stripe style="width:100%;margin-top:12px;" id="product-table">
                <el-table-column label="排名" type="index" width="60" />
                <el-table-column label="商品" prop="name" min-width="150" />
                <el-table-column label="销量" prop="sales" width="80" />
                <el-table-column label="销售额" width="110">
                  <template #default="{row}"><span class="price">&yen;{{ row.groupPrice ? (row.sales * row.groupPrice).toFixed(2) : '-' }}</span></template>
                </el-table-column>
              </el-table>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="card">
              <h3>团长业绩排行</h3>
              <el-table :data="leaderRanking" stripe style="width:100%;margin-top:12px;" id="leader-table">
                <el-table-column label="排名" type="index" width="60" />
                <el-table-column label="团长" prop="realName" min-width="100" />
                <el-table-column label="订单数" prop="completedOrderCount" width="80" />
                <el-table-column label="社区" prop="communityName" width="120" />
                <el-table-column label="佣金率" width="100">
                  <template #default="{row}">{{ row.commissionRate ? (row.commissionRate * 100).toFixed(1) + '%' : '-' }}</template>
                </el-table-column>
              </el-table>
            </div>
          </el-col>
        </el-row>

        <!-- 佣金汇总统计 -->
        <div class="card" style="margin-top:20px;">
          <h3>团长佣金汇总</h3>
          <el-table :data="commissionData" stripe style="width:100%;margin-top:12px;" id="commission-table">
            <el-table-column label="排名" type="index" width="60" />
            <el-table-column label="团长" prop="leaderName" min-width="100" />
            <el-table-column label="社区" prop="communityName" width="140" />
            <el-table-column label="佣金率" width="100">
              <template #default="{row}">{{ row.commissionRate ? (row.commissionRate * 100).toFixed(1) + '%' : '-' }}</template>
            </el-table-column>
            <el-table-column label="累计佣金" width="120">
              <template #default="{row}"><span class="price">&yen;{{ row.totalCommission }}</span></template>
            </el-table-column>
            <el-table-column label="已结算" width="120">
              <template #default="{row}"><span style="color:#67c23a;">&yen;{{ row.settledCommission }}</span></template>
            </el-table-column>
            <el-table-column label="待结算" width="120">
              <template #default="{row}"><span style="color:#e6a23c;">&yen;{{ row.pendingCommission }}</span></template>
            </el-table-column>
          </el-table>
          <div v-if="commissionData.length === 0" style="text-align:center;color:#999;padding:24px 0;">暂无数据</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { Download, Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import { getDashboard, getSalesStats, getTopProducts, getLeaderRanking, getSalesTrend, getUserGrowth, getCommunityStats, getCommissionStats } from '@/api/statistics'

const sales = ref({})
const topProducts = ref([])
const leaderRanking = ref([])
const salesDetail = ref([])
const dateRange = ref([])
const trendDays = ref(7)
const communityData = ref([])
const commissionData = ref([])

// Chart refs
const trendChartRef = ref(null)
const productChartRef = ref(null)
const leaderChartRef = ref(null)
const userGrowthChartRef = ref(null)
const communityChartRef = ref(null)
let trendChart = null
let productChart = null
let leaderChart = null
let userGrowthChart = null
let communityChart = null

function initTrendChart(data) {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)
  const dates = data.map(d => d.date)
  const amounts = data.map(d => d.amount)
  const counts = data.map(d => d.orderCount)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['销售额', '订单数'] },
    grid: { left: 60, right: 60, bottom: 30, top: 40 },
    xAxis: { type: 'category', data: dates },
    yAxis: [
      { type: 'value', name: '销售额(元)', position: 'left' },
      { type: 'value', name: '订单数', position: 'right' }
    ],
    series: [
      {
        name: '销售额', type: 'line', smooth: true, data: amounts,
        itemStyle: { color: '#409eff' },
        areaStyle: { color: 'rgba(64,158,255,0.1)' }
      },
      {
        name: '订单数', type: 'bar', yAxisIndex: 1, data: counts,
        itemStyle: { color: '#67c23a' }, barMaxWidth: 30
      }
    ]
  })
}

function initProductChart(data) {
  if (!productChartRef.value) return
  if (!productChart) productChart = echarts.init(productChartRef.value)
  const names = data.map(d => d.name).reverse()
  const salesData = data.map(d => d.sales).reverse()
  productChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 120, right: 30, bottom: 20, top: 10 },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: names, axisLabel: { width: 100, overflow: 'truncate' } },
    series: [{
      type: 'bar', data: salesData, barMaxWidth: 24,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#409eff' },
          { offset: 1, color: '#79bbff' }
        ])
      }
    }]
  })
}

function initLeaderChart(data) {
  if (!leaderChartRef.value) return
  if (!leaderChart) leaderChart = echarts.init(leaderChartRef.value)
  const names = data.map(d => d.realName || '未知').reverse()
  const counts = data.map(d => d.completedOrderCount || 0).reverse()
  leaderChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 100, right: 30, bottom: 20, top: 10 },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: names },
    series: [{
      type: 'bar', data: counts, barMaxWidth: 24,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#67c23a' },
          { offset: 1, color: '#95d475' }
        ])
      }
    }]
  })
}

async function loadTrend() {
  try {
    const data = await getSalesTrend({ days: trendDays.value })
    initTrendChart(data || [])
  } catch {}
}

async function loadSalesDetail() {
  try {
    const params = {}
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getSalesStats(params)
    if (Array.isArray(res)) {
      salesDetail.value = res
    } else if (res && res.details) {
      salesDetail.value = res.details
      sales.value = { ...sales.value, ...res }
    } else {
      sales.value = { ...sales.value, ...res }
      salesDetail.value = []
    }
  } catch {}
}

function handleResize() {
  trendChart?.resize()
  productChart?.resize()
  leaderChart?.resize()
  userGrowthChart?.resize()
  communityChart?.resize()
}

function initUserGrowthChart(data) {
  if (!userGrowthChartRef.value) return
  if (!userGrowthChart) userGrowthChart = echarts.init(userGrowthChartRef.value)
  const dates = data.map(d => d.date)
  const counts = data.map(d => d.count)
  userGrowthChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 60, right: 30, bottom: 30, top: 40 },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', name: '新增用户' },
    series: [{
      name: '新增用户', type: 'line', smooth: true, data: counts,
      itemStyle: { color: '#e6a23c' },
      areaStyle: { color: 'rgba(230,162,60,0.1)' }
    }]
  })
}

function initCommunityChart(data) {
  if (!communityChartRef.value) return
  if (!communityChart) communityChart = echarts.init(communityChartRef.value)
  const names = data.map(d => d.communityName || '未知').slice(0, 10)
  const orderCounts = data.map(d => d.orderCount).slice(0, 10)
  const amounts = data.map(d => d.totalAmount).slice(0, 10)
  communityChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单数', '销售额'] },
    grid: { left: 100, right: 60, bottom: 20, top: 40 },
    xAxis: { type: 'category', data: names, axisLabel: { rotate: 30 } },
    yAxis: [
      { type: 'value', name: '订单数', position: 'left' },
      { type: 'value', name: '销售额(元)', position: 'right' }
    ],
    series: [
      { name: '订单数', type: 'bar', data: orderCounts, itemStyle: { color: '#409eff' }, barMaxWidth: 30 },
      { name: '销售额', type: 'line', yAxisIndex: 1, data: amounts, itemStyle: { color: '#f56c6c' } }
    ]
  })
}

// 导出 Excel
async function exportExcel() {
  try {
    const XLSX = await import('xlsx')
    const wb = XLSX.utils.book_new()

    // 销售明细
    if (salesDetail.value.length) {
      const ws = XLSX.utils.json_to_sheet(salesDetail.value.map(r => ({
        日期: r.date, 销售额: r.amount, 订单数: r.orderCount,
        客单价: r.orderCount > 0 ? (r.amount / r.orderCount).toFixed(2) : '0.00'
      })))
      XLSX.utils.book_append_sheet(wb, ws, '销售明细')
    }

    // 商品排行
    if (topProducts.value.length) {
      const ws = XLSX.utils.json_to_sheet(topProducts.value.map((r, i) => ({
        排名: i + 1, 商品: r.name, 销量: r.sales,
        销售额: r.groupPrice ? (r.sales * r.groupPrice).toFixed(2) : '-'
      })))
      XLSX.utils.book_append_sheet(wb, ws, '商品排行')
    }

    // 团长排行
    if (leaderRanking.value.length) {
      const ws = XLSX.utils.json_to_sheet(leaderRanking.value.map((r, i) => ({
        排名: i + 1, 团长: r.realName, 订单数: r.completedOrderCount,
        社区: r.communityName,
        佣金率: r.commissionRate ? (r.commissionRate * 100).toFixed(1) + '%' : '-'
      })))
      XLSX.utils.book_append_sheet(wb, ws, '团长排行')
    }

    // 社区分析
    if (communityData.value.length) {
      const ws = XLSX.utils.json_to_sheet(communityData.value.map(r => ({
        社区: r.communityName, 团长: r.leaderName, 订单数: r.orderCount, 销售额: r.totalAmount
      })))
      XLSX.utils.book_append_sheet(wb, ws, '社区分析')
    }

    // 佣金汇总
    if (commissionData.value.length) {
      const ws = XLSX.utils.json_to_sheet(commissionData.value.map(r => ({
        团长: r.leaderName, 社区: r.communityName,
        佣金率: r.commissionRate ? (r.commissionRate * 100).toFixed(1) + '%' : '-',
        累计佣金: r.totalCommission, 已结算: r.settledCommission, 待结算: r.pendingCommission
      })))
      XLSX.utils.book_append_sheet(wb, ws, '佣金汇总')
    }

    XLSX.writeFile(wb, '数据统计报表.xlsx')
    ElMessage.success('导出成功')
  } catch (err) {
    ElMessage.error('导出失败：' + err.message)
  }
}

// 导出 PDF
async function exportPDF() {
  try {
    const [{ default: jsPDF }, autoTable] = await Promise.all([
      import('jspdf'),
      import('jspdf-autotable')
    ])

    const doc = new jsPDF()
    doc.setFontSize(16)
    doc.text('Community Group Buying - Statistics Report', 14, 20)
    doc.setFontSize(10)
    doc.text('Generated: ' + new Date().toLocaleString(), 14, 28)

    let startY = 36

    // 概览
    doc.setFontSize(12)
    doc.text('Overview', 14, startY)
    startY += 8
    autoTable.default(doc, {
      startY,
      head: [['Total Sales', 'Completed Orders', 'Users', 'Leaders']],
      body: [[
        '¥' + (sales.value.totalSales || sales.value.totalAmount || 0),
        sales.value.orderCount || 0,
        sales.value.userCount || 0,
        sales.value.leaderCount || 0
      ]]
    })
    startY = doc.lastAutoTable.finalY + 12

    // 商品排行
    if (topProducts.value.length) {
      doc.text('Top Products', 14, startY)
      startY += 8
      autoTable.default(doc, {
        startY,
        head: [['Rank', 'Product', 'Sales']],
        body: topProducts.value.map((r, i) => [i + 1, r.name, r.sales])
      })
      startY = doc.lastAutoTable.finalY + 12
    }

    // 团长排行
    if (leaderRanking.value.length) {
      if (startY > 250) { doc.addPage(); startY = 20 }
      doc.text('Leader Ranking', 14, startY)
      startY += 8
      autoTable.default(doc, {
        startY,
        head: [['Rank', 'Leader', 'Orders', 'Community']],
        body: leaderRanking.value.map((r, i) => [i + 1, r.realName || '-', r.completedOrderCount || 0, r.communityName || '-'])
      })
    }

    doc.save('数据统计报表.pdf')
    ElMessage.success('导出成功')
  } catch (err) {
    ElMessage.error('导出失败：' + err.message)
  }
}

onMounted(async () => {
  window.addEventListener('resize', handleResize)

  try {
    const dashboard = await getDashboard()
    sales.value = { ...dashboard }
  } catch {}
  try {
    const salesRes = await getSalesStats({})
    if (salesRes) sales.value = { ...sales.value, ...salesRes }
  } catch {}
  try { topProducts.value = await getTopProducts({}) || [] } catch {}
  try { leaderRanking.value = await getLeaderRanking({}) || [] } catch {}
  try { communityData.value = await getCommunityStats() || [] } catch {}
  try { commissionData.value = await getCommissionStats() || [] } catch {}

  await nextTick()
  loadTrend()
  initProductChart(topProducts.value)
  initLeaderChart(leaderRanking.value)
  initCommunityChart(communityData.value)

  try {
    const growthData = await getUserGrowth({ days: 30 })
    await nextTick()
    initUserGrowthChart(growthData || [])
  } catch {}
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  productChart?.dispose()
  leaderChart?.dispose()
  userGrowthChart?.dispose()
  communityChart?.dispose()
})
</script>

<style scoped>
.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.stat-value { font-size: 28px; font-weight: bold; margin-bottom: 8px; }
.stat-label { font-size: 13px; color: #999; }
.chart-container { width: 100%; height: 360px; }
.export-actions { display: flex; gap: 10px; }
</style>
