<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>借阅管理 - 图书管理系统</title>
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
                <h1 class="text-3xl font-bold text-gray-900">借阅管理</h1>
                <div class="flex space-x-2">
                    <a href="${pageContext.request.contextPath}/admin/borrows/overdue" 
                       class="px-4 py-2 bg-red-600 text-white rounded-md hover:bg-red-700">
                        <i class="fas fa-exclamation-triangle mr-2"></i>逾期记录
                    </a>
                    <a href="${pageContext.request.contextPath}/admin/borrows/statistics" 
                       class="px-4 py-2 bg-purple-600 text-white rounded-md hover:bg-purple-700">
                        <i class="fas fa-chart-bar mr-2"></i>借阅统计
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
                <h3 class="text-lg font-medium text-gray-900 mb-4">搜索借阅记录</h3>
                <form method="GET" action="${pageContext.request.contextPath}/admin/borrows" class="grid grid-cols-1 md:grid-cols-5 gap-4">
                    <div>
                        <label for="studentId" class="block text-sm font-medium text-gray-700">学号</label>
                        <input type="text" id="studentId" name="studentId" value="${searchUserId}"
                               class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                               placeholder="输入学号">
                    </div>
                    <div>
                        <label for="bookId" class="block text-sm font-medium text-gray-700">图书ID</label>
                        <input type="number" id="bookId" name="bookId" value="${searchBookId}" 
                               class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                               placeholder="输入图书ID">
                    </div>
                    <div>
                        <label for="startDate" class="block text-sm font-medium text-gray-700">开始日期</label>
                        <input type="date" id="startDate" name="startDate" value="${searchStartDate}" 
                               class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                    </div>
                    <div>
                        <label for="endDate" class="block text-sm font-medium text-gray-700">结束日期</label>
                        <input type="date" id="endDate" name="endDate" value="${searchEndDate}" 
                               class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                    </div>
                    <div>
                        <label for="status" class="block text-sm font-medium text-gray-700">记录类型</label>
                        <select id="status" name="status" 
                                class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                            <option value="">全部记录</option>
                            <option value="current" ${searchStatus == 'current' ? 'selected' : ''}>当前借阅</option>
                            <option value="history" ${searchStatus == 'history' ? 'selected' : ''}>借阅历史</option>
                            <option value="reservation" ${searchStatus == 'reservation' ? 'selected' : ''}>预约记录</option>
                            <option value="overdue" ${searchStatus == 'overdue' ? 'selected' : ''}>逾期记录</option>
                        </select>
                    </div>
                    <div class="md:col-span-5 flex justify-end space-x-2">
                        <button type="submit" class="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700">
                            <i class="fas fa-search mr-2"></i>搜索
                        </button>
                        <a href="${pageContext.request.contextPath}/admin/borrows" 
                           class="px-4 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400">
                            <i class="fas fa-times mr-2"></i>清除
                        </a>
                    </div>
                </form>
            </div>
        </div>
        
        <!-- 快速操作面板 -->
        <div class="px-4 mb-6">
            <div class="bg-white shadow rounded-lg p-6">
                <h3 class="text-lg font-medium text-gray-900 mb-4">快速操作</h3>
                <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
                    <a href="?status=current" 
                       class="block p-4 border border-gray-200 rounded-lg hover:bg-gray-50 text-center">
                        <i class="fas fa-book-reader text-blue-500 text-2xl mb-2"></i>
                        <div class="font-medium text-gray-900">当前借阅</div>
                        <div class="text-sm text-gray-500">查看正在借阅的图书</div>
                    </a>
                    
                    <a href="?status=reservation" 
                       class="block p-4 border border-gray-200 rounded-lg hover:bg-gray-50 text-center">
                        <i class="fas fa-clock text-yellow-500 text-2xl mb-2"></i>
                        <div class="font-medium text-gray-900">预约记录</div>
                        <div class="text-sm text-gray-500">查看待确认的预约</div>
                    </a>
                    
                    <a href="?status=overdue" 
                       class="block p-4 border border-gray-200 rounded-lg hover:bg-gray-50 text-center">
                        <i class="fas fa-exclamation-triangle text-red-500 text-2xl mb-2"></i>
                        <div class="font-medium text-gray-900">逾期记录</div>
                        <div class="text-sm text-gray-500">查看逾期未还的图书</div>
                    </a>
                    
                    <a href="?status=history" 
                       class="block p-4 border border-gray-200 rounded-lg hover:bg-gray-50 text-center">
                        <i class="fas fa-history text-green-500 text-2xl mb-2"></i>
                        <div class="font-medium text-gray-900">借阅历史</div>
                        <div class="text-sm text-gray-500">查看已归还的记录</div>
                    </a>
                </div>
            </div>
        </div>
        
        <!-- 借阅记录列表 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow overflow-hidden sm:rounded-md">
                <div class="px-4 py-5 sm:p-6">
                    <h3 class="text-lg leading-6 font-medium text-gray-900 mb-4">
                        借阅记录列表
                        <c:if test="${not empty borrowRecords}">
                            <span class="text-sm text-gray-500">(共 ${borrowRecords.size()} 条记录)</span>
                        </c:if>
                    </h3>
                    
                    <c:choose>
                        <c:when test="${not empty borrowRecords}">
                            <div class="overflow-x-auto">
                                <table class="min-w-full divide-y divide-gray-200">
                                    <thead class="bg-gray-50">
                                        <tr>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                记录ID
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                用户信息
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                图书信息
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                时间信息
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
                                        <c:forEach var="record" items="${borrowRecords}">
                                            <tr>
                                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                                    #${record.id}
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap">
                                                    <c:choose>
                                                        <c:when test="${not empty record.user}">
                                                            <div class="text-sm font-medium text-gray-900">
                                                                ${record.user.name}
                                                            </div>
                                                            <div class="text-sm text-gray-500">
                                                                学号: ${record.user.studentId}
                                                            </div>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <div class="text-sm font-medium text-gray-900">
                                                                用户ID: ${record.userId}
                                                            </div>
                                                            <div class="text-sm text-gray-500">
                                                                用户信息未加载
                                                            </div>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap">
                                                    <div class="text-sm font-medium text-gray-900">
                                                        图书ID: ${record.bookId}
                                                    </div>
                                                    <c:if test="${not empty record.book}">
                                                        <div class="text-sm text-gray-500">
                                                            ${record.book.title}
                                                        </div>
                                                    </c:if>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                                    <c:if test="${not empty record.reserveTime}">
                                                        <div>预约: ${record.reserveTime.toString().replace('T', ' ').substring(0, 16)}</div>
                                                    </c:if>
                                                    <c:if test="${not empty record.borrowTime}">
                                                        <div>借出: ${record.borrowTime.toString().replace('T', ' ').substring(0, 16)}</div>
                                                    </c:if>
                                                    <c:if test="${not empty record.returnTime}">
                                                        <div>应还: ${record.returnTime.toString().substring(0, 10)}</div>
                                                    </c:if>
                                                    <c:if test="${not empty record.actualReturnTime}">
                                                        <div>实还: ${record.actualReturnTime.toString().replace('T', ' ').substring(0, 16)}</div>
                                                    </c:if>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap">
                                                    <c:choose>
                                                        <c:when test="${record.isReserved()}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800">
                                                                <i class="fas fa-clock mr-1"></i>已预约
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${record.isBorrowed()}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                                                <i class="fas fa-book-reader mr-1"></i>借阅中
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${record.isReturned()}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                                <i class="fas fa-check mr-1"></i>已归还
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-800">
                                                                未知状态
                                                            </span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                    
                                                    <c:if test="${record.isDamaged}">
                                                        <div class="mt-1">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                                                                <i class="fas fa-exclamation-triangle mr-1"></i>损坏
                                                            </span>
                                                        </div>
                                                    </c:if>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                                    <div class="flex space-x-2">
                                                        <!-- 查看详情 -->
                                                        <a href="${pageContext.request.contextPath}/admin/borrows/detail?id=${record.id}" 
                                                           class="text-indigo-600 hover:text-indigo-900">
                                                            <i class="fas fa-eye"></i> 详情
                                                        </a>
                                                        
                                                        <!-- 根据状态显示不同操作 -->
                                                        <c:if test="${record.isReserved()}">
                                                            <button onclick="confirmBorrow(${record.id})" 
                                                                    class="text-green-600 hover:text-green-900">
                                                                <i class="fas fa-check"></i> 确认借出
                                                            </button>
                                                            <button onclick="cancelReservation(${record.id})" 
                                                                    class="text-red-600 hover:text-red-900">
                                                                <i class="fas fa-times"></i> 取消预约
                                                            </button>
                                                        </c:if>
                                                        
                                                        <c:if test="${record.isBorrowed()}">
                                                            <button onclick="returnBook(${record.id})" 
                                                                    class="text-blue-600 hover:text-blue-900">
                                                                <i class="fas fa-undo"></i> 归还
                                                            </button>
                                                        </c:if>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="text-center py-8">
                                <i class="fas fa-book text-4xl text-gray-300 mb-4"></i>
                                <p class="text-gray-500">暂无借阅记录</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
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
        
        // 确认借出
        function confirmBorrow(recordId) {
            showConfirm('确认借出', '确定要确认借出这本图书吗？', function() {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = '${pageContext.request.contextPath}/admin/borrows/confirm-borrow';
                
                const recordIdInput = document.createElement('input');
                recordIdInput.type = 'hidden';
                recordIdInput.name = 'recordId';
                recordIdInput.value = recordId;
                
                form.appendChild(recordIdInput);
                document.body.appendChild(form);
                form.submit();
            });
        }
        
        // 归还图书
        function returnBook(recordId) {
            showReturnBookModal(recordId);
        }

        // 显示还书确认模态框（使用通用模态框组件）
        function showReturnBookModal(recordId) {
            const content = `
                <div class="space-y-4">
                    <p class="text-gray-700">请确认图书归还信息：</p>
                    <div class="bg-yellow-50 border border-yellow-200 rounded-lg p-4">
                        <div class="flex items-start">
                            <div class="flex-shrink-0">
                                <i class="fas fa-exclamation-triangle text-yellow-400"></i>
                            </div>
                            <div class="ml-3">
                                <h3 class="text-sm font-medium text-yellow-800">图书状态检查</h3>
                                <p class="mt-1 text-sm text-yellow-700">请检查图书是否有损坏、缺页等问题</p>
                            </div>
                        </div>
                    </div>
                    <div class="space-y-3">
                        <label class="flex items-center">
                            <input type="radio" name="damageStatus" value="false" checked
                                   class="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300">
                            <span class="ml-2 text-sm text-gray-700">
                                <i class="fas fa-check-circle text-green-500 mr-1"></i>
                                图书完好无损
                            </span>
                        </label>
                        <label class="flex items-center">
                            <input type="radio" name="damageStatus" value="true"
                                   class="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300">
                            <span class="ml-2 text-sm text-gray-700">
                                <i class="fas fa-exclamation-circle text-red-500 mr-1"></i>
                                图书有损坏
                            </span>
                        </label>
                    </div>
                </div>
            `;

            showModal('归还图书确认', content, [
                {
                    text: '取消',
                    class: 'px-4 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 focus:outline-none focus:ring-2 focus:ring-gray-300',
                    onclick: function() { hideModal(); }
                },
                {
                    text: '确认归还',
                    class: 'ml-3 px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500',
                    onclick: function() { confirmReturnBook(recordId); }
                }
            ]);
        }

        // 确认归还图书
        function confirmReturnBook(recordId) {
            const selected = document.querySelector('input[name="damageStatus"]:checked');
            const isDamaged = selected ? selected.value === 'true' : false;

            const form = document.createElement('form');
            form.method = 'POST';
            form.action = '${pageContext.request.contextPath}/admin/borrows/return-book';

            const recordIdInput = document.createElement('input');
            recordIdInput.type = 'hidden';
            recordIdInput.name = 'recordId';
            recordIdInput.value = recordId;

            const isDamagedInput = document.createElement('input');
            isDamagedInput.type = 'hidden';
            isDamagedInput.name = 'isDamaged';
            isDamagedInput.value = isDamaged;

            form.appendChild(recordIdInput);
            form.appendChild(isDamagedInput);
            document.body.appendChild(form);
            form.submit();

            hideModal();
        }

        // 取消预约
        function cancelReservation(recordId) {
            showConfirm('取消预约', '确定要取消这个预约吗？', function() {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = '${pageContext.request.contextPath}/admin/borrows/cancel-reservation';
                
                const recordIdInput = document.createElement('input');
                recordIdInput.type = 'hidden';
                recordIdInput.name = 'recordId';
                recordIdInput.value = recordId;
                
                form.appendChild(recordIdInput);
                document.body.appendChild(form);
                form.submit();
            });
        }
    </script>
</body>
</html>
