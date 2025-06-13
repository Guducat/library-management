<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>借阅统计 - 图书管理系统</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</head>
<body class="bg-gray-50">
    <!-- 头部导航 -->
    <jsp:include page="../components/header.jsp" />
    
    <!-- 标签栏 -->
    <jsp:include page="../components/tabbar.jsp" />
    
    <!-- 主要内容区域 -->
    <main class="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        <!-- 页面标题 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="flex justify-between items-center">
                <h1 class="text-3xl font-bold text-gray-900">
                    <i class="fas fa-chart-bar text-purple-500 mr-3"></i>
                    借阅统计
                </h1>
                <div class="flex space-x-2">
                    <a href="${pageContext.request.contextPath}/admin/borrows" 
                       class="px-4 py-2 bg-gray-600 text-white rounded-md hover:bg-gray-700">
                        <i class="fas fa-arrow-left mr-2"></i>返回借阅管理
                    </a>
                    <button onclick="refreshPage()" class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
                        <i class="fas fa-sync-alt mr-2"></i>刷新
                    </button>
                </div>
            </div>
        </div>
        
        <!-- 统计概览 -->
        <div class="px-4 mb-6">
            <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div class="bg-white overflow-hidden shadow rounded-lg">
                    <div class="p-5">
                        <div class="flex items-center">
                            <div class="flex-shrink-0">
                                <i class="fas fa-book-reader text-blue-400 text-2xl"></i>
                            </div>
                            <div class="ml-5 w-0 flex-1">
                                <dl>
                                    <dt class="text-sm font-medium text-gray-500 truncate">
                                        当前借阅总数
                                    </dt>
                                    <dd class="text-lg font-medium text-gray-900">
                                        ${currentBorrowCount}
                                    </dd>
                                </dl>
                            </div>
                        </div>
                    </div>
                </div>
                
                <div class="bg-white overflow-hidden shadow rounded-lg">
                    <div class="p-5">
                        <div class="flex items-center">
                            <div class="flex-shrink-0">
                                <i class="fas fa-history text-green-400 text-2xl"></i>
                            </div>
                            <div class="ml-5 w-0 flex-1">
                                <dl>
                                    <dt class="text-sm font-medium text-gray-500 truncate">
                                        历史借阅总数
                                    </dt>
                                    <dd class="text-lg font-medium text-gray-900">
                                        ${historyBorrowCount}
                                    </dd>
                                </dl>
                            </div>
                        </div>
                    </div>
                </div>
                
                <div class="bg-white overflow-hidden shadow rounded-lg">
                    <div class="p-5">
                        <div class="flex items-center">
                            <div class="flex-shrink-0">
                                <i class="fas fa-clock text-yellow-400 text-2xl"></i>
                            </div>
                            <div class="ml-5 w-0 flex-1">
                                <dl>
                                    <dt class="text-sm font-medium text-gray-500 truncate">
                                        预约中图书
                                    </dt>
                                    <dd class="text-lg font-medium text-gray-900">
                                        ${reservationCount}
                                    </dd>
                                </dl>
                            </div>
                        </div>
                    </div>
                </div>
                
                <div class="bg-white overflow-hidden shadow rounded-lg">
                    <div class="p-5">
                        <div class="flex items-center">
                            <div class="flex-shrink-0">
                                <i class="fas fa-exclamation-triangle text-red-400 text-2xl"></i>
                            </div>
                            <div class="ml-5 w-0 flex-1">
                                <dl>
                                    <dt class="text-sm font-medium text-gray-500 truncate">
                                        逾期记录
                                    </dt>
                                    <dd class="text-lg font-medium text-gray-900">
                                        ${overdueCount}
                                    </dd>
                                </dl>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 图表区域 -->
        <div class="px-4 mb-6">
            <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
                <!-- 借阅趋势图 -->
                <div class="bg-white shadow rounded-lg">
                    <div class="px-6 py-4 border-b border-gray-200">
                        <h3 class="text-lg font-medium text-gray-900">
                            <i class="fas fa-chart-line mr-2"></i>
                            借阅趋势（最近30天）
                        </h3>
                    </div>
                    <div class="px-6 py-4">
                        <div class="text-center py-8 text-gray-500">
                            <i class="fas fa-chart-line text-4xl mb-4"></i>
                            <p>借阅趋势图表功能正在开发中</p>
                            <p class="text-sm">将显示最近30天的借阅数量变化</p>
                        </div>
                    </div>
                </div>
                
                <!-- 热门图书排行 -->
                <div class="bg-white shadow rounded-lg">
                    <div class="px-6 py-4 border-b border-gray-200">
                        <h3 class="text-lg font-medium text-gray-900">
                            <i class="fas fa-fire mr-2"></i>
                            热门图书排行（本月）
                        </h3>
                    </div>
                    <div class="px-6 py-4">
                        <div class="text-center py-8 text-gray-500">
                            <i class="fas fa-fire text-4xl mb-4"></i>
                            <p>热门图书排行功能正在开发中</p>
                            <p class="text-sm">将显示本月借阅次数最多的图书</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 分类统计 -->
        <div class="px-4 mb-6">
            <div class="bg-white shadow rounded-lg">
                <div class="px-6 py-4 border-b border-gray-200">
                    <h3 class="text-lg font-medium text-gray-900">
                        <i class="fas fa-tags mr-2"></i>
                        图书分类借阅统计
                    </h3>
                </div>
                <div class="px-6 py-4">
                    <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                        <div class="text-center p-4 border border-gray-200 rounded-lg">
                            <div class="text-2xl font-bold text-blue-600">0</div>
                            <div class="text-sm text-gray-600">计算机科学</div>
                        </div>
                        <div class="text-center p-4 border border-gray-200 rounded-lg">
                            <div class="text-2xl font-bold text-green-600">0</div>
                            <div class="text-sm text-gray-600">文学</div>
                        </div>
                        <div class="text-center p-4 border border-gray-200 rounded-lg">
                            <div class="text-2xl font-bold text-purple-600">0</div>
                            <div class="text-sm text-gray-600">历史</div>
                        </div>
                        <div class="text-center p-4 border border-gray-200 rounded-lg">
                            <div class="text-2xl font-bold text-yellow-600">0</div>
                            <div class="text-sm text-gray-600">哲学</div>
                        </div>
                        <div class="text-center p-4 border border-gray-200 rounded-lg">
                            <div class="text-2xl font-bold text-red-600">0</div>
                            <div class="text-sm text-gray-600">经济学</div>
                        </div>
                        <div class="text-center p-4 border border-gray-200 rounded-lg">
                            <div class="text-2xl font-bold text-indigo-600">0</div>
                            <div class="text-sm text-gray-600">其他</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 用户活跃度统计 -->
        <div class="px-4 mb-6">
            <div class="bg-white shadow rounded-lg">
                <div class="px-6 py-4 border-b border-gray-200">
                    <h3 class="text-lg font-medium text-gray-900">
                        <i class="fas fa-users mr-2"></i>
                        用户活跃度统计
                    </h3>
                </div>
                <div class="px-6 py-4">
                    <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
                        <div class="text-center p-4 border border-gray-200 rounded-lg">
                            <div class="text-2xl font-bold text-green-600">0</div>
                            <div class="text-sm text-gray-600">活跃用户</div>
                            <div class="text-xs text-gray-500">本月有借阅</div>
                        </div>
                        <div class="text-center p-4 border border-gray-200 rounded-lg">
                            <div class="text-2xl font-bold text-blue-600">0</div>
                            <div class="text-sm text-gray-600">新注册用户</div>
                            <div class="text-xs text-gray-500">本月新增</div>
                        </div>
                        <div class="text-center p-4 border border-gray-200 rounded-lg">
                            <div class="text-2xl font-bold text-yellow-600">0</div>
                            <div class="text-sm text-gray-600">平均借阅量</div>
                            <div class="text-xs text-gray-500">每用户/月</div>
                        </div>
                        <div class="text-center p-4 border border-gray-200 rounded-lg">
                            <div class="text-2xl font-bold text-purple-600">0</div>
                            <div class="text-sm text-gray-600">总注册用户</div>
                            <div class="text-xs text-gray-500">累计</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 快速操作 -->
        <div class="px-4 mb-6">
            <div class="bg-white shadow rounded-lg">
                <div class="px-6 py-4 border-b border-gray-200">
                    <h3 class="text-lg font-medium text-gray-900">
                        <i class="fas fa-bolt mr-2"></i>
                        快速操作
                    </h3>
                </div>
                <div class="px-6 py-4">
                    <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                        <a href="${pageContext.request.contextPath}/admin/borrows" 
                           class="block p-4 border border-gray-200 rounded-lg hover:bg-gray-50">
                            <div class="flex items-center">
                                <i class="fas fa-list text-blue-500 mr-3"></i>
                                <div>
                                    <h3 class="font-medium text-gray-900">借阅记录管理</h3>
                                    <p class="text-sm text-gray-500">查看和管理所有借阅记录</p>
                                </div>
                            </div>
                        </a>
                        
                        <a href="${pageContext.request.contextPath}/admin/borrows/overdue" 
                           class="block p-4 border border-gray-200 rounded-lg hover:bg-gray-50">
                            <div class="flex items-center">
                                <i class="fas fa-exclamation-triangle text-red-500 mr-3"></i>
                                <div>
                                    <h3 class="font-medium text-gray-900">逾期记录管理</h3>
                                    <p class="text-sm text-gray-500">处理逾期未还的图书</p>
                                </div>
                            </div>
                        </a>
                        
                        <a href="${pageContext.request.contextPath}/admin/books" 
                           class="block p-4 border border-gray-200 rounded-lg hover:bg-gray-50">
                            <div class="flex items-center">
                                <i class="fas fa-book text-green-500 mr-3"></i>
                                <div>
                                    <h3 class="font-medium text-gray-900">图书管理</h3>
                                    <p class="text-sm text-gray-500">管理图书信息和状态</p>
                                </div>
                            </div>
                        </a>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 开发说明 -->
        <div class="px-4 mb-6">
            <div class="bg-blue-50 border border-blue-200 rounded-lg p-4">
                <div class="flex">
                    <div class="flex-shrink-0">
                        <i class="fas fa-info-circle text-blue-400"></i>
                    </div>
                    <div class="ml-3">
                        <h3 class="text-sm font-medium text-blue-800">开发说明</h3>
                        <div class="mt-2 text-sm text-blue-700">
                            <p>借阅统计功能正在开发中，当前显示的是静态模板。完整功能将包括：</p>
                            <ul class="list-disc list-inside mt-2 space-y-1">
                                <li>实时借阅数据统计</li>
                                <li>借阅趋势图表展示</li>
                                <li>热门图书排行榜</li>
                                <li>用户活跃度分析</li>
                                <li>图书分类借阅统计</li>
                                <li>数据导出功能</li>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </main>

    <script>
        // 刷新页面
        function refreshPage() {
            window.location.reload();
        }
    </script>
</body>
</html>
