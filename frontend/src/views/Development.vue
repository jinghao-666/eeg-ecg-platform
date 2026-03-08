<template>
  <div class="development-container">
    <h1>知识学习模块</h1>
    <p>工作记忆相关的知识学习内容</p>

    <el-tabs type="border-card" style="margin-top: 20px;">
      <el-tab-pane label="工作记忆的概念">
        <div class="content-section">
          <h3>工作记忆的基本定义和特点</h3>
          <p>工作记忆（Working Memory）是指在短时间内存储和处理信息的认知系统。它是我们进行复杂认知任务（如语言理解、学习和推理）的核心组成部分。</p>
          <p>工作记忆的特点包括：</p>
          <ul>
            <li><strong>容量有限</strong>：工作记忆的容量是有限的，通常只能同时处理少量信息</li>
            <li><strong>时间短暂</strong>：信息在工作记忆中只能保持很短的时间，通常几秒到几分钟</li>
            <li><strong>多成分结构</strong>：包括中央执行系统、语音环路和视觉空间画板等子系统</li>
            <li><strong>执行控制</strong>：具有控制和协调认知过程的能力</li>
          </ul>
        </div>
      </el-tab-pane>

      <el-tab-pane label="工作记忆的发展规律">
        <div class="content-section">
          <h3>工作记忆随年龄发展的规律</h3>
          <p>工作记忆能力在人的一生中呈现出不同的发展轨迹：</p>
          <ul>
            <li><strong>婴幼儿期（0-3岁）</strong>：工作记忆开始萌芽，但容量非常有限</li>
            <li><strong>学龄前期（3-6岁）</strong>：工作记忆能力快速发展，但个体差异较大</li>
            <li><strong>学龄期（6-12岁）</strong>：工作记忆能力显著提升，是学习能力发展的关键期</li>
            <li><strong>青少年期（12-18岁）</strong>：工作记忆能力接近成人水平</li>
            <li><strong>成年期（18-60岁）</strong>：工作记忆能力相对稳定</li>
            <li><strong>老年期（60岁以上）</strong>：工作记忆能力可能有所下降</li>
          </ul>
          <p>了解工作记忆的发展规律有助于针对不同年龄段制定合适的教育策略。</p>
        </div>
      </el-tab-pane>

      <el-tab-pane label="工作记忆与学习">
        <div class="content-section">
          <h3>工作记忆对学习的影响</h3>
          <p>工作记忆在学习过程中起着至关重要的作用：</p>
          <ul>
            <li><strong>阅读理解</strong>：需要在阅读过程中保持和处理文本信息</li>
            <li><strong>数学计算</strong>：需要在计算过程中保持中间结果</li>
            <li><strong>语言学习</strong>：需要同时处理语音、语义和语法信息</li>
            <li><strong>问题解决</strong>：需要保持问题相关信息并进行操作</li>
          </ul>
          <p>工作记忆容量较大的学生通常在学习上表现更好，而工作记忆存在困难的学生可能在学习上遇到更多挑战。</p>
        </div>
      </el-tab-pane>

      <el-tab-pane label="工作记忆的训练方法">
        <div class="content-section">
          <h3>提升工作记忆的训练方法</h3>
          <p>有多种科学验证的方法可以帮助提升工作记忆能力：</p>
          <ul>
            <li><strong>N-back训练</strong>：通过记忆序列中n个位置前的刺激来训练工作记忆</li>
            <li><strong>双N-back训练</strong>：同时处理听觉和视觉刺激的N-back训练</li>
            <li><strong>记忆任务训练</strong>：如数字广度、空间广度等任务</li>
            <li><strong>认知策略训练</strong>：教授记忆策略如分块、组织、复述等</li>
            <li><strong>游戏化训练</strong>：通过有趣的游戏来提升工作记忆</li>
          </ul>
          <p>研究表明，持续的工作记忆训练可以有效提升相关认知能力，并可能对学习表现产生积极影响。</p>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'

onMounted(() => {
  console.log('知识学习模块已加载')
})
</script>

<style scoped>
.development-container {
  padding: 20px;
}

.content-section {
  padding: 20px 0;
}

.content-section h3 {
  color: #303133;
  margin-bottom: 15px;
}

.content-section p {
  line-height: 1.8;
  color: #606266;
  margin-bottom: 10px;
}

.content-section ul {
  padding-left: 20px;
  margin-bottom: 15px;
}

.content-section li {
  line-height: 1.8;
  color: #606266;
  margin-bottom: 8px;
}

.content-section strong {
  color: #303133;
}
</style>