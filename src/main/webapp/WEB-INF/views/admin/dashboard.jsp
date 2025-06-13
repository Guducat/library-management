<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>管理员仪表板 - 图书管理系统</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</head>
<body class="bg-gray-50">
    <!-- 页面头部 -->
    <jsp:include page="../components/header.jsp" />
    
    <!-- 标签栏 -->
    <jsp:include page="../components/tabbar.jsp" />
    
    <!-- 主要内容区域 -->
    <main class="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        <!-- 成功消息显示 -->
        <c:if test="${not empty sessionScope.successMessage}">
            <div class="mb-4 bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded relative" role="alert">
                <span class="block sm:inline">${sessionScope.successMessage}</span>
                <c:remove var="successMessage" scope="session" />
            </div>
        </c:if>
        
        <!-- 欢迎信息 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white overflow-hidden shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <div class="flex items-center">
                        <div class="flex-shrink-0">
                            <div class="h-12 w-12 rounded-full bg-red-500 flex items-center justify-center">
                                <i class="fas fa-user-shield text-white text-lg"></i>
                            </div>
                        </div>
                        <div class="ml-4">
                            <h1 class="text-2xl font-bold text-gray-900">
                                管理员控制台
                            </h1>
                            <p class="text-gray-600">
                                欢迎，${currentUser.name}
                                <c:if test="${currentUser.role == 'SUPER_ADMIN'}">
                                    <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-purple-100 text-purple-800 ml-2">
                                        超级管理员
                                    </span>
                                </c:if>
                                <c:if test="${currentUser.role == 'ADMIN'}">
                                    <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800 ml-2">
                                        管理员
                                    </span>
                                </c:if>
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 系统统计卡片 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4">
                <!-- 用户总数 -->
                <div class="bg-white overflow-hidden shadow rounded-lg">
                    <div class="p-6">
                        <div class="flex items-center">
                            <div class="flex-shrink-0">
                                <i class="fas fa-users text-2xl text-blue-500"></i>
                            </div>
                            <div class="ml-4">
                                <div class="text-2xl font-bold text-gray-900">${totalUsers}</div>
                                <div class="text-sm text-gray-500">注册用户</div>
                            </div>
                        </div>
                    </div>
                </div>
                
                <!-- 图书总数 -->
                <div class="bg-white overflow-hidden shadow rounded-lg">
                    <div class="p-6">
                        <div class="flex items-center">
                            <div class="flex-shrink-0">
                                <i class="fas fa-book text-2xl text-green-500"></i>
                            </div>
                            <div class="ml-4">
                                <div class="text-2xl font-bold text-gray-900">${totalBooks}</div>
                                <div class="text-sm text-gray-500">图书总数</div>
                            </div>
                        </div>
                    </div>
                </div>
                
                <!-- 借阅中 -->
                <div class="bg-white overflow-hidden shadow rounded-lg">
                    <div class="p-6">
                        <div class="flex items-center">
                            <div class="flex-shrink-0">
                                <i class="fas fa-book-reader text-2xl text-yellow-500"></i>
                            </div>
                            <div class="ml-4">
                                <div class="text-2xl font-bold text-gray-900">${currentBorrows}</div>
                                <div class="text-sm text-gray-500">借阅中</div>
                            </div>
                        </div>
                    </div>
                </div>
                
                <!-- 逾期未还 -->
                <div class="bg-white overflow-hidden shadow rounded-lg">
                    <div class="p-6">
                        <div class="flex items-center">
                            <div class="flex-shrink-0">
                                <i class="fas fa-exclamation-triangle text-2xl text-red-500"></i>
                            </div>
                            <div class="ml-4">
                                <div class="text-2xl font-bold text-gray-900">${overdueBooks}</div>
                                <div class="text-sm text-gray-500">逾期未还</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 快速操作 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <h3 class="text-lg leading-6 font-medium text-gray-900 mb-4">
                        快速操作
                    </h3>
                    <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
                        <a href="${pageContext.request.contextPath}/admin/users" 
                           class="flex items-center p-4 bg-blue-50 rounded-lg hover:bg-blue-100 transition-colors duration-200">
                            <i class="fas fa-users text-blue-500 text-xl mr-3"></i>
                            <div>
                                <div class="font-medium text-gray-900">用户管理</div>
                                <div class="text-sm text-gray-500">管理系统用户</div>
                            </div>
                        </a>
                        
                        <a href="${pageContext.request.contextPath}/admin/books" 
                           class="flex items-center p-4 bg-green-50 rounded-lg hover:bg-green-100 transition-colors duration-200">
                            <i class="fas fa-book text-green-500 text-xl mr-3"></i>
                            <div>
                                <div class="font-medium text-gray-900">图书管理</div>
                                <div class="text-sm text-gray-500">添加和管理图书</div>
                            </div>
                        </a>
                        
                        <a href="${pageContext.request.contextPath}/admin/borrows" 
                           class="flex items-center p-4 bg-yellow-50 rounded-lg hover:bg-yellow-100 transition-colors duration-200">
                            <i class="fas fa-exchange-alt text-yellow-500 text-xl mr-3"></i>
                            <div>
                                <div class="font-medium text-gray-900">借阅管理</div>
                                <div class="text-sm text-gray-500">处理借还书</div>
                            </div>
                        </a>
                        
                        <!-- <a href="${pageContext.request.contextPath}/admin/reports" 
                           class="flex items-center p-4 bg-purple-50 rounded-lg hover:bg-purple-100 transition-colors duration-200">
                            <i class="fas fa-chart-bar text-purple-500 text-xl mr-3"></i>
                            <div>
                                <div class="font-medium text-gray-900">统计报表</div>
                                <div class="text-sm text-gray-500">查看系统统计</div>
                            </div>
                        </a>
                        
                        <a href="${pageContext.request.contextPath}/admin/settings" 
                           class="flex items-center p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors duration-200">
                            <i class="fas fa-cog text-gray-500 text-xl mr-3"></i>
                            <div>
                                <div class="font-medium text-gray-900">系统设置</div>
                                <div class="text-sm text-gray-500">配置系统参数</div>
                            </div>
                        </a>
                        
                        <a href="${pageContext.request.contextPath}/admin/backup" 
                           class="flex items-center p-4 bg-indigo-50 rounded-lg hover:bg-indigo-100 transition-colors duration-200">
                            <i class="fas fa-database text-indigo-500 text-xl mr-3"></i>
                            <div>
                                <div class="font-medium text-gray-900">数据备份</div>
                                <div class="text-sm text-gray-500">备份系统数据</div>
                            </div>
                        </a> -->
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 最近活动 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="grid grid-cols-1 gap-6 lg:grid-cols-2">
                <!-- 最新用户 -->
                <div class="bg-white shadow rounded-lg">
                    <div class="px-4 py-5 sm:p-6">
                        <h3 class="text-lg leading-6 font-medium text-gray-900 mb-4">
                            最新注册用户
                        </h3>
                        <c:choose>
                            <c:when test="${not empty recentUsers}">
                                <div class="space-y-3">
                                    <c:forEach var="user" items="${recentUsers}" varStatus="status">
                                        <div class="flex items-center space-x-3 p-3 bg-gray-50 rounded-lg">
                                            <div class="flex-shrink-0">
                                                <div class="h-8 w-8 rounded-full bg-blue-500 flex items-center justify-center">
                                                    <span class="text-white text-sm font-medium">
                                                        ${user.name.substring(0, 1)}
                                                    </span>
                                                </div>
                                            </div>
                                            <div class="flex-1 min-w-0">
                                                <p class="text-sm font-medium text-gray-900 truncate">
                                                    ${user.name}
                                                </p>
                                                <p class="text-sm text-gray-500 truncate">
                                                    学号：${user.studentId}
                                                </p>
                                            </div>
                                            <div class="flex-shrink-0">
                                                <c:choose>
                                                    <c:when test="${user.role == 'ADMIN'}">
                                                        <span class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                                            管理员
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                            学生
                                                        </span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                                <div class="mt-4 text-center">
                                    <a href="${pageContext.request.contextPath}/admin/users"
                                       class="text-sm text-indigo-600 hover:text-indigo-500">
                                        查看所有用户 →
                                    </a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center py-8">
                                    <i class="fas fa-user-plus text-4xl text-gray-300 mb-4"></i>
                                    <p class="text-gray-500">暂无新用户</p>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
                
                <!-- 最新借阅 -->
                <div class="bg-white shadow rounded-lg">
                    <div class="px-4 py-5 sm:p-6">
                        <h3 class="text-lg leading-6 font-medium text-gray-900 mb-4">
                            最新借阅记录
                        </h3>
                        <c:choose>
                            <c:when test="${not empty recentBorrows}">
                                <div class="space-y-3">
                                    <c:forEach var="borrow" items="${recentBorrows}" varStatus="status">
                                        <div class="flex items-center space-x-3 p-3 bg-gray-50 rounded-lg">
                                            <div class="flex-shrink-0">
                                                <i class="fas fa-book text-blue-500"></i>
                                            </div>
                                            <div class="flex-1 min-w-0">
                                                <p class="text-sm font-medium text-gray-900 truncate">
                                                    ${borrow.book.title}
                                                </p>
                                                <p class="text-sm text-gray-500 truncate">
                                                    借阅人：${borrow.user.name} (${borrow.user.studentId})
                                                </p>
                                                <p class="text-xs text-gray-400">
                                                    <c:if test="${not empty borrow.borrowTime}">
                                                        ${borrow.borrowTime.toString().replace('T', ' ').substring(0, 16)}
                                                    </c:if>
                                                    <c:if test="${empty borrow.borrowTime and not empty borrow.reserveTime}">
                                                        预约: ${borrow.reserveTime.toString().replace('T', ' ').substring(0, 16)}
                                                    </c:if>
                                                </p>
                                            </div>
                                            <div class="flex-shrink-0">
                                                <c:choose>
                                                    <c:when test="${borrow.returned}">
                                                        <span class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                            已归还
                                                        </span>
                                                    </c:when>
                                                    <c:when test="${borrow.reserved}">
                                                        <span class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800">
                                                            已预约
                                                        </span>
                                                    </c:when>
                                                    <c:when test="${borrow.overdue}">
                                                        <span class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-red-100 text-red-800">
                                                            逾期
                                                        </span>
                                                    </c:when>
                                                    <c:when test="${borrow.borrowed}">
                                                        <span class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                                            借阅中
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-gray-100 text-gray-800">
                                                            未知状态
                                                        </span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                                <div class="mt-4 text-center">
                                    <a href="${pageContext.request.contextPath}/admin/borrows"
                                       class="text-sm text-indigo-600 hover:text-indigo-500">
                                        查看所有借阅记录 →
                                    </a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center py-8">
                                    <i class="fas fa-book-open text-4xl text-gray-300 mb-4"></i>
                                    <p class="text-gray-500">暂无借阅记录</p>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </div>
    </main>
    
    <!-- 模态框组件 -->
    <jsp:include page="../components/modal.jsp" />
    
    <script>
        // 页面加载完成后的初始化
        document.addEventListener('DOMContentLoaded', function() {
            // 这里可以添加页面初始化逻辑
            console.log('管理员仪表板加载完成');
            
            // 可以在这里加载统计数据
            // loadStatistics();
        });
        
        // 加载统计数据的函数（预留）
        function loadStatistics() {
            // 这里可以通过AJAX加载统计数据
            // 或者在服务器端直接渲染数据
        }
    </script>
</body>
</html>
