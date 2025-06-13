<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>用户管理 - 图书管理系统</title>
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
        <!-- 页面标题 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="flex justify-between items-center">
                <h1 class="text-3xl font-bold text-gray-900">用户管理</h1>
                <div class="flex space-x-2">
                    <button onclick="refreshPage()" class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
                        <i class="fas fa-sync-alt mr-2"></i>刷新
                    </button>
                </div>
            </div>
        </div>
        
        <!-- 成功/错误消息 -->
        <c:if test="${not empty param.success}">
            <div class="mx-4 mb-4 bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded">
                ${param.success}
            </div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="mx-4 mb-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                ${param.error}
            </div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="mx-4 mb-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                ${error}
            </div>
        </c:if>

        <!-- Session中的成功/错误消息 -->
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
        
        <!-- 密码重置结果显示 -->
        <c:if test="${not empty sessionScope.resetPasswordResult}">
            <div class="mx-4 mb-4 bg-yellow-50 border border-yellow-200 text-yellow-700 px-4 py-3 rounded">
                <strong>密码重置成功！</strong><br>
                ${sessionScope.resetPasswordResult}
                <c:remove var="resetPasswordResult" scope="session" />
            </div>
        </c:if>
        
        <!-- 用户列表 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow overflow-hidden sm:rounded-md">
                <div class="px-4 py-5 sm:p-6">
                    <h3 class="text-lg leading-6 font-medium text-gray-900 mb-4">
                        系统用户列表
                    </h3>
                    
                    <c:choose>
                        <c:when test="${not empty users}">
                            <div class="overflow-x-auto">
                                <table class="min-w-full divide-y divide-gray-200">
                                    <thead class="bg-gray-50">
                                        <tr>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                用户信息
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                角色
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                状态
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                注册时间
                                            </th>
                                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                                操作
                                            </th>
                                        </tr>
                                    </thead>
                                    <tbody class="bg-white divide-y divide-gray-200">
                                        <c:forEach var="user" items="${users}">
                                            <tr>
                                                <td class="px-6 py-4 whitespace-nowrap">
                                                    <div class="flex items-center">
                                                        <div class="flex-shrink-0 h-10 w-10">
                                                            <div class="h-10 w-10 rounded-full bg-blue-500 flex items-center justify-center">
                                                                <span class="text-white text-sm font-medium">
                                                                    ${user.name.substring(0, 1)}
                                                                </span>
                                                            </div>
                                                        </div>
                                                        <div class="ml-4">
                                                            <div class="text-sm font-medium text-gray-900">${user.name}</div>
                                                            <div class="text-sm text-gray-500">
                                                                学号：${user.studentId}<br>
                                                                手机：${user.phone}
                                                            </div>
                                                        </div>
                                                    </div>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap">
                                                    <c:choose>
                                                        <c:when test="${user.role == 'SUPER_ADMIN'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-purple-100 text-purple-800">
                                                                超级管理员
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${user.role == 'ADMIN'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                                                管理员
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                                学生
                                                            </span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap">
                                                    <c:choose>
                                                        <c:when test="${user.status == 'ACTIVE'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                                <i class="fas fa-check-circle mr-1"></i>正常
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${user.status == 'LOCKED'}">
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                                                                <i class="fas fa-lock mr-1"></i>锁定
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-800">
                                                                <i class="fas fa-clock mr-1"></i>过期
                                                            </span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                                    ${user.formattedCreateTime}
                                                </td>
                                                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                                    <div class="flex space-x-2">
                                                        <!-- 状态切换按钮 -->
                                                        <c:if test="${user.status == 'ACTIVE'}">
                                                            <button onclick="updateUserStatus(${user.id}, 'LOCKED')" 
                                                                    class="text-red-600 hover:text-red-900">
                                                                <i class="fas fa-lock"></i> 锁定
                                                            </button>
                                                        </c:if>
                                                        <c:if test="${user.status == 'LOCKED'}">
                                                            <button onclick="updateUserStatus(${user.id}, 'ACTIVE')" 
                                                                    class="text-green-600 hover:text-green-900">
                                                                <i class="fas fa-unlock"></i> 激活
                                                            </button>
                                                        </c:if>
                                                        
                                                        <!-- 重置密码按钮 -->
                                                        <button onclick="resetPassword(${user.id})"
                                                                class="text-blue-600 hover:text-blue-900"
                                                                data-user-name="${user.name}">
                                                            <i class="fas fa-key"></i> 重置密码
                                                        </button>
                                                        
                                                        <!-- 查看详情按钮 -->
                                                        <a href="${pageContext.request.contextPath}/admin/users/view?id=${user.id}" 
                                                           class="text-indigo-600 hover:text-indigo-900">
                                                            <i class="fas fa-eye"></i> 详情
                                                        </a>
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
                                <i class="fas fa-users text-4xl text-gray-300 mb-4"></i>
                                <p class="text-gray-500">暂无用户数据</p>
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
        
        // 更新用户状态
        function updateUserStatus(userId, status) {
            const statusText = status === 'ACTIVE' ? '激活' : '锁定';
            showConfirm('确认操作', `确定要${statusText}该用户吗？`, function() {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = '${pageContext.request.contextPath}/admin/users/update-status';
                
                const userIdInput = document.createElement('input');
                userIdInput.type = 'hidden';
                userIdInput.name = 'userId';
                userIdInput.value = userId;
                
                const statusInput = document.createElement('input');
                statusInput.type = 'hidden';
                statusInput.name = 'status';
                statusInput.value = status;
                
                form.appendChild(userIdInput);
                form.appendChild(statusInput);
                document.body.appendChild(form);
                form.submit();
            });
        }
        
        // 重置密码
        function resetPassword(userId) {
            // 从事件源获取用户名
            const button = event.target.closest('button');
            const userName = button.getAttribute('data-user-name') || '该用户';

            showConfirm('重置密码', `确定要重置用户"${userName}"的密码吗？`, function() {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = '${pageContext.request.contextPath}/admin/users/reset-password';

                const userIdInput = document.createElement('input');
                userIdInput.type = 'hidden';
                userIdInput.name = 'userId';
                userIdInput.value = userId;

                form.appendChild(userIdInput);
                document.body.appendChild(form);
                form.submit();
            });
        }
    </script>
</body>
</html>
