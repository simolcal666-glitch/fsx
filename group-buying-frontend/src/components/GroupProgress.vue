<template>
  <div class="group-progress">
    <div class="progress-bar-wrap">
      <el-progress
        :percentage="percentage"
        :color="progressColor"
        :stroke-width="10"
        :show-text="false"
      />
      <span class="progress-text">{{ current }}/{{ target }}人</span>
    </div>
    <div v-if="status === 0 && countdownText" class="countdown" :class="urgencyClass">
      <el-icon><Timer /></el-icon>
      <span>{{ countdownText }}</span>
    </div>
    <div v-if="status === 1" class="status-tag success">
      <el-icon><CircleCheck /></el-icon> 拼团成功
    </div>
    <div v-if="status === 2" class="status-tag failed">
      <el-icon><CircleClose /></el-icon> 拼团失败
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { Timer, CircleCheck, CircleClose } from '@element-plus/icons-vue'

const props = defineProps({
  current: { type: Number, default: 0 },
  target: { type: Number, default: 2 },
  expireTime: { type: String, default: '' },
  status: { type: Number, default: 0 }
})

const countdownText = ref('')
let timer = null

const percentage = computed(() => {
  if (!props.target) return 0
  return Math.min(100, Math.round((props.current / props.target) * 100))
})

const progressColor = computed(() => {
  if (percentage.value >= 100) return '#67c23a'
  if (percentage.value >= 50) return '#409eff'
  return '#e6a23c'
})

const urgencyClass = computed(() => {
  if (!props.expireTime) return ''
  const diff = new Date(props.expireTime).getTime() - Date.now()
  if (diff <= 3600000) return 'urgent'
  if (diff <= 7200000) return 'warning'
  return ''
})

function updateCountdown() {
  if (props.status !== 0 || !props.expireTime) {
    countdownText.value = ''
    return
  }
  const diff = new Date(props.expireTime).getTime() - Date.now()
  if (diff <= 0) {
    countdownText.value = '已过期'
    return
  }
  const hours = Math.floor(diff / 3600000)
  const minutes = Math.floor((diff % 3600000) / 60000)
  const seconds = Math.floor((diff % 60000) / 1000)
  if (hours > 0) {
    countdownText.value = `${hours}时${String(minutes).padStart(2, '0')}分${String(seconds).padStart(2, '0')}秒`
  } else {
    countdownText.value = `${String(minutes).padStart(2, '0')}分${String(seconds).padStart(2, '0')}秒`
  }
}

function startTimer() {
  stopTimer()
  updateCountdown()
  timer = setInterval(updateCountdown, 1000)
}

function stopTimer() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

watch(() => [props.expireTime, props.status], startTimer)
onMounted(startTimer)
onUnmounted(stopTimer)
</script>

<style scoped>
.group-progress {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}
.progress-bar-wrap {
  flex: 1;
  min-width: 120px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.progress-bar-wrap :deep(.el-progress) {
  flex: 1;
}
.progress-text {
  font-size: 13px;
  color: #606266;
  white-space: nowrap;
}
.countdown {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
}
.countdown.warning {
  color: #e6a23c;
}
.countdown.urgent {
  color: #f56c6c;
  font-weight: 600;
}
.status-tag {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  font-weight: 500;
}
.status-tag.success {
  color: #67c23a;
}
.status-tag.failed {
  color: #f56c6c;
}
</style>
