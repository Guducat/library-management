<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!-- 通用模态框组件 -->

<div id="modal-overlay" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full hidden z-50">
    <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
        <!-- 模态框头部 -->
        <div class="flex justify-between items-center pb-3">
            <h3 id="modal-title" class="text-lg font-bold text-gray-900">标题</h3>
            <button type="button" class="text-gray-400 hover:text-gray-600" onclick="hideModal()">
                <span class="sr-only">关闭</span>
                <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
            </button>
        </div>
        
        <!-- 模态框内容 -->
        <div id="modal-content" class="py-4">
            <p class="text-gray-700">内容</p>
        </div>
        
        <!-- 模态框按钮 -->
        <div id="modal-buttons" class="flex justify-end space-x-2 pt-4">
            <button type="button" 
                    class="px-4 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 focus:outline-none focus:ring-2 focus:ring-gray-300"
                    onclick="hideModal()">
                取消
            </button>
        </div>
    </div>
</div>

<script>
/**
 * 显示模态框
 * @param {string} title - 模态框标题
 * @param {string} content - 模态框内容（HTML字符串）
 * @param {Array} buttons - 按钮配置数组，每个按钮包含 {text, class, onclick}
 */
function showModal(title, content, buttons = []) {
    // 设置标题
    document.getElementById('modal-title').textContent = title;
    
    // 设置内容
    document.getElementById('modal-content').innerHTML = content;
    
    // 设置按钮
    const buttonContainer = document.getElementById('modal-buttons');
    buttonContainer.innerHTML = '';
    
    // 如果没有提供按钮，添加默认的关闭按钮
    if (buttons.length === 0) {
        buttons = [{
            text: '关闭',
            class: 'px-4 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 focus:outline-none focus:ring-2 focus:ring-gray-300',
            onclick: 'hideModal()'
        }];
    }
    
    // 创建按钮
    buttons.forEach(button => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = button.class || 'px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-300';
        btn.textContent = button.text;
        
        if (button.onclick) {
            if (typeof button.onclick === 'string') {
                btn.setAttribute('onclick', button.onclick);
            } else {
                btn.onclick = button.onclick;
            }
        }
        
        buttonContainer.appendChild(btn);
    });
    
    // 显示模态框
    document.getElementById('modal-overlay').classList.remove('hidden');
    document.body.style.overflow = 'hidden'; // 防止背景滚动
}

/**
 * 隐藏模态框
 */
function hideModal() {
    document.getElementById('modal-overlay').classList.add('hidden');
    document.body.style.overflow = 'auto'; // 恢复背景滚动
}

/**
 * 显示确认对话框
 * @param {string} title - 标题
 * @param {string} message - 消息内容
 * @param {function} onConfirm - 确认回调函数
 * @param {function} onCancel - 取消回调函数（可选）
 */
function showConfirm(title, message, onConfirm, onCancel = null) {
    const buttons = [
        {
            text: '取消',
            class: 'px-4 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 focus:outline-none focus:ring-2 focus:ring-gray-300',
            onclick: function() {
                hideModal();
                if (onCancel) onCancel();
            }
        },
        {
            text: '确认',
            class: 'px-4 py-2 bg-red-500 text-white rounded-md hover:bg-red-600 focus:outline-none focus:ring-2 focus:ring-red-300',
            onclick: function() {
                hideModal();
                if (onConfirm) onConfirm();
            }
        }
    ];
    
    showModal(title, '<p class="text-gray-700">' + message + '</p>', buttons);
}

/**
 * 显示信息对话框
 * @param {string} title - 标题
 * @param {string} message - 消息内容
 * @param {function} onClose - 关闭回调函数（可选）
 */
function showInfo(title, message, onClose = null) {
    const buttons = [{
        text: '确定',
        class: 'px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-300',
        onclick: function() {
            hideModal();
            if (onClose) onClose();
        }
    }];
    
    showModal(title, '<p class="text-gray-700">' + message + '</p>', buttons);
}

/**
 * 显示成功消息
 * @param {string} message - 消息内容
 * @param {function} onClose - 关闭回调函数（可选）
 */
function showSuccess(message, onClose = null) {
    showInfo('成功', message, onClose);
}

/**
 * 显示错误消息
 * @param {string} message - 消息内容
 * @param {function} onClose - 关闭回调函数（可选）
 */
function showError(message, onClose = null) {
    showInfo('错误', message, onClose);
}

// 点击模态框外部关闭
document.addEventListener('click', function(event) {
    const overlay = document.getElementById('modal-overlay');
    if (event.target === overlay) {
        hideModal();
    }
});

// ESC键关闭模态框
document.addEventListener('keydown', function(event) {
    if (event.key === 'Escape') {
        hideModal();
    }
});
</script>
