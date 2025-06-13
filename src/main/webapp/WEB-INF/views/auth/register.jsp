<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>用户注册 - 图书管理系统</title>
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
                创建您的新账户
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

            <form class="space-y-6" action="${pageContext.request.contextPath}/auth/register" method="post" id="registerForm">
                <div>
                    <label for="phone" class="block text-sm font-medium text-gray-700">
                        手机号 <span class="text-red-500">*</span>
                    </label>
                    <div class="mt-1">
                        <input id="phone" name="phone" type="tel" required
                               value="${phone}"
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请输入手机号">
                    </div>
                    <p class="mt-1 text-xs text-gray-500">用于登录和找回密码</p>
                </div>

                <div>
                    <label for="studentId" class="block text-sm font-medium text-gray-700">
                        学号 <span class="text-red-500">*</span>
                    </label>
                    <div class="mt-1">
                        <input id="studentId" name="studentId" type="text" required
                               value="${studentId}"
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请输入学号">
                    </div>
                </div>

                <div>
                    <label for="name" class="block text-sm font-medium text-gray-700">
                        姓名 <span class="text-red-500">*</span>
                    </label>
                    <div class="mt-1">
                        <input id="name" name="name" type="text" required
                               value="${name}"
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请输入真实姓名">
                    </div>
                </div>

                <div>
                    <label for="password" class="block text-sm font-medium text-gray-700">
                        密码 <span class="text-red-500">*</span>
                    </label>
                    <div class="mt-1">
                        <input id="password" name="password" type="password" required
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请输入密码">
                    </div>
                    <div class="mt-1">
                        <div id="password-strength" class="text-xs"></div>
                    </div>
                    <p class="mt-1 text-xs text-gray-500">密码至少6位，建议包含字母和数字</p>
                </div>

                <div>
                    <label for="confirmPassword" class="block text-sm font-medium text-gray-700">
                        确认密码 <span class="text-red-500">*</span>
                    </label>
                    <div class="mt-1">
                        <input id="confirmPassword" name="confirmPassword" type="password" required
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请再次输入密码">
                    </div>
                    <div id="password-match" class="mt-1 text-xs"></div>
                </div>

                <div class="flex items-center">
                    <input id="agree-terms" name="agree-terms" type="checkbox" required
                           class="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded">
                    <label for="agree-terms" class="ml-2 block text-sm text-gray-900">
                        我已阅读并同意 <a href="#" class="text-blue-600 hover:text-blue-500">用户协议</a> 和 <a href="#" class="text-blue-600 hover:text-blue-500">隐私政策</a>
                    </label>
                </div>

                <div>
                    <button type="submit"
                            class="group relative w-full flex justify-center py-2 px-4 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                        <span class="absolute left-0 inset-y-0 flex items-center pl-3">
                            <svg class="h-5 w-5 text-blue-500 group-hover:text-blue-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
                                <path d="M8 9a3 3 0 100-6 3 3 0 000 6zM8 11a6 6 0 016 6H2a6 6 0 016-6z" />
                            </svg>
                        </span>
                        注册
                    </button>
                </div>

                <div class="text-center">
                    <span class="text-sm text-gray-600">
                        已有账户？
                        <a href="${pageContext.request.contextPath}/auth/login" class="font-medium text-blue-600 hover:text-blue-500">
                            立即登录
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

        // 密码强度检查
        function checkPasswordStrength(password) {
            if (password.length < 6) {
                return { level: 'weak', text: '密码长度至少6位', color: 'text-red-500' };
            }

            const hasDigit = /\d/.test(password);
            const hasLetter = /[a-zA-Z]/.test(password);
            const hasSpecial = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password);

            if (hasDigit && hasLetter && hasSpecial) {
                return { level: 'strong', text: '强密码', color: 'text-green-500' };
            } else if (hasDigit && hasLetter) {
                return { level: 'medium', text: '中等密码', color: 'text-yellow-500' };
            } else {
                return { level: 'weak', text: '弱密码，建议包含字母和数字', color: 'text-red-500' };
            }
        }
        
        // 密码输入事件
        document.getElementById('password').addEventListener('input', function() {
            const password = this.value;
            const strengthDiv = document.getElementById('password-strength');
            
            if (password) {
                const strength = checkPasswordStrength(password);
                strengthDiv.textContent = strength.text;
                strengthDiv.className = 'text-xs ' + strength.color;
            } else {
                strengthDiv.textContent = '';
            }
        });
        
        // 确认密码检查
        function checkPasswordMatch() {
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            const matchDiv = document.getElementById('password-match');
            
            if (confirmPassword) {
                if (password === confirmPassword) {
                    matchDiv.textContent = '密码匹配';
                    matchDiv.className = 'mt-1 text-xs text-green-500';
                } else {
                    matchDiv.textContent = '密码不匹配';
                    matchDiv.className = 'mt-1 text-xs text-red-500';
                }
            } else {
                matchDiv.textContent = '';
            }
        }
        
        document.getElementById('password').addEventListener('input', checkPasswordMatch);
        document.getElementById('confirmPassword').addEventListener('input', checkPasswordMatch);
        
        // 表单提交验证
        document.getElementById('registerForm').addEventListener('submit', function(e) {
            const phone = document.getElementById('phone').value;
            const studentId = document.getElementById('studentId').value;
            const name = document.getElementById('name').value;
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            const agreeTerms = document.getElementById('agree-terms').checked;
            
            // 手机号格式验证
            const phoneRegex = /^1[3-9]\d{9}$/;
            if (!phoneRegex.test(phone)) {
                e.preventDefault();
                alert('请输入正确的手机号格式');
                return;
            }
            
            // 学号验证
            if (studentId.trim().length < 3) {
                e.preventDefault();
                alert('学号长度至少3位');
                return;
            }
            
            // 姓名验证
            if (name.trim().length < 2) {
                e.preventDefault();
                alert('姓名长度至少2位');
                return;
            }
            
            // 密码验证
            if (password.length < 6) {
                e.preventDefault();
                alert('密码长度至少6位');
                return;
            }
            
            // 确认密码验证
            if (password !== confirmPassword) {
                e.preventDefault();
                alert('两次输入的密码不一致');
                return;
            }
            
            // 协议确认
            if (!agreeTerms) {
                e.preventDefault();
                alert('请先同意用户协议和隐私政策');
                return;
            }
        });
        
        // 页面加载完成后检查登录状态
        document.addEventListener('DOMContentLoaded', function() {
            // 先检查登录状态
            checkLoginStatus();

            // 延迟聚焦，避免与重定向冲突
            setTimeout(function() {
                if (document.getElementById('phone')) {
                    document.getElementById('phone').focus();
                }
            }, 100);
        });
    </script>
</body>
</html>
