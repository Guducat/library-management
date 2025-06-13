<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>编辑图书 - 图书管理系统</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</head>
<body class="bg-gray-50">
    <!-- 头部导航 -->
    <jsp:include page="../components/header.jsp" />
    
    <!-- 主要内容区域 -->
    <main class="max-w-4xl mx-auto py-6 sm:px-6 lg:px-8">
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
                        <a href="${pageContext.request.contextPath}/admin/books" 
                           class="text-sm font-medium text-gray-700 hover:text-blue-600">
                            图书管理
                        </a>
                    </div>
                </li>
                <li aria-current="page">
                    <div class="flex items-center">
                        <i class="fas fa-chevron-right text-gray-400 mx-2"></i>
                        <span class="text-sm font-medium text-gray-500">编辑图书</span>
                    </div>
                </li>
            </ol>
        </nav>

        <!-- 页面标题 -->
        <div class="mb-6">
            <h1 class="text-3xl font-bold text-gray-900">
                <i class="fas fa-edit mr-3"></i>
                编辑图书
            </h1>
            <p class="mt-2 text-sm text-gray-600">正在编辑图书: <c:out value="${book.title}" /></p>
        </div>

        <!-- 编辑图书表单 -->
        <div class="bg-white shadow rounded-lg">
            <div class="px-6 py-4 border-b border-gray-200">
                <h2 class="text-lg font-medium text-gray-900">
                    <i class="fas fa-book mr-2"></i>
                    图书信息
                </h2>
            </div>
            <div class="px-6 py-4">
                <form method="POST" action="${pageContext.request.contextPath}/admin/books/edit" class="space-y-6">
                    <input type="hidden" name="id" value="<c:out value="${book.id}" />">
                    
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <!-- 书名 -->
                        <div class="md:col-span-2">
                            <label for="title" class="block text-sm font-medium text-gray-700">
                                书名 <span class="text-red-500">*</span>
                            </label>
                            <input type="text" id="title" name="title" required
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="请输入图书名称" value="<c:out value="${book.title}" />">
                        </div>
                        
                        <!-- 作者 -->
                        <div>
                            <label for="author" class="block text-sm font-medium text-gray-700">
                                作者
                            </label>
                            <input type="text" id="author" name="author"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="请输入作者姓名" value="<c:out value="${book.author}" />">
                        </div>
                        
                        <!-- ISBN -->
                        <div>
                            <label for="isbn" class="block text-sm font-medium text-gray-700">
                                ISBN
                            </label>
                            <input type="text" id="isbn" name="isbn"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="请输入ISBN号码" value="<c:out value="${book.isbn}" />">
                            <p class="mt-1 text-xs text-gray-500">ISBN号码用于唯一标识图书，可选填</p>
                        </div>
                        
                        <!-- 分类 -->
                        <div>
                            <label for="category" class="block text-sm font-medium text-gray-700">
                                分类
                            </label>
                            <select id="category" name="category"
                                    class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                                <option value="">请选择分类</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat}" <c:if test="${cat == book.category}">selected</c:if>>${cat}</option>
                                </c:forEach>
                                <!-- 常见分类选项 -->
                                <option value="计算机科学" <c:if test="${'计算机科学' == book.category}">selected</c:if>>计算机科学</option>
                                <option value="文学" <c:if test="${'文学' == book.category}">selected</c:if>>文学</option>
                                <option value="历史" <c:if test="${'历史' == book.category}">selected</c:if>>历史</option>
                                <option value="哲学" <c:if test="${'哲学' == book.category}">selected</c:if>>哲学</option>
                                <option value="经济学" <c:if test="${'经济学' == book.category}">selected</c:if>>经济学</option>
                                <option value="管理学" <c:if test="${'管理学' == book.category}">selected</c:if>>管理学</option>
                                <option value="艺术" <c:if test="${'艺术' == book.category}">selected</c:if>>艺术</option>
                                <option value="科学" <c:if test="${'科学' == book.category}">selected</c:if>>科学</option>
                                <option value="教育" <c:if test="${'教育' == book.category}">selected</c:if>>教育</option>
                                <option value="其他" <c:if test="${'其他' == book.category}">selected</c:if>>其他</option>
                            </select>
                        </div>
                        
                        <!-- 自定义分类 -->
                        <div>
                            <label for="customCategory" class="block text-sm font-medium text-gray-700">
                                自定义分类
                            </label>
                            <input type="text" id="customCategory" name="customCategory"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="如果上面没有合适的分类，请输入新分类" value="<c:out value="${customCategory}" />">
                            <p class="mt-1 text-xs text-gray-500">如果填写了自定义分类，将优先使用自定义分类</p>
                        </div>

                        <!-- 出版社 -->
                        <div>
                            <label for="publisher" class="block text-sm font-medium text-gray-700">
                                出版社
                            </label>
                            <input type="text" id="publisher" name="publisher"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="请输入出版社名称" value="<c:out value="${book.publisher}" />">
                        </div>

                        <!-- 出版年份 -->
                        <div>
                            <label for="publishYear" class="block text-sm font-medium text-gray-700">
                                出版年份
                            </label>
                            <input type="number" id="publishYear" name="publishYear" min="1000" max="2030"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="例如：2023" value="<c:out value="${book.publishYear}" />">
                            <p class="mt-1 text-xs text-gray-500">请输入有效的出版年份（1000-2030）</p>
                        </div>

                        <!-- 页数 -->
                        <div>
                            <label for="pages" class="block text-sm font-medium text-gray-700">
                                页数
                            </label>
                            <input type="number" id="pages" name="pages" min="1"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="例如：300" value="<c:out value="${book.pages}" />">
                            <p class="mt-1 text-xs text-gray-500">请输入图书的总页数</p>
                        </div>

                        <!-- 价格 -->
                        <div>
                            <label for="price" class="block text-sm font-medium text-gray-700">
                                价格（元）
                            </label>
                            <input type="number" id="price" name="price" min="0" step="0.01"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="例如：59.99" value="<c:out value="${book.price}" />">
                            <p class="mt-1 text-xs text-gray-500">请输入图书价格，支持小数</p>
                        </div>

                        <!-- 书架位置 -->
                        <div class="md:col-span-2">
                            <label for="location" class="block text-sm font-medium text-gray-700">
                                书架位置
                            </label>
                            <input type="text" id="location" name="location"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="例如：A区-1层-001号书架" value="<c:out value="${book.location}" />">
                            <p class="mt-1 text-xs text-gray-500">请输入图书在图书馆中的具体位置</p>
                        </div>

                        <!-- 损毁状态 -->
                        <div class="md:col-span-2">
                            <div class="flex items-center">
                                <input type="checkbox" id="isDamaged" name="isDamaged" value="true"
                                       class="h-4 w-4 text-red-600 focus:ring-red-500 border-gray-300 rounded"
                                       <c:if test="${book.status == 'DAMAGED'}">checked</c:if>>
                                <label for="isDamaged" class="ml-2 block text-sm font-medium text-gray-700">
                                    <i class="fas fa-exclamation-triangle text-red-500 mr-1"></i>
                                    标记为已损毁
                                </label>
                            </div>
                            <p class="mt-1 text-xs text-gray-500">勾选此项将把图书状态设置为"已损毁"，损毁的图书无法被借阅</p>
                        </div>
                    </div>
                    
                    <!-- 提交按钮 -->
                    <div class="flex justify-end space-x-3 pt-6 border-t border-gray-200">
                        <a href="${pageContext.request.contextPath}/admin/books" 
                           class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500">
                            <i class="fas fa-times mr-2"></i>
                            取消
                        </a>
                        <button type="submit" 
                                class="px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500">
                            <i class="fas fa-save mr-2"></i>
                            更新图书
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </main>

    <script>
        // 页面加载完成后初始化
        document.addEventListener('DOMContentLoaded', function() {
            // 如果有自定义分类，清空下拉选择
            const customCategoryInput = document.getElementById('customCategory');
            const categorySelect = document.getElementById('category');

            if (customCategoryInput.value.trim()) {
                categorySelect.value = '';
            }
        });

        // 处理自定义分类
        document.getElementById('customCategory').addEventListener('input', function() {
            const customCategory = this.value.trim();
            const categorySelect = document.getElementById('category');

            if (customCategory) {
                // 如果有自定义分类，清空下拉选择
                categorySelect.value = '';
            }
        });

        document.getElementById('category').addEventListener('change', function() {
            if (this.value) {
                // 如果选择了分类，清空自定义分类
                document.getElementById('customCategory').value = '';
            }
        });
        
        // 表单提交前处理分类和验证
        document.querySelector('form').addEventListener('submit', function(e) {
            // 处理自定义分类
            const customCategory = document.getElementById('customCategory').value.trim();
            const categorySelect = document.getElementById('category');

            if (customCategory) {
                // 如果有自定义分类，将其设置为分类值
                categorySelect.value = customCategory;
            }

            // 表单验证
            const title = document.getElementById('title').value.trim();
            const isbn = document.getElementById('isbn').value.trim();
            const publishYear = document.getElementById('publishYear').value;
            const pages = document.getElementById('pages').value;
            const price = document.getElementById('price').value;

            // 验证书名
            if (!title) {
                e.preventDefault();
                alert('请输入图书名称');
                document.getElementById('title').focus();
                return false;
            }

            // 验证ISBN格式（如果填写了）
            if (isbn && !/^\d{10}$|^\d{13}$/.test(isbn)) {
                e.preventDefault();
                alert('ISBN格式不正确，应为10位或13位数字');
                document.getElementById('isbn').focus();
                return false;
            }

            // 验证出版年份
            if (publishYear && (publishYear < 1900 || publishYear > 2100)) {
                e.preventDefault();
                alert('请检查出版年份！');
                document.getElementById('publishYear').focus();
                return false;
            }

            // 验证页数
            if (pages && pages <= 0) {
                e.preventDefault();
                alert('页数必须大于0');
                document.getElementById('pages').focus();
                return false;
            }

            // 验证价格
            if (price && price < 0) {
                e.preventDefault();
                alert('价格不能为负数');
                document.getElementById('price').focus();
                return false;
            }
        });
    </script>
</body>
</html>
