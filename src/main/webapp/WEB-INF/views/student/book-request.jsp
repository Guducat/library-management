<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>购书申请 - 图书管理系统</title>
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
        <!-- 成功/错误消息 -->
        <c:if test="${not empty sessionScope.successMessage}">
            <div class="mx-4 mb-4 bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded">
                <i class="fas fa-check-circle mr-2"></i>${sessionScope.successMessage}
                <c:remove var="successMessage" scope="session" />
            </div>
        </c:if>
        <c:if test="${not empty sessionScope.errorMessage}">
            <div class="mx-4 mb-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                <i class="fas fa-exclamation-circle mr-2"></i>${sessionScope.errorMessage}
                <c:remove var="errorMessage" scope="session" />
            </div>
        </c:if>
        
        <!-- 页面标题 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white overflow-hidden shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <div class="flex items-center">
                        <div class="flex-shrink-0">
                            <div class="h-12 w-12 rounded-full bg-blue-500 flex items-center justify-center">
                                <i class="fas fa-book-medical text-white text-lg"></i>
                            </div>
                        </div>
                        <div class="ml-4">
                            <h1 class="text-2xl font-bold text-gray-900">购书申请</h1>
                            <p class="text-gray-600">提交您希望图书馆采购的图书信息</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 申请状态提示 -->
        <c:if test="${not canSubmit}">
            <div class="px-4 py-6 sm:px-0">
                <div class="bg-yellow-50 border border-yellow-200 rounded-lg p-6">
                    <div class="flex">
                        <div class="flex-shrink-0">
                            <i class="fas fa-exclamation-triangle text-yellow-400 text-xl"></i>
                        </div>
                        <div class="ml-3">
                            <h3 class="text-sm font-medium text-yellow-800">暂时无法提交申请</h3>
                            <div class="mt-2 text-sm text-yellow-700">
                                <p>${canSubmitMessage}</p>
                            </div>
                            <div class="mt-4">
                                <a href="${pageContext.request.contextPath}/book-requests" 
                                   class="inline-flex items-center px-3 py-2 border border-transparent text-sm leading-4 font-medium rounded-md text-yellow-700 bg-yellow-100 hover:bg-yellow-200 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-yellow-500">
                                    查看我的申请
                                    <i class="fas fa-arrow-right ml-2"></i>
                                </a>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>
        
        <!-- 申请表单 -->
        <div class="px-4 py-6 sm:px-0">
            <div class="bg-white shadow rounded-lg">
                <div class="px-4 py-5 sm:p-6">
                    <h3 class="text-lg leading-6 font-medium text-gray-900 mb-6">
                        <i class="fas fa-edit mr-2"></i>填写申请信息
                    </h3>
                    
                    <form id="requestForm" method="post" action="${pageContext.request.contextPath}/book-requests/add" 
                          class="space-y-6" ${not canSubmit ? 'style="pointer-events: none; opacity: 0.6;"' : ''}>
                        
                        <!-- 书名 -->
                        <div>
                            <label for="title" class="block text-sm font-medium text-gray-700">
                                书名 <span class="text-red-500">*</span>
                            </label>
                            <div class="mt-1">
                                <input type="text" id="title" name="title" required maxlength="200"
                                       class="shadow-sm focus:ring-blue-500 focus:border-blue-500 block w-full sm:text-sm border-gray-300 rounded-md"
                                       placeholder="请输入图书名称">
                            </div>
                            <p class="mt-2 text-sm text-gray-500">请输入您希望图书馆采购的图书名称</p>
                        </div>
                        
                        <!-- 出版社 -->
                        <div>
                            <label for="publisher" class="block text-sm font-medium text-gray-700">
                                出版社 <span class="text-red-500">*</span>
                            </label>
                            <div class="mt-1">
                                <input type="text" id="publisher" name="publisher" required maxlength="100"
                                       class="shadow-sm focus:ring-blue-500 focus:border-blue-500 block w-full sm:text-sm border-gray-300 rounded-md"
                                       placeholder="请输入出版社名称">
                            </div>
                            <p class="mt-2 text-sm text-gray-500">请输入图书的出版社名称</p>
                        </div>
                        
                        <!-- 作者 -->
                        <div>
                            <label for="author" class="block text-sm font-medium text-gray-700">
                                作者 <span class="text-red-500">*</span>
                            </label>
                            <div class="mt-1">
                                <input type="text" id="author" name="author" required maxlength="100"
                                       class="shadow-sm focus:ring-blue-500 focus:border-blue-500 block w-full sm:text-sm border-gray-300 rounded-md"
                                       placeholder="请输入作者姓名">
                            </div>
                            <p class="mt-2 text-sm text-gray-500">请输入图书的作者姓名</p>
                        </div>
                        
                        <!-- ISBN号 -->
                        <div>
                            <label for="isbn" class="block text-sm font-medium text-gray-700">
                                ISBN号 <span class="text-gray-400">(可选)</span>
                            </label>
                            <div class="mt-1">
                                <input type="text" id="isbn" name="isbn" maxlength="20"
                                       class="shadow-sm focus:ring-blue-500 focus:border-blue-500 block w-full sm:text-sm border-gray-300 rounded-md"
                                       placeholder="请输入ISBN号（如果知道的话）">
                            </div>
                            <p class="mt-2 text-sm text-gray-500">如果您知道图书的ISBN号，请填写，这将有助于我们更准确地找到图书</p>
                        </div>
                        
                        <!-- 申请说明 -->
                        <div class="bg-blue-50 border border-blue-200 rounded-lg p-4">
                            <div class="flex">
                                <div class="flex-shrink-0">
                                    <i class="fas fa-info-circle text-blue-400"></i>
                                </div>
                                <div class="ml-3">
                                    <h3 class="text-sm font-medium text-blue-800">申请说明</h3>
                                    <div class="mt-2 text-sm text-blue-700">
                                        <ul class="list-disc list-inside space-y-1">
                                            <li>每位学生每3天只能提交一次购书申请</li>
                                            <li>请确保填写的图书信息准确无误</li>
                                            <li>管理员会在收到申请后进行审核</li>
                                            <li>审核通过的图书将在采购后通知您</li>
                                        </ul>
                                    </div>
                                </div>
                            </div>
                        </div>
                        
                        <!-- 提交按钮 -->
                        <div class="flex justify-end space-x-3">
                            <a href="${pageContext.request.contextPath}/book-requests"
                               class="inline-flex items-center px-4 py-2 border border-gray-300 shadow-sm text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                                <i class="fas fa-arrow-left mr-2"></i>返回列表
                            </a>
                            <c:if test="${canSubmit}">
                                <button type="submit"
                                        class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                                    <i class="fas fa-paper-plane mr-2"></i>提交申请
                                </button>
                            </c:if>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </main>
    
    <!-- 模态框组件 -->
    <jsp:include page="../components/modal.jsp" />
    
    <script>
        // 页面加载完成后的初始化
        document.addEventListener('DOMContentLoaded', function() {
            console.log('购书申请页面加载完成');
            
            // 如果不能提交申请，禁用表单
            <c:if test="${not canSubmit}">
                const form = document.getElementById('requestForm');
                const inputs = form.querySelectorAll('input, button');
                inputs.forEach(input => {
                    input.disabled = true;
                });
            </c:if>
        });
        
        // 表单验证
        document.getElementById('requestForm').addEventListener('submit', function(e) {
            const title = document.getElementById('title').value.trim();
            const publisher = document.getElementById('publisher').value.trim();
            const author = document.getElementById('author').value.trim();
            const isbn = document.getElementById('isbn').value.trim();
            
            // 验证必填字段
            if (!title) {
                e.preventDefault();
                showError('验证失败', '请输入图书名称');
                document.getElementById('title').focus();
                return false;
            }
            
            if (!publisher) {
                e.preventDefault();
                showError('验证失败', '请输入出版社名称');
                document.getElementById('publisher').focus();
                return false;
            }
            
            if (!author) {
                e.preventDefault();
                showError('验证失败', '请输入作者姓名');
                document.getElementById('author').focus();
                return false;
            }
            
            // 验证字段长度
            if (title.length > 200) {
                e.preventDefault();
                showError('验证失败', '图书名称长度不能超过200个字符');
                document.getElementById('title').focus();
                return false;
            }
            
            if (publisher.length > 100) {
                e.preventDefault();
                showError('验证失败', '出版社名称长度不能超过100个字符');
                document.getElementById('publisher').focus();
                return false;
            }
            
            if (author.length > 100) {
                e.preventDefault();
                showError('验证失败', '作者姓名长度不能超过100个字符');
                document.getElementById('author').focus();
                return false;
            }
            
            if (isbn && isbn.length > 20) {
                e.preventDefault();
                showError('验证失败', 'ISBN号长度不能超过20个字符');
                document.getElementById('isbn').focus();
                return false;
            }
            
            // 显示提交确认
            e.preventDefault();
            showConfirm('确认提交', '确定要提交这个购书申请吗？', function() {
                // 用户确认后提交表单
                document.getElementById('requestForm').submit();
            });
        });
    </script>
</body>
</html>
