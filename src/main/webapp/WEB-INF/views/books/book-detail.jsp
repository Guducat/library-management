<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>图书详情 - 图书管理系统</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</head>
<body class="bg-gray-50">
    <!-- 头部导航 -->
    <jsp:include page="../components/header.jsp" />
    
    <!-- 主要内容区域 -->
    <main class="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        <!-- 页面标题 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="flex items-center justify-between">
                <div>
                    <h1 class="text-3xl font-bold text-gray-900">图书详情</h1>
                    <p class="mt-2 text-sm text-gray-600">查看图书的详细信息</p>
                </div>
                <div>
                    <a href="${pageContext.request.contextPath}/books/search" 
                       class="inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500">
                        <i class="fas fa-arrow-left mr-2"></i>
                        返回搜索
                    </a>
                </div>
            </div>
        </div>

        <!-- 错误信息显示 -->
        <c:if test="${not empty error}">
            <div class="px-4 py-6 sm:px-0">
                <div class="bg-red-50 border border-red-200 rounded-md p-4">
                    <div class="flex">
                        <div class="flex-shrink-0">
                            <i class="fas fa-exclamation-circle text-red-400"></i>
                        </div>
                        <div class="ml-3">
                            <h3 class="text-sm font-medium text-red-800">错误</h3>
                            <div class="mt-2 text-sm text-red-700">
                                <p>${error}</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${not empty book}">
                <!-- 图书信息卡片 -->
                <div class="px-4 py-6 sm:px-0">
                    <div class="bg-white shadow rounded-lg">
                        <div class="px-6 py-4 border-b border-gray-200">
                            <h2 class="text-lg font-medium text-gray-900">
                                <i class="fas fa-book mr-2"></i>
                                图书信息
                            </h2>
                        </div>
                        <div class="px-6 py-4">
                            <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
                                <!-- 图书基本信息 -->
                                <div>
                                    <div class="space-y-4">
                                        <div>
                                            <h3 class="text-2xl font-bold text-gray-900 mb-2">${book.title}</h3>
                                            <p class="text-lg text-gray-600">${book.author}</p>
                                        </div>
                                        
                                        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                                            <div>
                                                <dt class="text-sm font-medium text-gray-500">ISBN</dt>
                                                <dd class="mt-1 text-sm text-gray-900">
                                                    <c:choose>
                                                        <c:when test="${not empty book.isbn}">
                                                            ${book.isbn}
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-gray-400">未设置</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </dd>
                                            </div>

                                            <div>
                                                <dt class="text-sm font-medium text-gray-500">分类</dt>
                                                <dd class="mt-1 text-sm text-gray-900">
                                                    <c:choose>
                                                        <c:when test="${not empty book.category}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                                                ${book.category}
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-gray-400">未分类</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </dd>
                                            </div>

                                            <div>
                                                <dt class="text-sm font-medium text-gray-500">出版社</dt>
                                                <dd class="mt-1 text-sm text-gray-900">
                                                    <c:choose>
                                                        <c:when test="${not empty book.publisher}">
                                                            <i class="fas fa-building mr-1 text-gray-400"></i>
                                                            ${book.publisher}
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-gray-400">未设置</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </dd>
                                            </div>

                                            <div>
                                                <dt class="text-sm font-medium text-gray-500">出版年份</dt>
                                                <dd class="mt-1 text-sm text-gray-900">
                                                    <c:choose>
                                                        <c:when test="${not empty book.publishYear}">
                                                            <i class="fas fa-calendar-alt mr-1 text-gray-400"></i>
                                                            ${book.publishYear}年
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-gray-400">未设置</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </dd>
                                            </div>

                                            <div>
                                                <dt class="text-sm font-medium text-gray-500">页数</dt>
                                                <dd class="mt-1 text-sm text-gray-900">
                                                    <c:choose>
                                                        <c:when test="${not empty book.pages}">
                                                            <i class="fas fa-file-alt mr-1 text-gray-400"></i>
                                                            ${book.pages}页
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-gray-400">未设置</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </dd>
                                            </div>

                                            <div>
                                                <dt class="text-sm font-medium text-gray-500">价格</dt>
                                                <dd class="mt-1 text-sm text-gray-900">
                                                    <c:choose>
                                                        <c:when test="${not empty book.price}">
                                                            <i class="fas fa-tag mr-1 text-gray-400"></i>
                                                            <span class="font-medium text-green-600">¥${book.price}</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-gray-400">未设置</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </dd>
                                            </div>

                                            <div>
                                                <dt class="text-sm font-medium text-gray-500">存放位置</dt>
                                                <dd class="mt-1 text-sm text-gray-900">
                                                    <c:choose>
                                                        <c:when test="${not empty book.location}">
                                                            <i class="fas fa-map-marker-alt mr-1 text-gray-400"></i>
                                                            ${book.location}
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-gray-400">未设置</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </dd>
                                            </div>

                                            <div>
                                                <dt class="text-sm font-medium text-gray-500">状态</dt>
                                                <dd class="mt-1 text-sm text-gray-900">
                                                    <c:choose>
                                                        <c:when test="${book.status == 'AVAILABLE'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                                <i class="fas fa-check-circle mr-1"></i>
                                                                可借阅
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${book.status == 'BORROWED'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                                                                <i class="fas fa-times-circle mr-1"></i>
                                                                已借出
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${book.status == 'RESERVED'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800">
                                                                <i class="fas fa-clock mr-1"></i>
                                                                已预约
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${book.status == 'DAMAGED'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                                                                <i class="fas fa-exclamation-triangle mr-1"></i>
                                                                已损毁
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-800">
                                                                ${book.status}
                                                            </span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </dd>
                                            </div>
                                        </div>
                                        
                                        <c:if test="${book.createdAt != null}">
                                            <div>
                                                <dt class="text-sm font-medium text-gray-500">创建时间</dt>
                                                <dd class="mt-1 text-sm text-gray-900">
                                                    <i class="fas fa-calendar-plus mr-1 text-gray-400"></i>
                                                    ${book.createdAt.toString().replace('T', ' ').substring(0, 19)}
                                                </dd>
                                            </div>
                                        </c:if>

                                        <c:if test="${book.updatedAt != null}">
                                            <div>
                                                <dt class="text-sm font-medium text-gray-500">更新时间</dt>
                                                <dd class="mt-1 text-sm text-gray-900">
                                                    <i class="fas fa-calendar-check mr-1 text-gray-400"></i>
                                                    ${book.updatedAt.toString().replace('T', ' ').substring(0, 19)}
                                                </dd>
                                            </div>
                                        </c:if>
                                    </div>
                                </div>
                                
                                <!-- 操作区域 -->
                                <div>
                                    <div class="bg-gray-50 rounded-lg p-6">
                                        <h4 class="text-lg font-medium text-gray-900 mb-4">
                                            <i class="fas fa-cogs mr-2"></i>
                                            操作
                                        </h4>
                                        
                                        <c:choose>
                                            <c:when test="${currentUser.role == 'STUDENT'}">
                                                <!-- 学生用户操作 -->
                                                <div class="space-y-3">
                                                    <c:choose>
                                                        <c:when test="${book.status == 'AVAILABLE'}">
                                                            <button onclick="reserveBook(${book.id})"
                                                                    class="w-full inline-flex justify-center items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                                                                <i class="fas fa-bookmark mr-2"></i>
                                                                预约图书
                                                            </button>
                                                            <p class="text-xs text-gray-500 text-center">
                                                                预约后请等待管理员确认借阅
                                                            </p>
                                                        </c:when>
                                                        <c:when test="${book.status == 'BORROWED'}">
                                                            <div class="text-center">
                                                                <i class="fas fa-info-circle text-red-500 text-2xl mb-2"></i>
                                                                <p class="text-sm text-red-600 font-medium">图书已被借出</p>
                                                                <p class="text-xs text-gray-500 mt-1">请等待归还后再预约</p>
                                                            </div>
                                                        </c:when>
                                                        <c:when test="${book.status == 'RESERVED'}">
                                                            <div class="text-center">
                                                                <i class="fas fa-clock text-yellow-500 text-2xl mb-2"></i>
                                                                <p class="text-sm text-yellow-600 font-medium">图书已被预约</p>
                                                                <p class="text-xs text-gray-500 mt-1">请等待当前预约处理完成</p>
                                                            </div>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <div class="text-center">
                                                                <i class="fas fa-ban text-gray-500 text-2xl mb-2"></i>
                                                                <p class="text-sm text-gray-600 font-medium">图书暂不可借阅</p>
                                                            </div>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <!-- 管理员用户操作 -->
                                                <div class="space-y-3">
                                                    <a href="${pageContext.request.contextPath}/admin/books/view?id=${book.id}" 
                                                       class="w-full inline-flex justify-center items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500">
                                                        <i class="fas fa-eye mr-2"></i>
                                                        管理员详情
                                                    </a>
                                                    <p class="text-xs text-gray-500 text-center">
                                                        查看完整的管理员功能
                                                    </p>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <!-- 图书不存在的提示 -->
                <div class="px-4 py-6 sm:px-0">
                    <div class="text-center py-12">
                        <i class="fas fa-book-open text-6xl text-gray-300 mb-4"></i>
                        <h3 class="text-lg font-medium text-gray-900 mb-2">图书不存在</h3>
                        <p class="text-gray-500 mb-6">请检查图书ID是否正确</p>
                        <a href="${pageContext.request.contextPath}/books/search" 
                           class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500">
                            <i class="fas fa-search mr-2"></i>
                            返回搜索
                        </a>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </main>
    
    <!-- 模态框组件 -->
    <jsp:include page="../components/modal.jsp" />
    
    <script>
        // 预约图书
        function reserveBook(bookId) {
            showConfirm('确认预约', '确定要预约这本图书吗？', function() {
                fetch('${pageContext.request.contextPath}/student/borrows/reserve', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded',
                    },
                    body: 'bookId=' + bookId
                })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        showSuccess(data.message, function() {
                            location.reload(); // 刷新页面以更新图书状态
                        });
                    } else {
                        showError('预约失败', data.message);
                    }
                })
                .catch(error => {
                    showError('预约失败', '网络错误，请稍后重试');
                });
            });
        }
    </script>
</body>
</html>
