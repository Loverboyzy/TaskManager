package com.taskmanager.servlet;

import com.taskmanager.dao.UserDAO;
import com.taskmanager.model.User;
import com.taskmanager.util.JsonUtil;
import com.taskmanager.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * 用户管理Servlet
 */
@WebServlet("/user/*")
public class UserServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/logout":
                logout(request, response);
                break;
            case "/profile":
                getProfile(request, response);
                break;
            case "/list":
                listUsers(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/register":
                register(request, response);
                break;
            case "/login":
                login(request, response);
                break;
            case "/update":
                updateProfile(request, response);
                break;
            case "/changePassword":
                changePassword(request, response);
                break;
            case "/adminUpdate":
                adminUpdateUser(request, response);
                break;
            case "/delete":
                deleteUser(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 用户注册
     */
    private void register(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String nickname = request.getParameter("nickname");

        // 验证参数
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            email == null || email.trim().isEmpty()) {
            JsonUtil.sendError(response, "请填写完整信息");
            return;
        }

        // 检查用户名是否已存在
        if (userDAO.findByUsername(username) != null) {
            JsonUtil.sendError(response, "用户名已存在");
            return;
        }

        // 检查邮箱是否已存在
        if (userDAO.findByEmail(email) != null) {
            JsonUtil.sendError(response, "邮箱已被注册");
            return;
        }

        // 加密密码
        String hashedPassword = PasswordUtil.hashPassword(password);

        // 创建用户
        User user = new User(username, hashedPassword, email, nickname != null ? nickname : username);
        user.setRole("member");
        user.setStatus("active");
        user.setAvatar("/images/default-avatar.png");

        if (userDAO.insert(user)) {
            JsonUtil.sendSuccess(response, "注册成功", user.getUserId());
        } else {
            JsonUtil.sendError(response, "注册失败，请稍后再试");
        }
    }

    /**
     * 用户登录
     */
    private void login(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String remember = request.getParameter("remember");

        // 验证参数
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            JsonUtil.sendError(response, "请输入用户名和密码");
            return;
        }

        // 查询用户
        User user = userDAO.findByUsername(username);
        if (user == null) {
            JsonUtil.sendError(response, "用户名或密码错误");
            return;
        }

        // 验证密码
        if (!PasswordUtil.checkPassword(password, user.getPassword())) {
            JsonUtil.sendError(response, "用户名或密码错误");
            return;
        }

        // 检查账户状态
        if (!"active".equals(user.getStatus())) {
            JsonUtil.sendError(response, "账户已被禁用，请联系管理员");
            return;
        }

        // 更新最后登录时间
        userDAO.updateLastLogin(user.getUserId());

        // 清除密码字段（不传给前端）
        user.setPassword(null);

        // 创建会话
        HttpSession session = request.getSession();
        session.setAttribute("user", user);
        session.setMaxInactiveInterval(30 * 60); // 30分钟

        // 记住我功能
        if ("true".equals(remember)) {
            Cookie cookie = new Cookie("username", username);
            cookie.setMaxAge(7 * 24 * 60 * 60); // 7天
            cookie.setPath(request.getContextPath());
            response.addCookie(cookie);
        }

        JsonUtil.sendSuccess(response, "登录成功", user);
    }

    /**
     * 用户登出
     */
    private void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }

    /**
     * 获取用户信息
     */
    private void getProfile(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User user = (User) session.getAttribute("user");
        user.setPassword(null); // 不返回密码
        JsonUtil.sendSuccess(response, "获取成功", user);
    }

    /**
     * 更新用户信息
     */
    private void updateProfile(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String nickname = request.getParameter("nickname");
        String email = request.getParameter("email");

        if (nickname != null && !nickname.trim().isEmpty()) {
            currentUser.setNickname(nickname);
        }
        if (email != null && !email.trim().isEmpty()) {
            // 检查邮箱是否被其他用户使用
            User existUser = userDAO.findByEmail(email);
            if (existUser != null && !existUser.getUserId().equals(currentUser.getUserId())) {
                JsonUtil.sendError(response, "邮箱已被其他用户使用");
                return;
            }
            currentUser.setEmail(email);
        }

        if (userDAO.update(currentUser)) {
            session.setAttribute("user", currentUser);
            JsonUtil.sendSuccess(response, "更新成功", currentUser);
        } else {
            JsonUtil.sendError(response, "更新失败");
        }
    }

    /**
     * 修改密码
     */
    private void changePassword(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");

        if (oldPassword == null || newPassword == null ||
            oldPassword.trim().isEmpty() || newPassword.trim().isEmpty()) {
            JsonUtil.sendError(response, "请输入完整信息");
            return;
        }

        // 验证旧密码
        User user = userDAO.findById(currentUser.getUserId());
        if (!PasswordUtil.checkPassword(oldPassword, user.getPassword())) {
            JsonUtil.sendError(response, "原密码错误");
            return;
        }

        // 更新密码
        String hashedPassword = PasswordUtil.hashPassword(newPassword);
        if (userDAO.updatePassword(currentUser.getUserId(), hashedPassword)) {
            JsonUtil.sendSuccess(response, "密码修改成功");
        } else {
            JsonUtil.sendError(response, "密码修改失败");
        }
    }

    /**
     * 获取用户列表（管理员功能）
     */
    private void listUsers(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        if (!"admin".equals(currentUser.getRole())) {
            JsonUtil.sendError(response, "权限不足");
            return;
        }

        List<User> users = userDAO.findAll();
        // 清除密码字段
        for (User user : users) {
            user.setPassword(null);
        }

        JsonUtil.sendSuccess(response, "获取成功", users);
    }

    /**
     * 管理员更新用户信息
     */
    private void adminUpdateUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        if (!"admin".equals(currentUser.getRole())) {
            JsonUtil.sendError(response, "权限不足");
            return;
        }

        try {
            String userIdStr = request.getParameter("userId");
            String nickname = request.getParameter("nickname");
            String email = request.getParameter("email");
            String role = request.getParameter("role");
            String status = request.getParameter("status");

            if (userIdStr == null || userIdStr.trim().isEmpty()) {
                JsonUtil.sendError(response, "用户ID不能为空");
                return;
            }

            Integer userId = Integer.parseInt(userIdStr);
            User user = userDAO.findById(userId);

            if (user == null) {
                JsonUtil.sendError(response, "用户不存在");
                return;
            }

            // 更新用户信息
            if (nickname != null && !nickname.trim().isEmpty()) {
                user.setNickname(nickname);
            }

            if (email != null && !email.trim().isEmpty()) {
                // 检查邮箱是否被其他用户使用
                User existUser = userDAO.findByEmail(email);
                if (existUser != null && !existUser.getUserId().equals(userId)) {
                    JsonUtil.sendError(response, "邮箱已被其他用户使用");
                    return;
                }
                user.setEmail(email);
            }

            if (role != null && (role.equals("admin") || role.equals("member") || role.equals("guest"))) {
                user.setRole(role);
            }

            if (status != null && (status.equals("active") || status.equals("inactive") || status.equals("locked"))) {
                user.setStatus(status);
            }

            if (userDAO.update(user)) {
                user.setPassword(null); // 不返回密码
                JsonUtil.sendSuccess(response, "更新成功", user);
            } else {
                JsonUtil.sendError(response, "更新失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "用户ID格式错误");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除用户（管理员功能）
     */
    private void deleteUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        if (!"admin".equals(currentUser.getRole())) {
            JsonUtil.sendError(response, "权限不足");
            return;
        }

        try {
            String userIdStr = request.getParameter("userId");

            if (userIdStr == null || userIdStr.trim().isEmpty()) {
                JsonUtil.sendError(response, "用户ID不能为空");
                return;
            }

            Integer userId = Integer.parseInt(userIdStr);

            // 不能删除自己
            if (userId.equals(currentUser.getUserId())) {
                JsonUtil.sendError(response, "不能删除自己的账户");
                return;
            }

            User user = userDAO.findById(userId);
            if (user == null) {
                JsonUtil.sendError(response, "用户不存在");
                return;
            }

            if (userDAO.delete(userId)) {
                JsonUtil.sendSuccess(response, "删除成功", null);
            } else {
                JsonUtil.sendError(response, "删除失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "用户ID格式错误");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "删除失败: " + e.getMessage());
        }
    }
}
