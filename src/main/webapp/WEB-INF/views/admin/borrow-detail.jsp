<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>借阅记录详情 - 图书管理系统</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</head>
<body class="bg-gray-50">
    <!-- 引入头部组件 -->
    <jsp:include page="../components/header.jsp" />
    
    <!-- 引入标签栏组件 -->
    <jsp:include page="../components/tabbar.jsp" />
    
    <main class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        <!-- 页面标题和导航 -->
        <div class="mb-6">
            <nav class="flex" aria-label="Breadcrumb">
                <ol class="inline-flex items-center space-x-1 md:space-x-3">
                    <li class="inline-flex items-center">
                        <a href="${pageContext.request.contextPath}/dashboard" 
                           class="inline-flex items-center text-sm font-medium text-gray-700 hover:text-blue-600">
                            <i class="fas fa-home mr-2"></i>
                            首页
                        </a>
                    </li>
                    <li>
                        <div class="flex items-center">
                            <i class="fas fa-chevron-right text-gray-400 mx-2"></i>
                            <a href="${pageContext.request.contextPath}/admin/borrows" 
                               class="text-sm font-medium text-gray-700 hover:text-blue-600">
                                借阅管理
                            </a>
                        </div>
                    </li>
                    <li aria-current="page">
                        <div class="flex items-center">
                            <i class="fas fa-chevron-right text-gray-400 mx-2"></i>
                            <span class="text-sm font-medium text-gray-500">借阅详情</span>
                        </div>
                    </li>
                </ol>
            </nav>
            
            <div class="mt-4">
                <h1 class="text-2xl font-bold text-gray-900">借阅记录详情</h1>
                <p class="mt-1 text-sm text-gray-600">查看借阅记录的详细信息</p>
            </div>
        </div>

        <!-- 错误消息 -->
        <c:if test="${not empty error}">
            <div class="mb-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded relative">
                <span class="block sm:inline">${error}</span>
                <div class="mt-4">
                    <a href="${pageContext.request.contextPath}/admin/borrows" 
                       class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-red-600 hover:bg-red-700">
                        返回借阅管理
                    </a>
                </div>
            </div>
        </c:if>

        <!-- 借阅记录详情 -->
        <c:if test="${not empty borrowRecord}">
            <div class="bg-white shadow rounded-lg overflow-hidden">
                <!-- 记录状态标题 -->
                <div class="px-6 py-4 border-b border-gray-200 bg-gray-50">
                    <div class="flex items-center justify-between">
                        <div class="flex items-center">
                            <h2 class="text-lg font-medium text-gray-900">
                                记录 #${borrowRecord.id}
                            </h2>
                            <div class="ml-4">
                                <c:choose>
                                    <c:when test="${borrowRecord.actualReturnTime != null}">
                                        <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                            <i class="fas fa-check mr-1"></i>
                                            已归还
                                        </span>
                                    </c:when>
                                    <c:when test="${borrowRecord.borrowTime != null && borrowRecord.actualReturnTime == null}">
                                        <c:choose>
                                            <c:when test="${borrowRecord.overdue}">
                                                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                                                    <i class="fas fa-exclamation-triangle mr-1"></i>
                                                    已逾期
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                                    <i class="fas fa-book mr-1"></i>
                                                    借阅中
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800">
                                            <i class="fas fa-clock mr-1"></i>
                                            预约中
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <div class="flex space-x-2">
                            <a href="${pageContext.request.contextPath}/admin/borrows" 
                               class="inline-flex items-center px-3 py-2 border border-gray-300 shadow-sm text-sm leading-4 font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50">
                                <i class="fas fa-arrow-left mr-2"></i>
                                返回列表
                            </a>
                        </div>
                    </div>
                </div>

                <div class="px-6 py-6">
                    <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
                        <!-- 图书信息 -->
                        <div>
                            <h3 class="text-lg font-medium text-gray-900 mb-4">图书信息</h3>
                            <div class="bg-gray-50 rounded-lg p-4">
                                <div class="flex items-start space-x-4">
                                    <div class="flex-shrink-0">
                                        <div class="w-16 h-20 bg-blue-100 rounded-lg flex items-center justify-center">
                                            <i class="fas fa-book text-blue-600 text-xl"></i>
                                        </div>
                                    </div>
                                    <div class="flex-1 min-w-0">
                                        <h4 class="text-lg font-medium text-gray-900 mb-2">
                                            ${borrowRecord.book.title}
                                        </h4>
                                        <div class="space-y-1 text-sm text-gray-600">
                                            <p><strong>作者：</strong>${borrowRecord.book.author}</p>
                                            <p><strong>ISBN：</strong>${borrowRecord.book.isbn}</p>
                                            <p><strong>分类：</strong>${borrowRecord.book.category}</p>
                                            <p><strong>出版社：</strong>${borrowRecord.book.publisher}</p>
                                            <p><strong>出版年份：</strong>${borrowRecord.book.publishYear}</p>
                                            <p><strong>页数：</strong>${borrowRecord.book.pages}</p>
                                            <p><strong>价格：</strong>¥${borrowRecord.book.price}</p>
                                        </div>
                                        <div class="mt-3">
                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium 
                                                       ${borrowRecord.book.status == 'AVAILABLE' ? 'bg-green-100 text-green-800' : 
                                                         borrowRecord.book.status == 'BORROWED' ? 'bg-blue-100 text-blue-800' : 
                                                         'bg-red-100 text-red-800'}">
                                                ${borrowRecord.book.status == 'AVAILABLE' ? '可借阅' : 
                                                  borrowRecord.book.status == 'BORROWED' ? '已借出' : '不可用'}
                                            </span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- 用户信息 -->
                        <div>
                            <h3 class="text-lg font-medium text-gray-900 mb-4">借阅用户</h3>
                            <div class="bg-gray-50 rounded-lg p-4">
                                <div class="flex items-start space-x-4">
                                    <div class="flex-shrink-0">
                                        <div class="w-12 h-12 bg-blue-500 rounded-full flex items-center justify-center">
                                            <span class="text-white text-lg font-medium">
                                                ${borrowRecord.user.name.substring(0, 1)}
                                            </span>
                                        </div>
                                    </div>
                                    <div class="flex-1 min-w-0">
                                        <h4 class="text-lg font-medium text-gray-900 mb-2">
                                            ${borrowRecord.user.name}
                                        </h4>
                                        <div class="space-y-1 text-sm text-gray-600">
                                            <p><strong>学号：</strong>${borrowRecord.user.studentId}</p>
                                            <p><strong>手机：</strong>${borrowRecord.user.phone}</p>
                                            <p><strong>角色：</strong>
                                                <span class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium 
                                                           ${borrowRecord.user.role == 'STUDENT' ? 'bg-blue-100 text-blue-800' : 'bg-purple-100 text-purple-800'}">
                                                    ${borrowRecord.user.role == 'STUDENT' ? '学生' : '管理员'}
                                                </span>
                                            </p>
                                        </div>
                                        <div class="mt-3">
                                            <a href="${pageContext.request.contextPath}/admin/users/view?id=${borrowRecord.user.id}" 
                                               class="text-blue-600 hover:text-blue-800 text-sm font-medium">
                                                查看用户详情 →
                                            </a>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 借阅时间线 -->
                    <div class="mt-8">
                        <h3 class="text-lg font-medium text-gray-900 mb-4">借阅时间线</h3>
                        <div class="flow-root">
                            <ul class="-mb-8">
                                <!-- 预约时间 -->
                                <c:if test="${borrowRecord.reserveTime != null}">
                                    <li>
                                        <div class="relative pb-8">
                                            <div class="relative flex space-x-3">
                                                <div>
                                                    <span class="h-8 w-8 rounded-full bg-yellow-500 flex items-center justify-center ring-8 ring-white">
                                                        <i class="fas fa-clock text-white text-sm"></i>
                                                    </span>
                                                </div>
                                                <div class="min-w-0 flex-1 pt-1.5 flex justify-between space-x-4">
                                                    <div>
                                                        <p class="text-sm text-gray-500">图书预约</p>
                                                    </div>
                                                    <div class="text-right text-sm whitespace-nowrap text-gray-500">
                                                        <c:if test="${not empty reserveTimeDate}">
                                                            <fmt:formatDate value="${reserveTimeDate}" pattern="yyyy-MM-dd HH:mm:ss"/>
                                                        </c:if>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </li>
                                </c:if>

                                <!-- 借阅时间 -->
                                <c:if test="${borrowRecord.borrowTime != null}">
                                    <li>
                                        <div class="relative pb-8">
                                            <div class="relative flex space-x-3">
                                                <div>
                                                    <span class="h-8 w-8 rounded-full bg-blue-500 flex items-center justify-center ring-8 ring-white">
                                                        <i class="fas fa-book text-white text-sm"></i>
                                                    </span>
                                                </div>
                                                <div class="min-w-0 flex-1 pt-1.5 flex justify-between space-x-4">
                                                    <div>
                                                        <p class="text-sm text-gray-500">确认借阅</p>
                                                    </div>
                                                    <div class="text-right text-sm whitespace-nowrap text-gray-500">
                                                        <c:if test="${not empty borrowTimeDate}">
                                                            <fmt:formatDate value="${borrowTimeDate}" pattern="yyyy-MM-dd HH:mm:ss"/>
                                                        </c:if>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </li>
                                </c:if>

                                <!-- 应还时间 -->
                                <c:if test="${borrowRecord.returnTime != null}">
                                    <li>
                                        <div class="relative pb-8">
                                            <div class="relative flex space-x-3">
                                                <div>
                                                    <span class="h-8 w-8 rounded-full ${borrowRecord.overdue ? 'bg-red-500' : 'bg-gray-400'} flex items-center justify-center ring-8 ring-white">
                                                        <i class="fas fa-calendar text-white text-sm"></i>
                                                    </span>
                                                </div>
                                                <div class="min-w-0 flex-1 pt-1.5 flex justify-between space-x-4">
                                                    <div>
                                                        <p class="text-sm text-gray-500">
                                                            应还时间
                                                            <c:if test="${borrowRecord.overdue}">
                                                                <span class="text-red-600 font-medium">（已逾期）</span>
                                                            </c:if>
                                                        </p>
                                                    </div>
                                                    <div class="text-right text-sm whitespace-nowrap text-gray-500">
                                                        <c:if test="${not empty returnTimeDate}">
                                                            <fmt:formatDate value="${returnTimeDate}" pattern="yyyy-MM-dd HH:mm:ss"/>
                                                        </c:if>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </li>
                                </c:if>

                                <!-- 实际归还时间 -->
                                <c:if test="${borrowRecord.actualReturnTime != null}">
                                    <li>
                                        <div class="relative">
                                            <div class="relative flex space-x-3">
                                                <div>
                                                    <span class="h-8 w-8 rounded-full bg-green-500 flex items-center justify-center ring-8 ring-white">
                                                        <i class="fas fa-check text-white text-sm"></i>
                                                    </span>
                                                </div>
                                                <div class="min-w-0 flex-1 pt-1.5 flex justify-between space-x-4">
                                                    <div>
                                                        <p class="text-sm text-gray-500">
                                                            实际归还
                                                            <c:if test="${borrowRecord.isDamaged}">
                                                                <span class="text-red-600 font-medium">（图书损坏）</span>
                                                            </c:if>
                                                        </p>
                                                    </div>
                                                    <div class="text-right text-sm whitespace-nowrap text-gray-500">
                                                        <c:if test="${not empty actualReturnTimeDate}">
                                                            <fmt:formatDate value="${actualReturnTimeDate}" pattern="yyyy-MM-dd HH:mm:ss"/>
                                                        </c:if>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </li>
                                </c:if>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>
    </main>
    
    <!-- 模态框组件 -->
    <jsp:include page="../components/modal.jsp" />
    
    <script>
        // 页面加载完成后的初始化
        document.addEventListener('DOMContentLoaded', function() {
            console.log('借阅记录详情页面加载完成');
        });
    </script>
</body>
</html>
