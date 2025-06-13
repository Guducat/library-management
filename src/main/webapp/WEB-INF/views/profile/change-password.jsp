<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>修改密码 - 图书管理系统</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
</head>
<body class="bg-gray-50">
    <!-- 引入头部组件 -->
    <jsp:include page="../components/header.jsp" />
    
    <!-- 引入标签栏组件 -->
    <jsp:include page="../components/tabbar.jsp" />
    
    <main class="max-w-2xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        <div class="mb-6">
            <h1 class="text-2xl font-bold text-gray-900">修改密码</h1>
            <p class="mt-1 text-sm text-gray-600">为了账户安全，请定期更换密码</p>
        </div>
        
        <!-- 成功消息 -->
        <c:if test="${not empty success}">
            <div class="mb-6 bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded relative">
                <span class="block sm:inline">${success}</span>
            </div>
        </c:if>
        
        <!-- 错误消息 -->
        <c:if test="${not empty error}">
            <div class="mb-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded relative">
                <span class="block sm:inline">${error}</span>
            </div>
        </c:if>
        
        <div class="bg-white shadow rounded-lg">
            <form method="post" action="${pageContext.request.contextPath}/profile/change-password" class="space-y-6 p-6">
                
                <!-- 当前密码 -->
                <div>
                    <label for="oldPassword" class="block text-sm font-medium text-gray-700">
                        当前密码 <span class="text-red-500">*</span>
                    </label>
                    <div class="mt-1 relative">
                        <input type="password" id="oldPassword" name="oldPassword" required
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请输入当前密码">
                        <button type="button" onclick="togglePassword('oldPassword')" 
                                class="absolute inset-y-0 right-0 pr-3 flex items-center">
                            <i class="fas fa-eye text-gray-400 hover:text-gray-600" id="oldPassword-icon"></i>
                        </button>
                    </div>
                    <p class="mt-2 text-sm text-gray-500">
                        请输入您当前使用的密码进行验证
                    </p>
                </div>
                
                <!-- 新密码 -->
                <div>
                    <label for="newPassword" class="block text-sm font-medium text-gray-700">
                        新密码 <span class="text-red-500">*</span>
                    </label>
                    <div class="mt-1 relative">
                        <input type="password" id="newPassword" name="newPassword" required
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请输入新密码">
                        <button type="button" onclick="togglePassword('newPassword')" 
                                class="absolute inset-y-0 right-0 pr-3 flex items-center">
                            <i class="fas fa-eye text-gray-400 hover:text-gray-600" id="newPassword-icon"></i>
                        </button>
                    </div>
                    <!-- 密码强度指示器 -->
                    <div class="mt-2">
                        <div class="flex items-center space-x-2">
                            <div class="flex-1">
                                <div class="bg-gray-200 rounded-full h-2">
                                    <div id="password-strength-bar" class="h-2 rounded-full transition-all duration-300" style="width: 0%"></div>
                                </div>
                            </div>
                            <span id="password-strength-text" class="text-sm text-gray-500">密码强度</span>
                        </div>
                    </div>
                    <p class="mt-2 text-sm text-gray-500">
                        密码至少6位，建议包含字母、数字和特殊字符
                    </p>
                </div>
                
                <!-- 确认新密码 -->
                <div>
                    <label for="confirmPassword" class="block text-sm font-medium text-gray-700">
                        确认新密码 <span class="text-red-500">*</span>
                    </label>
                    <div class="mt-1 relative">
                        <input type="password" id="confirmPassword" name="confirmPassword" required
                               class="appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                               placeholder="请再次输入新密码">
                        <button type="button" onclick="togglePassword('confirmPassword')" 
                                class="absolute inset-y-0 right-0 pr-3 flex items-center">
                            <i class="fas fa-eye text-gray-400 hover:text-gray-600" id="confirmPassword-icon"></i>
                        </button>
                    </div>
                    <p id="password-match-message" class="mt-2 text-sm text-gray-500">
                        请再次输入新密码进行确认
                    </p>
                </div>
                
                <!-- 密码要求说明 -->
                <div class="bg-blue-50 rounded-md p-4">
                    <h3 class="text-sm font-medium text-blue-900 mb-2">密码安全要求</h3>
                    <ul class="text-sm text-blue-700 space-y-1">
                        <li class="flex items-center">
                            <i class="fas fa-check-circle text-green-500 mr-2"></i>
                            密码长度至少6位字符
                        </li>
                        <li class="flex items-center">
                            <i class="fas fa-check-circle text-green-500 mr-2"></i>
                            建议包含大小写字母
                        </li>
                        <li class="flex items-center">
                            <i class="fas fa-check-circle text-green-500 mr-2"></i>
                            建议包含数字
                        </li>
                        <li class="flex items-center">
                            <i class="fas fa-check-circle text-green-500 mr-2"></i>
                            建议包含特殊字符（如 !@#$%^&*）
                        </li>
                        <li class="flex items-center">
                            <i class="fas fa-times-circle text-red-500 mr-2"></i>
                            不能与当前密码相同
                        </li>
                    </ul>
                </div>
                
                <!-- 操作按钮 -->
                <div class="flex justify-end space-x-3">
                    <a href="${pageContext.request.contextPath}/profile"
                       class="bg-white py-2 px-4 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                        取消
                    </a>
                    <button type="submit" id="submit-button" disabled
                            class="ml-3 inline-flex justify-center py-2 px-4 border border-transparent shadow-sm text-sm font-medium rounded-md text-white bg-gray-400 cursor-not-allowed">
                        修改密码
                    </button>
                </div>
            </form>
        </div>
        
        <!-- 安全提示 -->
        <div class="mt-6 bg-yellow-50 border border-yellow-200 rounded-md p-4">
            <div class="flex">
                <div class="flex-shrink-0">
                    <i class="fas fa-shield-alt text-yellow-400"></i>
                </div>
                <div class="ml-3">
                    <h3 class="text-sm font-medium text-yellow-800">安全提示</h3>
                    <div class="mt-2 text-sm text-yellow-700">
                        <ul class="list-disc pl-5 space-y-1">
                            <li>请使用强密码，避免使用生日、姓名等容易猜测的信息</li>
                            <li>不要在公共场所或他人面前输入密码</li>
                            <li>建议定期更换密码，提高账户安全性</li>
                            <li>如果怀疑密码泄露，请立即修改密码</li>
                        </ul>
                    </div>
                </div>
            </div>
        </div>
    </main>
    
    <script>
        // 切换密码显示/隐藏
        function togglePassword(inputId) {
            const input = document.getElementById(inputId);
            const icon = document.getElementById(inputId + '-icon');
            
            if (input.type === 'password') {
                input.type = 'text';
                icon.classList.remove('fa-eye');
                icon.classList.add('fa-eye-slash');
            } else {
                input.type = 'password';
                icon.classList.remove('fa-eye-slash');
                icon.classList.add('fa-eye');
            }
        }
        
        // 密码强度检查
        function checkPasswordStrength(password) {
            if (password.length < 6) {
                return { level: 'weak', text: '密码长度至少6位', color: 'bg-red-500', width: '25%' };
            }
            
            const hasDigit = /\d/.test(password);
            const hasLower = /[a-z]/.test(password);
            const hasUpper = /[A-Z]/.test(password);
            const hasSpecial = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password);
            
            const score = [hasDigit, hasLower, hasUpper, hasSpecial].filter(Boolean).length;
            
            if (score >= 3) {
                return { level: 'strong', text: '强密码', color: 'bg-green-500', width: '100%' };
            } else if (score >= 2) {
                return { level: 'medium', text: '中等密码', color: 'bg-yellow-500', width: '75%' };
            } else {
                return { level: 'weak', text: '弱密码', color: 'bg-red-500', width: '50%' };
            }
        }
        
        // 验证表单
        function validateForm() {
            const oldPassword = document.getElementById('oldPassword').value;
            const newPassword = document.getElementById('newPassword').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            const submitButton = document.getElementById('submit-button');
            
            const isValid = oldPassword.length > 0 && 
                           newPassword.length >= 6 && 
                           newPassword === confirmPassword &&
                           oldPassword !== newPassword;
            
            if (isValid) {
                submitButton.disabled = false;
                submitButton.classList.remove('bg-gray-400', 'cursor-not-allowed');
                submitButton.classList.add('bg-blue-600', 'hover:bg-blue-700');
            } else {
                submitButton.disabled = true;
                submitButton.classList.add('bg-gray-400', 'cursor-not-allowed');
                submitButton.classList.remove('bg-blue-600', 'hover:bg-blue-700');
            }
        }
        
        // 新密码输入事件
        document.getElementById('newPassword').addEventListener('input', function() {
            const password = this.value;
            const strength = checkPasswordStrength(password);
            
            const strengthBar = document.getElementById('password-strength-bar');
            const strengthText = document.getElementById('password-strength-text');
            
            // 移除所有可能的颜色类
            strengthBar.classList.remove('bg-gray-200', 'bg-red-500', 'bg-yellow-500', 'bg-green-500');
            
            // 设置宽度和添加颜色类
            strengthBar.style.width = strength.width;
            strengthBar.classList.add(strength.color);
            
            // 更新文本和颜色
            strengthText.textContent = strength.text;
            strengthText.classList.remove('text-gray-500', 'text-red-600', 'text-yellow-600', 'text-green-600');
            
            if (strength.level === 'strong') {
                strengthText.classList.add('text-green-600');
            } else if (strength.level === 'medium') {
                strengthText.classList.add('text-yellow-600');
            } else {
                strengthText.classList.add('text-red-600');
            }
            
            validateForm();
        });
        
        // 确认密码输入事件
        document.getElementById('confirmPassword').addEventListener('input', function() {
            const newPassword = document.getElementById('newPassword').value;
            const confirmPassword = this.value;
            const messageElement = document.getElementById('password-match-message');
            
            if (confirmPassword.length > 0) {
                if (newPassword === confirmPassword) {
                    messageElement.textContent = '密码匹配';
                    messageElement.className = 'mt-2 text-sm text-green-600';
                } else {
                    messageElement.textContent = '密码不匹配';
                    messageElement.className = 'mt-2 text-sm text-red-600';
                }
            } else {
                messageElement.textContent = '请再次输入新密码进行确认';
                messageElement.className = 'mt-2 text-sm text-gray-500';
            }
            
            validateForm();
        });
        
        // 旧密码输入事件
        document.getElementById('oldPassword').addEventListener('input', validateForm);
        
        // 表单提交验证
        document.querySelector('form').addEventListener('submit', function(e) {
            const oldPassword = document.getElementById('oldPassword').value;
            const newPassword = document.getElementById('newPassword').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            
            if (!oldPassword) {
                e.preventDefault();
                alert('请输入当前密码');
                return;
            }
            
            if (newPassword.length < 6) {
                e.preventDefault();
                alert('新密码长度至少6位');
                return;
            }
            
            if (newPassword !== confirmPassword) {
                e.preventDefault();
                alert('新密码和确认密码不一致');
                return;
            }
            
            if (oldPassword === newPassword) {
                e.preventDefault();
                alert('新密码不能与当前密码相同');
                return;
            }
        });
    </script>
    
    <!-- Font Awesome图标库 -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</body>
</html>
