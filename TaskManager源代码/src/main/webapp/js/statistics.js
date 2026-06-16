// 统计分析页面脚本

document.addEventListener('DOMContentLoaded', function() {
    loadStatistics();
    loadNotificationCount();
    setInterval(loadNotificationCount, 30000);
});

/**
 * 加载所有统计数据
 */
async function loadStatistics() {
    await Promise.all([
        loadOverview(),
        loadPriorityChart(),
        loadTrendChart(),
        loadMemberChart(),
        loadGanttChart()
    ]);
}

/**
 * 加载总览数据
 */
async function loadOverview() {
    try {
        const response = await fetch('../statistics/overview');
        const result = await response.json();

        if (result.success && result.data) {
            const data = result.data;

            // 更新统计卡片
            document.getElementById('totalTasks').textContent = data.total || 0;
            document.getElementById('pendingTasks').textContent = data.pending || 0;
            document.getElementById('inProgressTasks').textContent = data.in_progress || 0;
            document.getElementById('completedTasks').textContent = data.completed || 0;
            document.getElementById('completionRate').textContent = data.completionRate || '0%';

            // 渲染状态饼图
            renderStatusPieChart(data.statusData);
        }
    } catch (error) {
        console.error('加载总览数据失败:', error);
    }
}

/**
 * 渲染任务状态分布饼图
 */
function renderStatusPieChart(data) {
    const chart = echarts.init(document.getElementById('statusPieChart'));

    const option = {
        tooltip: {
            trigger: 'item',
            formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
            orient: 'vertical',
            left: 'left'
        },
        series: [
            {
                name: '任务状态',
                type: 'pie',
                radius: ['40%', '70%'],
                avoidLabelOverlap: false,
                itemStyle: {
                    borderRadius: 10,
                    borderColor: '#fff',
                    borderWidth: 2
                },
                label: {
                    show: true,
                    formatter: '{b}: {c}'
                },
                emphasis: {
                    label: {
                        show: true,
                        fontSize: 16,
                        fontWeight: 'bold'
                    }
                },
                labelLine: {
                    show: true
                },
                data: data,
                color: ['#f39c12', '#9b59b6', '#2ecc71']
            }
        ]
    };

    chart.setOption(option);

    // 响应式调整
    window.addEventListener('resize', function() {
        chart.resize();
    });
}

/**
 * 加载优先级分布数据并渲染图表
 */
async function loadPriorityChart() {
    try {
        const response = await fetch('../statistics/priority');
        const result = await response.json();

        if (result.success && result.data) {
            renderPriorityBarChart(result.data);
        }
    } catch (error) {
        console.error('加载优先级数据失败:', error);
    }
}

/**
 * 渲染优先级分布柱状图
 */
function renderPriorityBarChart(data) {
    const chart = echarts.init(document.getElementById('priorityBarChart'));

    const option = {
        tooltip: {
            trigger: 'axis',
            axisPointer: {
                type: 'shadow'
            }
        },
        xAxis: {
            type: 'category',
            data: data.categories,
            axisLabel: {
                interval: 0,
                rotate: 0
            }
        },
        yAxis: {
            type: 'value'
        },
        series: [
            {
                name: '任务数',
                type: 'bar',
                data: data.values,
                itemStyle: {
                    color: function(params) {
                        const colors = ['#e74c3c', '#f39c12', '#3498db'];
                        return colors[params.dataIndex];
                    },
                    borderRadius: [5, 5, 0, 0]
                },
                label: {
                    show: true,
                    position: 'top'
                }
            }
        ]
    };

    chart.setOption(option);

    window.addEventListener('resize', function() {
        chart.resize();
    });
}

/**
 * 加载任务完成趋势数据并渲染图表
 */
async function loadTrendChart() {
    try {
        const response = await fetch('../statistics/trend');
        const result = await response.json();

        if (result.success && result.data) {
            renderTrendLineChart(result.data);
        }
    } catch (error) {
        console.error('加载趋势数据失败:', error);
    }
}

/**
 * 渲染任务完成趋势折线图
 */
function renderTrendLineChart(data) {
    const chart = echarts.init(document.getElementById('trendLineChart'));

    const option = {
        tooltip: {
            trigger: 'axis'
        },
        legend: {
            data: ['创建任务', '完成任务']
        },
        grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
        },
        xAxis: {
            type: 'category',
            boundaryGap: false,
            data: data.dates
        },
        yAxis: {
            type: 'value'
        },
        series: [
            {
                name: '创建任务',
                type: 'line',
                data: data.created,
                smooth: true,
                itemStyle: {
                    color: '#3498db'
                },
                areaStyle: {
                    color: 'rgba(52, 152, 219, 0.2)'
                }
            },
            {
                name: '完成任务',
                type: 'line',
                data: data.completed,
                smooth: true,
                itemStyle: {
                    color: '#2ecc71'
                },
                areaStyle: {
                    color: 'rgba(46, 204, 113, 0.2)'
                }
            }
        ]
    };

    chart.setOption(option);

    window.addEventListener('resize', function() {
        chart.resize();
    });
}

/**
 * 加载成员工作量数据并渲染图表
 */
async function loadMemberChart() {
    try {
        const response = await fetch('../statistics/members');
        const result = await response.json();

        if (result.success && result.data) {
            renderMemberBarChart(result.data);
        }
    } catch (error) {
        console.error('加载成员数据失败:', error);
    }
}

/**
 * 渲染成员任务分布柱状图
 */
function renderMemberBarChart(data) {
    const chart = echarts.init(document.getElementById('memberBarChart'));

    const option = {
        tooltip: {
            trigger: 'axis',
            axisPointer: {
                type: 'shadow'
            }
        },
        legend: {
            data: ['总任务数', '已完成']
        },
        grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
        },
        xAxis: {
            type: 'category',
            data: data.users,
            axisLabel: {
                interval: 0,
                rotate: 30
            }
        },
        yAxis: {
            type: 'value'
        },
        series: [
            {
                name: '总任务数',
                type: 'bar',
                data: data.total,
                itemStyle: {
                    color: '#3498db'
                }
            },
            {
                name: '已完成',
                type: 'bar',
                data: data.completed,
                itemStyle: {
                    color: '#2ecc71'
                }
            }
        ]
    };

    chart.setOption(option);

    window.addEventListener('resize', function() {
        chart.resize();
    });
}

/**
 * 加载未读通知数
 */
async function loadNotificationCount() {
    try {
        const response = await fetch('../notification/count');
        const result = await response.json();

        if (result.success) {
            const count = result.data || 0;
            const badge = document.getElementById('notificationBadge');
            if (badge) {
                badge.textContent = count;
                badge.style.display = count > 0 ? 'inline-block' : 'none';
            }
        }
    } catch (error) {
        console.error('加载未读通知数失败:', error);
    }
}

/**
 * 加载甘特图数据并渲染图表
 */
async function loadGanttChart() {
    try {
        const response = await fetch('../statistics/gantt');
        const result = await response.json();

        if (result.success && result.data) {
            renderGanttChart(result.data.tasks);
        } else {
            console.error('获取甘特图数据失败:', result.message);
            const ganttContainer = document.getElementById('ganttChart');
            if (ganttContainer) {
                ganttContainer.innerHTML = '<div style="display: flex; justify-content: center; align-items: center; height: 400px; color: #999; font-size: 16px;">暂无甘特图数据</div>';
            }
        }
    } catch (error) {
        console.error('加载甘特图数据失败:', error);
        const ganttContainer = document.getElementById('ganttChart');
        if (ganttContainer) {
            ganttContainer.innerHTML = '<div style="display: flex; flex-direction: column; justify-content: center; align-items: center; height: 400px; color: #f44336; font-size: 16px;">' +
                '<div style="margin-bottom: 10px;">❌ 甘特图加载失败</div>' +
                '<small style="color: #666; font-size: 14px;">错误信息: ' + error.message + '</small>' +
                '</div>';
        }
    }
}

/**
 * 渲染甘特图
 */
function renderGanttChart(tasks) {
    console.log('甘特图原始数据:', tasks); // 调试用

    // 检查任务数据
    if (!tasks || tasks.length === 0) {
        console.log('没有甘特图数据');
        const ganttContainer = document.getElementById('ganttChart');
        if (ganttContainer) {
            ganttContainer.innerHTML = '<div style="display: flex; justify-content: center; align-items: center; height: 400px; color: #999; font-size: 16px;">暂无甘特图数据<br/><small style="display:block; margin-top:10px; font-size:14px;">提示：任务需要设置截止日期才能在甘特图中显示</small></div>';
        }
        return;
    }

    // 转换数据格式为ECharts所需格式
    const ganttTasks = tasks.map(task => {
        // 确保任务有开始和结束日期
        if (!task.start || !task.end) {
            console.log('任务缺少日期:', task); // 调试用
            return null;
        }

        // 获取优先级颜色
        const priorityColors = {
            'high': '#e74c3c',   // 红色
            'medium': '#f39c12', // 橙色
            'low': '#3498db'     // 蓝色
        };

        // 获取状态颜色
        const statusColors = {
            'pending': '#95a5a6',      // 灰色
            'in_progress': '#3498db',  // 蓝色
            'completed': '#2ecc71'     // 绿色
        };

        return {
            id: String(task.id),
            name: task.name || '未命名任务',
            start: task.start,
            end: task.end,
            priority: task.priority || 'medium',
            status: task.status || 'pending',
            priorityColor: priorityColors[task.priority] || '#3498db',
            statusColor: statusColors[task.status] || '#95a5a6'
        };
    }).filter(Boolean); // 过滤掉没有开始或结束日期的任务

    console.log('转换后的甘特图数据:', ganttTasks); // 调试用

    // 获取甘特图容器
    const ganttContainer = document.getElementById('ganttChart');
    if (!ganttContainer) {
        console.error('找不到甘特图容器元素');
        return;
    }

    // 清空容器
    ganttContainer.innerHTML = '';

    // 如果没有有效数据，显示提示信息
    if (ganttTasks.length === 0) {
        ganttContainer.innerHTML = '<div style="display: flex; justify-content: center; align-items: center; height: 400px; color: #999; font-size: 16px;">暂无有效的甘特图数据<br/><small style="display:block; margin-top:10px; font-size:14px;">提示：任务需要设置截止日期才能在甘特图中显示</small></div>';
        return;
    }

    try {
        console.log('开始创建ECharts甘特图实例...'); // 调试用

        // 初始化ECharts实例
        const chart = echarts.init(ganttContainer);

        // 准备甘特图数据
        const categories = ganttTasks.map(task => task.name);
        const baseDates = ganttTasks.map(task => task.start);
        const durations = ganttTasks.map(task => {
            const start = new Date(task.start);
            const end = new Date(task.end);
            return Math.max(1, Math.ceil((end - start) / (1000 * 60 * 60 * 24))); // 持续天数
        });

        // 构建甘特图数据
        const ganttData = ganttTasks.map((task, index) => ({
            name: task.name,
            value: [
                index, // 类别索引
                new Date(task.start).getTime(), // 开始时间
                new Date(task.end).getTime(),   // 结束时间
                durations[index] // 持续时间
            ],
            itemStyle: {
                color: task.priorityColor
            },
            priority: task.priority,
            status: task.status,
            startDate: task.start,
            endDate: task.end
        }));

        // 构建进度数据
        const progressData = ganttTasks.map((task, index) => {
            let progress = 0;
            if (task.status === 'completed') {
                progress = 100;
            } else if (task.status === 'in_progress') {
                progress = 50;
            }
            return {
                name: task.name + ' 进度',
                value: [
                    index,
                    new Date(task.start).getTime(),
                    new Date(task.start).getTime() + (new Date(task.end) - new Date(task.start)) * (progress / 100)
                ],
                itemStyle: {
                    color: task.statusColor
                }
            };
        });

        const option = {
            title: {
                text: '任务甘特图',
                left: 'center',
                textStyle: {
                    fontSize: 16,
                    fontWeight: 'bold'
                }
            },
            tooltip: {
                trigger: 'item',
                formatter: function(params) {
                    const data = params.data;
                    if (data && data.priority) {
                        // 使用自定义日期格式化，避免locale兼容性问题
                        const formatDate = function(dateStr) {
                            const date = new Date(dateStr);
                            const year = date.getFullYear();
                            const month = String(date.getMonth() + 1).padStart(2, '0');
                            const day = String(date.getDate()).padStart(2, '0');
                            return year + '-' + month + '-' + day;
                        };
                        const start = formatDate(data.startDate);
                        const end = formatDate(data.endDate);
                        const statusText = data.status === 'completed' ? '已完成' :
                                         data.status === 'in_progress' ? '进行中' : '未开始';
                        const priorityText = data.priority === 'high' ? '高' :
                                           data.priority === 'medium' ? '中' : '低';
                        return `
                            <div style="padding: 10px;">
                                <h4 style="margin: 0 0 8px 0; color: #333;">${data.name}</h4>
                                <p style="margin: 4px 0; font-size: 13px;"><strong>状态:</strong> ${statusText}</p>
                                <p style="margin: 4px 0; font-size: 13px;"><strong>优先级:</strong> ${priorityText}</p>
                                <p style="margin: 4px 0; font-size: 13px;"><strong>开始:</strong> ${start}</p>
                                <p style="margin: 4px 0; font-size: 13px;"><strong>结束:</strong> ${end}</p>
                            </div>
                        `;
                    }
                    return params.name;
                }
            },
            grid: {
                left: '15%',
                right: '5%',
                top: '10%',
                bottom: '5%'
            },
            xAxis: {
                type: 'time',
                min: new Date(new Date().setDate(new Date().getDate() - 7)).getTime(), // 最近7天
                max: new Date(new Date().setDate(new Date().getDate() + 60)).getTime(), // 未来60天
                axisLabel: {
                    formatter: function(value) {
                        const date = new Date(value);
                        return (date.getMonth() + 1) + '-' + date.getDate();
                    }
                }
            },
            yAxis: {
                type: 'category',
                data: categories,
                axisLabel: {
                    interval: 0,
                    formatter: function(value) {
                        const chars = Array.from(value);
                        return chars.length > 15 ? chars.slice(0, 15).join('') + '...' : value;
                    }
                }
            },
            series: [
                {
                    type: 'custom',
                    name: '甘特图',
                    renderItem: function(params, api) {
                        const categoryIndex = api.value(0);
                        const start = api.coord([api.value(1), categoryIndex]);
                        const end = api.coord([api.value(2), categoryIndex]);
                        const height = api.size([0, 1])[1] * 0.6;

                        const rectShape = echarts.graphic.clipRectByRect({
                            x: start[0],
                            y: start[1] - height / 2,
                            width: end[0] - start[0],
                            height: height
                        }, {
                            x: params.coordSys.x,
                            y: params.coordSys.y,
                            width: params.coordSys.width,
                            height: params.coordSys.height
                        });

                        return rectShape && {
                            type: 'rect',
                            transition: ['shape'],
                            shape: rectShape,
                            style: {
                                fill: api.style().color
                            }
                        };
                    },
                    encode: {
                        x: [1, 2],
                        y: 0
                    },
                    data: ganttData
                }
            ]
        };

        // 设置配置并渲染
        chart.setOption(option);

        console.log('ECharts甘特图创建成功！'); // 调试用

        // 响应式调整
        window.addEventListener('resize', function() {
            chart.resize();
        });

    } catch (error) {
        console.error('ECharts甘特图创建失败，错误详情:', error);
        console.error('错误堆栈:', error.stack); // 调试用

        ganttContainer.innerHTML = `
            <div style="display: flex; flex-direction: column; justify-content: center; align-items: center; height: 400px; color: #f44336; font-size: 16px; text-align: center;">
                <div style="margin-bottom: 15px;">❌ 甘特图加载失败</div>
                <div style="color: #666; font-size: 14px; margin-bottom: 10px;">${error.message}</div>
                <small style="color: #999; font-size: 12px;">请检查控制台错误信息，或联系管理员</small>
            </div>
        `;
    }
}

// 监听窗口大小变化，重新渲染甘特图
window.addEventListener('resize', function() {
    // 重新加载甘特图数据并渲染
    loadGanttChart();
});
