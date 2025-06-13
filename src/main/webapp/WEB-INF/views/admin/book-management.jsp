<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>图书管理 - 图书管理系统</title>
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
        <!-- 页面标题和操作按钮 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="flex justify-between items-center">
                <h1 class="text-3xl font-bold text-gray-900">图书管理</h1>
                <div class="flex space-x-2">
                    <a href="${pageContext.request.contextPath}/admin/books/add" 
                       class="px-4 py-2 bg-green-600 text-white rounded-md hover:bg-green-700">
                        <i class="fas fa-plus mr-2"></i>添加图书
                    </a>
                    <button onclick="refreshPage()" class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
                        <i class="fas fa-sync-alt mr-2"></i>刷新
                    </button>
                </div>
            </div>
        </div>
        
        <!-- 成功/错误消息 -->
        <c:if test="${not empty sessionScope.successMessage}">
            <div class="mx-4 mb-4 bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded">
                ${sessionScope.successMessage}
                <c:remove var="successMessage" scope="session" />
            </div>
        </c:if>
        <c:if test="${not empty sessionScope.errorMessage}">
            <div class="mx-4 mb-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                ${sessionScope.errorMessage}
                <c:remove var="errorMessage" scope="session" />
            </div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="mx-4 mb-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                ${error}
            </div>
        </c:if>
        
        <!-- 搜索表单 -->
        <div class="px-4 mb-6">
            <div class="bg-white shadow rounded-lg p-6">
                <div class="flex justify-between items-center mb-4">
                    <h3 class="text-lg font-medium text-gray-900">
                        <i class="fas fa-search mr-2 text-indigo-500"></i>
                        搜索图书
                    </h3>
                    <button type="button" onclick="toggleAdvancedSearch()"
                            class="text-sm text-indigo-600 hover:text-indigo-800 flex items-center">
                        <i class="fas fa-cog mr-1"></i>
                        <span id="advancedToggleText">高级搜索</span>
                    </button>
                </div>

                <form method="GET" action="${pageContext.request.contextPath}/admin/books" id="searchForm">
                    <!-- 基础搜索 -->
                    <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-4">
                        <div>
                            <label for="title" class="block text-sm font-medium text-gray-700">书名</label>
                            <input type="text" id="title" name="title" value="${searchTitle}"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="输入书名进行搜索">
                        </div>
                        <div>
                            <label for="author" class="block text-sm font-medium text-gray-700">作者</label>
                            <input type="text" id="author" name="author" value="${searchAuthor}"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="输入作者姓名">
                        </div>
                        <div>
                            <label for="category" class="block text-sm font-medium text-gray-700">分类</label>
                            <select id="category" name="category"
                                    class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                                <option value="">全部分类</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat}" ${cat == searchCategory ? 'selected' : ''}>${cat}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div>
                            <label for="keyword" class="block text-sm font-medium text-gray-700">关键词</label>
                            <input type="text" id="keyword" name="keyword" value="${searchKeyword}"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="全文搜索">
                        </div>
                    </div>

                    <!-- 高级搜索选项 -->
                    <div id="advancedSearch" class="hidden border-t border-gray-200 pt-4">
                        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
                            <div>
                                <label for="isbn" class="block text-sm font-medium text-gray-700">ISBN</label>
                                <input type="text" id="isbn" name="isbn" value="${searchIsbn}"
                                       class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                       placeholder="输入ISBN号码">
                            </div>
                            <div>
                                <label for="publisher" class="block text-sm font-medium text-gray-700">出版社</label>
                                <input type="text" id="publisher" name="publisher" value="${searchPublisher}"
                                       class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                       placeholder="输入出版社名称">
                            </div>
                            <div>
                                <label for="location" class="block text-sm font-medium text-gray-700">书架位置</label>
                                <input type="text" id="location" name="location" value="${searchLocation}"
                                       class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                       placeholder="输入书架位置">
                            </div>
                        </div>
                        <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
                            <div>
                                <label for="publishYearFrom" class="block text-sm font-medium text-gray-700">出版年份（从）</label>
                                <input type="number" id="publishYearFrom" name="publishYearFrom" value="${searchPublishYearFrom}"
                                       class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                       placeholder="例如：2000" min="1000" max="2030">
                            </div>
                            <div>
                                <label for="publishYearTo" class="block text-sm font-medium text-gray-700">出版年份（到）</label>
                                <input type="number" id="publishYearTo" name="publishYearTo" value="${searchPublishYearTo}"
                                       class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                       placeholder="例如：2023" min="1000" max="2030">
                            </div>
                            <div>
                                <label for="priceFrom" class="block text-sm font-medium text-gray-700">价格（从）</label>
                                <input type="number" id="priceFrom" name="priceFrom" value="${searchPriceFrom}"
                                       class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                       placeholder="例如：10.00" min="0" step="0.01">
                            </div>
                            <div>
                                <label for="priceTo" class="block text-sm font-medium text-gray-700">价格（到）</label>
                                <input type="number" id="priceTo" name="priceTo" value="${searchPriceTo}"
                                       class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                       placeholder="例如：100.00" min="0" step="0.01">
                            </div>
                        </div>
                    </div>

                    <!-- 搜索按钮 -->
                    <div class="flex justify-between items-center pt-4">
                        <div class="text-sm text-gray-500">
                            <i class="fas fa-info-circle mr-1"></i>
                            支持模糊搜索和多条件组合搜索
                        </div>
                        <div class="flex space-x-2">
                            <button type="submit" class="px-6 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2 transition-colors">
                                <i class="fas fa-search mr-2"></i>搜索
                            </button>
                            <a href="${pageContext.request.contextPath}/admin/books"
                               class="px-6 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 transition-colors">
                                <i class="fas fa-times mr-2"></i>清除
                            </a>
                        </div>
                    </div>
                </form>
            </div>
        </div>
        
        <!-- 图书列表 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow overflow-hidden sm:rounded-md">
                <div class="px-4 py-5 sm:p-6">
                    <div class="flex justify-between items-center mb-4">
                        <h3 class="text-lg leading-6 font-medium text-gray-900">
                            图书列表
                            <c:if test="${not empty searchResult}">
                                <span class="text-sm text-gray-500">
                                    (共 ${searchResult.totalCount} 本图书，第 ${searchResult.currentPage}/${searchResult.totalPages} 页)
                                </span>
                            </c:if>
                        </h3>
                    </div>
                    
                    <c:choose>
                        <c:when test="${not empty books}">
                            <div class="overflow-x-auto">
                                <table class="min-w-full divide-y divide-gray-200">
                                    <thead class="bg-gray-50">
                                        <tr>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                图书信息
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                出版信息
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                分类/位置
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                价格/页数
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
                                        <c:forEach var="book" items="${books}">
                                            <tr class="hover:bg-gray-50">
                                                <td class="px-6 py-4">
                                                    <div class="flex items-center">
                                                        <div class="flex-shrink-0 h-12 w-12">
                                                            <div class="h-12 w-12 rounded-lg bg-indigo-500 flex items-center justify-center">
                                                                <i class="fas fa-book text-white text-lg"></i>
                                                            </div>
                                                        </div>
                                                        <div class="ml-4">
                                                            <div class="text-sm font-medium text-gray-900 mb-1">${book.title}</div>
                                                            <div class="text-xs text-gray-500">
                                                                <div>作者：${book.author}</div>
                                                                <c:if test="${not empty book.isbn}">
                                                                    <div>ISBN：${book.isbn}</div>
                                                                </c:if>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </td>
                                                <td class="px-6 py-4">
                                                    <div class="text-sm text-gray-900">
                                                        <c:if test="${not empty book.publisher}">
                                                            <div class="mb-1">
                                                                <i class="fas fa-building text-gray-400 mr-1"></i>
                                                                ${book.publisher}
                                                            </div>
                                                        </c:if>
                                                        <c:if test="${not empty book.publishYear}">
                                                            <div class="text-xs text-gray-500">
                                                                <i class="fas fa-calendar-alt text-gray-400 mr-1"></i>
                                                                ${book.publishYear}年
                                                            </div>
                                                        </c:if>
                                                    </div>
                                                </td>
                                                <td class="px-6 py-4">
                                                    <div class="text-sm">
                                                        <div class="mb-1">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                                                ${book.category}
                                                            </span>
                                                        </div>
                                                        <div class="text-xs text-gray-500">
                                                            <i class="fas fa-map-marker-alt text-gray-400 mr-1"></i>
                                                            ${book.location}
                                                        </div>
                                                    </div>
                                                </td>
                                                <td class="px-6 py-4">
                                                    <div class="text-sm">
                                                        <c:if test="${not empty book.price}">
                                                            <div class="text-green-600 font-medium mb-1">
                                                                <i class="fas fa-tag text-gray-400 mr-1"></i>
                                                                ¥${book.price}
                                                            </div>
                                                        </c:if>
                                                        <c:if test="${not empty book.pages}">
                                                            <div class="text-xs text-gray-500">
                                                                <i class="fas fa-file-alt text-gray-400 mr-1"></i>
                                                                ${book.pages}页
                                                            </div>
                                                        </c:if>
                                                    </div>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap">
                                                    <c:choose>
                                                        <c:when test="${book.status == 'AVAILABLE'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                                <i class="fas fa-check-circle mr-1"></i>可借阅
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${book.status == 'BORROWED'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                                                                <i class="fas fa-user mr-1"></i>已借出
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${book.status == 'RESERVED'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800">
                                                                <i class="fas fa-clock mr-1"></i>已预约
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${book.status == 'DAMAGED'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                                                                <i class="fas fa-exclamation-triangle mr-1"></i>已损毁
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-800">
                                                                ${book.status}
                                                            </span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                                    <div class="flex space-x-2">
                                                        <!-- 查看详情按钮 -->
                                                        <a href="${pageContext.request.contextPath}/admin/books/view?id=${book.id}" 
                                                           class="text-indigo-600 hover:text-indigo-900">
                                                            <i class="fas fa-eye"></i> 详情
                                                        </a>
                                                        
                                                        <!-- 编辑按钮 -->
                                                        <a href="${pageContext.request.contextPath}/admin/books/edit?id=${book.id}" 
                                                           class="text-blue-600 hover:text-blue-900">
                                                            <i class="fas fa-edit"></i> 编辑
                                                        </a>
                                                        
                                                        <!-- 状态切换按钮 -->
                                                        <c:if test="${book.status == 'AVAILABLE'}">
                                                            <button onclick="updateBookStatus(${book.id}, 'RESERVED')" 
                                                                    class="text-yellow-600 hover:text-yellow-900">
                                                                <i class="fas fa-clock"></i> 预约
                                                            </button>
                                                        </c:if>
                                                        <c:if test="${book.status != 'AVAILABLE'}">
                                                            <button onclick="updateBookStatus(${book.id}, 'AVAILABLE')" 
                                                                    class="text-green-600 hover:text-green-900">
                                                                <i class="fas fa-check"></i> 可借
                                                            </button>
                                                        </c:if>
                                                        
                                                        <!-- 删除按钮 -->
                                                        <button onclick="deleteBook(${book.id})" 
                                                                class="text-red-600 hover:text-red-900">
                                                            <i class="fas fa-trash"></i> 删除
                                                        </button>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                            
                            <!-- 分页导航 -->
                            <c:if test="${not empty searchResult && searchResult.totalPages > 1}">
                                <div class="mt-6 flex justify-between items-center">
                                    <div class="text-sm text-gray-700">
                                        显示第 ${(searchResult.currentPage - 1) * searchResult.pageSize + 1} 到 
                                        ${searchResult.currentPage * searchResult.pageSize > searchResult.totalCount ? searchResult.totalCount : searchResult.currentPage * searchResult.pageSize} 
                                        条，共 ${searchResult.totalCount} 条记录
                                    </div>
                                    <div class="flex space-x-1">
                                        <c:if test="${searchResult.currentPage > 1}">
                                            <a href="?page=${searchResult.currentPage - 1}&title=${searchTitle}&author=${searchAuthor}&category=${searchCategory}&keyword=${searchKeyword}" 
                                               class="px-3 py-2 text-sm bg-white border border-gray-300 rounded-md hover:bg-gray-50">
                                                上一页
                                            </a>
                                        </c:if>
                                        
                                        <c:forEach begin="1" end="${searchResult.totalPages}" var="pageNum">
                                            <c:if test="${pageNum <= 10 || (pageNum >= searchResult.currentPage - 2 && pageNum <= searchResult.currentPage + 2)}">
                                                <a href="?page=${pageNum}&title=${searchTitle}&author=${searchAuthor}&category=${searchCategory}&keyword=${searchKeyword}" 
                                                   class="px-3 py-2 text-sm ${pageNum == searchResult.currentPage ? 'bg-indigo-600 text-white' : 'bg-white text-gray-700 hover:bg-gray-50'} border border-gray-300 rounded-md">
                                                    ${pageNum}
                                                </a>
                                            </c:if>
                                        </c:forEach>
                                        
                                        <c:if test="${searchResult.currentPage < searchResult.totalPages}">
                                            <a href="?page=${searchResult.currentPage + 1}&title=${searchTitle}&author=${searchAuthor}&category=${searchCategory}&keyword=${searchKeyword}" 
                                               class="px-3 py-2 text-sm bg-white border border-gray-300 rounded-md hover:bg-gray-50">
                                                下一页
                                            </a>
                                        </c:if>
                                    </div>
                                </div>
                            </c:if>
                        </c:when>
                        <c:otherwise>
                            <div class="text-center py-8">
                                <i class="fas fa-book text-4xl text-gray-300 mb-4"></i>
                                <p class="text-gray-500">暂无图书数据</p>
                                <a href="${pageContext.request.contextPath}/admin/books/add" 
                                   class="mt-4 inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700">
                                    <i class="fas fa-plus mr-2"></i>
                                    添加第一本图书
                                </a>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <!-- 损毁图书管理区域 -->
        <div class="bg-white shadow rounded-lg mt-6">
            <div class="px-4 py-5 sm:p-6">
                <div class="flex items-center justify-between mb-4">
                    <h3 class="text-lg leading-6 font-medium text-gray-900">
                        <i class="fas fa-exclamation-triangle text-red-500 mr-2"></i>
                        损毁图书管理
                    </h3>
                    <div class="flex space-x-2">
                        <button onclick="checkDamagedBooks()"
                                class="inline-flex items-center px-3 py-2 border border-transparent text-sm leading-4 font-medium rounded-md text-white bg-red-600 hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500">
                            <i class="fas fa-search mr-2"></i>
                            检查损毁图书
                        </button>
                        <button onclick="loadDamagedRecords()"
                                class="inline-flex items-center px-3 py-2 border border-gray-300 text-sm leading-4 font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500">
                            <i class="fas fa-sync-alt mr-2"></i>
                            刷新列表
                        </button>
                    </div>
                </div>

                <!-- 损毁记录列表 -->
                <div id="damagedRecordsContainer" class="hidden">
                    <div class="overflow-hidden shadow ring-1 ring-black ring-opacity-5 md:rounded-lg">
                        <table class="min-w-full divide-y divide-gray-300">
                            <thead class="bg-red-50">
                                <tr>
                                    <th class="px-6 py-3 text-left text-xs font-medium text-red-700 uppercase tracking-wider">
                                        图书信息
                                    </th>
                                    <th class="px-6 py-3 text-left text-xs font-medium text-red-700 uppercase tracking-wider">
                                        借阅用户
                                    </th>
                                    <th class="px-6 py-3 text-left text-xs font-medium text-red-700 uppercase tracking-wider">
                                        借阅时间
                                    </th>
                                    <th class="px-6 py-3 text-left text-xs font-medium text-red-700 uppercase tracking-wider">
                                        应还时间
                                    </th>
                                    <th class="px-6 py-3 text-left text-xs font-medium text-red-700 uppercase tracking-wider">
                                        逾期天数
                                    </th>
                                    <th class="px-6 py-3 text-left text-xs font-medium text-red-700 uppercase tracking-wider">
                                        操作
                                    </th>
                                </tr>
                            </thead>
                            <tbody id="damagedRecordsBody" class="bg-white divide-y divide-gray-200">
                                <!-- 损毁记录将通过JavaScript动态加载 -->
                            </tbody>
                        </table>
                    </div>

                    <!-- 空状态 -->
                    <div id="noDamagedRecords" class="text-center py-8 hidden">
                        <i class="fas fa-check-circle text-green-500 text-4xl mb-4"></i>
                        <p class="text-gray-500">暂无损毁图书记录</p>
                    </div>
                </div>

                <!-- 初始状态 -->
                <div id="damagedRecordsPlaceholder" class="text-center py-8">
                    <i class="fas fa-info-circle text-blue-500 text-4xl mb-4"></i>
                    <p class="text-gray-500">点击"检查损毁图书"或"刷新列表"查看损毁记录</p>
                </div>
            </div>
        </div>
    </main>

    <!-- 模态框组件 -->
    <jsp:include page="../components/modal.jsp" />
    
    <script>
        // 刷新页面
        function refreshPage() {
            window.location.reload();
        }

        // 切换高级搜索显示
        function toggleAdvancedSearch() {
            const advancedSearch = document.getElementById('advancedSearch');
            const toggleText = document.getElementById('advancedToggleText');

            if (advancedSearch.classList.contains('hidden')) {
                advancedSearch.classList.remove('hidden');
                toggleText.textContent = '收起高级搜索';
            } else {
                advancedSearch.classList.add('hidden');
                toggleText.textContent = '高级搜索';
            }
        }

        // 页面加载时检查是否有高级搜索参数
        document.addEventListener('DOMContentLoaded', function() {
            const urlParams = new URLSearchParams(window.location.search);
            const hasAdvancedParams = urlParams.has('isbn') || urlParams.has('publisher') ||
                                     urlParams.has('location') || urlParams.has('publishYearFrom') ||
                                     urlParams.has('publishYearTo') || urlParams.has('priceFrom') ||
                                     urlParams.has('priceTo');

            if (hasAdvancedParams) {
                toggleAdvancedSearch();
            }
        });
        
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

        // 损毁图书管理功能
        function checkDamagedBooks() {
            showConfirm('确认检查', '确定要检查并标记损毁图书吗？这将自动处理超过44天未归还的图书。', function() {
                fetch('${pageContext.request.contextPath}/admin/borrows/check-damaged', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    }
                })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        showSuccess('检查完成', data.message, function() {
                            loadDamagedRecords();
                        });
                    } else {
                        showError('检查失败', data.message);
                    }
                })
                .catch(error => {
                    showError('检查失败', '网络错误，请稍后重试');
                });
            });
        }

        function loadDamagedRecords() {
            fetch('${pageContext.request.contextPath}/admin/borrows/damaged-records')
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        displayDamagedRecords(data.data);
                    } else {
                        showError('加载失败', data.message);
                    }
                })
                .catch(error => {
                    showError('加载失败', '网络错误，请稍后重试');
                });
        }

        function displayDamagedRecords(records) {
            const container = document.getElementById('damagedRecordsContainer');
            const placeholder = document.getElementById('damagedRecordsPlaceholder');
            const noRecords = document.getElementById('noDamagedRecords');
            const tbody = document.getElementById('damagedRecordsBody');

            // 隐藏占位符
            placeholder.classList.add('hidden');

            if (records && records.length > 0) {
                // 显示记录表格
                container.classList.remove('hidden');
                noRecords.classList.add('hidden');

                // 清空现有内容
                tbody.innerHTML = '';

                records.forEach(record => {
                    const row = document.createElement('tr');
                    row.className = 'hover:bg-red-50';

                    // 计算逾期天数
                    const returnDate = new Date(record.returnTime);
                    const now = new Date();
                    const overdueDays = Math.floor((now - returnDate) / (1000 * 60 * 60 * 24));

                    row.innerHTML =
                        '<td class="px-6 py-4 whitespace-nowrap">' +
                            '<div class="text-sm font-medium text-gray-900">' + (record.book ? record.book.title : '未知图书') + '</div>' +
                            '<div class="text-sm text-gray-500">ISBN: ' + (record.book ? (record.book.isbn || '无') : '无') + '</div>' +
                        '</td>' +
                        '<td class="px-6 py-4 whitespace-nowrap">' +
                            '<div class="text-sm font-medium text-gray-900">' + (record.user ? record.user.name : '未知用户') + '</div>' +
                            '<div class="text-sm text-gray-500">学号: ' + (record.user ? record.user.studentId : '无') + '</div>' +
                        '</td>' +
                        '<td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">' +
                            formatDateTime(record.borrowTime) +
                        '</td>' +
                        '<td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">' +
                            formatDateTime(record.returnTime) +
                        '</td>' +
                        '<td class="px-6 py-4 whitespace-nowrap">' +
                            '<span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">' +
                                '<i class="fas fa-exclamation-triangle mr-1"></i>' +
                                overdueDays + ' 天' +
                            '</span>' +
                        '</td>' +
                        '<td class="px-6 py-4 whitespace-nowrap text-sm font-medium">' +
                            '<div class="flex space-x-2">' +
                                '<button onclick="unlockUser(' + record.userId + ')" class="text-green-600 hover:text-green-900">' +
                                    '<i class="fas fa-unlock"></i> 解锁账户' +
                                '</button>' +
                                '<button onclick="markAsCompensated(' + record.id + ')" class="text-blue-600 hover:text-blue-900">' +
                                    '<i class="fas fa-check"></i> 标记已赔偿' +
                                '</button>' +
                            '</div>' +
                        '</td>';

                    tbody.appendChild(row);
                });
            } else {
                // 显示无记录状态
                container.classList.add('hidden');
                noRecords.classList.remove('hidden');
            }
        }

        function unlockUser(userId) {
            showConfirm('确认解锁', '确定要解锁该用户账户吗？', function() {
                fetch('${pageContext.request.contextPath}/admin/users/unlock', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded',
                    },
                    body: 'userId=' + userId
                })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        showSuccess('解锁成功', data.message);
                    } else {
                        showError('解锁失败', data.message);
                    }
                })
                .catch(error => {
                    showError('解锁失败', '网络错误，请稍后重试');
                });
            });
        }

        function markAsCompensated(recordId) {
            showConfirm('确认标记', '确定要标记该图书已赔偿吗？', function() {
                fetch('${pageContext.request.contextPath}/admin/borrows/mark-compensated', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded',
                    },
                    body: 'recordId=' + recordId
                })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        showSuccess('标记成功', data.message, function() {
                            loadDamagedRecords();
                        });
                    } else {
                        showError('标记失败', data.message);
                    }
                })
                .catch(error => {
                    showError('标记失败', '网络错误，请稍后重试');
                });
            });
        }

        function formatDateTime(dateTimeStr) {
            if (!dateTimeStr) return '无';
            const date = new Date(dateTimeStr);
            return date.toLocaleString('zh-CN', {
                year: 'numeric',
                month: '2-digit',
                day: '2-digit',
                hour: '2-digit',
                minute: '2-digit'
            });
        }
    </script>
</body>
</html>
