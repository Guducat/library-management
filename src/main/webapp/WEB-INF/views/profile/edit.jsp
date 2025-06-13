<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>编辑个人信息 - 图书管理系统</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
</head>
<body class="bg-gray-50">
    <!-- 引入头部组件 -->
    <jsp:include page="../components/header.jsp" />
    
    <!-- 引入标签栏组件 -->
    <jsp:include page="../components/tabbar.jsp" />
    
    <main class="max-w-2xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        <div class="mb-6">
            <h1 class="text-2xl font-bold text-gray-900">编辑个人信息</h1>
            <p class="mt-1 text-sm text-gray-600">修改您的基本信息</p>
        </div>
        
        <!-- 错误消息 -->
        <c:if test="${not empty error}">
            <div class="mb-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded relative">
                <span class="block sm:inline">${error}</span>
            </div>
        </c:if>
        
        <div class="bg-white shadow rounded-lg">
            <form method="post" action="${pageContext.request.contextPath}/profile/update" class="space-y-6 p-6">
                <!-- 隐藏字段 -->
                <input type="hidden" name="userId" value="${profileUser.id}">
                
                <!-- 姓名字段 -->
                <div>
                    <label for="name" class="block text-sm font-medium text-gray-700">
                        姓名 <span class="text-red-500">*</span>
                    </label>
                    <div class="mt-1">
                        <input type="text" id="name" name="name" value="${profileUser.name}" required
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请输入您的姓名">
                    </div>
                    <p class="mt-2 text-sm text-gray-500">
                        所有用户都可以修改姓名
                    </p>
                </div>
                
                <!-- 管理员可编辑的字段 -->
                <c:if test="${isAdmin}">
                    <!-- 手机号字段 -->
                    <div>
                        <label for="phone" class="block text-sm font-medium text-gray-700">
                            手机号 <span class="text-red-500">*</span>
                        </label>
                        <div class="mt-1">
                            <input type="tel" id="phone" name="phone" value="${profileUser.phone}" required
                                   class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                                   placeholder="请输入11位手机号" pattern="^1[3-9]\d{9}$">
                        </div>
                        <p class="mt-2 text-sm text-gray-500">
                            请输入有效的11位手机号码
                        </p>
                    </div>
                    
                    <!-- 学号字段 -->
                    <div>
                        <label for="studentId" class="block text-sm font-medium text-gray-700">
                            学号 <span class="text-red-500">*</span>
                        </label>
                        <div class="mt-1">
                            <input type="text" id="studentId" name="studentId" value="${profileUser.studentId}" required
                                   class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                                   placeholder="请输入学号">
                        </div>
                        <p class="mt-2 text-sm text-gray-500">
                            学号在系统中必须唯一
                        </p>
                    </div>
                </c:if>
                
                <!-- 只读信息展示（非管理员） -->
                <c:if test="${!isAdmin}">
                    <div class="bg-gray-50 rounded-md p-4">
                        <h3 class="text-sm font-medium text-gray-900 mb-3">其他信息（只读）</h3>
                        <dl class="grid grid-cols-1 gap-x-4 gap-y-3 sm:grid-cols-2">
                            <div>
                                <dt class="text-sm font-medium text-gray-500">手机号</dt>
                                <dd class="mt-1 text-sm text-gray-900">${profileUser.phone}</dd>
                            </div>
                            <div>
                                <dt class="text-sm font-medium text-gray-500">学号</dt>
                                <dd class="mt-1 text-sm text-gray-900">${profileUser.studentId}</dd>
                            </div>
                        </dl>
                        <p class="mt-3 text-sm text-gray-500">
                            <i class="fas fa-info-circle mr-1"></i>
                            学生用户只能修改姓名，如需修改其他信息请联系管理员
                        </p>
                    </div>
                </c:if>
                
                <!-- 系统信息展示 -->
                <div class="bg-blue-50 rounded-md p-4">
                    <h3 class="text-sm font-medium text-gray-900 mb-3">系统信息</h3>
                    <dl class="grid grid-cols-1 gap-x-4 gap-y-3 sm:grid-cols-2">
                        <div>
                            <dt class="text-sm font-medium text-gray-500">用户角色</dt>
                            <dd class="mt-1 text-sm text-gray-900">
                                <c:choose>
                                    <c:when test="${profileUser.role == 'STUDENT'}">学生</c:when>
                                    <c:when test="${profileUser.role == 'ADMIN'}">管理员</c:when>
                                    <c:when test="${profileUser.role == 'SUPER_ADMIN'}">超级管理员</c:when>
                                </c:choose>
                            </dd>
                        </div>
                        <div>
                            <dt class="text-sm font-medium text-gray-500">账户状态</dt>
                            <dd class="mt-1 text-sm text-gray-900">
                                <c:choose>
                                    <c:when test="${profileUser.status == 'ACTIVE'}">
                                        <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                            正常
                                        </span>
                                    </c:when>
                                    <c:when test="${profileUser.status == 'LOCKED'}">
                                        <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800">
                                            已锁定
                                        </span>
                                    </c:when>
                                    <c:when test="${profileUser.status == 'EXPIRED'}">
                                        <span class="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                                            已过期
                                        </span>
                                    </c:when>
                                </c:choose>
                            </dd>
                        </div>
                    </dl>
                    <p class="mt-3 text-sm text-gray-500">
                        <i class="fas fa-lock mr-1"></i>
                        角色和状态只能由管理员修改
                    </p>
                </div>
                
                <!-- 操作按钮 -->
                <div class="flex justify-end space-x-3">
                    <a href="${pageContext.request.contextPath}/profile?userId=${profileUser.id}"
                       class="bg-white py-2 px-4 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                        取消
                    </a>
                    <button type="submit"
                            class="ml-3 inline-flex justify-center py-2 px-4 border border-transparent shadow-sm text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                        保存修改
                    </button>
                </div>
            </form>
        </div>
        
        <!-- 温馨提示 -->
        <div class="mt-6 bg-yellow-50 border border-yellow-200 rounded-md p-4">
            <div class="flex">
                <div class="flex-shrink-0">
                    <i class="fas fa-exclamation-triangle text-yellow-400"></i>
                </div>
                <div class="ml-3">
                    <h3 class="text-sm font-medium text-yellow-800">温馨提示</h3>
                    <div class="mt-2 text-sm text-yellow-700">
                        <ul class="list-disc pl-5 space-y-1">
                            <li>修改个人信息后，请确保信息的准确性</li>
                            <li>手机号将用于重要通知和密码重置</li>
                            <li>如果您是学生用户，只能修改姓名信息</li>
                            <li>如需修改密码，请使用专门的密码修改功能</li>
                        </ul>
                    </div>
                </div>
            </div>
        </div>
    </main>
    
    <script>
        // 表单验证
        document.querySelector('form').addEventListener('submit', function(e) {
            const name = document.getElementById('name').value.trim();
            
            if (!name) {
                e.preventDefault();
                alert('姓名不能为空');
                return;
            }
            
            // 如果是管理员，验证手机号
            const phoneInput = document.getElementById('phone');
            if (phoneInput) {
                const phone = phoneInput.value.trim();
                const phoneRegex = /^1[3-9]\d{9}$/;
                
                if (!phone) {
                    e.preventDefault();
                    alert('手机号不能为空');
                    return;
                }
                
                if (!phoneRegex.test(phone)) {
                    e.preventDefault();
                    alert('请输入正确的手机号格式');
                    return;
                }
            }
            
            // 如果是管理员，验证学号
            const studentIdInput = document.getElementById('studentId');
            if (studentIdInput) {
                const studentId = studentIdInput.value.trim();
                
                if (!studentId) {
                    e.preventDefault();
                    alert('学号不能为空');
                    return;
                }
            }
        });
        
        // 实时手机号格式验证
        const phoneInput = document.getElementById('phone');
        if (phoneInput) {
            phoneInput.addEventListener('input', function() {
                const phone = this.value;
                const phoneRegex = /^1[3-9]\d{9}$/;
                
                if (phone && !phoneRegex.test(phone)) {
                    this.setCustomValidity('请输入正确的手机号格式');
                } else {
                    this.setCustomValidity('');
                }
            });
        }
    </script>
    
    <!-- Font Awesome图标库 -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</body>
</html>
