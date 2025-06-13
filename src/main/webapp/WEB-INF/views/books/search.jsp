<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>图书检索 - 图书管理系统</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
    <style>
        @keyframes fadeInUp {
            from {
                opacity: 0;
                transform: translateY(20px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }

        @keyframes slideInLeft {
            from {
                opacity: 0;
                transform: translateX(-20px);
            }
            to {
                opacity: 1;
                transform: translateX(0);
            }
        }

        .book-row {
            animation: fadeInUp 0.6s ease-out forwards;
            opacity: 0;
        }

        .search-form {
            animation: slideInLeft 0.8s ease-out;
        }

        .results-container {
            animation: fadeInUp 0.8s ease-out 0.2s forwards;
            opacity: 0;
        }

        .pagination-nav {
            animation: fadeInUp 0.6s ease-out 0.4s forwards;
            opacity: 0;
        }

        /* 加载动画 */
        .loading-spinner {
            border: 3px solid #f3f3f3;
            border-top: 3px solid #3498db;
            border-radius: 50%;
            width: 20px;
            height: 20px;
            animation: spin 1s linear infinite;
        }

        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }

        /* 悬停效果增强 */
        .hover-lift {
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        }

        .hover-lift:hover {
            box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
        }
    </style>
</head>
<body class="bg-gray-50">
    <!-- 引入头部组件 -->
    <jsp:include page="../components/header.jsp" />
    
    <!-- 引入标签栏组件 -->
    <jsp:include page="../components/tabbar.jsp" />
    
    <main class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        <div class="mb-6">
            <h1 class="text-2xl font-bold text-gray-900">图书检索</h1>
            <p class="mt-1 text-sm text-gray-600">搜索图书资源</p>
        </div>
        
        <!-- 搜索表单 -->
        <div class="bg-white shadow rounded-lg p-6 mb-6 search-form hover-lift">
            <form method="post" action="${pageContext.request.contextPath}/books/search" class="space-y-4">
                <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                    <!-- 书名搜索 -->
                    <div>
                        <label for="title" class="block text-sm font-medium text-gray-700">书名</label>
                        <input type="text" id="title" name="title" value="${searchTitle}"
                               class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="输入书名进行模糊搜索">
                    </div>
                    
                    <!-- 作者搜索 -->
                    <div>
                        <label for="author" class="block text-sm font-medium text-gray-700">作者</label>
                        <input type="text" id="author" name="author" value="${searchAuthor}"
                               class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="输入作者姓名进行模糊搜索">
                    </div>
                    
                    <!-- ISBN搜索 -->
                    <div>
                        <label for="isbn" class="block text-sm font-medium text-gray-700">ISBN</label>
                        <input type="text" id="isbn" name="isbn" value="${searchIsbn}"
                               class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="输入完整ISBN号">
                    </div>
                    
                    <!-- 分类筛选 -->
                    <div>
                        <label for="category" class="block text-sm font-medium text-gray-700">分类</label>
                        <select id="category" name="category"
                                class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm">
                            <option value="">全部分类</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat}" ${searchCategory == cat ? 'selected' : ''}>${cat}</option>
                            </c:forEach>
                        </select>
                    </div>
                    
                    <!-- 关键词搜索 -->
                    <div>
                        <label for="keyword" class="block text-sm font-medium text-gray-700">关键词</label>
                        <input type="text" id="keyword" name="keyword" value="${searchKeyword}"
                               class="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="输入关键词进行全文搜索">
                    </div>
                </div>
                
                <!-- 搜索按钮 -->
                <div class="flex justify-end space-x-3">
                    <button type="button" onclick="clearForm()"
                            class="px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                        清空
                    </button>
                    <button type="submit"
                            class="px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                        <i class="fas fa-search mr-2"></i>搜索
                    </button>
                </div>
            </form>
        </div>
        
        <!-- 错误消息 -->
        <c:if test="${not empty error}">
            <div class="mb-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded relative">
                <span class="block sm:inline">${error}</span>
            </div>
        </c:if>
        
        <!-- 搜索结果 -->
        <c:if test="${not empty books}">
            <div class="bg-white shadow rounded-lg results-container hover-lift">
                <!-- 结果统计 -->
                <div class="px-6 py-4 border-b border-gray-200">
                    <div class="flex justify-between items-center">
                        <div>
                            <h2 class="text-lg font-medium text-gray-900">搜索结果</h2>
                            <p class="text-sm text-gray-600">共找到 ${totalCount} 本图书</p>
                        </div>
                        <div class="text-sm text-gray-500">
                            第 ${currentPage} 页，共 ${totalPages} 页
                        </div>
                    </div>
                </div>
                
                <!-- 图书列表 -->
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200">
                        <thead class="bg-gray-50">
                            <tr>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    图书信息
                                </th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    作者
                                </th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    分类
                                </th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    位置
                                </th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    状态
                                </th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    操作
                                </th>
                            </tr>
                        </thead>
                        <tbody class="bg-white divide-y divide-gray-200">
                            <c:forEach var="book" items="${books}" varStatus="status">
                                <tr class="hover:bg-gray-50 transition-all duration-200 transform hover:shadow-sm book-row"
                                    style="animation-delay: ${status.index * 0.1}s">
                                    <td class="px-6 py-4 whitespace-nowrap">
                                        <div class="flex items-center">
                                            <div class="flex-shrink-0 h-10 w-10">
                                                <div class="h-10 w-10 rounded-lg bg-gradient-to-br from-blue-400 to-blue-600 flex items-center justify-center">
                                                    <i class="fas fa-book text-white text-sm"></i>
                                                </div>
                                            </div>
                                            <div class="ml-4">
                                                <div class="text-sm font-medium text-gray-900 hover:text-blue-600 transition-colors duration-200">
                                                    ${book.title}
                                                </div>
                                                <c:if test="${not empty book.isbn}">
                                                    <div class="text-sm text-gray-500">ISBN: ${book.isbn}</div>
                                                </c:if>
                                            </div>
                                        </div>
                                    </td>
                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                        <div class="flex items-center">
                                            <i class="fas fa-user text-gray-400 mr-2"></i>
                                            ${book.author}
                                        </div>
                                    </td>
                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                        <div class="flex items-center">
                                            <i class="fas fa-tag text-gray-400 mr-2"></i>
                                            ${book.category}
                                        </div>
                                    </td>
                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                        <div class="flex items-center">
                                            <i class="fas fa-map-marker-alt text-gray-400 mr-2"></i>
                                            ${book.location}
                                        </div>
                                    </td>
                                    <td class="px-6 py-4 whitespace-nowrap">
                                        <c:choose>
                                            <c:when test="${book.status == 'AVAILABLE'}">
                                                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800 animate-pulse">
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
                                        </c:choose>
                                    </td>
                                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                        <div class="flex space-x-2">
                                            <c:if test="${book.status == 'AVAILABLE' && currentUser.role == 'STUDENT'}">
                                                <button onclick="reserveBook(${book.id})"
                                                        class="inline-flex items-center px-3 py-1 border border-transparent text-xs font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 transition-all duration-200 transform hover:scale-105 hover:shadow-md">
                                                    <i class="fas fa-bookmark mr-1"></i>
                                                    借阅
                                                </button>
                                            </c:if>
                                            <button onclick="viewBookDetail(${book.id})"
                                                    class="inline-flex items-center px-3 py-1 border border-gray-300 text-xs font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 transition-all duration-200 transform hover:scale-105 hover:shadow-md">
                                                <i class="fas fa-eye mr-1"></i>
                                                详情
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                
                <!-- 分页导航 -->
                <c:if test="${totalPages > 1}">
                    <div class="px-6 py-4 border-t border-gray-200 pagination-nav">
                        <div class="flex items-center justify-between">
                            <div class="flex-1 flex justify-between sm:hidden">
                                <c:if test="${hasPrevious}">
                                    <a href="?page=${currentPage - 1}${urlParams}"
                                       class="relative inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50">
                                        上一页
                                    </a>
                                </c:if>
                                <c:if test="${hasNext}">
                                    <a href="?page=${currentPage + 1}${urlParams}"
                                       class="ml-3 relative inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50">
                                        下一页
                                    </a>
                                </c:if>
                            </div>
                            <div class="hidden sm:flex-1 sm:flex sm:items-center sm:justify-between">
                                <div>
                                    <p class="text-sm text-gray-700">
                                        显示第 <span class="font-medium">${(currentPage - 1) * 10 + 1}</span> 到 
                                        <span class="font-medium">${currentPage * 10 > totalCount ? totalCount : currentPage * 10}</span> 条，
                                        共 <span class="font-medium">${totalCount}</span> 条结果
                                    </p>
                                </div>
                                <div>
                                    <nav class="relative z-0 inline-flex rounded-md shadow-sm -space-x-px">
                                        <c:if test="${hasPrevious}">
                                            <a href="?page=${currentPage - 1}${urlParams}"
                                               class="relative inline-flex items-center px-2 py-2 rounded-l-md border border-gray-300 bg-white text-sm font-medium text-gray-500 hover:bg-gray-50">
                                                <span class="sr-only">上一页</span>
                                                <i class="fas fa-chevron-left"></i>
                                            </a>
                                        </c:if>
                                        
                                        <!-- 页码 -->
                                        <c:choose>
                                            <c:when test="${totalPages <= 7}">
                                                <!-- 总页数少于等于7页，显示所有页码 -->
                                                <c:forEach begin="1" end="${totalPages}" var="pageNum">
                                                    <c:choose>
                                                        <c:when test="${pageNum == currentPage}">
                                                            <span class="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-blue-50 text-sm font-medium text-blue-600 transition-all duration-200">
                                                                ${pageNum}
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <a href="?page=${pageNum}${urlParams}"
                                                               class="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-white text-sm font-medium text-gray-700 hover:bg-gray-50 hover:text-blue-600 transition-all duration-200 transform hover:scale-105">
                                                                ${pageNum}
                                                            </a>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </c:forEach>
                                            </c:when>
                                            <c:otherwise>
                                                <!-- 总页数大于7页，智能显示页码 -->

                                                <!-- 第一页 -->
                                                <c:if test="${currentPage > 3}">
                                                    <a href="?page=1${urlParams}"
                                                       class="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-white text-sm font-medium text-gray-700 hover:bg-gray-50 hover:text-blue-600 transition-all duration-200 transform hover:scale-105">
                                                        1
                                                    </a>
                                                    <c:if test="${currentPage > 4}">
                                                        <span class="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-white text-sm font-medium text-gray-500">
                                                            ...
                                                        </span>
                                                    </c:if>
                                                </c:if>

                                                <!-- 当前页前后的页码 -->
                                                <c:set var="startPage" value="${currentPage - 2 > 1 ? currentPage - 2 : 1}" />
                                                <c:set var="endPage" value="${currentPage + 2 < totalPages ? currentPage + 2 : totalPages}" />

                                                <c:forEach begin="${startPage}" end="${endPage}" var="pageNum">
                                                    <c:choose>
                                                        <c:when test="${pageNum == currentPage}">
                                                            <span class="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-blue-50 text-sm font-medium text-blue-600 transition-all duration-200 shadow-md">
                                                                ${pageNum}
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <a href="?page=${pageNum}${urlParams}"
                                                               class="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-white text-sm font-medium text-gray-700 hover:bg-gray-50 hover:text-blue-600 transition-all duration-200 transform hover:scale-105">
                                                                ${pageNum}
                                                            </a>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </c:forEach>

                                                <!-- 最后一页 -->
                                                <c:if test="${currentPage < totalPages - 2}">
                                                    <c:if test="${currentPage < totalPages - 3}">
                                                        <span class="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-white text-sm font-medium text-gray-500">
                                                            ...
                                                        </span>
                                                    </c:if>
                                                    <a href="?page=${totalPages}${urlParams}"
                                                       class="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-white text-sm font-medium text-gray-700 hover:bg-gray-50 hover:text-blue-600 transition-all duration-200 transform hover:scale-105">
                                                        ${totalPages}
                                                    </a>
                                                </c:if>
                                            </c:otherwise>
                                        </c:choose>
                                        
                                        <c:if test="${hasNext}">
                                            <a href="?page=${currentPage + 1}${urlParams}"
                                               class="relative inline-flex items-center px-2 py-2 rounded-r-md border border-gray-300 bg-white text-sm font-medium text-gray-500 hover:bg-gray-50">
                                                <span class="sr-only">下一页</span>
                                                <i class="fas fa-chevron-right"></i>
                                            </a>
                                        </c:if>
                                    </nav>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:if>
            </div>
        </c:if>
        
        <!-- 无搜索结果时的提示 -->
        <c:if test="${empty books && (not empty searchTitle || not empty searchAuthor || not empty searchIsbn || not empty searchCategory || not empty searchKeyword)}">
            <div class="text-center py-12">
                <i class="fas fa-search text-gray-400 text-4xl mb-4"></i>
                <h3 class="text-lg font-medium text-gray-900 mb-2">未找到相关图书</h3>
                <p class="text-gray-600">请尝试调整搜索条件或使用其他关键词</p>
            </div>
        </c:if>
    </main>
    
    <!-- 引入模态框组件 -->
    <jsp:include page="../components/modal.jsp" />
    
    <script>
        // 清空表单
        function clearForm() {
            document.getElementById('title').value = '';
            document.getElementById('author').value = '';
            document.getElementById('isbn').value = '';
            document.getElementById('category').value = '';
            document.getElementById('keyword').value = '';
        }
        
        // 借阅图书
        function reserveBook(bookId) {
            showConfirm('确认借阅', '确定要借阅这本图书吗？<br><small class="text-gray-600">系统将根据您的借阅状态自动批准或提交审批</small>', function() {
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
                        // 检查是否为自动批准
                        if (data.message.includes('自动批准') || data.message.includes('借阅成功')) {
                            showSuccess('🎉 ' + data.message, function() {
                                location.reload(); // 刷新页面以更新图书状态
                            });
                        } else {
                            showSuccess('📋 ' + data.message, function() {
                                location.reload(); // 刷新页面以更新图书状态
                            });
                        }
                    } else {
                        showError('预约失败', data.message);
                    }
                })
                .catch(error => {
                    showError('预约失败', '网络错误，请稍后重试');
                });
            });
        }
        
        // 查看图书详情
        function viewBookDetail(bookId) {
            window.location.href = '${pageContext.request.contextPath}/books/search/detail?id=' + bookId;
        }
    </script>
    
    <!-- Font Awesome图标库 -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</body>
</html>
