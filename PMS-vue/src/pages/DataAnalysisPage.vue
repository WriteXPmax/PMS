<template>
  <div class="analysis-page">
    <div class="chart-card">
      <div ref="chart1Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart2Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart3Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart4Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart5Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart6Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart7Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart8Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart9Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart10Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart11Ref" class="chart"></div>
    </div>
    <div class="chart-card">
      <div ref="chart12Ref" class="chart"></div>
    </div>
  </div>
  <van-empty v-if="errorText" :description="errorText" />
</template>

<script setup lang="ts">
  import { ref, onMounted, onUnmounted } from 'vue';
  import * as echarts from 'echarts';
  import myAxios from '../plugings/myAxios';

  const chart1Ref = ref<HTMLDivElement>();
  const chart2Ref = ref<HTMLDivElement>();
  const chart3Ref = ref<HTMLDivElement>();
  const chart4Ref = ref<HTMLDivElement>();
  const chart5Ref = ref<HTMLDivElement>();
  const chart6Ref = ref<HTMLDivElement>();
  const chart7Ref = ref<HTMLDivElement>();
  const chart8Ref = ref<HTMLDivElement>();
  const chart9Ref = ref<HTMLDivElement>();
  const chart10Ref = ref<HTMLDivElement>();
  const chart11Ref = ref<HTMLDivElement>();
  const chart12Ref = ref<HTMLDivElement>();
  const errorText = ref('');

  const messageCount = ref([]);
  const preMessageCount = ref([]);
  const activeTeams = ref([]);
  const activeUsers = ref([]);
  const highValueTags = ref([]);

  let chart1: echarts.ECharts;
  let chart2: echarts.ECharts;
  let chart3: echarts.ECharts;
  let chart4: echarts.ECharts;
  let chart5: echarts.ECharts;
  let chart6: echarts.ECharts;
  let chart7: echarts.ECharts;
  let chart8: echarts.ECharts;
  let chart9: echarts.ECharts;
  let chart10: echarts.ECharts;
  let chart11: echarts.ECharts;
  let chart12: echarts.ECharts;

  // 挂载时初始化图表
  onMounted(async () =>{
    getmessageCount();
    getPreMessageCount();
    getActiveTeams();
    getActiveUsers();
    getHighValueTags();

    // 初始化图表
    if (chart1Ref.value) {
      chart1 = echarts.init(chart1Ref.value);
      drawChart1();
    }
    if (chart2Ref.value) {
      chart2 = echarts.init(chart2Ref.value);
      drawChart2();
    }
    if (chart3Ref.value) {
      chart3 = echarts.init(chart3Ref.value);
    }
    if (chart4Ref.value) {
      chart4 = echarts.init(chart4Ref.value);
    }
    if (chart5Ref.value) {
      chart5 = echarts.init(chart5Ref.value);
    }
    if (chart6Ref.value) {
      chart6 = echarts.init(chart6Ref.value);
      drawChart6();
    }
    if (chart7Ref.value) {
      chart7 = echarts.init(chart7Ref.value);
    }
    if (chart8Ref.value) {
      chart8 = echarts.init(chart8Ref.value);
    }
    if (chart9Ref.value) {
      chart9 = echarts.init(chart9Ref.value);
    }
    if (chart10Ref.value) {
      chart10 = echarts.init(chart10Ref.value);
    }
    if (chart11Ref.value) {
      chart11 = echarts.init(chart11Ref.value);
    }
    if (chart12Ref.value) {
      chart12 = echarts.init(chart12Ref.value);
    }

    // 监听窗口resize
    window.addEventListener('resize', handleResize);
  });

  // 卸载时清理
  onUnmounted(() => {
    window.removeEventListener('resize', handleResize);
    if (chart1) chart1.dispose();
    if (chart2) chart2.dispose();
    if (chart3) chart3.dispose();
    if (chart4) chart4.dispose();
    if (chart5) chart5.dispose();
    if (chart6) chart6.dispose();
    if (chart7) chart7.dispose();
    if (chart8) chart8.dispose();
    if (chart9) chart9.dispose();
    if (chart10) chart10.dispose();
    if (chart11) chart11.dispose();
    if (chart12) chart12.dispose();
  });

  // 处理窗口resize
  const handleResize = () => {
    if (chart1) chart1.resize();
    if (chart2) chart2.resize();
    if (chart3) chart3.resize();
    if (chart4) chart4.resize();
    if (chart5) chart5.resize();
    if (chart6) chart6.resize();
    if (chart7) chart7.resize();
    if (chart8) chart8.resize();
    if (chart9) chart9.resize();
    if (chart10) chart10.resize();
    if (chart11) chart11.resize();
    if (chart12) chart12.resize();
  };

  // 绘制第一张图：平台每天消息统计条形图
  const drawChart1 = () => {
    if (!chart1 || !messageCount.value.length) return;
    const data = messageCount.value;
    const dates = data.map((item: any) => item.date);
    const counts = data.map((item: any) => item.messageCount);
    const option = {
      title: {
        text: '平台每天消息统计'
      },
      tooltip: {
        formatter: '{b}: {c} 条'
      },
      grid: {
        top: '15%',
        bottom: '40%'
      },
      xAxis: {
        type: 'category',
        data: dates,
        name: '日期',
        axisLabel: {
          rotate: 45,
          margin: 20,
          interval: 10
        }
      },
      yAxis: {
        type: 'value',
        name: '消息数量 (条)'
      },
      dataZoom: [
        {
          type: 'inside'
        },
        {
          type: 'slider',
          start: 80,
          end: 100
        }
      ],
      series: [{
        name: '消息数量',
        type: 'bar',
        data: counts
      }]
    };
    chart1.setOption(option);
  };

  // 绘制第二张图：预测消息数量
  const drawChart2 = () => {
    if (!chart2 || !preMessageCount.value.length) return;
    const data = preMessageCount.value;
    const dates = data.map((item: any) => item.date);
    const counts = data.map((item: any) => item.messageCount);
    const option = {
      title: {
        text: '预测未来消息数量'
      },
      tooltip: {
        formatter: '{b}: {c} 条'
      },
      xAxis: {
        type: 'category',
        data: dates,
        name: '日期'
      },
      yAxis: {
        type: 'value',
        name: '消息数量 (条)'
      },
      series: [{
        name: '预测消息数量',
        type: 'bar',
        data: counts
      }]
    };
    chart2.setOption(option);
  };

  // 绘制第三张图：活跃队伍多指标对比柱状图
  const drawChart3 = () => {
    if (!chart3 || !activeTeams.value.length) return;
    const data = activeTeams.value;
    const teamNames = data.map((item: any) => item.teamName);
    const validMessageCounts = data.map((item: any) => item.validMessageCount);
    const activeMemberCounts = data.map((item: any) => item.activeMemberCount);
    const perPersonCounts = data.map((item: any) => item.perPersonMessageCount);
    const option = {
      title: {
        text: '活跃队伍多指标对比'
      },
      tooltip: {
        formatter: '{a}: {c}'
      },
      legend: {},
      grid: {
        bottom: '10%', 
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: teamNames,
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '有效消息数',
          type: 'bar',
          data: validMessageCounts,
          itemStyle: { color: 'red' }
        },
        {
          name: '活跃成员数',
          type: 'bar',
          data: activeMemberCounts,
          itemStyle: { color: 'blue' }
        },
        {
          name: '人均消息数',
          type: 'bar',
          data: perPersonCounts,
          itemStyle: { color: 'green' }
        }
      ]
    };
    chart3.setOption(option);
  };

  // 绘制第四张图：队伍活跃强度散点图
  const drawChart4 = () => {
    if (!chart4 || !activeTeams.value.length) return;
    const data = activeTeams.value;
    const scatterData = data.map((item: any) => ({
      value: [item.memberActiveRate, item.perPersonMessageCount, item.validMessageCount],
      name: item.teamName
    }));
    const option = {
      title: {
        text: '队伍活跃强度散点图'
      },
      tooltip: {
        formatter: (params: any) => `${params.data.name}<br/>活跃率: ${params.data.value[0]}<br/>人均消息: ${params.data.value[1]}<br/>有效消息: ${params.data.value[2]}`
      },
      xAxis: {
        type: 'value',
        name: '成员活跃率'
      },
      yAxis: {
        type: 'value',
        name: '人均消息数'
      },
      series: [{
        name: '队伍',
        type: 'scatter',
        data: scatterData,
        symbolSize: (val: any) => Math.sqrt(val[2]) * 2,
        itemStyle: {
          color: (params: any) => {
            const rate = params.data.value[0];
            return rate > 0.3 ? 'red' : rate > 0.2 ? 'orange' : 'yellow';
          }
        },
        label: {
          show: true,
          position: 'top',
          formatter: (params: any) => params.data.name
        }
      }]
    };
    chart4.setOption(option);
  };

  // 绘制第五张图：队伍活跃人数贡献饼图
  const drawChart5 = () => {
    if (!chart5 || !activeTeams.value.length) return;
    const data = activeTeams.value;
    const totalActive = data.reduce((sum: number, item: any) => sum + item.activeMemberCount, 0);
    const pieData = data.map((item: any) => ({
      name: item.teamName,
      value: item.activeMemberCount
    }));
    const maxIndex = pieData.reduce((maxIdx, item, idx) => item.value > pieData[maxIdx].value ? idx : maxIdx, 0);
    const option = {
      title: {
        text: `活跃贡献\n总活跃成员: ${totalActive}`,
        left: 'center',
        top: 'center'
      },
      tooltip: {
        formatter: '{b}: {c} 人'
      },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: pieData,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        label: {
          show: true,
          position: 'outside', 
          fontSize: 10,
          formatter: '{b}', 
          color: '#333'
        },
        labelLine: {
          show: true, 
          length: 5, 
          length2: 5,
          lineStyle: { width: 1, opacity: 0.8 }
        },
        media: [
          {
            query: { maxWidth: 768 }, 
            option: {
              label: {
                position: 'inside', 
                fontSize: 8,
                color: '#fff',
                formatter: '{b}'
              },
              labelLine: { show: false } 
            }
          }
        ]
      }]
    };
    chart5.setOption(option);
  };

  // 绘制第六张图：用户消息量横向条形图
  const drawChart6 = () => {
    if (!chart6 || !activeUsers.value.length) {
      return;
    }
    const data = activeUsers.value
    const userNames = data.map((item: any) => item.userName);
    const msgCounts = data.map((item: any) => item.msgCount);
    const option = {
      title: {
        text: '用户消息量排名'
      },
      tooltip: {
        formatter: '{b}: {c} 条'
      },
      grid: {
        left: '10%',
        right: '15%',
        bottom: '10%'
      },
      xAxis: {
        type: 'value',
        name: '消息发送量 (条)'
      },
      yAxis: {
        type: 'category',
        data: userNames,
        name: '用户名',
        inverse: true
      },
      series: [{
        name: '消息量',
        type: 'bar',
        orient: 'horizontal',
        data: msgCounts,
        barWidth: '60%'
      }]
    };
    chart6.setOption(option);
  };

  // 绘制第七张图：用户前十高价值标签得分排序条形图
  const drawChart7 = () => {
    if (!chart7 || !highValueTags.value?.userTagDetail?.length) return;
    const data = highValueTags.value.userTagDetail.sort((a: any, b: any) => b.valueScore - a.valueScore).slice(0, 10);
    const tagNames = data.map((item: any) => item.tagName);
    const scores = data.map((item: any) => item.valueScore);
    const grades = data.map((item: any) => {
      if (item.valueGrade === 'High Value') return '高价值';
      if (item.valueGrade === 'Medium Value') return '中价值';
      return '低价值';
    });
    const option = {
      title: {
        text: '用户前十高价值标签得分排序'
      },
      tooltip: {
        formatter: '{b}: {c} 分'
      },
      xAxis: {
        type: 'category',
        data: tagNames,
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: {
        type: 'value',
        name: '价值得分'
      },
      series: [{
        name: '得分',
        type: 'bar',
        data: scores,
        itemStyle: {
          color: (params: any) => {
            const grade = grades[params.dataIndex];
            if (grade === '高价值') return 'red';
            if (grade === '中价值') return 'yellow';
            return 'gray';
          }
        },
        label: {
          show: true,
          position: 'top',
          formatter: (params: any) => params.value.toFixed(2)
        }
      }]
    };
    chart7.setOption(option);
  };

  // 绘制第八张图：用户标签价值等级分布饼图
  const drawChart8 = () => {
    if (!chart8 || !highValueTags.value?.userTagDetail?.length) return;
    const data = highValueTags.value.userTagDetail;
    const gradeCount: any = {};
    data.forEach((item: any) => {
      let grade = item.valueGrade;
      if (grade === 'High Value') grade = '高价值';
      else if (grade === 'Medium Value') grade = '中价值';
      else grade = '低价值';
      gradeCount[grade] = (gradeCount[grade] || 0) + 1;
    });
    const total = data.length;
    const pieData = Object.keys(gradeCount).map(grade => ({
      name: grade,
      value: gradeCount[grade]
    }));
    const option = {
      title: {
        text: '用户端签价值等级分布',
        left: 'center',
        top: 'center'
      },
      tooltip: {
        formatter: (params: any) => `${params.name}：${params.value} 个（${((params.value / total) * 100).toFixed(1)}%）`
      },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: pieData,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        label: {
          show: true, 
          position: 'outside', 
          fontSize: 15, 
          formatter: '{b}', 
          color: '#333'
        },
        labelLine: {
          show: true, 
          length: 5, 
          length2: 5,
          lineStyle: { width: 1, opacity: 0.8 }
        },
        media: [
          {
            query: { maxWidth: 768 }, 
            option: {
              label: {
                position: 'inside', 
                fontSize: 8,
                color: '#fff', 
                formatter: '{b}'
              },
              labelLine: { show: false }
            }
          }
        ]
      }]
    };
    const highIndex = pieData.findIndex(item => item.name === '高价值');
    if (highIndex !== -1) {
      option.series[0].data[highIndex].itemStyle = {
        borderWidth: 10,
        borderColor: 'rgba(255, 255, 255, 0.5)'
      };
    }
    chart8.setOption(option);
  };

  // 绘制第九张图：用户标签特征重要性条形图
  const drawChart9 = () => {
    if (!chart9 || !highValueTags.value?.userFeatureImportance?.length) return;
    const data = highValueTags.value.userFeatureImportance;
    const featureNames = data.map((item: any) => {
      if (item.featureName === 'total_quantity') return '总频次';
      if (item.featureName === 'related_entity_count') return '相关实体数';
      if (item.featureName === 'avg_entity_quantity') return '人均频次';
      if (item.featureName === 'tag_rarity') return '标签稀有度';
      return item.featureName;
    });
    const scores = data.map((item: any) => item.importanceScore);
    const option = {
      title: {
        text: '用户标签特征重要性'
      },
      tooltip: {
        formatter: '{b}: {c}'
      },
      grid: {
        left: '10%',
        right: '15%',
        bottom: '10%'
      },
      xAxis: {
        type: 'value',
        name: '重要性得分'
      },
      yAxis: {
        type: 'category',
        data: featureNames,
        name: '特征名称',
        inverse: true
      },
      series: [{
        name: '重要性',
        type: 'bar',
        orient: 'horizontal',
        data: scores,
        barWidth: '60%',
        itemStyle: {
          color: (params: any) => {
            const name = featureNames[params.dataIndex];
            if (name === '总频次') return 'red';
            return 'gray';
          }
        },
        label: {
          show: true,
          position: 'right',
          formatter: (params: any) => params.value.toFixed(4)
        }
      }]
    };
    chart9.setOption(option);
  };

  // 绘制第十张图：队伍前十价值得分排序条形图
  const drawChart10 = () => {
    if (!chart10 || !highValueTags.value?.teamTagDetail?.length) return;
    const data = highValueTags.value.teamTagDetail.sort((a: any, b: any) => b.valueScore - a.valueScore).slice(0, 10);
    const tagNames = data.map((item: any) => item.tagName);
    const scores = data.map((item: any) => item.valueScore);
    const grades = data.map((item: any) => {
      if (item.valueGrade === 'High Value') return '高价值';
      if (item.valueGrade === 'Medium Value') return '中价值';
      return '低价值';
    });
    const option = {
      title: {
        text: '队伍前十高价值标签得分排序'
      },
      tooltip: {
        formatter: '{b}: {c} 分'
      },
      xAxis: {
        type: 'category',
        data: tagNames,
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: {
        type: 'value',
        name: '价值得分'
      },
      series: [{
        name: '得分',
        type: 'bar',
        data: scores,
        itemStyle: {
          color: (params: any) => {
            const index = params.dataIndex;
            const grade = grades[index];
            if (index < 2) {
              return new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: index === 0 ? '#ff0000' : '#ff3333' },
                { offset: 1, color: index === 0 ? '#ff6666' : '#ff9999' }
              ]);
            }
            if (grade === '高价值') return 'red';
            if (grade === '中价值') return 'yellow';
            return 'gray';
          }
        },
        label: {
          show: true,
          position: 'top',
          formatter: (params: any) => params.value.toFixed(2)
        }
      }]
    };
    chart10.setOption(option);
  };

  // 绘制第十一张图：队伍标签价值等级分布饼图
  const drawChart11 = () => {
    if (!chart11 || !highValueTags.value?.teamTagDetail?.length) return;
    const data = highValueTags.value.teamTagDetail;
    const gradeCount: any = {};
    data.forEach((item: any) => {
      let grade = item.valueGrade;
      if (grade === 'High Value') grade = '高价值';
      else if (grade === 'Medium Value') grade = '中价值';
      else grade = '低价值';
      gradeCount[grade] = (gradeCount[grade] || 0) + 1;
    });
    const total = data.length;
    const pieData = Object.keys(gradeCount).map(grade => ({
      name: grade,
      value: gradeCount[grade]
    }));
    const option = {
      title: {
        text: '队伍标签价值等级分布',
        left: 'center',
        top: 'center'
      },
      tooltip: {
        formatter: (params: any) => `${params.name}：${params.value} 个（${((params.value / total) * 100).toFixed(1)}%）`
      },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: pieData,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        label: {
          show: true, 
          position: 'outside', 
          fontSize: 15, 
          formatter: '{b}', 
          color: '#333'
        },
        labelLine: {
          show: true, 
          length: 5, 
          length2: 5,
          lineStyle: { width: 1, opacity: 0.8 }
        },
        media: [
          {
            query: { maxWidth: 768 }, 
            option: {
              label: {
                position: 'inside', 
                fontSize: 8,
                color: '#fff', 
                formatter: '{b}'
              },
              labelLine: { show: false }
            }
          }
        ]
      }]
    };
    // 高价值 突出
    const highIndex = pieData.findIndex(item => item.name === '高价值');
    if (highIndex !== -1) {
      option.series[0].data[highIndex].itemStyle = {
        borderWidth: 10,
        borderColor: 'rgba(255, 255, 255, 0.5)'
      };
    }
    chart11.setOption(option);
  };

  // 绘制第十二张图：队伍标签特征重要性条形图
  const drawChart12 = () => {
    if (!chart12 || !highValueTags.value?.teamFeatureImportance?.length) return;
    const data = highValueTags.value.teamFeatureImportance;
    const featureNames = data.map((item: any) => {
      if (item.featureName === 'total_quantity') return '总频次';
      if (item.featureName === 'related_entity_count') return '相关实体数';
      if (item.featureName === 'avg_entity_quantity') return '人均频次';
      if (item.featureName === 'tag_rarity') return '标签稀有度';
      return item.featureName;
    });
    const scores = data.map((item: any) => item.importanceScore);
    const option = {
      title: {
        text: '队伍标签特征重要性'
      },
      tooltip: {
        formatter: '{b}: {c}'
      },
      grid: {
        left: '10%',
        right: '15%',
        bottom: '10%'
      },
      xAxis: {
        type: 'value',
        name: '重要性得分'
      },
      yAxis: {
        type: 'category',
        data: featureNames,
        name: '特征名称',
        inverse: true
      },
      series: [{
        name: '重要性',
        type: 'bar',
        orient: 'horizontal',
        data: scores,
        barWidth: '60%',
        itemStyle: {
          color: (params: any) => {
            const name = featureNames[params.dataIndex];
            if (name === '总频次') return 'red';
            if (name === '人均频次') return 'blue';
            return 'gray';
          }
        },
        label: {
          show: true,
          position: 'right',
          formatter: (params: any) => params.value.toFixed(4)
        }
      }]
    };
    chart12.setOption(option);
  };

  // 获取消息统计数据
  const getmessageCount =  async () => {
    const res = await myAxios.get('dataAnalysis/message/count')
    if(res.code === 200){
      messageCount.value = res.data;
      drawChart1(); // 数据加载后绘制图表
    }
  }

  // 获取预测消息数量
  const getPreMessageCount =  async () => {
    const res = await myAxios.get('dataAnalysis/message/pre/count')
    if(res.code === 200){
      preMessageCount.value = res.data;
      drawChart2(); // 数据加载后绘制图表
    }
  }

  // 获取高价值标签数据
  const getHighValueTags =  async () => {
    const res: any = await myAxios.get('dataAnalysis/tags/value')
    if(res.code === 200){
      highValueTags.value = res.data;
      drawChart7();
      drawChart8();
      drawChart9();
      drawChart10();
      drawChart11();
      drawChart12();
    }
  }

  // 获取活跃队伍
  const getActiveTeams =  async () => {
    const res: any = await myAxios.get('dataAnalysis/team/active')
    if(res.code === 200){
      activeTeams.value = res.data;
      drawChart3();
      drawChart4();
      drawChart5();
    }
  }

  // 获取活跃用户
  const getActiveUsers =  async () => {
    const res = await myAxios.get('dataAnalysis/user/active')
    if(res.code === 200){
      activeUsers.value = res.data;
      drawChart6();
    }
  }

</script>

<style>
  .analysis-page {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
    padding: 12px;
  }
  .chart-card {
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.06);
    overflow: hidden;
    padding: 16px 0;
  }
  .chart {
    width: 100%;
    height: 300px;
  }
  @media (max-width: 600px) {
    .analysis-page {
      grid-template-columns: 1fr;
    }
    .chart {
      height: 300px;
    }
  }
</style>
