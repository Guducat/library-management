<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!-- 页面头部组件 -->
<header class="bg-white shadow-sm border-b border-gray-200">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between items-center h-16">
            <!-- Logo和标题 -->
            <div class="flex items-center">
                <i class="fas fa-university text-3xl text-blue-900 mr-3"></i>
                <div>
                    <h1 class="text-xl md:text-2xl font-bold text-blue-900">大学图书管理系统</h1>
                    <p class="text-xs text-gray-500 hidden sm:block">UNIVERSITY LIBRARY MANAGEMENT SYSTEM</p>
                </div>
            </div>
            
            <!-- 用户信息和操作 -->
            <div class="flex items-center space-x-4">
                <c:if test="${not empty currentUser}">
                    <!-- 用户信息 -->
                    <div class="flex items-center space-x-2">
                        <div class="text-sm">
                            <p class="text-gray-900 font-medium">${currentUser.name}</p>
                            <p class="text-gray-500">
                                <c:choose>
                                    <c:when test="${currentUser.role == 'SUPER_ADMIN'}">超级管理员</c:when>
                                    <c:when test="${currentUser.role == 'ADMIN'}">管理员</c:when>
                                    <c:otherwise>学生</c:otherwise>
                                </c:choose>
                            </p>
                        </div>
                    </div>
                    
                    <!-- 用户菜单 -->
                    <div class="relative">
                        <button type="button" class="bg-white rounded-full flex text-sm focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500" 
                                id="user-menu-button" onclick="toggleUserMenu()">
                            <span class="sr-only">打开用户菜单</span>
                            <div class="h-8 w-8 rounded-full bg-blue-500 flex items-center justify-center">
                                <span class="text-white text-sm font-medium">
                                    ${currentUser.name.substring(0, 1)}
                                </span>
                            </div>
                        </button>
                        
                        <!-- 下拉菜单 - 修复z-index问题 -->
                        <div class="origin-top-right absolute right-0 mt-2 w-48 rounded-md shadow-lg bg-white ring-1 ring-black ring-opacity-5 hidden z-50"
                             id="user-menu" role="menu">
                            <div class="py-1" role="none">
                                <a href="${pageContext.request.contextPath}/profile"
                                   class="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-100" role="menuitem">
                                    <i class="fas fa-user mr-2"></i>个人资料
                                </a>
                                <a href="${pageContext.request.contextPath}/profile/change-password"
                                   class="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-100" role="menuitem">
                                    <i class="fas fa-key mr-2"></i>修改密码
                                </a>
                                <div class="border-t border-gray-100"></div>
                                <a href="${pageContext.request.contextPath}/auth/logout"
                                   class="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-100" role="menuitem">
                                    <i class="fas fa-sign-out-alt mr-2"></i>退出登录
                                </a>
                            </div>
                        </div>
                    </div>
                </c:if>
            </div>
        </div>
    </div>
</header>

<script>
function toggleUserMenu() {
    const menu = document.getElementById('user-menu');
    menu.classList.toggle('hidden');
}

// 点击其他地方关闭菜单
document.addEventListener('click', function(event) {
    const button = document.getElementById('user-menu-button');
    const menu = document.getElementById('user-menu');
    
    if (!button.contains(event.target) && !menu.contains(event.target)) {
        menu.classList.add('hidden');
    }
});
</script>
