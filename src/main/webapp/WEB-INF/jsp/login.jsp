<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Login"/>
<jsp:include page="includes/header.jsp"/>

<div class="form-card">
    <h2 style="text-align:center;margin-bottom:1.5rem;color:var(--primary);">Welcome Back</h2>

    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>
    <c:if test="${not empty success}">
        <div class="alert alert-success"><c:out value="${success}"/></div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <div class="form-group">
            <label>College Email</label>
            <input type="email" name="email" value="${email}" required placeholder="you@college.edu">
        </div>
        <div class="form-group">
            <label>Password</label>
            <input type="password" name="password" required>
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%;">Login</button>
    </form>

    <p style="text-align:center;margin-top:1rem;font-size:0.9rem;">
        <a href="${pageContext.request.contextPath}/forgot-password">Forgot password?</a><br>
        Don't have an account? <a href="${pageContext.request.contextPath}/register">Register</a>
    </p>

    <div style="margin-top:1.25rem;padding:0.9rem;border-radius:10px;background:#f0fdf4;border:1px solid #bbf7d0;font-size:0.84rem;">
        <div style="font-weight:700;color:#166534;margin-bottom:0.5rem;">Quick Demo Sign-In</div>
        <div style="display:flex;gap:0.5rem;flex-wrap:wrap;margin-bottom:0.5rem;">
            <button type="button" class="btn btn-outline btn-sm" onclick="fillDemoLogin('admin@college.edu','admin123')">Admin Demo</button>
            <button type="button" class="btn btn-primary btn-sm" onclick="fillDemoLogin('rohan@college.edu','admin123')">Student Demo</button>
        </div>
        <div style="color:#475569;line-height:1.5;">
            Admin: <code>admin@college.edu / admin123</code><br>
            Student: <code>rohan@college.edu / admin123</code>
        </div>
    </div>
</div>
<script>
    function fillDemoLogin(email, password) {
        var form = document.querySelector('form[action$="/login"]');
        if (!form) return;
        form.querySelector('input[name="email"]').value = email;
        form.querySelector('input[name="password"]').value = password;
        form.submit();
    }
</script>

<jsp:include page="includes/footer.jsp"/>
