package com.campuscycle.servlet;

import com.campuscycle.model.User;
import com.campuscycle.service.AuthService;
import com.campuscycle.service.ListingService;
import com.campuscycle.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private final ListingService listingService = new ListingService();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = SessionUtil.getUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            req.setAttribute("myListings", listingService.getUserListings(user.getId()));
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load profile.");
        }
        req.getRequestDispatcher("/WEB-INF/jsp/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = SessionUtil.getUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String name = req.getParameter("name");
        if (name == null || name.isBlank()) {
            req.getSession().setAttribute("flashError", "Name cannot be blank.");
            resp.sendRedirect(req.getContextPath() + "/profile");
            return;
        }
        User updated = new User();
        updated.setId(user.getId());
        updated.setEmail(user.getEmail());
        updated.setRole(user.getRole());
        updated.setVerified(user.isVerified());
        updated.setName(name.trim());
        updated.setDepartment(req.getParameter("department"));
        updated.setSemester(req.getParameter("semester"));
        updated.setHostel(req.getParameter("hostel"));
        updated.setPhone(req.getParameter("phone"));
        try {
            authService.updateProfile(updated);
            user.setName(updated.getName());
            user.setDepartment(updated.getDepartment());
            user.setSemester(updated.getSemester());
            user.setHostel(updated.getHostel());
            user.setPhone(updated.getPhone());
            SessionUtil.setUser(req, user);
            req.getSession().setAttribute("flash", "Profile updated.");
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Profile update failed.");
        }
        resp.sendRedirect(req.getContextPath() + "/profile");
    }
}
