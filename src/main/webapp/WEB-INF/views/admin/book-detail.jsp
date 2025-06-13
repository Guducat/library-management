<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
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
        <!-- 面包屑导航 -->
        <nav class="flex mb-6" aria-label="Breadcrumb">
            <ol class="inline-flex items-center space-x-1 md:space-x-3">
                <li class="inline-flex items-center">
                    <a href="${pageContext.request.contextPath}/admin/dashboard" 
                       class="inline-flex items-center text-sm font-medium text-gray-700 hover:text-blue-600">
                        <i class="fas fa-home mr-2"></i>
                        管理后台
                    </a>
                </li>
                <li>
                    <div class="flex items-center">
                        <i class="fas fa-chevron-right text-gray-400 mx-2"></i>
                        <a href="${pageContext.request.contextPath}/admin/books" 
                           class="text-sm font-medium text-gray-700 hover:text-blue-600">
                            图书管理
                        </a>
                    </div>
                </li>
                <li aria-current="page">
                    <div class="flex items-center">
                        <i class="fas fa-chevron-right text-gray-400 mx-2"></i>
                        <span class="text-sm font-medium text-gray-500">图书详情</span>
                    </div>
                </li>
            </ol>
        </nav>

        <!-- 错误提示 -->
        <c:if test="${not empty error}">
            <div class="mb-6 bg-red-50 border border-red-200 rounded-md p-4">
                <div class="flex">
                    <div class="flex-shrink-0">
                        <i class="fas fa-exclamation-circle text-red-400"></i>
                    </div>
                    <div class="ml-3">
                        <p class="text-sm text-red-800">${error}</p>
                    </div>
                </div>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${not empty book}">
                <!-- 图书信息卡片 -->
                <div class="bg-white shadow rounded-lg mb-6">
                    <div class="px-6 py-4 border-b border-gray-200">
                        <h2 class="text-lg font-medium text-gray-900">
                            <i class="fas fa-book mr-2"></i>
                            图书基本信息
                        </h2>
                    </div>
                    <div class="px-6 py-4">
                        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <!-- 图书封面和基本信息 -->
                            <div class="flex items-center space-x-4">
                                <div class="flex-shrink-0">
                                    <div class="h-32 w-24 rounded-lg bg-indigo-500 flex items-center justify-center">
                                        <i class="fas fa-book text-white text-3xl"></i>
                                    </div>
                                </div>
                                <div>
                                    <h3 class="text-xl font-semibold text-gray-900">${book.title}</h3>
                                    <p class="text-sm text-gray-500 mt-1">作者：${book.author}</p>
                                    <c:if test="${not empty book.isbn}">
                                        <p class="text-sm text-gray-500">ISBN：${book.isbn}</p>
                                    </c:if>
                                    <p class="text-sm text-gray-500">ID：${book.id}</p>
                                </div>
                            </div>
                            
                            <!-- 详细信息 -->
                            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                                <div class="space-y-4">
                                    <div>
                                        <label class="block text-sm font-medium text-gray-700">分类</label>
                                        <div class="mt-1">
                                            <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-blue-100 text-blue-800">
                                                <i class="fas fa-tag mr-1"></i> ${book.category}
                                            </span>
                                        </div>
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium text-gray-700">书架位置</label>
                                        <p class="mt-1 text-sm text-gray-900">
                                            <i class="fas fa-map-marker-alt mr-1"></i> ${book.location}
                                        </p>
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium text-gray-700">出版社</label>
                                        <p class="mt-1 text-sm text-gray-900">
                                            <c:choose>
                                                <c:when test="${not empty book.publisher}">
                                                    <i class="fas fa-building mr-1 text-gray-400"></i> ${book.publisher}
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-gray-400">未设置</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </p>
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium text-gray-700">出版年份</label>
                                        <p class="mt-1 text-sm text-gray-900">
                                            <c:choose>
                                                <c:when test="${not empty book.publishYear}">
                                                    <i class="fas fa-calendar-alt mr-1 text-gray-400"></i> ${book.publishYear}年
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-gray-400">未设置</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </p>
                                    </div>
                                </div>

                                <div class="space-y-4">
                                    <div>
                                        <label class="block text-sm font-medium text-gray-700">页数</label>
                                        <p class="mt-1 text-sm text-gray-900">
                                            <c:choose>
                                                <c:when test="${not empty book.pages}">
                                                    <i class="fas fa-file-alt mr-1 text-gray-400"></i> ${book.pages}页
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-gray-400">未设置</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </p>
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium text-gray-700">价格</label>
                                        <p class="mt-1 text-sm text-gray-900">
                                            <c:choose>
                                                <c:when test="${not empty book.price}">
                                                    <i class="fas fa-tag mr-1 text-gray-400"></i>
                                                    <span class="font-medium text-green-600">¥${book.price}</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-gray-400">未设置</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </p>
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium text-gray-700">当前状态</label>
                                        <div class="mt-1">
                                            <c:choose>
                                                <c:when test="${book.status == 'AVAILABLE'}">
                                                    <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-green-100 text-green-800">
                                                        <i class="fas fa-check-circle mr-1"></i> 可借阅
                                                    </span>
                                                </c:when>
                                                <c:when test="${book.status == 'BORROWED'}">
                                                    <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-red-100 text-red-800">
                                                        <i class="fas fa-user mr-1"></i> 已借出
                                                    </span>
                                                </c:when>
                                                <c:when test="${book.status == 'RESERVED'}">
                                                    <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-yellow-100 text-yellow-800">
                                                        <i class="fas fa-clock mr-1"></i> 已预约
                                                    </span>
                                                </c:when>
                                                <c:when test="${book.status == 'DAMAGED'}">
                                                    <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-red-100 text-red-800">
                                                        <i class="fas fa-exclamation-triangle mr-1"></i> 已损毁
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-gray-100 text-gray-800">
                                                        <i class="fas fa-question-circle mr-1"></i> ${book.status}
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>

                                    <c:if test="${book.createdAt != null}">
                                        <div>
                                            <label class="block text-sm font-medium text-gray-700">创建时间</label>
                                            <p class="mt-1 text-sm text-gray-900">
                                                <i class="fas fa-calendar-plus mr-1 text-gray-400"></i>
                                                ${book.createdAt.toString().replace('T', ' ').substring(0, 19)}
                                            </p>
                                        </div>
                                    </c:if>

                                    <c:if test="${book.updatedAt != null}">
                                        <div>
                                            <label class="block text-sm font-medium text-gray-700">更新时间</label>
                                            <p class="mt-1 text-sm text-gray-900">
                                                <i class="fas fa-calendar-check mr-1 text-gray-400"></i>
                                                ${book.updatedAt.toString().replace('T', ' ').substring(0, 19)}
                                            </p>
                                        </div>
                                    </c:if>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 操作按钮区域 -->
                <div class="bg-white shadow rounded-lg mb-6">
                    <div class="px-6 py-4 border-b border-gray-200">
                        <h2 class="text-lg font-medium text-gray-900">
                            <i class="fas fa-cogs mr-2"></i>
                            图书操作
                        </h2>
                    </div>
                    <div class="px-6 py-4">
                        <div class="flex flex-wrap gap-3">
                            <!-- 编辑按钮 -->
                            <a href="${pageContext.request.contextPath}/admin/books/edit?id=${book.id}" 
                               class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                                <i class="fas fa-edit mr-2"></i>
                                编辑图书
                            </a>
                            
                            <!-- 状态切换按钮 -->
                            <c:choose>
                                <c:when test="${book.status == 'AVAILABLE'}">
                                    <button onclick="updateBookStatus(${book.id}, 'RESERVED')" 
                                            class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-yellow-600 hover:bg-yellow-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-yellow-500">
                                        <i class="fas fa-clock mr-2"></i>
                                        设为预约
                                    </button>
                                </c:when>
                                <c:when test="${book.status == 'BORROWED'}">
                                    <button onclick="updateBookStatus(${book.id}, 'AVAILABLE')" 
                                            class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500">
                                        <i class="fas fa-undo mr-2"></i>
                                        归还图书
                                    </button>
                                </c:when>
                                <c:when test="${book.status == 'RESERVED'}">
                                    <button onclick="updateBookStatus(${book.id}, 'BORROWED')" 
                                            class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-orange-600 hover:bg-orange-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-orange-500">
                                        <i class="fas fa-hand-holding mr-2"></i>
                                        确认借出
                                    </button>
                                    <button onclick="updateBookStatus(${book.id}, 'AVAILABLE')"
                                            class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500">
                                        <i class="fas fa-times mr-2"></i>
                                        取消预约
                                    </button>
                                </c:when>
                                <c:when test="${book.status == 'DAMAGED'}">
                                    <button onclick="updateBookStatus(${book.id}, 'AVAILABLE')"
                                            class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500">
                                        <i class="fas fa-tools mr-2"></i>
                                        修复完成
                                    </button>
                                </c:when>
                            </c:choose>
                            
                            <!-- 删除按钮 -->
                            <button onclick="deleteBook(${book.id})" 
                                    class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-red-600 hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500">
                                <i class="fas fa-trash mr-2"></i>
                                删除图书
                            </button>
                            
                            <!-- 返回按钮 -->
                            <a href="${pageContext.request.contextPath}/admin/books" 
                               class="inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500">
                                <i class="fas fa-arrow-left mr-2"></i>
                                返回图书列表
                            </a>
                        </div>
                    </div>
                </div>

                <!-- 借阅历史区域 -->
                <div class="bg-white shadow rounded-lg">
                    <div class="px-6 py-4 border-b border-gray-200">
                        <h2 class="text-lg font-medium text-gray-900">
                            <i class="fas fa-history mr-2"></i>
                            借阅历史
                        </h2>
                    </div>
                    <div class="px-6 py-4">
                        <div class="text-center py-8 text-gray-500">
                            <i class="fas fa-clock text-4xl mb-4"></i>
                            <p>借阅历史功能待实现</p>
                            <p class="text-sm">将在借阅管理模块中实现</p>
                        </div>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <!-- 图书不存在的提示 -->
                <div class="text-center py-12">
                    <i class="fas fa-book-open text-6xl text-gray-300 mb-4"></i>
                    <h3 class="text-lg font-medium text-gray-900 mb-2">图书不存在</h3>
                    <p class="text-gray-500 mb-6">请检查图书ID是否正确</p>
                    <a href="${pageContext.request.contextPath}/admin/books" 
                       class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700">
                        <i class="fas fa-arrow-left mr-2"></i>
                        返回图书列表
                    </a>
                </div>
            </c:otherwise>
        </c:choose>
    </main>

    <!-- 模态框组件 -->
    <jsp:include page="../components/modal.jsp" />

    <script>
        // 更新图书状态
        function updateBookStatus(bookId, status) {
            let statusText = '';
            switch(status) {
                case 'AVAILABLE': statusText = '设为可借'; break;
                case 'BORROWED': statusText = '确认借出'; break;
                case 'RESERVED': statusText = '设为预约'; break;
                case 'DAMAGED': statusText = '标记为损毁'; break;
                default: statusText = '更新状态';
            }
            
            showConfirm('确认操作', `确定要${statusText}这本图书吗？`, function() {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = '${pageContext.request.contextPath}/admin/books/update-status';
                
                const bookIdInput = document.createElement('input');
                bookIdInput.type = 'hidden';
                bookIdInput.name = 'bookId';
                bookIdInput.value = bookId;
                
                const statusInput = document.createElement('input');
                statusInput.type = 'hidden';
                statusInput.name = 'status';
                statusInput.value = status;
                
                form.appendChild(bookIdInput);
                form.appendChild(statusInput);
                document.body.appendChild(form);
                form.submit();
            });
        }
        
        // 删除图书
        function deleteBook(bookId) {
            showConfirm('确认删除', '确定要删除这本图书吗？删除后无法恢复。', function() {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = '${pageContext.request.contextPath}/admin/books/delete';
                
                const bookIdInput = document.createElement('input');
                bookIdInput.type = 'hidden';
                bookIdInput.name = 'id';
                bookIdInput.value = bookId;
                
                form.appendChild(bookIdInput);
                document.body.appendChild(form);
                form.submit();
            });
        }
    </script>
</body>
</html>
