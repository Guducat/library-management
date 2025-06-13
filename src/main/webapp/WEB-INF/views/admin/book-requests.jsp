<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>购书请求管理 - 图书管理系统</title>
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
        <!-- 成功/错误消息 -->
        <c:if test="${not empty sessionScope.successMessage}">
            <div class="mx-4 mb-4 bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded">
                <i class="fas fa-check-circle mr-2"></i>${sessionScope.successMessage}
                <c:remove var="successMessage" scope="session" />
            </div>
        </c:if>
        <c:if test="${not empty sessionScope.errorMessage}">
            <div class="mx-4 mb-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                <i class="fas fa-exclamation-circle mr-2"></i>${sessionScope.errorMessage}
                <c:remove var="errorMessage" scope="session" />
            </div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="mx-4 mb-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                <i class="fas fa-exclamation-circle mr-2"></i>${error}
            </div>
        </c:if>
        
        <!-- 页面标题 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white overflow-hidden shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <div class="flex items-center">
                        <div class="flex-shrink-0">
                            <div class="h-12 w-12 rounded-full bg-purple-500 flex items-center justify-center">
                                <i class="fas fa-tasks text-white text-lg"></i>
                            </div>
                        </div>
                        <div class="ml-4">
                            <h1 class="text-2xl font-bold text-gray-900">购书请求管理</h1>
                            <p class="text-gray-600">管理和处理学生的购书申请</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 搜索和筛选 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <h3 class="text-lg leading-6 font-medium text-gray-900 mb-4">
                        <i class="fas fa-search mr-2"></i>搜索和筛选
                    </h3>
                    
                    <form method="get" action="${pageContext.request.contextPath}/book-requests/admin" class="space-y-4">
                        <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
                            <!-- 书名搜索 -->
                            <div>
                                <label for="title" class="block text-sm font-medium text-gray-700">书名</label>
                                <input type="text" id="title" name="title" value="${searchTitle}"
                                       class="mt-1 focus:ring-purple-500 focus:border-purple-500 block w-full shadow-sm sm:text-sm border-gray-300 rounded-md"
                                       placeholder="搜索书名">
                            </div>
                            
                            <!-- 作者搜索 -->
                            <div>
                                <label for="author" class="block text-sm font-medium text-gray-700">作者</label>
                                <input type="text" id="author" name="author" value="${searchAuthor}"
                                       class="mt-1 focus:ring-purple-500 focus:border-purple-500 block w-full shadow-sm sm:text-sm border-gray-300 rounded-md"
                                       placeholder="搜索作者">
                            </div>
                            
                            <!-- 出版社搜索 -->
                            <div>
                                <label for="publisher" class="block text-sm font-medium text-gray-700">出版社</label>
                                <input type="text" id="publisher" name="publisher" value="${searchPublisher}"
                                       class="mt-1 focus:ring-purple-500 focus:border-purple-500 block w-full shadow-sm sm:text-sm border-gray-300 rounded-md"
                                       placeholder="搜索出版社">
                            </div>
                            
                            <!-- 状态筛选 -->
                            <div>
                                <label for="status" class="block text-sm font-medium text-gray-700">状态</label>
                                <select id="status" name="status"
                                        class="mt-1 block w-full pl-3 pr-10 py-2 text-base border-gray-300 focus:outline-none focus:ring-purple-500 focus:border-purple-500 sm:text-sm rounded-md">
                                    <option value="">全部状态</option>
                                    <option value="PENDING" ${searchStatus == 'PENDING' ? 'selected' : ''}>待处理</option>
                                    <option value="APPROVED" ${searchStatus == 'APPROVED' ? 'selected' : ''}>已批准</option>
                                    <option value="REJECTED" ${searchStatus == 'REJECTED' ? 'selected' : ''}>已拒绝</option>
                                    <option value="PURCHASED" ${searchStatus == 'PURCHASED' ? 'selected' : ''}>已采购</option>
                                </select>
                            </div>
                        </div>
                        
                        <div class="flex justify-end space-x-3">
                            <a href="${pageContext.request.contextPath}/book-requests/admin"
                               class="inline-flex items-center px-4 py-2 border border-gray-300 shadow-sm text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-purple-500">
                                <i class="fas fa-undo mr-2"></i>重置
                            </a>
                            <button type="submit"
                                    class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-purple-600 hover:bg-purple-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-purple-500">
                                <i class="fas fa-search mr-2"></i>搜索
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
        
        <!-- 申请列表 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <div class="flex items-center justify-between mb-6">
                        <h3 class="text-lg leading-6 font-medium text-gray-900">
                            <i class="fas fa-list mr-2"></i>申请列表
                        </h3>
                        <c:if test="${not empty searchResult}">
                            <span class="text-sm text-gray-500">
                                共 ${searchResult.totalCount} 条记录，第 ${searchResult.currentPage} / ${searchResult.totalPages} 页
                            </span>
                        </c:if>
                    </div>
                    
                    <c:if test="${not empty requests}">
                        <div class="space-y-4">
                            <c:forEach var="request" items="${requests}" varStatus="status">
                                <div class="border border-gray-200 rounded-lg p-4 hover:shadow-md transition-shadow duration-200">
                                    <div class="flex items-start justify-between">
                                        <div class="flex-1">
                                            <div class="flex items-center space-x-3">
                                                <h4 class="text-lg font-medium text-gray-900">${request.title}</h4>
                                                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium
                                                    <c:choose>
                                                        <c:when test="${request.status == 'PENDING'}">bg-yellow-100 text-yellow-800</c:when>
                                                        <c:when test="${request.status == 'APPROVED'}">bg-green-100 text-green-800</c:when>
                                                        <c:when test="${request.status == 'REJECTED'}">bg-red-100 text-red-800</c:when>
                                                        <c:when test="${request.status == 'PURCHASED'}">bg-blue-100 text-blue-800</c:when>
                                                    </c:choose>">
                                                    ${request.statusDisplayName}
                                                </span>
                                            </div>
                                            <div class="mt-2 grid grid-cols-1 gap-2 sm:grid-cols-2">
                                                <div class="space-y-1">
                                                    <p class="text-sm text-gray-600">
                                                        <i class="fas fa-user mr-1"></i>作者：${request.author}
                                                    </p>
                                                    <p class="text-sm text-gray-600">
                                                        <i class="fas fa-building mr-1"></i>出版社：${request.publisher}
                                                    </p>
                                                    <c:if test="${not empty request.isbn}">
                                                        <p class="text-sm text-gray-600">
                                                            <i class="fas fa-barcode mr-1"></i>ISBN：${request.isbn}
                                                        </p>
                                                    </c:if>
                                                </div>
                                                <div class="space-y-1">
                                                    <p class="text-sm text-gray-600">
                                                        <i class="fas fa-user-graduate mr-1"></i>申请人：${request.user.name} (${request.user.studentId})
                                                    </p>
                                                    <p class="text-sm text-gray-500">
                                                        <i class="fas fa-clock mr-1"></i>申请时间：${request.formattedRequestTime}
                                                    </p>
                                                    <c:if test="${not empty request.processTime}">
                                                        <p class="text-sm text-gray-500">
                                                            <i class="fas fa-check mr-1"></i>处理时间：${request.formattedProcessTime}
                                                        </p>
                                                    </c:if>
                                                    <c:if test="${not empty request.processor}">
                                                        <p class="text-sm text-gray-500">
                                                            <i class="fas fa-user-tie mr-1"></i>处理人：${request.processor.name}
                                                        </p>
                                                    </c:if>
                                                </div>
                                            </div>
                                            <c:if test="${not empty request.adminComment}">
                                                <div class="mt-3 p-2 bg-gray-50 rounded">
                                                    <p class="text-sm text-gray-700">
                                                        <i class="fas fa-comment mr-1"></i>管理员备注：${request.adminComment}
                                                    </p>
                                                </div>
                                            </c:if>
                                        </div>
                                        <div class="flex-shrink-0 ml-4">
                                            <div class="flex flex-col space-y-1">
                                                <c:if test="${request.status == 'PENDING'}">
                                                    <button onclick="processRequest(${request.id}, '${request.title}')"
                                                            class="inline-flex items-center px-3 py-1 border border-purple-300 shadow-sm text-xs font-medium rounded text-purple-700 bg-purple-50 hover:bg-purple-100 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-purple-500">
                                                        <i class="fas fa-cog mr-1"></i>处理
                                                    </button>
                                                </c:if>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                        
                        <!-- 分页 -->
                        <c:if test="${not empty searchResult and searchResult.totalPages > 1}">
                            <div class="mt-6 flex items-center justify-between">
                                <div class="flex-1 flex justify-between sm:hidden">
                                    <c:if test="${searchResult.hasPrevious}">
                                        <a href="?page=${searchResult.currentPage - 1}&title=${searchTitle}&author=${searchAuthor}&publisher=${searchPublisher}&status=${searchStatus}"
                                           class="relative inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50">
                                            上一页
                                        </a>
                                    </c:if>
                                    <c:if test="${searchResult.hasNext}">
                                        <a href="?page=${searchResult.currentPage + 1}&title=${searchTitle}&author=${searchAuthor}&publisher=${searchPublisher}&status=${searchStatus}"
                                           class="ml-3 relative inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50">
                                            下一页
                                        </a>
                                    </c:if>
                                </div>
                                <div class="hidden sm:flex-1 sm:flex sm:items-center sm:justify-between">
                                    <div>
                                        <p class="text-sm text-gray-700">
                                            显示第 <span class="font-medium">${(searchResult.currentPage - 1) * searchResult.pageSize + 1}</span> 到 
                                            <span class="font-medium">${searchResult.currentPage * searchResult.pageSize > searchResult.totalCount ? searchResult.totalCount : searchResult.currentPage * searchResult.pageSize}</span> 条，
                                            共 <span class="font-medium">${searchResult.totalCount}</span> 条记录
                                        </p>
                                    </div>
                                    <div>
                                        <nav class="relative z-0 inline-flex rounded-md shadow-sm -space-x-px" aria-label="Pagination">
                                            <c:if test="${searchResult.hasPrevious}">
                                                <a href="?page=${searchResult.currentPage - 1}&title=${searchTitle}&author=${searchAuthor}&publisher=${searchPublisher}&status=${searchStatus}"
                                                   class="relative inline-flex items-center px-2 py-2 rounded-l-md border border-gray-300 bg-white text-sm font-medium text-gray-500 hover:bg-gray-50">
                                                    <i class="fas fa-chevron-left"></i>
                                                </a>
                                            </c:if>
                                            
                                            <c:forEach begin="1" end="${searchResult.totalPages}" var="pageNum">
                                                <c:choose>
                                                    <c:when test="${pageNum == searchResult.currentPage}">
                                                        <span class="relative inline-flex items-center px-4 py-2 border border-purple-500 bg-purple-50 text-sm font-medium text-purple-600">
                                                            ${pageNum}
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <a href="?page=${pageNum}&title=${searchTitle}&author=${searchAuthor}&publisher=${searchPublisher}&status=${searchStatus}"
                                                           class="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-white text-sm font-medium text-gray-700 hover:bg-gray-50">
                                                            ${pageNum}
                                                        </a>
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:forEach>
                                            
                                            <c:if test="${searchResult.hasNext}">
                                                <a href="?page=${searchResult.currentPage + 1}&title=${searchTitle}&author=${searchAuthor}&publisher=${searchPublisher}&status=${searchStatus}"
                                                   class="relative inline-flex items-center px-2 py-2 rounded-r-md border border-gray-300 bg-white text-sm font-medium text-gray-500 hover:bg-gray-50">
                                                    <i class="fas fa-chevron-right"></i>
                                                </a>
                                            </c:if>
                                        </nav>
                                    </div>
                                </div>
                            </div>
                        </c:if>
                    </c:if>
                    
                    <c:if test="${empty requests}">
                        <div class="text-center py-12">
                            <i class="fas fa-inbox text-4xl text-gray-300 mb-4"></i>
                            <h3 class="text-lg font-medium text-gray-900 mb-2">暂无申请记录</h3>
                            <p class="text-gray-500">没有找到符合条件的购书申请</p>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>
    </main>

    <!-- 处理申请模态框 -->
    <div id="processModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full hidden">
        <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
            <div class="mt-3">
                <div class="flex items-center pb-3">
                    <div class="flex-shrink-0">
                        <i class="fas fa-cog text-purple-500 text-xl"></i>
                    </div>
                    <h3 class="ml-3 text-lg font-medium text-gray-900" id="processModalTitle">处理购书申请</h3>
                </div>
                <form id="processForm" method="post" action="${pageContext.request.contextPath}/book-requests/process">
                    <input type="hidden" id="processRequestId" name="requestId">

                    <div class="mb-4">
                        <label for="processStatus" class="block text-sm font-medium text-gray-700 mb-2">处理结果</label>
                        <select id="processStatus" name="status" required
                                class="block w-full pl-3 pr-10 py-2 text-base border-gray-300 focus:outline-none focus:ring-purple-500 focus:border-purple-500 sm:text-sm rounded-md">
                            <option value="">请选择处理结果</option>
                            <option value="APPROVED">批准申请</option>
                            <option value="REJECTED">拒绝申请</option>
                            <option value="PURCHASED">已采购</option>
                        </select>
                    </div>

                    <div class="mb-4">
                        <label for="adminComment" class="block text-sm font-medium text-gray-700 mb-2">备注说明</label>
                        <textarea id="adminComment" name="adminComment" rows="3"
                                  class="shadow-sm focus:ring-purple-500 focus:border-purple-500 block w-full sm:text-sm border-gray-300 rounded-md"
                                  placeholder="请输入处理说明或备注信息（可选）"></textarea>
                    </div>

                    <div class="flex justify-end space-x-3">
                        <button type="button" onclick="hideProcessModal()"
                                class="inline-flex items-center px-4 py-2 border border-gray-300 shadow-sm text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-purple-500">
                            取消
                        </button>
                        <button type="submit"
                                class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-purple-600 hover:bg-purple-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-purple-500">
                            <i class="fas fa-check mr-2"></i>确认处理
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- 模态框组件 -->
    <jsp:include page="../components/modal.jsp" />

    <script>
        // 页面加载完成后的初始化
        document.addEventListener('DOMContentLoaded', function() {
            console.log('购书请求管理页面加载完成');
        });

        // 处理申请
        function processRequest(requestId, title) {
            document.getElementById('processRequestId').value = requestId;
            document.getElementById('processModalTitle').textContent = '处理申请：' + title;
            document.getElementById('processStatus').value = '';
            document.getElementById('adminComment').value = '';
            document.getElementById('processModal').classList.remove('hidden');
        }

        // 隐藏处理模态框
        function hideProcessModal() {
            document.getElementById('processModal').classList.add('hidden');
        }

        // 处理表单提交
        document.getElementById('processForm').addEventListener('submit', function(e) {
            const status = document.getElementById('processStatus').value;
            if (!status) {
                e.preventDefault();
                showError('验证失败', '请选择处理结果');
                return false;
            }

            e.preventDefault();
            const statusText = document.getElementById('processStatus').selectedOptions[0].text;
            showConfirm('确认处理', '确定要将此申请标记为"' + statusText + '"吗？', function() {
                document.getElementById('processForm').submit();
            });
        });

        // 点击模态框外部关闭
        document.getElementById('processModal').addEventListener('click', function(e) {
            if (e.target === this) {
                hideProcessModal();
            }
        });

        // ESC键关闭模态框
        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape') {
                hideProcessModal();
            }
        });
    </script>
</body>
</html>
