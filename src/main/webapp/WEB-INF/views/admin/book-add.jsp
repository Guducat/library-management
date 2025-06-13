<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>添加图书 - 图书管理系统</title>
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
                        <span class="text-sm font-medium text-gray-500">添加图书</span>
                    </div>
                </li>
            </ol>
        </nav>

        <!-- 页面标题 -->
        <div class="mb-6">
            <h1 class="text-3xl font-bold text-gray-900">
                <i class="fas fa-plus mr-3"></i>
                添加图书
            </h1>
            <p class="mt-2 text-sm text-gray-600">请填写图书的基本信息</p>
        </div>

        <!-- 添加图书表单 -->
        <div class="bg-white shadow rounded-lg">
            <div class="px-6 py-4 border-b border-gray-200">
                <h2 class="text-lg font-medium text-gray-900">
                    <i class="fas fa-book mr-2"></i>
                    图书信息
                </h2>
            </div>
            <div class="px-6 py-4">
                <form method="POST" action="${pageContext.request.contextPath}/admin/books/add" class="space-y-6">
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <!-- 书名 -->
                        <div class="md:col-span-2">
                            <label for="title" class="block text-sm font-medium text-gray-700">
                                书名 <span class="text-red-500">*</span>
                            </label>
                            <input type="text" id="title" name="title" required
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="请输入图书名称">
                        </div>
                        
                        <!-- 作者 -->
                        <div>
                            <label for="author" class="block text-sm font-medium text-gray-700">
                                作者
                            </label>
                            <input type="text" id="author" name="author"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="请输入作者姓名">
                        </div>
                        
                        <!-- ISBN -->
                        <div>
                            <label for="isbn" class="block text-sm font-medium text-gray-700">
                                ISBN
                            </label>
                            <input type="text" id="isbn" name="isbn"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="请输入ISBN号码">
                            <p class="mt-1 text-xs text-gray-500">ISBN号码用于唯一标识图书，可选填</p>
                        </div>
                        
                        <!-- 分类 -->
                        <div>
                            <label for="category" class="block text-sm font-medium text-gray-700">
                                分类
                            </label>
                            <div class="relative">
                                <select id="category" name="category"
                                        class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500">
                                    <option value="">请选择分类</option>
                                    <c:forEach var="cat" items="${categories}">
                                        <option value="${cat}">${cat}</option>
                                    </c:forEach>
                                    <!-- 常见分类选项 -->
                                    <option value="计算机科学">计算机科学</option>
                                    <option value="文学">文学</option>
                                    <option value="历史">历史</option>
                                    <option value="哲学">哲学</option>
                                    <option value="经济学">经济学</option>
                                    <option value="管理学">管理学</option>
                                    <option value="艺术">艺术</option>
                                    <option value="科学">科学</option>
                                    <option value="教育">教育</option>
                                    <option value="其他">其他</option>
                                </select>
                                <button type="button" onclick="refreshCategories()"
                                        class="absolute right-8 top-1/2 transform -translate-y-1/2 text-gray-400 hover:text-indigo-600"
                                        title="刷新分类列表">
                                    <i class="fas fa-sync-alt text-sm"></i>
                                </button>
                            </div>
                        </div>

                        <!-- 自定义分类 -->
                        <div>
                            <label for="customCategory" class="block text-sm font-medium text-gray-700">
                                自定义分类
                            </label>
                            <div class="flex space-x-2">
                                <input type="text" id="customCategory" name="customCategory"
                                       class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                       placeholder="如果上面没有合适的分类，请输入新分类"
                                       maxlength="50">
                                <button type="button" onclick="addNewCategory()"
                                        class="mt-1 px-3 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-green-500 focus:ring-offset-2 whitespace-nowrap"
                                        title="添加到分类列表">
                                    <i class="fas fa-plus"></i>
                                </button>
                            </div>
                            <p class="mt-1 text-xs text-gray-500">如果填写了自定义分类，将优先使用自定义分类。点击"+"按钮可将新分类添加到系统中</p>
                        </div>

                        <!-- 出版社 -->
                        <div>
                            <label for="publisher" class="block text-sm font-medium text-gray-700">
                                出版社
                            </label>
                            <input type="text" id="publisher" name="publisher"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="请输入出版社名称">
                        </div>

                        <!-- 出版年份 -->
                        <div>
                            <label for="publishYear" class="block text-sm font-medium text-gray-700">
                                出版年份
                            </label>
                            <input type="number" id="publishYear" name="publishYear" min="1000" max="2030"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="例如：2023">
                            <p class="mt-1 text-xs text-gray-500">请输入有效的出版年份（1000-2030）</p>
                        </div>

                        <!-- 页数 -->
                        <div>
                            <label for="pages" class="block text-sm font-medium text-gray-700">
                                页数
                            </label>
                            <input type="number" id="pages" name="pages" min="1"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="例如：300">
                            <p class="mt-1 text-xs text-gray-500">请输入图书的总页数</p>
                        </div>

                        <!-- 价格 -->
                        <div>
                            <label for="price" class="block text-sm font-medium text-gray-700">
                                价格（元）
                            </label>
                            <input type="number" id="price" name="price" min="0" step="0.01"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="例如：59.99">
                            <p class="mt-1 text-xs text-gray-500">请输入图书价格，支持小数</p>
                        </div>

                        <!-- 书架位置 -->
                        <div class="md:col-span-2">
                            <label for="location" class="block text-sm font-medium text-gray-700">
                                书架位置
                            </label>
                            <input type="text" id="location" name="location"
                                   class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
                                   placeholder="例如：A区-1层-001号书架">
                            <p class="mt-1 text-xs text-gray-500">请输入图书在图书馆中的具体位置</p>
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
                            保存图书
                        </button>
                    </div>
                </form>
            </div>
        </div>
        
        <!-- 使用说明 -->
        <div class="mt-6 bg-blue-50 border border-blue-200 rounded-lg p-4">
            <div class="flex">
                <div class="flex-shrink-0">
                    <i class="fas fa-info-circle text-blue-400"></i>
                </div>
                <div class="ml-3">
                    <h3 class="text-sm font-medium text-blue-800">使用说明</h3>
                    <div class="mt-2 text-sm text-blue-700">
                        <ul class="list-disc list-inside space-y-1">
                            <li>书名为必填项，其他信息可选填</li>
                            <li>ISBN号码如果填写，系统会检查是否重复，格式为10位或13位数字</li>
                            <li>分类可以从下拉列表选择，也可以输入自定义分类</li>
                            <li>出版年份应在1000年到2030年之间</li>
                            <li>页数和价格必须为正数</li>
                            <li>书架位置建议使用统一的编码规则，便于查找，系统会检查位置是否重复</li>
                            <li>新添加的图书默认状态为"可借阅"</li>
                        </ul>
                    </div>
                </div>
            </div>
        </div>
    </main>

    <script>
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

        // 刷新分类列表
        function refreshCategories() {
            fetch('${pageContext.request.contextPath}/books/categories')
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        const categorySelect = document.getElementById('category');
                        const currentValue = categorySelect.value;

                        // 清空现有的动态分类选项（保留静态选项）
                        const staticOptions = categorySelect.querySelectorAll('option[data-static="true"], option[value=""]');
                        categorySelect.innerHTML = '';

                        // 重新添加静态选项
                        categorySelect.appendChild(document.createElement('option')).textContent = '请选择分类';
                        categorySelect.lastChild.value = '';

                        // 添加从数据库获取的分类
                        data.data.forEach(category => {
                            const option = document.createElement('option');
                            option.value = category;
                            option.textContent = category;
                            categorySelect.appendChild(option);
                        });

                        // 添加常见分类选项
                        const commonCategories = ['计算机科学', '文学', '历史', '哲学', '经济学', '管理学', '艺术', '科学', '教育', '其他'];
                        commonCategories.forEach(category => {
                            // 检查是否已存在
                            if (!data.data.includes(category)) {
                                const option = document.createElement('option');
                                option.value = category;
                                option.textContent = category;
                                option.setAttribute('data-static', 'true');
                                categorySelect.appendChild(option);
                            }
                        });

                        // 恢复之前的选择
                        categorySelect.value = currentValue;

                        showMessage('分类列表已刷新', 'success');
                    } else {
                        showMessage('刷新分类列表失败: ' + data.message, 'error');
                    }
                })
                .catch(error => {
                    console.error('刷新分类列表失败:', error);
                    showMessage('刷新分类列表失败，请稍后重试', 'error');
                });
        }

        // 添加新分类
        function addNewCategory() {
            const customCategoryInput = document.getElementById('customCategory');
            const newCategory = customCategoryInput.value.trim();

            if (!newCategory) {
                showMessage('请输入分类名称', 'error');
                customCategoryInput.focus();
                return;
            }

            // 验证分类名称格式
            if (newCategory.length > 50) {
                showMessage('分类名称长度不能超过50个字符', 'error');
                customCategoryInput.focus();
                return;
            }

            if (!/^[\u4e00-\u9fa5a-zA-Z0-9\s\-_]+$/.test(newCategory)) {
                showMessage('分类名称只能包含中文、英文、数字、空格、横线和下划线', 'error');
                customCategoryInput.focus();
                return;
            }

            // 检查分类是否已存在
            const categorySelect = document.getElementById('category');
            const existingOptions = Array.from(categorySelect.options);
            if (existingOptions.some(option => option.value === newCategory)) {
                showMessage('分类 "' + newCategory + '" 已存在', 'warning');
                categorySelect.value = newCategory;
                customCategoryInput.value = '';
                return;
            }

            // 添加到下拉列表
            const option = document.createElement('option');
            option.value = newCategory;
            option.textContent = newCategory;
            option.selected = true;

            // 插入到合适位置（按字母顺序）
            let inserted = false;
            for (let i = 1; i < categorySelect.options.length; i++) {
                if (categorySelect.options[i].textContent > newCategory) {
                    categorySelect.insertBefore(option, categorySelect.options[i]);
                    inserted = true;
                    break;
                }
            }
            if (!inserted) {
                categorySelect.appendChild(option);
            }

            // 清空自定义分类输入框
            customCategoryInput.value = '';

            showMessage('分类 "' + newCategory + '" 已添加', 'success');
        }

        // 显示消息
        function showMessage(message, type) {
            // 创建消息元素
            const messageDiv = document.createElement('div');
            messageDiv.className = `fixed top-4 right-4 px-4 py-2 rounded-md shadow-lg z-50 ${
                type === 'success' ? 'bg-green-100 text-green-800 border border-green-200' :
                type === 'warning' ? 'bg-yellow-100 text-yellow-800 border border-yellow-200' :
                'bg-red-100 text-red-800 border border-red-200'
            }`;
            messageDiv.textContent = message;

            document.body.appendChild(messageDiv);

            // 3秒后自动移除
            setTimeout(() => {
                if (messageDiv.parentNode) {
                    messageDiv.parentNode.removeChild(messageDiv);
                }
            }, 3000);
        }

        // 表单提交前处理分类
        document.querySelector('form').addEventListener('submit', function(e) {
            const customCategory = document.getElementById('customCategory').value.trim();
            const categorySelect = document.getElementById('category');

            if (customCategory) {
                // 如果有自定义分类，将其设置为分类值
                categorySelect.value = customCategory;
            }
        });
        
        // 表单验证
        document.querySelector('form').addEventListener('submit', function(e) {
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
            if (publishYear && (publishYear < 1000 || publishYear > 2030)) {
                e.preventDefault();
                alert('出版年份应在1000年到2030年之间');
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
