<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>用户登录 - 图书管理系统</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
</head>
<body class="min-h-screen bg-gray-50 flex flex-col justify-center py-12 sm:px-6 lg:px-8">
    <div class="sm:mx-auto sm:w-full sm:max-w-md">
        <div class="text-center">
            <div class="flex items-center justify-center">
                <i class="fas fa-university text-4xl text-blue-900 mr-3"></i>
                <div>
                    <h1 class="text-xl md:text-2xl font-bold text-blue-900">大学图书管理系统</h1>
                    <p class="text-xs text-gray-500">UNIVERSITY LIBRARY MANAGEMENT SYSTEM</p>
                </div>
            </div>
            <p class="mt-2 text-sm text-gray-600">
                请登录您的账户
            </p>
        </div>
    </div>

    <div class="mt-8 sm:mx-auto sm:w-full sm:max-w-md">
        <div class="bg-white py-8 px-4 shadow sm:rounded-lg sm:px-10">
            <!-- 错误消息显示 -->
            <c:if test="${not empty error}">
                <div class="mb-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded relative" role="alert">
                    <span class="block sm:inline">${error}</span>
                </div>
            </c:if>

            <form class="space-y-6" action="${pageContext.request.contextPath}/auth/login" method="post">
                <div>
                    <label for="phone" class="block text-sm font-medium text-gray-700">
                        手机号
                    </label>
                    <div class="mt-1">
                        <input id="phone" name="phone" type="tel" required
                               value="${phone}"
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请输入手机号">
                    </div>
                </div>

                <div>
                    <label for="password" class="block text-sm font-medium text-gray-700">
                        密码
                    </label>
                    <div class="mt-1">
                        <input id="password" name="password" type="password" required
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请输入密码">
                    </div>
                </div>

                <div class="flex items-center justify-between">
                    <div class="flex items-center">
                        <input id="remember-me" name="remember-me" type="checkbox"
                               <c:if test="${rememberMe}">checked="checked"</c:if>
                               class="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded">
                        <label for="remember-me" class="ml-2 block text-sm text-gray-900">
                            记住我
                        </label>
                    </div>

                    <div class="text-sm">
                        <a href="#" class="font-medium text-blue-600 hover:text-blue-500">
                            忘记密码？
                        </a>
                    </div>
                </div>

                <div>
                    <button type="submit"
                            class="group relative w-full flex justify-center py-2 px-4 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                        <span class="absolute left-0 inset-y-0 flex items-center pl-3">
                            <svg class="h-5 w-5 text-blue-500 group-hover:text-blue-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
                                <path fill-rule="evenodd" d="M5 9V7a5 5 0 0110 0v2a2 2 0 012 2v5a2 2 0 01-2 2H5a2 2 0 01-2-2v-5a2 2 0 012-2zm8-2v2H7V7a3 3 0 016 0z" clip-rule="evenodd" />
                            </svg>
                        </span>
                        登录
                    </button>
                </div>

                <div class="text-center">
                    <span class="text-sm text-gray-600">
                        还没有账户？
                        <a href="${pageContext.request.contextPath}/auth/register" class="font-medium text-blue-600 hover:text-blue-500">
                            立即注册
                        </a>
                    </span>
                </div>
            </form>
        </div>
    </div>

    <!-- Loading状态显示 -->
    <div id="loading-overlay" class="fixed inset-0 bg-gray-600 bg-opacity-50 flex items-center justify-center hidden z-50">
        <div class="bg-white rounded-lg p-6 flex items-center space-x-3">
            <div class="animate-spin rounded-full h-6 w-6 border-b-2 border-blue-600"></div>
            <span class="text-gray-700">正在检查登录状态...</span>
        </div>
    </div>

    <script>
        // 显示loading状态
        function showLoading() {
            document.getElementById('loading-overlay').classList.remove('hidden');
        }

        // 隐藏loading状态
        function hideLoading() {
            document.getElementById('loading-overlay').classList.add('hidden');
        }

        // 检查用户是否已登录
        function checkLoginStatus() {
            showLoading();

            // 发送AJAX请求检查登录状态
            fetch('${pageContext.request.contextPath}/auth/check-login', {
                method: 'GET',
                credentials: 'same-origin'
            })
            .then(response => response.json())
            .then(data => {
                hideLoading();
                if (data.loggedIn) {
                    // 用户已登录，重定向到dashboard
                    window.location.href = '${pageContext.request.contextPath}/dashboard';
                }
            })
            .catch(error => {
                hideLoading();
                console.error('检查登录状态失败:', error);
            });
        }

        // 表单验证
        document.querySelector('form').addEventListener('submit', function(e) {
            const phone = document.getElementById('phone').value;
            const password = document.getElementById('password').value;

            // 手机号格式验证
            const phoneRegex = /^1[3-9]\d{9}$/;
            if (!phoneRegex.test(phone)) {
                e.preventDefault();
                alert('请输入正确的手机号格式');
                return;
            }

            // 密码长度验证
            if (password.length < 6) {
                e.preventDefault();
                alert('密码长度至少6位');
                return;
            }
        });

        // 获取Cookie值的函数
        function getCookie(name) {
            const value = "; " + document.cookie;
            const parts = value.split("; " + name + "=");
            if (parts.length === 2) return parts.pop().split(";").shift();
            return null;
        }

        // 页面加载完成后检查登录状态
        document.addEventListener('DOMContentLoaded', function() {
            // 先检查登录状态
            checkLoginStatus();

            // 自动填充记住的手机号
            const rememberedPhone = getCookie('rememberPhone');
            if (rememberedPhone && !document.getElementById('phone').value) {
                document.getElementById('phone').value = rememberedPhone;
                document.getElementById('remember-me').checked = true;
                // 如果有记住的手机号，聚焦到密码框
                document.getElementById('password').focus();
            } else {
                // 延迟聚焦到手机号框，避免与重定向冲突
                setTimeout(function() {
                    if (document.getElementById('phone')) {
                        document.getElementById('phone').focus();
                    }
                }, 100);
            }
        });
    </script>
</body>
</html>
