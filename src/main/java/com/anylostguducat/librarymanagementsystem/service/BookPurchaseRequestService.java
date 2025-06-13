package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.dao.BookPurchaseRequestDao;
import com.anylostguducat.librarymanagementsystem.dao.impl.BookPurchaseRequestDaoImpl;
import com.anylostguducat.librarymanagementsystem.model.BookPurchaseRequest;
import com.anylostguducat.librarymanagementsystem.model.User;

import java.util.List;

/**
 * 购书申请业务逻辑服务类
 */
public class BookPurchaseRequestService {
    
    private final BookPurchaseRequestDao requestDao;
    
    // 3天限制常量（72小时）
    private static final int REQUEST_COOLDOWN_HOURS = 72;
    
    public BookPurchaseRequestService() {
        this.requestDao = new BookPurchaseRequestDaoImpl();
    }
    
    /**
     * 创建购书申请
     * @param userId 用户ID
     * @param title 书名
     * @param publisher 出版社
     * @param author 作者
     * @param isbn ISBN号（可选）
     * @return 申请结果
     */
    public ServiceResult<BookPurchaseRequest> createRequest(Long userId, String title, String publisher, 
                                                           String author, String isbn) {
        // 参数验证
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }
        if (title == null || title.trim().isEmpty()) {
            return ServiceResult.error("书名不能为空");
        }
        if (publisher == null || publisher.trim().isEmpty()) {
            return ServiceResult.error("出版社不能为空");
        }
        if (author == null || author.trim().isEmpty()) {
            return ServiceResult.error("作者不能为空");
        }
        
        // 字段长度验证
        if (title.trim().length() > 200) {
            return ServiceResult.error("书名长度不能超过200个字符");
        }
        if (publisher.trim().length() > 100) {
            return ServiceResult.error("出版社名称长度不能超过100个字符");
        }
        if (author.trim().length() > 100) {
            return ServiceResult.error("作者名称长度不能超过100个字符");
        }
        if (isbn != null && !isbn.trim().isEmpty() && isbn.trim().length() > 20) {
            return ServiceResult.error("ISBN号长度不能超过20个字符");
        }
        
        // 检查3天内是否已有申请
        if (requestDao.hasRecentRequest(userId, REQUEST_COOLDOWN_HOURS)) {
            String lastRequestTime = requestDao.getLastRequestTime(userId);
            return ServiceResult.error("您在3天内已提交过购书申请，请等待处理完成后再申请。上次申请时间：" + lastRequestTime);
        }
        
        // 创建申请对象
        BookPurchaseRequest request = new BookPurchaseRequest(userId, title.trim(), publisher.trim(), author.trim());
        if (isbn != null && !isbn.trim().isEmpty()) {
            request.setIsbn(isbn.trim());
        }
        
        try {
            if (requestDao.create(request)) {
                return ServiceResult.success(request, "购书申请提交成功，请等待管理员审核");
            } else {
                return ServiceResult.error("提交申请失败，请稍后重试");
            }
        } catch (Exception e) {
            System.err.println("创建购书申请失败: " + e.getMessage());
            return ServiceResult.error("提交申请失败，请稍后重试");
        }
    }
    
    /**
     * 获取用户的购书申请列表
     * @param userId 用户ID
     * @return 申请列表
     */
    public ServiceResult<List<BookPurchaseRequest>> getUserRequests(Long userId) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }
        
        try {
            List<BookPurchaseRequest> requests = requestDao.findByUserId(userId);
            return ServiceResult.success(requests, "获取申请列表成功");
        } catch (Exception e) {
            System.err.println("获取用户申请列表失败: " + e.getMessage());
            return ServiceResult.error("获取申请列表失败，请稍后重试");
        }
    }
    
    /**
     * 获取所有购书申请（管理员功能）
     * @param operatorRole 操作者角色
     * @return 申请列表
     */
    public ServiceResult<List<BookPurchaseRequest>> getAllRequests(User.Role operatorRole) {
        // 权限检查
        if (!isAdmin(operatorRole)) {
            return ServiceResult.error("权限不足，只有管理员可以查看所有申请");
        }
        
        try {
            List<BookPurchaseRequest> requests = requestDao.findAll();
            return ServiceResult.success(requests, "获取申请列表成功");
        } catch (Exception e) {
            System.err.println("获取所有申请列表失败: " + e.getMessage());
            return ServiceResult.error("获取申请列表失败，请稍后重试");
        }
    }
    
    /**
     * 分页获取购书申请（管理员功能）
     * @param page 页码（从1开始）
     * @param pageSize 每页大小
     * @param operatorRole 操作者角色
     * @return 分页结果
     */
    public ServiceResult<SearchResult> getRequestsWithPagination(int page, int pageSize, User.Role operatorRole) {
        // 权限检查
        if (!isAdmin(operatorRole)) {
            return ServiceResult.error("权限不足，只有管理员可以查看申请列表");
        }
        
        // 参数验证
        if (page < 1) page = 1;
        if (pageSize < 1 || pageSize > 100) pageSize = 10;
        
        int offset = (page - 1) * pageSize;
        
        try {
            List<BookPurchaseRequest> requests = requestDao.findWithPagination(offset, pageSize);
            int totalCount = requestDao.getTotalCount();
            
            // 计算分页信息
            int totalPages = (int) Math.ceil((double) totalCount / pageSize);
            
            SearchResult result = new SearchResult();
            result.setRequests(requests);
            result.setTotalCount(totalCount);
            result.setCurrentPage(page);
            result.setPageSize(pageSize);
            result.setTotalPages(totalPages);
            result.setHasNext(page < totalPages);
            result.setHasPrevious(page > 1);
            
            return ServiceResult.success(result, "获取申请列表成功");
        } catch (Exception e) {
            System.err.println("分页获取申请列表失败: " + e.getMessage());
            return ServiceResult.error("获取申请列表失败，请稍后重试");
        }
    }
    
    /**
     * 搜索购书申请（管理员功能）
     * @param title 书名（模糊搜索）
     * @param author 作者（模糊搜索）
     * @param publisher 出版社（模糊搜索）
     * @param status 申请状态
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页大小
     * @param operatorRole 操作者角色
     * @return 搜索结果
     */
    public ServiceResult<SearchResult> searchRequests(String title, String author, String publisher,
                                                     BookPurchaseRequest.Status status, Long userId,
                                                     int page, int pageSize, User.Role operatorRole) {
        // 权限检查
        if (!isAdmin(operatorRole)) {
            return ServiceResult.error("权限不足，只有管理员可以搜索申请");
        }
        
        // 参数验证
        if (page < 1) page = 1;
        if (pageSize < 1 || pageSize > 100) pageSize = 10;
        
        int offset = (page - 1) * pageSize;
        
        try {
            List<BookPurchaseRequest> requests = requestDao.searchRequests(title, author, publisher, 
                                                                          status, userId, offset, pageSize);
            int totalCount = requestDao.getSearchCount(title, author, publisher, status, userId);
            
            // 计算分页信息
            int totalPages = (int) Math.ceil((double) totalCount / pageSize);
            
            SearchResult result = new SearchResult();
            result.setRequests(requests);
            result.setTotalCount(totalCount);
            result.setCurrentPage(page);
            result.setPageSize(pageSize);
            result.setTotalPages(totalPages);
            result.setHasNext(page < totalPages);
            result.setHasPrevious(page > 1);
            
            return ServiceResult.success(result, "搜索申请成功");
        } catch (Exception e) {
            System.err.println("搜索申请失败: " + e.getMessage());
            return ServiceResult.error("搜索申请失败，请稍后重试");
        }
    }
    
    /**
     * 处理购书申请（管理员功能）
     * @param requestId 申请ID
     * @param status 新状态
     * @param adminComment 管理员备注
     * @param processedBy 处理人ID
     * @param operatorRole 操作者角色
     * @return 处理结果
     */
    public ServiceResult<BookPurchaseRequest> processRequest(Long requestId, BookPurchaseRequest.Status status,
                                                           String adminComment, Long processedBy, User.Role operatorRole) {
        // 权限检查
        if (!isAdmin(operatorRole)) {
            return ServiceResult.error("权限不足，只有管理员可以处理申请");
        }
        
        // 参数验证
        if (requestId == null) {
            return ServiceResult.error("申请ID不能为空");
        }
        if (status == null) {
            return ServiceResult.error("处理状态不能为空");
        }
        if (status == BookPurchaseRequest.Status.PENDING) {
            return ServiceResult.error("不能将申请状态设置为待处理");
        }
        
        try {
            // 检查申请是否存在
            BookPurchaseRequest request = requestDao.findById(requestId);
            if (request == null) {
                return ServiceResult.error("申请不存在");
            }
            
            // 检查申请是否已处理
            if (request.isProcessed()) {
                return ServiceResult.error("申请已被处理，当前状态：" + request.getStatusDisplayName());
            }
            
            // 更新申请状态
            if (requestDao.updateStatus(requestId, status, processedBy, adminComment)) {
                // 重新获取更新后的申请信息
                BookPurchaseRequest updatedRequest = requestDao.findById(requestId);
                return ServiceResult.success(updatedRequest, "申请处理成功");
            } else {
                return ServiceResult.error("处理申请失败，请稍后重试");
            }
        } catch (Exception e) {
            System.err.println("处理申请失败: " + e.getMessage());
            return ServiceResult.error("处理申请失败，请稍后重试");
        }
    }

    /**
     * 根据ID获取购书申请详情
     * @param requestId 申请ID
     * @param userId 当前用户ID
     * @param userRole 当前用户角色
     * @return 申请详情
     */
    public ServiceResult<BookPurchaseRequest> getRequestById(Long requestId, Long userId, User.Role userRole) {
        if (requestId == null) {
            return ServiceResult.error("申请ID不能为空");
        }

        try {
            BookPurchaseRequest request = requestDao.findById(requestId);
            if (request == null) {
                return ServiceResult.error("申请不存在");
            }

            // 权限检查：学生只能查看自己的申请，管理员可以查看所有申请
            if (userRole == User.Role.STUDENT && !request.getUserId().equals(userId)) {
                return ServiceResult.error("权限不足，只能查看自己的申请");
            }

            return ServiceResult.success(request, "获取申请详情成功");
        } catch (Exception e) {
            System.err.println("获取申请详情失败: " + e.getMessage());
            return ServiceResult.error("获取申请详情失败，请稍后重试");
        }
    }

    /**
     * 检查用户是否可以提交新申请
     * @param userId 用户ID
     * @return 检查结果
     */
    public ServiceResult<Boolean> canSubmitRequest(Long userId) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        try {
            boolean hasRecent = requestDao.hasRecentRequest(userId, REQUEST_COOLDOWN_HOURS);
            if (hasRecent) {
                String lastRequestTime = requestDao.getLastRequestTime(userId);
                return ServiceResult.success(false, "您在3天内已提交过申请，上次申请时间：" + lastRequestTime);
            } else {
                return ServiceResult.success(true, "可以提交新申请");
            }
        } catch (Exception e) {
            System.err.println("检查申请权限失败: " + e.getMessage());
            return ServiceResult.error("检查申请权限失败，请稍后重试");
        }
    }

    /**
     * 获取用户申请统计信息
     * @param userId 用户ID
     * @return 统计信息
     */
    public ServiceResult<RequestStats> getUserRequestStats(Long userId) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        try {
            int[] stats = requestDao.getUserRequestStats(userId);
            RequestStats requestStats = new RequestStats();
            requestStats.setTotalRequests(stats[0]);
            requestStats.setPendingRequests(stats[1]);
            requestStats.setApprovedRequests(stats[2]);
            requestStats.setRejectedRequests(stats[3]);
            requestStats.setPurchasedRequests(stats[4]);

            return ServiceResult.success(requestStats, "获取统计信息成功");
        } catch (Exception e) {
            System.err.println("获取用户申请统计失败: " + e.getMessage());
            return ServiceResult.error("获取统计信息失败，请稍后重试");
        }
    }

    /**
     * 获取待处理申请数量（管理员功能）
     * @param operatorRole 操作者角色
     * @return 待处理申请数量
     */
    public ServiceResult<Long> getPendingRequestCount(User.Role operatorRole) {
        // 权限检查
        if (!isAdmin(operatorRole)) {
            return ServiceResult.error("权限不足，只有管理员可以查看统计信息");
        }

        try {
            long count = requestDao.countPendingRequests();
            return ServiceResult.success(count, "获取待处理申请数量成功");
        } catch (Exception e) {
            System.err.println("获取待处理申请数量失败: " + e.getMessage());
            return ServiceResult.error("获取统计信息失败，请稍后重试");
        }
    }

    /**
     * 删除购书申请（仅限待处理状态的申请，且只能删除自己的申请）
     * @param requestId 申请ID
     * @param userId 当前用户ID
     * @param userRole 当前用户角色
     * @return 删除结果
     */
    public ServiceResult<Boolean> deleteRequest(Long requestId, Long userId, User.Role userRole) {
        if (requestId == null) {
            return ServiceResult.error("申请ID不能为空");
        }

        try {
            BookPurchaseRequest request = requestDao.findById(requestId);
            if (request == null) {
                return ServiceResult.error("申请不存在");
            }

            // 权限检查：学生只能删除自己的申请，管理员可以删除所有申请
            if (userRole == User.Role.STUDENT && !request.getUserId().equals(userId)) {
                return ServiceResult.error("权限不足，只能删除自己的申请");
            }

            // 只能删除待处理状态的申请
            if (request.getStatus() != BookPurchaseRequest.Status.PENDING) {
                return ServiceResult.error("只能删除待处理状态的申请");
            }

            if (requestDao.delete(requestId)) {
                return ServiceResult.success(true, "删除申请成功");
            } else {
                return ServiceResult.error("删除申请失败，请稍后重试");
            }
        } catch (Exception e) {
            System.err.println("删除申请失败: " + e.getMessage());
            return ServiceResult.error("删除申请失败，请稍后重试");
        }
    }

    /**
     * 检查是否为管理员
     */
    private boolean isAdmin(User.Role role) {
        return role == User.Role.ADMIN || role == User.Role.SUPER_ADMIN;
    }

    /**
     * 搜索结果封装类
     */
    public static class SearchResult {
        private List<BookPurchaseRequest> requests;
        private int totalCount;
        private int currentPage;
        private int pageSize;
        private int totalPages;
        private boolean hasNext;
        private boolean hasPrevious;

        // Getters and Setters
        public List<BookPurchaseRequest> getRequests() { return requests; }
        public void setRequests(List<BookPurchaseRequest> requests) { this.requests = requests; }

        public int getTotalCount() { return totalCount; }
        public void setTotalCount(int totalCount) { this.totalCount = totalCount; }

        public int getCurrentPage() { return currentPage; }
        public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }

        public int getPageSize() { return pageSize; }
        public void setPageSize(int pageSize) { this.pageSize = pageSize; }

        public int getTotalPages() { return totalPages; }
        public void setTotalPages(int totalPages) { this.totalPages = totalPages; }

        public boolean isHasNext() { return hasNext; }
        public void setHasNext(boolean hasNext) { this.hasNext = hasNext; }

        public boolean isHasPrevious() { return hasPrevious; }
        public void setHasPrevious(boolean hasPrevious) { this.hasPrevious = hasPrevious; }
    }

    /**
     * 申请统计信息封装类
     */
    public static class RequestStats {
        private int totalRequests;
        private int pendingRequests;
        private int approvedRequests;
        private int rejectedRequests;
        private int purchasedRequests;

        // Getters and Setters
        public int getTotalRequests() { return totalRequests; }
        public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }

        public int getPendingRequests() { return pendingRequests; }
        public void setPendingRequests(int pendingRequests) { this.pendingRequests = pendingRequests; }

        public int getApprovedRequests() { return approvedRequests; }
        public void setApprovedRequests(int approvedRequests) { this.approvedRequests = approvedRequests; }

        public int getRejectedRequests() { return rejectedRequests; }
        public void setRejectedRequests(int rejectedRequests) { this.rejectedRequests = rejectedRequests; }

        public int getPurchasedRequests() { return purchasedRequests; }
        public void setPurchasedRequests(int purchasedRequests) { this.purchasedRequests = purchasedRequests; }
    }

    /**
     * 服务结果封装类
     */
    public static class ServiceResult<T> {
        private boolean success;
        private String message;
        private T data;

        private ServiceResult(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public static <T> ServiceResult<T> success(T data, String message) {
            return new ServiceResult<>(true, message, data);
        }

        public static <T> ServiceResult<T> error(String message) {
            return new ServiceResult<>(false, message, null);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public T getData() { return data; }
    }
}
