<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>我的购书申请 - 图书管理系统</title>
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
        
        <!-- 页面标题和操作 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white overflow-hidden shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <div class="flex items-center justify-between">
                        <div class="flex items-center">
                            <div class="flex-shrink-0">
                                <div class="h-12 w-12 rounded-full bg-blue-500 flex items-center justify-center">
                                    <i class="fas fa-list-alt text-white text-lg"></i>
                                </div>
                            </div>
                            <div class="ml-4">
                                <h1 class="text-2xl font-bold text-gray-900">我的购书申请</h1>
                                <p class="text-gray-600">查看和管理您的购书申请记录</p>
                            </div>
                        </div>
                        <div>
                            <a href="${pageContext.request.contextPath}/book-requests/add"
                               class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                                <i class="fas fa-plus mr-2"></i>新建申请
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 统计信息 -->
        <c:if test="${not empty stats}">
            <div class="px-4 py-6 sm:px-0">
                <div class="bg-white shadow rounded-lg">
                    <div class="px-4 py-5 sm:p-6">
                        <h3 class="text-lg leading-6 font-medium text-gray-900 mb-4">
                            <i class="fas fa-chart-bar mr-2"></i>申请统计
                        </h3>
                        <div class="grid grid-cols-1 gap-6 sm:grid-cols-5">
                            <div class="text-center">
                                <div class="text-3xl font-bold text-gray-600">${stats.totalRequests}</div>
                                <div class="text-sm text-gray-500">总申请数</div>
                            </div>
                            <div class="text-center">
                                <div class="text-3xl font-bold text-yellow-600">${stats.pendingRequests}</div>
                                <div class="text-sm text-gray-500">待处理</div>
                            </div>
                            <div class="text-center">
                                <div class="text-3xl font-bold text-green-600">${stats.approvedRequests}</div>
                                <div class="text-sm text-gray-500">已批准</div>
                            </div>
                            <div class="text-center">
                                <div class="text-3xl font-bold text-red-600">${stats.rejectedRequests}</div>
                                <div class="text-sm text-gray-500">已拒绝</div>
                            </div>
                            <div class="text-center">
                                <div class="text-3xl font-bold text-blue-600">${stats.purchasedRequests}</div>
                                <div class="text-sm text-gray-500">已采购</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>
        
        <!-- 申请列表 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <h3 class="text-lg leading-6 font-medium text-gray-900 mb-6">
                        <i class="fas fa-book mr-2"></i>申请记录
                    </h3>
                    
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
                                            <div class="mt-2 space-y-1">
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
                                                <p class="text-sm text-gray-500">
                                                    <i class="fas fa-clock mr-1"></i>申请时间：${request.formattedRequestTime}
                                                </p>
                                                <c:if test="${not empty request.processTime}">
                                                    <p class="text-sm text-gray-500">
                                                        <i class="fas fa-check mr-1"></i>处理时间：${request.formattedProcessTime}
                                                    </p>
                                                </c:if>
                                                <c:if test="${not empty request.adminComment}">
                                                    <div class="mt-2 p-2 bg-gray-50 rounded">
                                                        <p class="text-sm text-gray-700">
                                                            <i class="fas fa-comment mr-1"></i>管理员备注：${request.adminComment}
                                                        </p>
                                                    </div>
                                                </c:if>
                                            </div>
                                        </div>
                                        <div class="flex-shrink-0 ml-4">
                                            <div class="flex space-x-2">
                                                <a href="${pageContext.request.contextPath}/book-requests/view?id=${request.id}"
                                                   class="inline-flex items-center px-3 py-1 border border-gray-300 shadow-sm text-xs font-medium rounded text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                                                    <i class="fas fa-eye mr-1"></i>查看
                                                </a>
                                                <c:if test="${request.status == 'PENDING'}">
                                                    <button onclick="deleteRequest(${request.id})"
                                                            class="inline-flex items-center px-3 py-1 border border-red-300 shadow-sm text-xs font-medium rounded text-red-700 bg-red-50 hover:bg-red-100 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500">
                                                        <i class="fas fa-trash mr-1"></i>删除
                                                    </button>
                                                </c:if>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>
                    
                    <c:if test="${empty requests}">
                        <div class="text-center py-12">
                            <i class="fas fa-inbox text-4xl text-gray-300 mb-4"></i>
                            <h3 class="text-lg font-medium text-gray-900 mb-2">暂无申请记录</h3>
                            <p class="text-gray-500 mb-6">您还没有提交过购书申请</p>
                            <a href="${pageContext.request.contextPath}/book-requests/add"
                               class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-blue-600 bg-blue-50 hover:bg-blue-100 transition-colors duration-200">
                                <i class="fas fa-plus mr-2"></i>提交第一个申请
                            </a>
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
            console.log('购书申请列表页面加载完成');
        });
        
        // 删除申请
        function deleteRequest(requestId) {
            showConfirm('确认删除', '确定要删除这个购书申请吗？删除后无法恢复。', function() {
                // 创建表单并提交
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = '${pageContext.request.contextPath}/book-requests/delete';
                
                const requestIdInput = document.createElement('input');
                requestIdInput.type = 'hidden';
                requestIdInput.name = 'requestId';
                requestIdInput.value = requestId;
                
                form.appendChild(requestIdInput);
                document.body.appendChild(form);
                form.submit();
            });
        }
    </script>
</body>
</html>
