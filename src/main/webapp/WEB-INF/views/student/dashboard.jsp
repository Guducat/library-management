<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>学生首页 - 图书管理系统</title>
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
                            <div class="h-12 w-12 rounded-full bg-blue-500 flex items-center justify-center">
                                <span class="text-white text-lg font-medium">
                                    ${currentUser.name.substring(0, 1)}
                                </span>
                            </div>
                        </div>
                        <div class="ml-4">
                            <h1 class="text-2xl font-bold text-gray-900">
                                欢迎回来，${currentUser.name}！
                            </h1>
                            <p class="text-gray-600">
                                学号：${currentUser.studentId} | 手机：${currentUser.phone}
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 快速操作卡片 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4">
                <!-- 图书检索 -->
                <div class="bg-white overflow-hidden shadow rounded-lg hover:shadow-md transition-shadow duration-200">
                    <a href="${pageContext.request.contextPath}/books/search" class="block">
                        <div class="p-6">
                            <div class="flex items-center">
                                <div class="flex-shrink-0">
                                    <i class="fas fa-search text-2xl text-blue-500"></i>
                                </div>
                                <div class="ml-4">
                                    <h3 class="text-lg font-medium text-gray-900">图书检索</h3>
                                    <p class="text-sm text-gray-500">搜索和浏览图书</p>
                                </div>
                            </div>
                        </div>
                    </a>
                </div>
                
                <!-- 我的借阅 -->
                <div class="bg-white overflow-hidden shadow rounded-lg hover:shadow-md transition-shadow duration-200">
                    <a href="${pageContext.request.contextPath}/student/borrows" class="block">
                        <div class="p-6">
                            <div class="flex items-center">
                                <div class="flex-shrink-0">
                                    <i class="fas fa-book-reader text-2xl text-green-500"></i>
                                </div>
                                <div class="ml-4">
                                    <h3 class="text-lg font-medium text-gray-900">我的借阅</h3>
                                    <p class="text-sm text-gray-500">查看借阅记录</p>
                                </div>
                            </div>
                        </div>
                    </a>
                </div>
                
                <!-- 我的预约 -->
                <div class="bg-white overflow-hidden shadow rounded-lg hover:shadow-md transition-shadow duration-200">
                    <a href="${pageContext.request.contextPath}/student/reservations" class="block">
                        <div class="p-6">
                            <div class="flex items-center">
                                <div class="flex-shrink-0">
                                    <i class="fas fa-bookmark text-2xl text-yellow-500"></i>
                                </div>
                                <div class="ml-4">
                                    <h3 class="text-lg font-medium text-gray-900">我的预约</h3>
                                    <p class="text-sm text-gray-500">管理图书预约</p>
                                </div>
                            </div>
                        </div>
                    </a>
                </div>
                
                <!-- 个人资料 -->
                <div class="bg-white overflow-hidden shadow rounded-lg hover:shadow-md transition-shadow duration-200">
                    <a href="${pageContext.request.contextPath}/profile" class="block">
                        <div class="p-6">
                            <div class="flex items-center">
                                <div class="flex-shrink-0">
                                    <i class="fas fa-user text-2xl text-purple-500"></i>
                                </div>
                                <div class="ml-4">
                                    <h3 class="text-lg font-medium text-gray-900">个人资料</h3>
                                    <p class="text-sm text-gray-500">编辑个人信息</p>
                                </div>
                            </div>
                        </div>
                    </a>
                </div>
            </div>
        </div>
        
        <!-- 统计信息 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <h3 class="text-lg leading-6 font-medium text-gray-900 mb-4">
                        我的统计
                    </h3>
                    <div class="grid grid-cols-1 gap-6 sm:grid-cols-4">
                        <div class="text-center">
                            <div class="text-3xl font-bold text-blue-600">${currentBorrows}</div>
                            <div class="text-sm text-gray-500">当前借阅</div>
                        </div>
                        <div class="text-center">
                            <div class="text-3xl font-bold text-green-600">${borrowHistory}</div>
                            <div class="text-sm text-gray-500">历史借阅</div>
                        </div>
                        <div class="text-center">
                            <div class="text-3xl font-bold text-yellow-600">${reservations}</div>
                            <div class="text-sm text-gray-500">预约中</div>
                        </div>
                        <div class="text-center">
                            <div class="text-3xl font-bold text-red-600">${overdueBooks}</div>
                            <div class="text-sm text-gray-500">逾期图书</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 最近活动 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <h3 class="text-lg leading-6 font-medium text-gray-900 mb-4">
                        最近活动
                    </h3>

                    <c:if test="${not empty recentActivities}">
                        <div class="space-y-4">
                            <c:forEach var="activity" items="${recentActivities}" varStatus="status">
                                <div class="flex items-center space-x-4 p-3 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors duration-200">
                                    <div class="flex-shrink-0">
                                        <c:choose>
                                            <c:when test="${activity.actualReturnTime != null}">
                                                <div class="w-8 h-8 bg-green-100 rounded-full flex items-center justify-center">
                                                    <i class="fas fa-check text-green-600 text-sm"></i>
                                                </div>
                                            </c:when>
                                            <c:when test="${activity.borrowTime != null}">
                                                <div class="w-8 h-8 bg-blue-100 rounded-full flex items-center justify-center">
                                                    <i class="fas fa-book text-blue-600 text-sm"></i>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="w-8 h-8 bg-yellow-100 rounded-full flex items-center justify-center">
                                                    <i class="fas fa-clock text-yellow-600 text-sm"></i>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div class="flex-1 min-w-0">
                                        <div class="text-sm font-medium text-gray-900">
                                            <c:choose>
                                                <c:when test="${activity.actualReturnTime != null}">
                                                    归还了《${activity.book.title}》
                                                </c:when>
                                                <c:when test="${activity.borrowTime != null}">
                                                    借阅了《${activity.book.title}》
                                                </c:when>
                                                <c:otherwise>
                                                    预约了《${activity.book.title}》
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                        <div class="text-sm text-gray-500">
                                            <c:choose>
                                                <c:when test="${activity.actualReturnTime != null}">
                                                    <fmt:formatDate value="${actualReturnTimesAsDate[status.index]}" pattern="yyyy-MM-dd HH:mm"/>
                                                </c:when>
                                                <c:when test="${activity.borrowTime != null}">
                                                    <fmt:formatDate value="${borrowTimesAsDate[status.index]}" pattern="yyyy-MM-dd HH:mm"/>
                                                </c:when>
                                                <c:otherwise>
                                                    <fmt:formatDate value="${reserveTimesAsDate[status.index]}" pattern="yyyy-MM-dd HH:mm"/>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                    <div class="flex-shrink-0">
                                        <c:choose>
                                            <c:when test="${activity.actualReturnTime != null}">
                                                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                    已归还
                                                </span>
                                            </c:when>
                                            <c:when test="${activity.borrowTime != null && activity.actualReturnTime == null}">
                                                <c:choose>
                                                    <c:when test="${activity.isOverdue}">
                                                        <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                                                            已逾期
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                                            借阅中
                                                        </span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800">
                                                    预约中
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>

                        <!-- 查看更多链接 -->
                        <div class="mt-6 text-center">
                            <a href="${pageContext.request.contextPath}/student/borrows"
                               class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-blue-600 bg-blue-50 hover:bg-blue-100 transition-colors duration-200">
                                查看全部借阅记录
                                <i class="fas fa-arrow-right ml-2"></i>
                            </a>
                        </div>
                    </c:if>

                    <c:if test="${empty recentActivities}">
                        <div class="text-center py-8">
                            <i class="fas fa-inbox text-4xl text-gray-300 mb-4"></i>
                            <p class="text-gray-500">暂无活动记录</p>
                            <div class="mt-4">
                                <a href="${pageContext.request.contextPath}/books/search"
                                   class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-blue-600 bg-blue-50 hover:bg-blue-100 transition-colors duration-200">
                                    开始借阅图书
                                    <i class="fas fa-search ml-2"></i>
                                </a>
                            </div>
                        </div>
                    </c:if>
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
            console.log('学生仪表板加载完成');
        });
    </script>
</body>
</html>
