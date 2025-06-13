<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>我的借阅 - 图书管理系统</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
</head>
<body class="bg-gray-50">
    <!-- 引入头部组件 -->
    <jsp:include page="../components/header.jsp" />
    
    <!-- 引入标签栏组件 -->
    <jsp:include page="../components/tabbar.jsp" />
    
    <main class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        <div class="mb-6">
            <h1 class="text-2xl font-bold text-gray-900">我的借阅</h1>
            <p class="mt-1 text-sm text-gray-600">管理您的图书借阅、预约和历史记录</p>
        </div>
        
        <!-- 错误消息 -->
        <c:if test="${not empty error}">
            <div class="mb-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded relative">
                <span class="block sm:inline">${error}</span>
            </div>
        </c:if>
        
        <!-- 标签页导航 -->
        <div class="bg-white shadow rounded-lg">
            <div class="border-b border-gray-200">
                <nav class="-mb-px flex space-x-8 px-6" aria-label="Tabs">
                    <button onclick="showTab('current')" 
                            class="tab-button border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm"
                            data-tab="current">
                        <i class="fas fa-book-open mr-2"></i>当前借阅
                        <span class="ml-2 bg-blue-100 text-blue-600 py-1 px-2 rounded-full text-xs" id="current-count">
                            ${currentBorrows != null ? currentBorrows.size() : 0}
                        </span>
                    </button>
                    
                    <button onclick="showTab('reservations')" 
                            class="tab-button border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm"
                            data-tab="reservations">
                        <i class="fas fa-bookmark mr-2"></i>我的预约
                        <span class="ml-2 bg-yellow-100 text-yellow-600 py-1 px-2 rounded-full text-xs" id="reservations-count">
                            ${reservations != null ? reservations.size() : 0}
                        </span>
                    </button>
                    
                    <button onclick="showTab('history')" 
                            class="tab-button border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm"
                            data-tab="history">
                        <i class="fas fa-history mr-2"></i>借阅历史
                        <span class="ml-2 bg-gray-100 text-gray-600 py-1 px-2 rounded-full text-xs" id="history-count">
                            ${borrowHistory != null ? borrowHistory.size() : 0}
                        </span>
                    </button>
                    
                    <c:if test="${overdueRecords != null && overdueRecords.size() > 0}">
                        <button onclick="showTab('overdue')" 
                                class="tab-button border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm"
                                data-tab="overdue">
                            <i class="fas fa-exclamation-triangle mr-2"></i>逾期记录
                            <span class="ml-2 bg-red-100 text-red-600 py-1 px-2 rounded-full text-xs" id="overdue-count">
                                ${overdueRecords.size()}
                            </span>
                        </button>
                    </c:if>
                </nav>
            </div>
            
            <!-- 当前借阅标签页 -->
            <div id="current-tab" class="tab-content">
                <div class="p-6">
                    <div class="flex justify-between items-center mb-4">
                        <h2 class="text-lg font-medium text-gray-900">当前借阅</h2>
                        <button onclick="refreshCurrentBorrows()" 
                                class="text-blue-600 hover:text-blue-800 text-sm">
                            <i class="fas fa-sync-alt mr-1"></i>刷新
                        </button>
                    </div>
                    
                    <div id="current-borrows-content">
                        <c:choose>
                            <c:when test="${currentBorrows != null && currentBorrows.size() > 0}">
                                <div class="overflow-x-auto">
                                    <table class="min-w-full divide-y divide-gray-200">
                                        <thead class="bg-gray-50">
                                            <tr>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">图书信息</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">借阅时间</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">应还时间</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
                                            </tr>
                                        </thead>
                                        <tbody class="bg-white divide-y divide-gray-200">
                                            <c:forEach var="record" items="${currentBorrows}">
                                                <tr class="hover:bg-gray-50">
                                                    <td class="px-6 py-4 whitespace-nowrap">
                                                        <div>
                                                            <div class="text-sm font-medium text-gray-900">${record.book.title}</div>
                                                            <div class="text-sm text-gray-500">作者：${record.book.author}</div>
                                                        </div>
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                                        ${record.borrowTime.toString().replace('T', ' ').substring(0, 16)}
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                                        ${record.returnTime.toString().substring(0, 10)}
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap">
                                                        <c:choose>
                                                            <c:when test="${record.overdue}">
                                                                <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                                                    已逾期
                                                                </span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                                                    正常
                                                                </span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                                        <c:if test="${!record.overdue}">
                                                            <button onclick="renewBook(${record.id})"
                                                                    class="text-blue-600 hover:text-blue-900 mr-3">
                                                                续借
                                                            </button>
                                                        </c:if>
                                                        <button onclick="viewBookDetail(${record.book.id})"
                                                                class="text-gray-600 hover:text-gray-900">
                                                            详情
                                                        </button>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center py-12">
                                    <i class="fas fa-book-open text-gray-400 text-4xl mb-4"></i>
                                    <h3 class="text-lg font-medium text-gray-900 mb-2">暂无借阅记录</h3>
                                    <p class="text-gray-600">您当前没有借阅任何图书</p>
                                    <a href="${pageContext.request.contextPath}/books/search" 
                                       class="mt-4 inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700">
                                        <i class="fas fa-search mr-2"></i>去搜索图书
                                    </a>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
            
            <!-- 预约记录标签页 -->
            <div id="reservations-tab" class="tab-content hidden">
                <div class="p-6">
                    <div class="flex justify-between items-center mb-4">
                        <h2 class="text-lg font-medium text-gray-900">我的预约</h2>
                        <button onclick="refreshReservations()" 
                                class="text-blue-600 hover:text-blue-800 text-sm">
                            <i class="fas fa-sync-alt mr-1"></i>刷新
                        </button>
                    </div>
                    
                    <div id="reservations-content">
                        <c:choose>
                            <c:when test="${reservations != null && reservations.size() > 0}">
                                <div class="overflow-x-auto">
                                    <table class="min-w-full divide-y divide-gray-200">
                                        <thead class="bg-gray-50">
                                            <tr>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">图书信息</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">预约时间</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
                                            </tr>
                                        </thead>
                                        <tbody class="bg-white divide-y divide-gray-200">
                                            <c:forEach var="record" items="${reservations}">
                                                <tr class="hover:bg-gray-50">
                                                    <td class="px-6 py-4 whitespace-nowrap">
                                                        <div>
                                                            <div class="text-sm font-medium text-gray-900">${record.book.title}</div>
                                                            <div class="text-sm text-gray-500">作者：${record.book.author}</div>
                                                        </div>
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                                        ${record.reserveTime.toString().replace('T', ' ').substring(0, 16)}
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap">
                                                        <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                                                            已预约
                                                        </span>
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                                        <button onclick="cancelReservation(${record.id})"
                                                                class="text-red-600 hover:text-red-900 mr-3">
                                                            取消预约
                                                        </button>
                                                        <button onclick="viewBookDetail(${record.book.id})"
                                                                class="text-gray-600 hover:text-gray-900">
                                                            详情
                                                        </button>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center py-12">
                                    <i class="fas fa-bookmark text-gray-400 text-4xl mb-4"></i>
                                    <h3 class="text-lg font-medium text-gray-900 mb-2">暂无预约记录</h3>
                                    <p class="text-gray-600">您当前没有预约任何图书</p>
                                    <a href="${pageContext.request.contextPath}/books/search" 
                                       class="mt-4 inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700">
                                        <i class="fas fa-search mr-2"></i>去搜索图书
                                    </a>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
            
            <!-- 借阅历史标签页 -->
            <div id="history-tab" class="tab-content hidden">
                <div class="p-6">
                    <div class="flex justify-between items-center mb-4">
                        <h2 class="text-lg font-medium text-gray-900">借阅历史</h2>
                        <button onclick="refreshHistory()" 
                                class="text-blue-600 hover:text-blue-800 text-sm">
                            <i class="fas fa-sync-alt mr-1"></i>刷新
                        </button>
                    </div>
                    
                    <div id="history-content">
                        <c:choose>
                            <c:when test="${borrowHistory != null && borrowHistory.size() > 0}">
                                <div class="overflow-x-auto">
                                    <table class="min-w-full divide-y divide-gray-200">
                                        <thead class="bg-gray-50">
                                            <tr>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">图书信息</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">借阅时间</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">归还时间</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
                                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
                                            </tr>
                                        </thead>
                                        <tbody class="bg-white divide-y divide-gray-200">
                                            <c:forEach var="record" items="${borrowHistory}">
                                                <tr class="hover:bg-gray-50">
                                                    <td class="px-6 py-4 whitespace-nowrap">
                                                        <div>
                                                            <div class="text-sm font-medium text-gray-900">${record.book.title}</div>
                                                            <div class="text-sm text-gray-500">作者：${record.book.author}</div>
                                                        </div>
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                                        ${record.borrowTime.toString().substring(0, 10)}
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                                        ${record.actualReturnTime.toString().substring(0, 10)}
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap">
                                                        <c:choose>
                                                            <c:when test="${record.isDamaged}">
                                                                <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                                                    损坏
                                                                </span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                                                    正常归还
                                                                </span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                                        <button onclick="viewBookDetail(${record.book.id})"
                                                                class="text-gray-600 hover:text-gray-900">
                                                            详情
                                                        </button>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center py-12">
                                    <i class="fas fa-history text-gray-400 text-4xl mb-4"></i>
                                    <h3 class="text-lg font-medium text-gray-900 mb-2">暂无借阅历史</h3>
                                    <p class="text-gray-600">您还没有借阅过任何图书</p>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
            
            <!-- 逾期记录标签页 -->
            <c:if test="${overdueRecords != null && overdueRecords.size() > 0}">
                <div id="overdue-tab" class="tab-content hidden">
                    <div class="p-6">
                        <div class="flex justify-between items-center mb-4">
                            <h2 class="text-lg font-medium text-gray-900">逾期记录</h2>
                            <div class="text-sm text-red-600">
                                <i class="fas fa-exclamation-triangle mr-1"></i>
                                请尽快处理逾期图书
                            </div>
                        </div>
                        
                        <div class="overflow-x-auto">
                            <table class="min-w-full divide-y divide-gray-200">
                                <thead class="bg-gray-50">
                                    <tr>
                                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">图书信息</th>
                                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">应还时间</th>
                                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">逾期天数</th>
                                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
                                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
                                    </tr>
                                </thead>
                                <tbody class="bg-white divide-y divide-gray-200">
                                    <c:forEach var="record" items="${overdueRecords}">
                                        <tr class="hover:bg-gray-50">
                                            <td class="px-6 py-4 whitespace-nowrap">
                                                <div>
                                                    <div class="text-sm font-medium text-gray-900">${record.book.title}</div>
                                                    <div class="text-sm text-gray-500">作者：${record.book.author}</div>
                                                </div>
                                            </td>
                                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                                ${record.returnTime.toString().substring(0, 10)}
                                            </td>
                                            <td class="px-6 py-4 whitespace-nowrap text-sm text-red-600 font-medium">
                                                <!-- 这里需要计算逾期天数，暂时显示为逾期 -->
                                                逾期
                                            </td>
                                            <td class="px-6 py-4 whitespace-nowrap">
                                                <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                                    逾期未还
                                                </span>
                                            </td>
                                            <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                                <button onclick="viewBookDetail(${record.book.id})"
                                                        class="text-gray-600 hover:text-gray-900">
                                                    详情
                                                </button>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </c:if>
        </div>
    </main>
    
    <!-- 引入模态框组件 -->
    <jsp:include page="../components/modal.jsp" />
    
    <script>
        // 标签页切换
        function showTab(tabName) {
            // 隐藏所有标签页内容
            document.querySelectorAll('.tab-content').forEach(tab => {
                tab.classList.add('hidden');
            });
            
            // 重置所有标签按钮样式
            document.querySelectorAll('.tab-button').forEach(button => {
                button.classList.remove('border-blue-500', 'text-blue-600');
                button.classList.add('border-transparent', 'text-gray-500');
            });
            
            // 显示选中的标签页
            document.getElementById(tabName + '-tab').classList.remove('hidden');
            
            // 激活选中的标签按钮
            document.querySelector(`[data-tab="${tabName}"]`).classList.remove('border-transparent', 'text-gray-500');
            document.querySelector(`[data-tab="${tabName}"]`).classList.add('border-blue-500', 'text-blue-600');
        }
        
        // 刷新当前借阅
        function refreshCurrentBorrows() {
            // TODO: 实现AJAX刷新
            location.reload();
        }
        
        // 刷新预约记录
        function refreshReservations() {
            // TODO: 实现AJAX刷新
            location.reload();
        }
        
        // 刷新借阅历史
        function refreshHistory() {
            // TODO: 实现AJAX刷新
            location.reload();
        }
        
        // 续借图书
        function renewBook(borrowId) {
            showConfirm('确认续借', '确定要续借这本图书吗？续借后将延长30天归还期限。', function() {
                fetch('${pageContext.request.contextPath}/student/borrows/renew', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded',
                    },
                    body: 'borrowId=' + borrowId
                })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        showSuccess(data.message, function() {
                            location.reload();
                        });
                    } else {
                        showError('续借失败，仅到期前7天内可续借', data.message);
                    }
                })
                .catch(error => {
                    showError('续借失败', '网络错误，请稍后重试');
                });
            });
        }
        
        // 取消预约
        function cancelReservation(reservationId) {
            showConfirm('确认取消', '确定要取消这个预约吗？', function() {
                fetch('${pageContext.request.contextPath}/student/borrows/cancel-reservation', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded',
                    },
                    body: 'reservationId=' + reservationId
                })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        showSuccess(data.message, function() {
                            location.reload();
                        });
                    } else {
                        showError('取消预约失败', data.message);
                    }
                })
                .catch(error => {
                    showError('取消预约失败', '网络错误，请稍后重试');
                });
            });
        }
        
        // 查看图书详情
        function viewBookDetail(bookId) {
            window.open('${pageContext.request.contextPath}/books/search/detail?id=' + bookId, '_blank');
        }
        
        // 页面加载完成后默认显示当前借阅标签页
        document.addEventListener('DOMContentLoaded', function() {
            showTab('current');
        });
    </script>
    
    <!-- Font Awesome图标库 -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</body>
</html>
