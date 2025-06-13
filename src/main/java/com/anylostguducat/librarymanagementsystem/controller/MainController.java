package com.anylostguducat.librarymanagementsystem.controller;

import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.service.StatisticsService;
import com.anylostguducat.librarymanagementsystem.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

/**
 * 主控制器
 * 处理主页面和基本路由
 */
public class MainController extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String servletPath = request.getServletPath();

        // 处理根路径访问
        if ("/".equals(servletPath)) {
            // 根路径直接显示index.jsp，不进行重定向
            // 用户信息会在index.jsp中通过JSP代码获取
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        // 检查用户是否已登录
        if (!SessionUtil.isLoggedIn(request)) {
            // 未登录，重定向到登录页面
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        // 获取当前用户信息
        User currentUser = SessionUtil.getCurrentUser(request);
        request.setAttribute("currentUser", currentUser);

        // 根据用户角色显示不同的仪表板页面
        String viewPath;
        User.Role userRole = currentUser.getRole();
        if (userRole == User.Role.SUPER_ADMIN || userRole == User.Role.ADMIN) {
            // 管理员仪表板，获取统计数据
            loadAdminDashboardData(request, currentUser);
            viewPath = "/WEB-INF/views/admin/dashboard.jsp";
        } else {
            // 学生仪表板，获取学生统计数据
            loadStudentDashboardData(request, currentUser);
            viewPath = "/WEB-INF/views/student/dashboard.jsp";
        }

        request.getRequestDispatcher(viewPath).forward(request, response);
    }

    /**
     * 加载管理员仪表板数据
     */
    private void loadAdminDashboardData(HttpServletRequest request, User currentUser) {
        StatisticsService statisticsService = new StatisticsService();

        try {
            // 获取系统统计数据
            StatisticsService.ServiceResult<StatisticsService.SystemStatistics> result =
                statisticsService.getSystemStatistics(currentUser.getRole());

            if (result.isSuccess()) {
                StatisticsService.SystemStatistics statistics = result.getData();

                // 设置统计数据到request属性
                request.setAttribute("totalUsers", statistics.getTotalUsers());
                request.setAttribute("totalBooks", statistics.getTotalBooks());
                request.setAttribute("currentBorrows", statistics.getCurrentBorrows());
                request.setAttribute("overdueBooks", statistics.getOverdueBooks());
                request.setAttribute("recentUsers", statistics.getRecentUsers());
                request.setAttribute("recentBorrows", statistics.getRecentBorrows());

                // 设置当前时间用于时间比较
                request.setAttribute("now", java.time.LocalDateTime.now());

            } else {
                // 如果获取统计数据失败，设置默认值
                request.setAttribute("totalUsers", 0L);
                request.setAttribute("totalBooks", 0L);
                request.setAttribute("currentBorrows", 0L);
                request.setAttribute("overdueBooks", 0L);
                request.setAttribute("recentUsers", java.util.Collections.emptyList());
                request.setAttribute("recentBorrows", java.util.Collections.emptyList());
                request.setAttribute("statisticsError", result.getMessage());
            }

        } catch (Exception e) {
            System.err.println("加载管理员仪表板数据失败: " + e.getMessage());
            e.printStackTrace();

            // 设置默认值
            request.setAttribute("totalUsers", 0L);
            request.setAttribute("totalBooks", 0L);
            request.setAttribute("currentBorrows", 0L);
            request.setAttribute("overdueBooks", 0L);
            request.setAttribute("recentUsers", java.util.Collections.emptyList());
            request.setAttribute("recentBorrows", java.util.Collections.emptyList());
            request.setAttribute("statisticsError", "加载统计数据失败");
        }
    }

    /**
     * 加载学生仪表板数据
     */
    private void loadStudentDashboardData(HttpServletRequest request, User currentUser) {
        StatisticsService statisticsService = new StatisticsService();

        try {
            // 获取学生统计数据
            StatisticsService.ServiceResult<StatisticsService.StudentStatistics> result =
                statisticsService.getStudentStatistics(currentUser.getId(), currentUser.getId(), currentUser.getRole());

            if (result.isSuccess()) {
                StatisticsService.StudentStatistics statistics = result.getData();

                // 设置统计数据到request属性
                request.setAttribute("currentBorrows", statistics.getCurrentBorrows());
                request.setAttribute("borrowHistory", statistics.getBorrowHistory());
                request.setAttribute("reservations", statistics.getReservations());
                request.setAttribute("overdueBooks", statistics.getOverdueBooks());

                // 设置原始的 recentActivities
                request.setAttribute("recentActivities", statistics.getRecentActivities());

                // 为每个 BorrowRecord 创建对应的 Date 对象，供 JSP 使用
                List<BorrowRecord> recentActivities = statistics.getRecentActivities();
                if (recentActivities != null) {
                    List<Date> reserveTimes = new ArrayList<>();
                    List<Date> borrowTimes = new ArrayList<>();
                    List<Date> actualReturnTimes = new ArrayList<>();

                    for (BorrowRecord record : recentActivities) {
                        reserveTimes.add(convertLocalDateTimeToDate(record.getReserveTime()));
                        borrowTimes.add(convertLocalDateTimeToDate(record.getBorrowTime()));
                        actualReturnTimes.add(convertLocalDateTimeToDate(record.getActualReturnTime()));
                    }

                    request.setAttribute("reserveTimesAsDate", reserveTimes);
                    request.setAttribute("borrowTimesAsDate", borrowTimes);
                    request.setAttribute("actualReturnTimesAsDate", actualReturnTimes);
                }

            } else {
                // 如果获取统计数据失败，设置默认值
                request.setAttribute("currentBorrows", 0L);
                request.setAttribute("borrowHistory", 0L);
                request.setAttribute("reservations", 0L);
                request.setAttribute("overdueBooks", 0L);
                request.setAttribute("recentActivities", java.util.Collections.emptyList());
                request.setAttribute("statisticsError", result.getMessage());
            }

        } catch (Exception e) {
            System.err.println("加载学生仪表板数据失败: " + e.getMessage());
            e.printStackTrace();

            // 设置默认值
            request.setAttribute("currentBorrows", 0L);
            request.setAttribute("borrowHistory", 0L);
            request.setAttribute("reservations", 0L);
            request.setAttribute("overdueBooks", 0L);
            request.setAttribute("recentActivities", java.util.Collections.emptyList());
            request.setAttribute("statisticsError", "加载统计数据失败");
        }
    }



    /**
     * 将 LocalDateTime 转换为 Date
     */
    private Date convertLocalDateTimeToDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}
