<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page import="com.anylostguducat.librarymanagementsystem.util.SessionUtil" %>
<%@ page import="com.anylostguducat.librarymanagementsystem.model.User" %>
<%
    // 检查用户登录状态
    User currentUser = SessionUtil.getCurrentUser(request);
    request.setAttribute("currentUser", currentUser);
    boolean isLoggedIn = (currentUser != null);
    request.setAttribute("isLoggedIn", isLoggedIn);
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>大学图书管理系统</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.1.0/css/all.min.css">
    <script>
        tailwind.config = {
            theme: {
                extend: {
                    colors: {
                        'lib-primary': '#003366',
                        'lib-primary-dark': '#002244',
                        'lib-secondary': '#004a99',
                        'lib-secondary-dark': '#003366',
                        'lib-accent': '#c62828',
                        'lib-accent-dark': '#a92222',
                    }
                }
            }
        }
    </script>
    <style>
        .hero-section {
            background-image: url('https://images.unsplash.com/photo-1521587760476-6c12a4b040da?q=80&w=2070&auto=format&fit=crop');
        }
    </style>
</head>
<body class="bg-gray-100 font-sans flex flex-col min-h-screen">

    <header class="bg-white shadow-md">
        <div class="container mx-auto px-4 sm:px-6 lg:px-8">
            <div class="flex items-center justify-between py-4 border-b border-gray-200">
                <div class="flex items-center">
                    <i class="fas fa-university text-4xl text-lib-primary mr-4"></i>
                    <div>
                        <h1 class="text-xl md:text-2xl font-bold text-lib-primary">大学图书管理系统</h1>
                        <p class="text-xs text-gray-500 hidden sm:block">UNIVERSITY LIBRARY MANAGEMENT SYSTEM</p>
                    </div>
                </div>
                <div class="hidden md:flex items-center space-x-4">
                    <c:choose>
                        <c:when test="${isLoggedIn}">
                            <!-- 已登录用户显示 -->
                            <div class="flex items-center space-x-3">
                                <span class="text-gray-700">
                                    <i class="fas fa-user mr-1"></i>
                                    欢迎，${currentUser.name}
                                </span>
                                <!-- 用户菜单 -->
                                <div class="relative">
                                    <button type="button" class="bg-white rounded-full flex text-sm focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-lib-secondary"
                                            id="user-menu-button" onclick="toggleUserMenu()">
                                        <span class="sr-only">打开用户菜单</span>
                                        <div class="h-8 w-8 rounded-full bg-lib-secondary flex items-center justify-center">
                                            <span class="text-white text-sm font-medium">
                                                ${currentUser.name.substring(0, 1)}
                                            </span>
                                        </div>
                                    </button>

                                    <!-- 下拉菜单 - 修复z-index问题 -->
                                    <div class="origin-top-right absolute right-0 mt-2 w-48 rounded-md shadow-lg bg-white ring-1 ring-black ring-opacity-5 hidden z-50"
                                         id="user-menu" role="menu">
                                        <div class="py-1" role="none">
                                            <a href="${pageContext.request.contextPath}/dashboard"
                                               class="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-100" role="menuitem">
                                                <i class="fas fa-tachometer-alt mr-2"></i>我的仪表板
                                            </a>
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
                            </div>
                        </c:when>
                        <c:otherwise>
                            <!-- 未登录用户显示 -->
                            <a href="${pageContext.request.contextPath}/auth/login" class="text-gray-700 hover:text-lib-secondary"><i class="fas fa-sign-in-alt mr-1"></i>登录</a>
                            <a href="${pageContext.request.contextPath}/auth/register" class="text-gray-700 hover:text-lib-secondary"><i class="fas fa-user-plus mr-1"></i>注册</a>
                        </c:otherwise>
                    </c:choose>
                </div>
                <button id="mobile-menu-button" class="md:hidden text-2xl">
                    <i class="fas fa-bars"></i>
                </button>
            </div>
        </div>
        <nav class="bg-lib-secondary">
            <div id="desktop-menu" class="container mx-auto px-4 sm:px-6 lg:px-8 hidden md:flex justify-center">
                <a href="#" class="text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark bg-lib-secondary-dark">首页</a>
                <a href="#" class="text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark">本馆概况</a>
                <a href="#" class="text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark">文献资源</a>
                <a href="#" class="text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark">读者服务</a>
                <a href="${pageContext.request.contextPath}/dashboard" class="text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark">我的图书馆</a>
            </div>
            <div id="mobile-menu" class="md:hidden hidden">
                <a href="#" class="block text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark bg-lib-secondary-dark">首页</a>
                <a href="#" class="block text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark">本馆概况</a>
                <a href="#" class="block text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark">文献资源</a>
                <a href="#" class="block text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark">读者服务</a>
                <a href="${pageContext.request.contextPath}/dashboard" class="block text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark">我的图书馆</a>
                <c:choose>
                    <c:when test="${isLoggedIn}">
                        <!-- 已登录用户移动端菜单 -->
                        <div class="border-t border-lib-secondary-dark my-2"></div>
                        <div class="px-4 py-2 text-white text-sm">
                            <i class="fas fa-user mr-1"></i>欢迎，${currentUser.name}
                        </div>
                        <a href="${pageContext.request.contextPath}/dashboard" class="block text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark"><i class="fas fa-tachometer-alt mr-1"></i>我的仪表板</a>
                        <a href="${pageContext.request.contextPath}/profile" class="block text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark"><i class="fas fa-user mr-1"></i>个人资料</a>
                        <a href="${pageContext.request.contextPath}/auth/logout" class="block text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark"><i class="fas fa-sign-out-alt mr-1"></i>退出登录</a>
                    </c:when>
                    <c:otherwise>
                        <!-- 未登录用户移动端菜单 -->
                        <a href="${pageContext.request.contextPath}/auth/login" class="block text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark"><i class="fas fa-sign-in-alt mr-1"></i>登录</a>
                        <a href="${pageContext.request.contextPath}/auth/register" class="block text-white px-4 py-3 text-sm font-medium hover:bg-lib-secondary-dark"><i class="fas fa-user-plus mr-1"></i>注册</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </nav>
    </header>

    <main class="flex-grow">
        <section class="hero-section bg-cover bg-center py-16 md:py-24">
            <div class="container mx-auto px-4">
                <div class="w-full max-w-3xl mx-auto bg-white/90 backdrop-blur-sm rounded-lg shadow-xl">
                    <div id="search-tabs" class="flex border-b-4 border-lib-accent rounded-t-lg overflow-hidden">
                        <button class="search-tab flex-1 p-4 text-center font-semibold text-lib-accent bg-white">统一检索</button>
                        <button class="search-tab flex-1 p-4 text-center font-semibold text-gray-600 hover:bg-gray-50">馆藏书目</button>
                    </div>
                    <div class="p-6 md:p-8">
                        <form action="${pageContext.request.contextPath}/books/search" method="get" class="flex flex-col sm:flex-row items-center">
                            <input type="text" name="title" placeholder="输入关键词..." class="flex-grow w-full p-3 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-lib-secondary" onfocus="showPrompt()" onblur="hidePrompt()">
                            <button type="submit" class="w-full sm:w-auto mt-2 sm:mt-0 sm:ml-2 px-4 py-3 bg-lib-accent text-white font-semibold rounded-md hover:bg-lib-accent-dark transition-colors flex items-center justify-center min-w-max">
                                <i class="fas fa-search mr-1"></i><span>搜索</span>
                            </button>
                        </form>
                        <c:choose>
                            <c:when test="${isLoggedIn}">
                                <p id="search-prompt" class="text-center text-sm text-gray-600 mt-4" style="display: none;">
                                    您可以搜索所有校内资源，包括图书、期刊等。
                                </p>
                            </c:when>
                            <c:otherwise>
                                <p id="search-prompt" class="text-center text-sm text-gray-600 mt-4" style="display: none;">
                                    本校资源仅对校内用户开放，请<a href='${pageContext.request.contextPath}/auth/login' class="text-lib-secondary hover:underline">登录</a>后使用。
                                </p>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </section>

        <section class="py-12 md:py-16 bg-white">
            <div class="container mx-auto px-4">
                <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-8 text-center">
                    <a href="#" class="p-4 rounded-lg hover:bg-gray-100 transition-colors">
                        <i class="fas fa-paper-plane text-4xl text-lib-secondary mb-3"></i>
                        <span class="font-medium">文献传递</span>
                    </a>
                    <a href="#" class="p-4 rounded-lg hover:bg-gray-100 transition-colors">
                        <i class="fas fa-calendar-check text-4xl text-lib-secondary mb-3"></i>
                        <span class="font-medium">智慧预约</span>
                    </a>
                    <a href="#" class="p-4 rounded-lg hover:bg-gray-100 transition-colors">
                        <i class="fas fa-graduation-cap text-4xl text-lib-secondary mb-3"></i>
                        <span class="font-medium">论文提交</span>
                    </a>
                    <a href="#" class="p-4 rounded-lg hover:bg-gray-100 transition-colors">
                        <i class="fas fa-book-medical text-4xl text-lib-secondary mb-3"></i>
                        <span class="font-medium">新书通报</span>
                    </a>
                    <a href="#" class="p-4 rounded-lg hover:bg-gray-100 transition-colors">
                        <i class="far fa-clock text-4xl text-lib-secondary mb-3"></i>
                        <span class="font-medium">开馆时间</span>
                    </a>
                    <a href="#" class="p-4 rounded-lg hover:bg-gray-100 transition-colors">
                        <i class="fas fa-chalkboard-teacher text-4xl text-lib-secondary mb-3"></i>
                        <span class="font-medium">新生指南</span>
                    </a>
                </div>
            </div>
        </section>
    </main>

    <footer class="bg-gray-800 text-white py-8">
        <div class="container mx-auto px-4 text-center text-sm">
            <p>&copy; 2025 大学图书管理系统. All Rights Reserved.</p>
        </div>
    </footer>

    <script>
        // 移动端菜单切换
        document.getElementById('mobile-menu-button').addEventListener('click', function() {
            var menu = document.getElementById('mobile-menu');
            menu.classList.toggle('hidden');
        });

        // 用户菜单切换
        function toggleUserMenu() {
            const menu = document.getElementById('user-menu');
            if (menu) {
                menu.classList.toggle('hidden');
            }
        }

        // 点击其他地方关闭用户菜单
        document.addEventListener('click', function(event) {
            const button = document.getElementById('user-menu-button');
            const menu = document.getElementById('user-menu');

            if (button && menu && !button.contains(event.target) && !menu.contains(event.target)) {
                menu.classList.add('hidden');
            }
        });

        // 搜索提示显示/隐藏
        function showPrompt() {
            document.getElementById('search-prompt').style.display = 'block';
        }
        function hidePrompt() {
            if (document.querySelector('input[name="keyword"]').value === '') {
                document.getElementById('search-prompt').style.display = 'none';
            }
        }

        // 搜索选项卡切换
        const searchTabs = document.querySelectorAll('.search-tab');
        searchTabs.forEach(tab => {
            tab.addEventListener('click', function() {
                // 移除所有选项卡的激活状态
                searchTabs.forEach(t => {
                    t.classList.remove('text-lib-accent', 'bg-white');
                    t.classList.add('text-gray-600', 'hover:bg-gray-50');
                });
                // 激活当前点击的选项卡
                this.classList.add('text-lib-accent', 'bg-white');
                this.classList.remove('text-gray-600', 'hover:bg-gray-50');
            });
        });
    </script>

</body>
</html>
