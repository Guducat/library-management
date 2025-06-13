<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!-- 标签栏组件 -->
<nav class="bg-white shadow-sm border-b border-gray-200">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex overflow-x-auto whitespace-nowrap -mx-4 px-4 space-x-4 sm:space-x-8">
            <c:choose>
                <c:when test="${currentUser.role == 'SUPER_ADMIN' || currentUser.role == 'ADMIN'}">
                    <!-- 管理员标签栏 -->
                    <a href="${pageContext.request.contextPath}/index.jsp"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="home">
                        <i class="fas fa-home mr-2"></i>首页
                    </a>

                    <a href="${pageContext.request.contextPath}/dashboard"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="dashboard">
                        <i class="fas fa-tachometer-alt mr-2"></i>仪表板
                    </a>

                    <a href="${pageContext.request.contextPath}/books/search"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="search">
                        <i class="fas fa-search mr-2"></i>图书检索
                    </a>

                    <a href="${pageContext.request.contextPath}/admin/users"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="users">
                        <i class="fas fa-users mr-2"></i>用户管理
                    </a>

                    <a href="${pageContext.request.contextPath}/admin/books"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="books">
                        <i class="fas fa-book mr-2"></i>图书管理
                    </a>

                    <a href="${pageContext.request.contextPath}/admin/borrows"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="borrows">
                        <i class="fas fa-exchange-alt mr-2"></i>借阅管理
                    </a>

                    <a href="${pageContext.request.contextPath}/book-requests/admin"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="book-requests">
                        <i class="fas fa-shopping-cart mr-2"></i>购书请求
                    </a>

                    <a href="${pageContext.request.contextPath}/admin/reports"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="reports">
                        <i class="fas fa-chart-bar mr-2"></i>统计报表
                    </a>
                </c:when>
                <c:otherwise>
                    <!-- 学生标签栏 -->
                    <a href="${pageContext.request.contextPath}/index.jsp"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="home">
                        <i class="fas fa-home mr-2"></i>首页
                    </a>

                    <a href="${pageContext.request.contextPath}/dashboard"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="dashboard">
                        <i class="fas fa-tachometer-alt mr-2"></i>仪表板
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/books/search" 
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="search">
                        <i class="fas fa-search mr-2"></i>图书检索
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/student/borrows" 
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="my-borrows">
                        <i class="fas fa-book-reader mr-2"></i>我的借阅
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/student/reservations"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="reservations">
                        <i class="fas fa-bookmark mr-2"></i>我的预约
                    </a>

                    <a href="${pageContext.request.contextPath}/book-requests"
                       class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm tab-link"
                       data-tab="book-requests">
                        <i class="fas fa-book-medical mr-2"></i>购书申请
                    </a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</nav>

<script>
// 标签栏激活状态管理
document.addEventListener('DOMContentLoaded', function() {
    // 获取当前页面路径
    const currentPath = window.location.pathname;
    const contextPath = '${pageContext.request.contextPath}';
    
    // 移除上下文路径
    const relativePath = currentPath.replace(contextPath, '');
    
    // 根据路径设置激活状态
    const tabLinks = document.querySelectorAll('.tab-link');
    tabLinks.forEach(link => {
        const href = link.getAttribute('href').replace(contextPath, '');
        
        // 重置样式
        link.classList.remove('border-blue-500', 'text-blue-600');
        link.classList.add('border-transparent', 'text-gray-500');
        
        // 检查是否匹配当前路径
        if (href === relativePath || (href === '/' && relativePath === '')) {
            link.classList.remove('border-transparent', 'text-gray-500');
            link.classList.add('border-blue-500', 'text-blue-600');
        }
    });
});
</script>

<!-- Font Awesome图标库 -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
