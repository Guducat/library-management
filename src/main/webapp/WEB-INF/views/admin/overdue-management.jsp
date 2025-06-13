<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>逾期记录管理 - 图书管理系统</title>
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
                    <i class="fas fa-exclamation-triangle text-red-500 mr-3"></i>
                    逾期记录管理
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
        
        <!-- 提示信息 -->
        <c:if test="${not empty message}">
            <div class="mx-4 mb-4 bg-yellow-50 border border-yellow-200 text-yellow-700 px-4 py-3 rounded">
                <div class="flex">
                    <div class="flex-shrink-0">
                        <i class="fas fa-info-circle text-yellow-400"></i>
                    </div>
                    <div class="ml-3">
                        <p class="text-sm">${message}</p>
                    </div>
                </div>
            </div>
        </c:if>
        
        <!-- 错误提示 -->
        <c:if test="${not empty error}">
            <div class="mx-4 mb-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                <div class="flex">
                    <div class="flex-shrink-0">
                        <i class="fas fa-exclamation-circle text-red-400"></i>
                    </div>
                    <div class="ml-3">
                        <p class="text-sm">${error}</p>
                    </div>
                </div>
            </div>
        </c:if>
        
        <!-- 统计卡片 -->
        <div class="px-4 mb-6">
            <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div class="bg-white overflow-hidden shadow rounded-lg">
                    <div class="p-5">
                        <div class="flex items-center">
                            <div class="flex-shrink-0">
                                <i class="fas fa-exclamation-triangle text-red-400 text-2xl"></i>
                            </div>
                            <div class="ml-5 w-0 flex-1">
                                <dl>
                                    <dt class="text-sm font-medium text-gray-500 truncate">
                                        逾期记录总数
                                    </dt>
                                    <dd class="text-lg font-medium text-gray-900">
                                        <c:choose>
                                            <c:when test="${not empty overdueRecords}">
                                                ${overdueRecords.size()}
                                            </c:when>
                                            <c:otherwise>
                                                0
                                            </c:otherwise>
                                        </c:choose>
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
                                        超期1-7天
                                    </dt>
                                    <dd class="text-lg font-medium text-gray-900">
                                        0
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
                                <i class="fas fa-exclamation text-orange-400 text-2xl"></i>
                            </div>
                            <div class="ml-5 w-0 flex-1">
                                <dl>
                                    <dt class="text-sm font-medium text-gray-500 truncate">
                                        超期8-30天
                                    </dt>
                                    <dd class="text-lg font-medium text-gray-900">
                                        0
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
                                <i class="fas fa-ban text-red-400 text-2xl"></i>
                            </div>
                            <div class="ml-5 w-0 flex-1">
                                <dl>
                                    <dt class="text-sm font-medium text-gray-500 truncate">
                                        超期30天以上
                                    </dt>
                                    <dd class="text-lg font-medium text-gray-900">
                                        0
                                    </dd>
                                </dl>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 快速操作 -->
        <div class="px-4 mb-6">
            <div class="bg-white shadow rounded-lg p-6">
                <h3 class="text-lg font-medium text-gray-900 mb-4">快速操作</h3>
                <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <a href="${pageContext.request.contextPath}/admin/borrows?status=overdue" 
                       class="block p-4 border border-gray-200 rounded-lg hover:bg-gray-50">
                        <div class="flex items-center">
                            <i class="fas fa-search text-blue-500 mr-3"></i>
                            <div>
                                <h3 class="font-medium text-gray-900">查看所有逾期记录</h3>
                                <p class="text-sm text-gray-500">在借阅管理中查看逾期记录</p>
                            </div>
                        </div>
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/admin/borrows" 
                       class="block p-4 border border-gray-200 rounded-lg hover:bg-gray-50">
                        <div class="flex items-center">
                            <i class="fas fa-list text-green-500 mr-3"></i>
                            <div>
                                <h3 class="font-medium text-gray-900">借阅记录管理</h3>
                                <p class="text-sm text-gray-500">管理所有借阅记录</p>
                            </div>
                        </div>
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/admin/borrows/statistics" 
                       class="block p-4 border border-gray-200 rounded-lg hover:bg-gray-50">
                        <div class="flex items-center">
                            <i class="fas fa-chart-bar text-purple-500 mr-3"></i>
                            <div>
                                <h3 class="font-medium text-gray-900">借阅统计</h3>
                                <p class="text-sm text-gray-500">查看借阅统计报表</p>
                            </div>
                        </div>
                    </a>
                </div>
            </div>
        </div>
        
        <!-- 逾期记录列表 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow overflow-hidden sm:rounded-md">
                <div class="px-4 py-5 sm:p-6">
                    <h3 class="text-lg leading-6 font-medium text-gray-900 mb-4">
                        逾期记录列表
                    </h3>
                    
                    <c:choose>
                        <c:when test="${not empty overdueRecords}">
                            <div class="overflow-x-auto">
                                <table class="min-w-full divide-y divide-gray-200">
                                    <thead class="bg-gray-50">
                                        <tr>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                用户信息
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                图书信息
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                借阅时间
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                应还时间
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                逾期天数
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                操作
                                            </th>
                                        </tr>
                                    </thead>
                                    <tbody class="bg-white divide-y divide-gray-200">
                                        <c:forEach var="record" items="${overdueRecords}">
                                            <tr>
                                                <td class="px-6 py-4 whitespace-nowrap">
                                                    <div class="text-sm font-medium text-gray-900">
                                                        用户ID: ${record.userId}
                                                    </div>
                                                    <c:if test="${not empty record.user}">
                                                        <div class="text-sm text-gray-500">
                                                            ${record.user.name}
                                                        </div>
                                                    </c:if>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap">
                                                    <div class="text-sm font-medium text-gray-900">
                                                        图书ID: ${record.bookId}
                                                    </div>
                                                    <c:if test="${not empty record.book}">
                                                        <div class="text-sm text-gray-500">
                                                            ${record.book.title}
                                                        </div>
                                                    </c:if>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                                    <fmt:formatDate value="${record.borrowTime}" pattern="yyyy-MM-dd"/>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                                    <fmt:formatDate value="${record.returnTime}" pattern="yyyy-MM-dd"/>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap">
                                                    <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                                                        逾期中
                                                    </span>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                                    <a href="${pageContext.request.contextPath}/admin/borrows/detail?id=${record.id}" 
                                                       class="text-indigo-600 hover:text-indigo-900">
                                                        查看详情
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="text-center py-8">
                                <i class="fas fa-check-circle text-4xl text-green-300 mb-4"></i>
                                <h3 class="text-lg font-medium text-gray-900 mb-2">暂无逾期记录</h3>
                                <p class="text-gray-500">所有图书都按时归还，表现良好！</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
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
