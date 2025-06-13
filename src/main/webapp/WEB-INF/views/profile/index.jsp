<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>个人资料 - 图书管理系统</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
</head>
<body class="bg-gray-50">
    <!-- 引入头部组件 -->
    <jsp:include page="../components/header.jsp" />
    
    <!-- 引入标签栏组件 -->
    <jsp:include page="../components/tabbar.jsp" />
    
    <main class="max-w-4xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        <div class="mb-6">
            <h1 class="text-2xl font-bold text-gray-900">个人资料</h1>
            <p class="mt-1 text-sm text-gray-600">查看和管理您的个人信息</p>
        </div>
        
        <!-- 成功消息 -->
        <c:if test="${not empty success}">
            <div class="mb-6 bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded relative">
                <span class="block sm:inline">${success}</span>
            </div>
        </c:if>
        
        <!-- 错误消息 -->
        <c:if test="${not empty error}">
            <div class="mb-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded relative">
                <span class="block sm:inline">${error}</span>
            </div>
        </c:if>
        
        <div class="bg-white shadow rounded-lg">
            <!-- 个人信息展示区域 -->
            <div class="px-6 py-4 border-b border-gray-200">
                <div class="flex justify-between items-center">
                    <h2 class="text-lg font-medium text-gray-900">基本信息</h2>
                    <c:if test="${canEdit}">
                        <div class="space-x-3">
                            <a href="${pageContext.request.contextPath}/profile/edit?userId=${profileUser.id}"
                               class="inline-flex items-center px-3 py-2 border border-gray-300 shadow-sm text-sm leading-4 font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                                <i class="fas fa-edit mr-2"></i>编辑信息
                            </a>
                            <a href="${pageContext.request.contextPath}/profile/change-password"
                               class="inline-flex items-center px-3 py-2 border border-transparent text-sm leading-4 font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                                <i class="fas fa-key mr-2"></i>修改密码
                            </a>
                        </div>
                    </c:if>
                </div>
            </div>
            
            <div class="px-6 py-4">
                <dl class="grid grid-cols-1 gap-x-4 gap-y-6 sm:grid-cols-2">
                    <!-- 用户头像区域 -->
                    <div class="sm:col-span-2">
                        <div class="flex items-center space-x-4">
                            <div class="h-20 w-20 rounded-full bg-gray-300 flex items-center justify-center">
                                <i class="fas fa-user text-gray-600 text-2xl"></i>
                            </div>
                            <div>
                                <h3 class="text-lg font-medium text-gray-900">${profileUser.name}</h3>
                                <p class="text-sm text-gray-500">
                                    <c:choose>
                                        <c:when test="${profileUser.role == 'STUDENT'}">学生</c:when>
                                        <c:when test="${profileUser.role == 'ADMIN'}">管理员</c:when>
                                        <c:when test="${profileUser.role == 'SUPER_ADMIN'}">超级管理员</c:when>
                                    </c:choose>
                                </p>
                                <p class="text-sm">
                                    <c:choose>
                                        <c:when test="${profileUser.status == 'ACTIVE'}">
                                            <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                                正常
                                            </span>
                                        </c:when>
                                        <c:when test="${profileUser.status == 'LOCKED'}">
                                            <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                                已锁定
                                            </span>
                                        </c:when>
                                        <c:when test="${profileUser.status == 'EXPIRED'}">
                                            <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                                                已过期
                                            </span>
                                        </c:when>
                                    </c:choose>
                                </p>
                            </div>
                        </div>
                    </div>
                    
                    <!-- 姓名 -->
                    <div>
                        <dt class="text-sm font-medium text-gray-500">姓名</dt>
                        <dd class="mt-1 text-sm text-gray-900">${profileUser.name}</dd>
                    </div>
                    
                    <!-- 学号 -->
                    <div>
                        <dt class="text-sm font-medium text-gray-500">学号</dt>
                        <dd class="mt-1 text-sm text-gray-900">${profileUser.studentId}</dd>
                    </div>
                    
                    <!-- 手机号 -->
                    <div>
                        <dt class="text-sm font-medium text-gray-500">手机号</dt>
                        <dd class="mt-1 text-sm text-gray-900">${profileUser.phone}</dd>
                    </div>
                    
                    <!-- 角色 -->
                    <div>
                        <dt class="text-sm font-medium text-gray-500">角色</dt>
                        <dd class="mt-1 text-sm text-gray-900">
                            <c:choose>
                                <c:when test="${profileUser.role == 'STUDENT'}">学生</c:when>
                                <c:when test="${profileUser.role == 'ADMIN'}">管理员</c:when>
                                <c:when test="${profileUser.role == 'SUPER_ADMIN'}">超级管理员</c:when>
                            </c:choose>
                        </dd>
                    </div>
                    
                    <!-- 账户状态 -->
                    <div>
                        <dt class="text-sm font-medium text-gray-500">账户状态</dt>
                        <dd class="mt-1 text-sm text-gray-900">
                            <c:choose>
                                <c:when test="${profileUser.status == 'ACTIVE'}">
                                    <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                        正常
                                    </span>
                                </c:when>
                                <c:when test="${profileUser.status == 'LOCKED'}">
                                    <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                        已锁定
                                    </span>
                                </c:when>
                                <c:when test="${profileUser.status == 'EXPIRED'}">
                                    <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                                        已过期
                                    </span>
                                </c:when>
                            </c:choose>
                        </dd>
                    </div>
                    
                    <!-- 注册时间 -->
                    <div>
                        <dt class="text-sm font-medium text-gray-500">注册时间</dt>
                        <dd class="mt-1 text-sm text-gray-900">
                            ${profileUser.createTime.toString().replace('T', ' ').substring(0, 19)}
                        </dd>
                    </div>
                </dl>
            </div>
        </div>
        
        <!-- 快捷操作区域 -->
        <c:if test="${canEdit}">
            <div class="mt-6 bg-white shadow rounded-lg">
                <div class="px-6 py-4 border-b border-gray-200">
                    <h2 class="text-lg font-medium text-gray-900">快捷操作</h2>
                </div>
                <div class="px-6 py-4">
                    <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
                        <!-- 编辑个人信息 -->
                        <a href="${pageContext.request.contextPath}/profile/edit?userId=${profileUser.id}"
                           class="relative rounded-lg border border-gray-300 bg-white px-6 py-5 shadow-sm flex items-center space-x-3 hover:border-gray-400 focus-within:ring-2 focus-within:ring-offset-2 focus-within:ring-blue-500">
                            <div class="flex-shrink-0">
                                <i class="fas fa-edit text-gray-400 text-xl"></i>
                            </div>
                            <div class="flex-1 min-w-0">
                                <span class="absolute inset-0" aria-hidden="true"></span>
                                <p class="text-sm font-medium text-gray-900">编辑个人信息</p>
                                <p class="text-sm text-gray-500">修改姓名、手机号等基本信息</p>
                            </div>
                        </a>
                        
                        <!-- 修改密码 -->
                        <a href="${pageContext.request.contextPath}/profile/change-password"
                           class="relative rounded-lg border border-gray-300 bg-white px-6 py-5 shadow-sm flex items-center space-x-3 hover:border-gray-400 focus-within:ring-2 focus-within:ring-offset-2 focus-within:ring-blue-500">
                            <div class="flex-shrink-0">
                                <i class="fas fa-key text-gray-400 text-xl"></i>
                            </div>
                            <div class="flex-1 min-w-0">
                                <span class="absolute inset-0" aria-hidden="true"></span>
                                <p class="text-sm font-medium text-gray-900">修改密码</p>
                                <p class="text-sm text-gray-500">更改登录密码，保护账户安全</p>
                            </div>
                        </a>
                        
                        <!-- 我的借阅 -->
                        <c:if test="${profileUser.role == 'STUDENT'}">
                            <a href="${pageContext.request.contextPath}/student/borrows"
                               class="relative rounded-lg border border-gray-300 bg-white px-6 py-5 shadow-sm flex items-center space-x-3 hover:border-gray-400 focus-within:ring-2 focus-within:ring-offset-2 focus-within:ring-blue-500">
                                <div class="flex-shrink-0">
                                    <i class="fas fa-book text-gray-400 text-xl"></i>
                                </div>
                                <div class="flex-1 min-w-0">
                                    <span class="absolute inset-0" aria-hidden="true"></span>
                                    <p class="text-sm font-medium text-gray-900">我的借阅</p>
                                    <p class="text-sm text-gray-500">查看借阅记录和预约信息</p>
                                </div>
                            </a>
                        </c:if>
                        
                        <!-- 图书检索 -->
                        <a href="${pageContext.request.contextPath}/books/search"
                           class="relative rounded-lg border border-gray-300 bg-white px-6 py-5 shadow-sm flex items-center space-x-3 hover:border-gray-400 focus-within:ring-2 focus-within:ring-offset-2 focus-within:ring-blue-500">
                            <div class="flex-shrink-0">
                                <i class="fas fa-search text-gray-400 text-xl"></i>
                            </div>
                            <div class="flex-1 min-w-0">
                                <span class="absolute inset-0" aria-hidden="true"></span>
                                <p class="text-sm font-medium text-gray-900">图书检索</p>
                                <p class="text-sm text-gray-500">搜索和浏览图书资源</p>
                            </div>
                        </a>
                        
                        <!-- 用户管理（管理员） -->
                        <c:if test="${currentUser.role == 'ADMIN' || currentUser.role == 'SUPER_ADMIN'}">
                            <a href="${pageContext.request.contextPath}/admin/users"
                               class="relative rounded-lg border border-gray-300 bg-white px-6 py-5 shadow-sm flex items-center space-x-3 hover:border-gray-400 focus-within:ring-2 focus-within:ring-offset-2 focus-within:ring-blue-500">
                                <div class="flex-shrink-0">
                                    <i class="fas fa-users text-gray-400 text-xl"></i>
                                </div>
                                <div class="flex-1 min-w-0">
                                    <span class="absolute inset-0" aria-hidden="true"></span>
                                    <p class="text-sm font-medium text-gray-900">用户管理</p>
                                    <p class="text-sm text-gray-500">管理系统用户和权限</p>
                                </div>
                            </a>
                        </c:if>
                        
                        <!-- 返回首页 -->
                        <a href="${pageContext.request.contextPath}/dashboard"
                           class="relative rounded-lg border border-gray-300 bg-white px-6 py-5 shadow-sm flex items-center space-x-3 hover:border-gray-400 focus-within:ring-2 focus-within:ring-offset-2 focus-within:ring-blue-500">
                            <div class="flex-shrink-0">
                                <i class="fas fa-home text-gray-400 text-xl"></i>
                            </div>
                            <div class="flex-1 min-w-0">
                                <span class="absolute inset-0" aria-hidden="true"></span>
                                <p class="text-sm font-medium text-gray-900">返回首页</p>
                                <p class="text-sm text-gray-500">回到系统主页面</p>
                            </div>
                        </a>
                    </div>
                </div>
            </div>
        </c:if>
    </main>
    
    <!-- Font Awesome图标库 -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</body>
</html>
