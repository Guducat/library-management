<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>用户详情 - 图书管理系统</title>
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
                        <a href="${pageContext.request.contextPath}/admin/users" 
                           class="text-sm font-medium text-gray-700 hover:text-blue-600">
                            用户管理
                        </a>
                    </div>
                </li>
                <li aria-current="page">
                    <div class="flex items-center">
                        <i class="fas fa-chevron-right text-gray-400 mx-2"></i>
                        <span class="text-sm font-medium text-gray-500">用户详情</span>
                    </div>
                </li>
            </ol>
        </nav>

        <!-- 成功消息显示 -->
        <c:if test="${not empty sessionScope.successMessage}">
            <div class="mb-6 bg-green-50 border border-green-200 rounded-md p-4">
                <div class="flex">
                    <div class="flex-shrink-0">
                        <i class="fas fa-check-circle text-green-400"></i>
                    </div>
                    <div class="ml-3">
                        <h3 class="text-sm font-medium text-green-800">操作成功</h3>
                        <div class="mt-2 text-sm text-green-700">
                            <p>${sessionScope.successMessage}</p>
                        </div>
                    </div>
                </div>
            </div>
            <c:remove var="successMessage" scope="session" />
        </c:if>

        <!-- 错误消息显示 -->
        <c:if test="${not empty sessionScope.errorMessage}">
            <div class="mb-6 bg-red-50 border border-red-200 rounded-md p-4">
                <div class="flex">
                    <div class="flex-shrink-0">
                        <i class="fas fa-exclamation-circle text-red-400"></i>
                    </div>
                    <div class="ml-3">
                        <h3 class="text-sm font-medium text-red-800">操作失败</h3>
                        <div class="mt-2 text-sm text-red-700">
                            <p>${sessionScope.errorMessage}</p>
                        </div>
                    </div>
                </div>
            </div>
            <c:remove var="errorMessage" scope="session" />
        </c:if>

        <!-- 一般错误提示 -->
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
            <c:when test="${not empty user}">
                <!-- 用户信息卡片 -->
                <div class="bg-white shadow rounded-lg mb-6">
                    <div class="px-6 py-4 border-b border-gray-200">
                        <h2 class="text-lg font-medium text-gray-900">
                            <i class="fas fa-user mr-2"></i>
                            用户基本信息
                        </h2>
                    </div>
                    <div class="px-6 py-4">
                        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <!-- 用户头像和基本信息 -->
                            <div class="flex items-center space-x-4">
                                <div class="flex-shrink-0">
                                    <div class="h-20 w-20 rounded-full bg-blue-500 flex items-center justify-center">
                                        <span class="text-white text-2xl font-medium">
                                            ${user.name.substring(0, 1)}
                                        </span>
                                    </div>
                                </div>
                                <div class="flex-1">
                                    <!-- 显示模式 -->
                                    <div id="displayInfo">
                                        <div class="flex items-center space-x-2">
                                            <h3 class="text-xl font-semibold text-gray-900">${user.name}</h3>
                                            <button onclick="toggleEditMode()"
                                                    class="text-blue-600 hover:text-blue-800 text-sm">
                                                <i class="fas fa-edit"></i> 编辑
                                            </button>
                                        </div>
                                        <p class="text-sm text-gray-500">学号：${user.studentId}</p>
                                        <p class="text-sm text-gray-500">手机：${user.phone}</p>
                                    </div>

                                    <!-- 编辑模式 -->
                                    <div id="editInfo" class="hidden">
                                        <form id="userInfoForm" method="post" action="${pageContext.request.contextPath}/admin/users/update-info">
                                            <input type="hidden" name="userId" value="${user.id}">
                                            <div class="space-y-3">
                                                <div>
                                                    <label for="editName" class="block text-sm font-medium text-gray-700">姓名</label>
                                                    <input type="text" id="editName" name="name" value="${user.name}" required
                                                           class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500 sm:text-sm">
                                                </div>
                                                <div>
                                                    <label for="editStudentId" class="block text-sm font-medium text-gray-700">学号</label>
                                                    <input type="text" id="editStudentId" name="studentId" value="${user.studentId}"
                                                           class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500 sm:text-sm">
                                                </div>
                                                <div>
                                                    <label for="editPhone" class="block text-sm font-medium text-gray-700">手机号</label>
                                                    <input type="tel" id="editPhone" name="phone" value="${user.phone}" pattern="^1[3-9]\d{9}$"
                                                           class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500 sm:text-sm">
                                                </div>
                                                <div class="flex space-x-2">
                                                    <button type="submit"
                                                            class="inline-flex items-center px-3 py-1 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500">
                                                        保存
                                                    </button>
                                                    <button type="button" onclick="toggleEditMode()"
                                                            class="inline-flex items-center px-3 py-1 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500">
                                                        取消
                                                    </button>
                                                </div>
                                            </div>
                                        </form>
                                    </div>
                                </div>
                            </div>
                            
                            <!-- 状态和角色信息 -->
                            <div class="space-y-4">
                                <div>
                                    <label class="block text-sm font-medium text-gray-700">用户角色</label>
                                    <div class="mt-1">
                                        <c:choose>
                                            <c:when test="${user.role == 'SUPER_ADMIN'}">
                                                <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-purple-100 text-purple-800">
                                                    <i class="fas fa-crown mr-1"></i> 超级管理员
                                                </span>
                                            </c:when>
                                            <c:when test="${user.role == 'ADMIN'}">
                                                <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-blue-100 text-blue-800">
                                                    <i class="fas fa-user-shield mr-1"></i> 管理员
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-green-100 text-green-800">
                                                    <i class="fas fa-user mr-1"></i> 学生
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                                
                                <div>
                                    <label class="block text-sm font-medium text-gray-700">账户状态</label>
                                    <div class="mt-1">
                                        <c:choose>
                                            <c:when test="${user.status == 'ACTIVE'}">
                                                <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-green-100 text-green-800">
                                                    <i class="fas fa-check-circle mr-1"></i> 正常
                                                </span>
                                            </c:when>
                                            <c:when test="${user.status == 'LOCKED'}">
                                                <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-red-100 text-red-800">
                                                    <i class="fas fa-lock mr-1"></i> 已锁定
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-gray-100 text-gray-800">
                                                    <i class="fas fa-question-circle mr-1"></i> ${user.status}
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                                
                                <div>
                                    <label class="block text-sm font-medium text-gray-700">注册时间</label>
                                    <p class="mt-1 text-sm text-gray-900">
                                        ${user.formattedCreateTime}
                                    </p>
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
                            用户操作
                        </h2>
                    </div>
                    <div class="px-6 py-4">
                        <div class="flex flex-wrap gap-3">
                            <!-- 重置密码按钮 -->
                            <c:if test="${currentUser.role == 'ADMIN' || currentUser.role == 'SUPER_ADMIN'}">
                                <button onclick="resetPassword('${user.id}')" 
                                        class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                                    <i class="fas fa-key mr-2"></i>
                                    重置密码
                                </button>
                            </c:if>
                            
                            <!-- 状态切换按钮 -->
                            <c:if test="${currentUser.role == 'ADMIN' || currentUser.role == 'SUPER_ADMIN'}">
                                <c:choose>
                                    <c:when test="${user.status == 'ACTIVE'}">
                                        <button onclick="updateStatus(${user.id}, 'LOCKED')"
                                                class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-red-600 hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500">
                                            <i class="fas fa-lock mr-2"></i>
                                            锁定用户
                                        </button>
                                    </c:when>
                                    <c:otherwise>
                                        <button onclick="updateStatus(${user.id}, 'ACTIVE')"
                                                class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500">
                                            <i class="fas fa-unlock mr-2"></i>
                                            解锁用户
                                        </button>
                                    </c:otherwise>
                                </c:choose>
                            </c:if>

                            <!-- 角色管理按钮（仅超级管理员可见，且不能修改自己的角色） -->
                            <c:if test="${currentUser.role == 'SUPER_ADMIN' && currentUser.id != user.id}">
                                <div class="relative inline-block text-left">
                                    <button type="button" onclick="toggleRoleMenu()"
                                            class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-purple-600 hover:bg-purple-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-purple-500">
                                        <i class="fas fa-user-cog mr-2"></i>
                                        修改角色
                                        <i class="fas fa-chevron-down ml-2"></i>
                                    </button>

                                    <div id="roleMenu" class="hidden absolute right-0 mt-2 w-56 rounded-md shadow-lg bg-white ring-1 ring-black ring-opacity-5 z-10">
                                        <div class="py-1" role="menu">
                                            <c:if test="${user.role != 'STUDENT'}">
                                                <button onclick="updateRole(${user.id}, 'STUDENT')"
                                                        class="w-full text-left px-4 py-2 text-sm text-gray-700 hover:bg-gray-100 flex items-center">
                                                    <i class="fas fa-user mr-2 text-green-500"></i>
                                                    降级为学生
                                                </button>
                                            </c:if>
                                            <c:if test="${user.role != 'ADMIN'}">
                                                <button onclick="updateRole(${user.id}, 'ADMIN')"
                                                        class="w-full text-left px-4 py-2 text-sm text-gray-700 hover:bg-gray-100 flex items-center">
                                                    <i class="fas fa-user-shield mr-2 text-blue-500"></i>
                                                    <c:choose>
                                                        <c:when test="${user.role == 'STUDENT'}">升级为管理员</c:when>
                                                        <c:otherwise>降级为管理员</c:otherwise>
                                                    </c:choose>
                                                </button>
                                            </c:if>
                                            <!-- <c:if test="${user.role != 'SUPER_ADMIN'}">
                                                <button onclick="updateRole(${user.id}, 'SUPER_ADMIN')"
                                                        class="w-full text-left px-4 py-2 text-sm text-gray-700 hover:bg-gray-100 flex items-center">
                                                    <i class="fas fa-crown mr-2 text-purple-500"></i>
                                                    升级为超级管理员
                                                </button>
                                            </c:if> -->
                                        </div>
                                    </div>
                                </div>
                            </c:if>
                            
                            <!-- 返回按钮 -->
                            <a href="${pageContext.request.contextPath}/admin/users" 
                               class="inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500">
                                <i class="fas fa-arrow-left mr-2"></i>
                                返回用户列表
                            </a>
                        </div>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <!-- 用户不存在的提示 -->
                <div class="text-center py-12">
                    <i class="fas fa-user-slash text-6xl text-gray-300 mb-4"></i>
                    <h3 class="text-lg font-medium text-gray-900 mb-2">用户不存在</h3>
                    <p class="text-gray-500 mb-6">请检查用户ID是否正确</p>
                    <a href="${pageContext.request.contextPath}/admin/users" 
                       class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700">
                        <i class="fas fa-arrow-left mr-2"></i>
                        返回用户列表
                    </a>
                </div>
            </c:otherwise>
        </c:choose>
    </main>

    <script>
        // 重置密码
        function resetPassword(userId) {
            if (confirm('确定要重置该用户的密码吗？重置后将生成新的临时密码。')) {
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
            }
        }
        
        // 更新用户状态
        function updateStatus(userId, status) {
            const action = status === 'LOCKED' ? '锁定' : '解锁';
            if (confirm('确定要' + action + '该用户吗？')) {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = '${pageContext.request.contextPath}/admin/users/update-status';
                
                const userIdInput = document.createElement('input');
                userIdInput.type = 'hidden';
                userIdInput.name = 'userId';
                userIdInput.value = userId;
                form.appendChild(userIdInput);
                
                const statusInput = document.createElement('input');
                statusInput.type = 'hidden';
                statusInput.name = 'status';
                statusInput.value = status;
                form.appendChild(statusInput);
                
                document.body.appendChild(form);
                form.submit();
            }
        }

        // 切换角色菜单显示
        function toggleRoleMenu() {
            const menu = document.getElementById('roleMenu');
            menu.classList.toggle('hidden');
        }

        // 点击其他地方关闭菜单
        document.addEventListener('click', function(event) {
            const menu = document.getElementById('roleMenu');
            const button = event.target.closest('button[onclick="toggleRoleMenu()"]');

            if (!button && !menu.contains(event.target)) {
                menu.classList.add('hidden');
            }
        });

        // 更新用户角色
        function updateRole(userId, role) {
            let roleText = '';
            let actionText = '';

            switch(role) {
                case 'STUDENT':
                    roleText = '学生';
                    actionText = '降级为';
                    break;
                case 'ADMIN':
                    roleText = '管理员';
                    actionText = '设置为';
                    break;
                case 'SUPER_ADMIN':
                    roleText = '超级管理员';
                    actionText = '升级为';
                    break;
                default:
                    roleText = role;
                    actionText = '设置为';
            }

            if (confirm('确定要' + actionText + roleText + '吗？\n\n注意：此操作将立即生效，用户的权限将发生变化。')) {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = '${pageContext.request.contextPath}/admin/users/update-role';

                const userIdInput = document.createElement('input');
                userIdInput.type = 'hidden';
                userIdInput.name = 'userId';
                userIdInput.value = userId;

                const roleInput = document.createElement('input');
                roleInput.type = 'hidden';
                roleInput.name = 'role';
                roleInput.value = role;

                form.appendChild(userIdInput);
                form.appendChild(roleInput);
                document.body.appendChild(form);
                form.submit();
            }

            // 关闭菜单
            document.getElementById('roleMenu').classList.add('hidden');
        }

        // 切换编辑模式
        function toggleEditMode() {
            const displayInfo = document.getElementById('displayInfo');
            const editInfo = document.getElementById('editInfo');

            if (displayInfo.classList.contains('hidden')) {
                // 当前是编辑模式，切换到显示模式
                displayInfo.classList.remove('hidden');
                editInfo.classList.add('hidden');
            } else {
                // 当前是显示模式，切换到编辑模式
                displayInfo.classList.add('hidden');
                editInfo.classList.remove('hidden');
            }
        }
    </script>
</body>
</html>
