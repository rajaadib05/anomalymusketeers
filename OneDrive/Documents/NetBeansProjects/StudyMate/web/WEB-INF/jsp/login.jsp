<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="crumb" value="Login"/>
<%@ include file="header.jspf" %>
<div class="card narrow">
    <p class="eyebrow">Welcome back</p>
    <h2>Log in to StudyMate</h2>
    <form method="post" action="${ctx}/login">
        <label>Email <input type="email" name="email" required value="<c:out value='${param.email}'/>"></label>
        <label>Password <input type="password" name="password" required></label>
        <button class="btn" type="submit">Login</button>
    </form>
    <p class="muted">No account? <a href="${ctx}/register">Register here</a></p>
</div>
<%@ include file="footer.jspf" %>
