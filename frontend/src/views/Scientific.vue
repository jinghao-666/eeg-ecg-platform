<template>
  <div class="scientific-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <div class="page-header">
          <h1>工作记忆与心率变异性研究</h1>
          <p class="subtitle">探索工作记忆与心率变异性(HRV)之间的关系及相关干预研究</p>
        </div>
      </el-col>
    </el-row>

    <!-- 搜索筛选部分 -->
    <el-row :gutter="20" class="section">
      <el-col :span="24">
        <el-card class="filter-card">
          <template #header>
            <div class="card-header">
              <h2>搜索与筛选</h2>
              <el-button @click="resetFilters" type="primary" plain size="small" class="reset-button">
                <el-icon><RefreshRight /></el-icon> 重置筛选
              </el-button>
            </div>
          </template>
          <div class="filter-content">
            <el-row :gutter="20">
              <!-- 关键词搜索 -->
              <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
                <el-input
                  v-model="searchKeyword"
                  placeholder="搜索论文标题或标签"
                  :prefix-icon="Search"
                  clearable
                  @clear="handleClear"
                />
              </el-col>
              
              <!-- 年份范围筛选 -->
              <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
                <el-select
                  v-model="yearRange"
                  placeholder="发表年份"
                  style="width: 100%"
                  clearable
                >
                  <el-option
                    v-for="option in yearOptions"
                    :key="option.value"
                    :label="option.label"
                    :value="option.value"
                  />
                </el-select>
              </el-col>

              <!-- 期刊分区筛选 -->
              <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
                <el-select
                  v-model="selectedQuartile"
                  placeholder="期刊分区"
                  style="width: 100%"
                  clearable
                  multiple
                  collapse-tags
                >
                  <el-option
                    v-for="option in quartileOptions"
                    :key="option.value"
                    :label="option.label"
                    :value="option.value"
                  />
                </el-select>
              </el-col>
            </el-row>

            <el-divider>常见研究主题</el-divider>
            
            <!-- 标签筛选 -->
            <div class="tag-filters">
              <el-tag
                v-for="tag in commonTags"
                :key="tag"
                :type="selectedTags.includes(tag) ? 'primary' : 'info'"
                effect="plain"
                class="filter-tag"
                @click="toggleTag(tag)"
              >
                {{ tag }}
              </el-tag>
            </div>
            
            <!-- 搜索结果统计 -->
            <div class="search-results-info">
              <el-alert
                v-if="filteredPapers.length > 0"
                :title="`找到 ${filteredPapers.length} 篇相关研究论文`"
                type="success"
                :closable="false"
                show-icon
              />
              <el-alert
                v-else
                title="没有找到符合条件的研究论文，请尝试调整筛选条件"
                type="info"
                :closable="false"
                show-icon
              />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 论文展示部分 -->
    <el-row :gutter="20" class="section">
      <el-col :span="24">
        <h2 class="section-title">精选研究论文</h2>
        <p class="section-desc">工作记忆与心率变异性研究领域的关键文献</p>
      </el-col>

      <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="8" v-for="(paper, index) in filteredPapers" :key="index" class="paper-col">
        <el-card class="paper-card" :body-style="{ padding: '0px' }">
          <div class="paper-header" :style="{ background: paper.color }">
            <div class="impact-factor" v-if="paper.impactFactor">
              IF: {{ paper.impactFactor }}
            </div>
          </div>
          <div class="paper-content">
            <h3 class="paper-title">{{ paper.title }}</h3>
            <div class="paper-meta">
              <span class="journal">{{ paper.journal }}</span>
              <span class="year">{{ paper.year }}</span>
              <el-tag v-if="paper.quartile" size="small" :type="getQuartileType(paper.quartile)" class="quartile-tag">
                {{ paper.quartile }}
              </el-tag>
            </div>
            <div class="paper-tags">
              <el-tag v-for="(tag, i) in paper.tags" :key="i" size="small" class="paper-tag" :type="getTagType(i)">
                {{ tag }}
              </el-tag>
            </div>
            <div class="paper-footer">
              <el-button type="primary" @click="openPaper(paper.link)" size="small" class="paper-button">
                阅读论文
                <el-icon class="el-icon--right"><ArrowRight /></el-icon>
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 页脚 -->
    <div class="scientific-footer">
      <p>本页面展示的研究文献均来自PubMed数据库，为同行评审的学术期刊论文。如需了解更多信息，请点击相应论文链接查看原文。</p>
      <div class="update-info">
        <p>最后更新日期: {{ new Date().toISOString().split('T')[0] }}</p>
        <p>数据来源: PubMed</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { DataLine, Connection, Monitor, ArrowRight, Search, RefreshRight } from '@element-plus/icons-vue'

// 论文数据
const papers = ref([
  {
    title: "Parasympathetic and sympathetic nervous systems interactively predict change in cognitive functioning in midlife adults",
    link: "https://pubmed.ncbi.nlm.nih.gov/32598489/",
    year: "2020",
    journal: "Psychophysiology",
    quartile: "二区",
    impactFactor: "2.9",
    color: "linear-gradient(135deg, #4a7bdc, #2e5baa)",
    tags: ["副交感神经系统", "交感神经系统", "认知功能", "中年成人"]
  },
  {
    title: "Heart rate variability is a trait marker of major depressive disorder: evidence from the sertraline vs. electric current therapy to treat depression clinical study",
    link: "https://pubmed.ncbi.nlm.nih.gov/23759172/",
    year: "2013",
    journal: "Int J Neuropsychopharmacol",
    quartile: "二区",
    impactFactor: "4.5",
    color: "linear-gradient(135deg, #4a7bdc, #2e5baa)",
    tags: ["心率变异性", "抑郁障碍", "特质标记", "临床研究"]
  },
  {
    title: "Vagal influence on working memory and attention",
    link: "https://pubmed.ncbi.nlm.nih.gov/12798986/",
    year: "2003",
    journal: "Int J Psychophysiol",
    quartile: "三区",
    impactFactor: "2.5",
    color: "linear-gradient(135deg, #42b983, #2f9768)",
    tags: ["迷走神经", "工作记忆", "注意力", "心理生理学"]
  },
  {
    title: "Contrasts between the cardiovascular concomitants of tests of planning and attention",
    link: "https://pubmed.ncbi.nlm.nih.gov/10442029/",
    year: "1999",
    journal: "Psychophysiology",
    quartile: "二区",
    impactFactor: "2.9",
    color: "linear-gradient(135deg, #4a7bdc, #2e5baa)",
    tags: ["心血管反应", "计划测试", "注意力测试", "认知功能"]
  },
  {
    title: "Heart rate variability and its relation to prefrontal cognitive function: the effects of training and detraining",
    link: "https://pubmed.ncbi.nlm.nih.gov/15338220/",
    year: "2004",
    journal: "Eur J Appl Physiol",
    quartile: "三区",
    impactFactor: "2.8",
    color: "linear-gradient(135deg, #42b983, #2f9768)",
    tags: ["心率变异性", "前额叶认知功能", "训练效应", "去训练效应"]
  },
  {
    title: "Effects of a Randomised Trial of 5-Week Heart Rate Variability Biofeedback Intervention on Cognitive Function: Possible Benefits for Inhibitory Control",
    link: "https://pubmed.ncbi.nlm.nih.gov/36030457/",
    year: "2023",
    journal: "Appl Psychophysiol Biofeedback",
    quartile: "三区",
    impactFactor: "2.2",
    color: "linear-gradient(135deg, #42b983, #2f9768)",
    tags: ["心率变异性", "生物反馈", "认知功能", "抑制控制"]
  },
  {
    title: "Anodal tDCS augments and preserves working memory beyond time-on-task deficits",
    link: "https://pubmed.ncbi.nlm.nih.gov/34580390/",
    year: "2021",
    journal: "Sci Rep",
    quartile: "二区",
    impactFactor: "3.8",
    color: "linear-gradient(135deg, #4a7bdc, #2e5baa)",
    tags: ["经颅直流电刺激", "工作记忆", "增强", "时间效应"]
  },
  {
    title: "Combined effect of prefrontal transcranial direct current stimulation and a working memory task on heart rate variability",
    link: "https://pubmed.ncbi.nlm.nih.gov/28771509/",
    year: "2017",
    journal: "PLoS One",
    quartile: "三区",
    impactFactor: "2.9",
    color: "linear-gradient(135deg, #42b983, #2f9768)",
    tags: ["前额叶tDCS", "工作记忆", "心率变异性", "复合效应"]
  },
  {
    title: "Heart rate variability indices as bio-markers of top-down self-regulatory mechanisms: A meta-analytic review",
    link: "https://pubmed.ncbi.nlm.nih.gov/28057463/",
    year: "2017",
    journal: "Neurosci Biobehav Rev",
    quartile: "一区",
    impactFactor: "7.5",
    color: "linear-gradient(135deg, #f56c6c, #c43e3e)",
    tags: ["心率变异性指标", "生物标记", "自我调节", "元分析"]
  },
  {
    title: "High vagally mediated resting-state heart rate variability is associated with superior working memory function",
    link: "https://pubmed.ncbi.nlm.nih.gov/36891458/",
    year: "2023",
    journal: "Front Neurosci",
    quartile: "三区",
    impactFactor: "3.2",
    color: "linear-gradient(135deg, #42b983, #2f9768)",
    tags: ["迷走神经调节", "静息态HRV", "工作记忆", "认知功能"]
  }
])

// 搜索筛选相关变量
const searchKeyword = ref('')
const yearRange = ref('')
const selectedQuartile = ref([])
const selectedTags = ref([])

// 年份范围选项
const yearOptions = [
  { value: '2020-2024', label: '2020-2024年' },
  { value: '2015-2019', label: '2015-2019年' },
  { value: '2010-2014', label: '2010-2014年' },
  { value: '2005-2009', label: '2005-2009年' },
  { value: '1999-2004', label: '1999-2004年' }
]

// 期刊分区选项
const quartileOptions = [
  { value: '一区', label: '一区期刊' },
  { value: '二区', label: '二区期刊' },
  { value: '三区', label: '三区期刊' },
  { value: '四区', label: '四区期刊' }
]

// 获取所有常见标签
const allTags = computed(() => {
  const tagMap = {}
  papers.value.forEach(paper => {
    paper.tags.forEach(tag => {
      if (tagMap[tag]) {
        tagMap[tag]++
      } else {
        tagMap[tag] = 1
      }
    })
  })
  
  // 返回出现频率前12的标签
  return Object.entries(tagMap)
    .sort((a, b) => b[1] - a[1])
    .slice(0, 12)
    .map(entry => entry[0])
})

// 常见标签列表
const commonTags = computed(() => allTags.value)

// 过滤后的论文列表
const filteredPapers = computed(() => {
  return papers.value.filter(paper => {
    // 关键词筛选
    if (searchKeyword.value && !paper.title.toLowerCase().includes(searchKeyword.value.toLowerCase()) && 
        !paper.tags.some(tag => tag.toLowerCase().includes(searchKeyword.value.toLowerCase()))) {
      return false
    }
    
    // 年份范围筛选
    if (yearRange.value) {
      const [startYear, endYear] = yearRange.value.split('-').map(Number)
      const paperYear = parseInt(paper.year)
      if (paperYear < startYear || paperYear > endYear) {
        return false
      }
    }
    
    // 期刊分区筛选
    if (selectedQuartile.value.length > 0 && !selectedQuartile.value.includes(paper.quartile)) {
      return false
    }
    
    // 标签筛选
    if (selectedTags.value.length > 0 && !selectedTags.value.some(tag => paper.tags.includes(tag))) {
      return false
    }
    
    return true
  })
})

// 切换标签选择状态
const toggleTag = (tag) => {
  const index = selectedTags.value.indexOf(tag)
  if (index === -1) {
    selectedTags.value.push(tag)
  } else {
    selectedTags.value.splice(index, 1)
  }
}

// 重置所有筛选条件
const resetFilters = () => {
  searchKeyword.value = ''
  yearRange.value = ''
  selectedQuartile.value = []
  selectedTags.value = []
}

// 清除搜索关键词
const handleClear = () => {
  searchKeyword.value = ''
}

// 获取标签类型，循环使用几种不同类型
const getTagType = (index) => {
  const types = ['primary', 'success', 'info', 'warning', 'danger'];
  return types[index % types.length];
}

// 获取分区标签类型
const getQuartileType = (quartile) => {
  const types = {
    '一区': 'danger',
    '二区': 'warning',
    '三区': 'info',
    '四区': 'info'
  };
  return types[quartile] || 'info';
}

// 打开论文链接
const openPaper = (link) => {
  window.open(link, '_blank');
}
</script>

<style scoped>
.scientific-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  color: #333;
  background-color: #f9fafb;
}

.page-header {
  text-align: center;
  margin-bottom: 3rem;
  padding: 3rem 0;
  background: linear-gradient(135deg, #4F46E5, #7C3AED);
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(124, 58, 237, 0.3);
  color: #fff;
}

.page-header h1 {
  font-size: 2.8rem;
  font-weight: 700;
  margin-bottom: 1rem;
  letter-spacing: -0.5px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.subtitle {
  font-size: 1.3rem;
  font-weight: 400;
  max-width: 700px;
  margin: 0 auto;
  opacity: 0.9;
}

.section {
  margin-bottom: 4rem;
  animation: fadeIn 0.6s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.section-title {
  font-size: 2rem;
  color: #1a202c;
  margin-bottom: 1.5rem;
  padding-bottom: 0.8rem;
  border-bottom: 3px solid #7C3AED;
  display: inline-block;
}

.section-desc {
  color: #4a5568;
  margin-bottom: 2.5rem;
  font-size: 1.1rem;
}

.overview-card, .filter-card {
  margin-bottom: 2rem;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.overview-card:hover, .filter-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(to right, #f8fafc, #f1f5f9);
  border-bottom: 1px solid #e2e8f0;
  padding: 1rem 1.5rem;
}

.card-header h2 {
  margin: 0;
  font-size: 1.6rem;
  color: #1e293b;
  font-weight: 600;
}

.overview-content {
  line-height: 1.8;
  padding: 1.5rem;
  font-size: 1.05rem;
}

.filter-content {
  padding: 1.5rem;
}

.filter-card .el-divider {
  margin: 1.5rem 0;
}

.tag-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 1.5rem;
}

.filter-tag {
  cursor: pointer;
  transition: all 0.2s ease;
  margin-right: 0;
}

.filter-tag:hover {
  transform: translateY(-2px);
}

.search-results-info {
  margin-top: 1.5rem;
}

.reset-button {
  display: flex;
  align-items: center;
  gap: 5px;
}

.stats-container {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
  margin-top: 2.5rem;
  padding: 1.5rem;
  background-color: #f1f5f9;
  border-radius: 12px;
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.05);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 1.5rem;
  transition: transform 0.3s ease;
}

.stat-item:hover {
  transform: scale(1.05);
}

.stat-number {
  font-size: 2.5rem;
  font-weight: 700;
  color: #4F46E5;
  margin: 0.8rem 0;
}

.stat-label {
  color: #4b5563;
  text-align: center;
  font-weight: 500;
}

.stat-source {
  font-size: 0.8rem;
  color: #64748b;
  text-align: center;
  margin-top: 0.3rem;
}

.paper-col {
  margin-bottom: 2.5rem;
  display: flex;
}

.paper-card {
  height: 100%;
  width: 100%;
  display: flex;
  flex-direction: column;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  background-color: #fff;
}

.paper-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.15);
}

.paper-header {
  height: 8px;
  width: 100%;
  position: relative;
}

.impact-factor {
  position: absolute;
  top: 8px;
  right: 10px;
  background-color: #fff;
  color: #1e293b;
  padding: 2px 10px;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 700;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.paper-content {
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  flex-grow: 1;
}

.paper-title {
  font-size: 1.2rem;
  margin: 0.5rem 0 1rem;
  line-height: 1.4;
  color: #1e293b;
  font-weight: 600;
  min-height: 65px;
}

.paper-meta {
  display: flex;
  align-items: center;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.journal {
  font-weight: 600;
  color: #4a5568;
  margin-right: 1rem;
}

.year {
  font-weight: 500;
  color: #64748b;
  background-color: #f1f5f9;
  padding: 0.2rem 0.8rem;
  border-radius: 20px;
  font-size: 0.9rem;
  margin-right: 0.8rem;
}

.quartile-tag {
  font-weight: 600;
}

.paper-tags {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 1rem;
}

.paper-tag {
  margin-right: 0.5rem;
  margin-bottom: 0.5rem;
  font-weight: 500;
}

.paper-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: auto;
}

.paper-button {
  font-weight: 500;
}

.scientific-footer {
  margin-top: 4rem;
  padding-top: 2rem;
  border-top: 1px solid #e2e8f0;
  text-align: center;
  font-size: 0.9rem;
  color: #64748b;
}

.scientific-footer .update-info {
  margin-top: 1rem;
  font-size: 0.8rem;
}

@media (max-width: 768px) {
  .scientific-container {
    padding: 1rem;
  }
  
  .page-header {
    padding: 2rem 1rem;
  }
  
  .page-header h1 {
    font-size: 2rem;
  }
  
  .subtitle {
    font-size: 1.1rem;
  }
  
  .paper-title {
    min-height: auto;
  }

  .filter-content .el-row {
    row-gap: 15px;
  }
}
</style>