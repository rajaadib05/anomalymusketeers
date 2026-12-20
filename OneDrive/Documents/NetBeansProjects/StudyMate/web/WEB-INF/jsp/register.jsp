<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="crumb" value="Register"/>
<%@ include file="header.jspf" %>
<div class="card narrow wide">
    <p class="eyebrow">Join the community</p>
    <h2>Create an account</h2>
    <form method="post" action="${ctx}/register">
        <label>Full name <input type="text" name="fullName" maxlength="100" required value="<c:out value='${param.fullName}'/>"></label>
        <label>Email <input type="email" name="email" maxlength="100" required value="<c:out value='${param.email}'/>"></label>
        <div class="form-row">
            <label>Contact number <input type="text" name="contactNo" maxlength="20" placeholder="e.g. 012-3456789" value="<c:out value='${param.contactNo}'/>"></label>
            <label>Education level
                <select name="eduLevel">
                    <option value="">Select...</option>
                    <c:forEach var="e" items="${eduLevels}"><option value="<c:out value='${e}'/>" ${param.eduLevel == e ? 'selected' : ''}><c:out value="${e}"/></option></c:forEach>
                </select>
            </label>
        </div>
        <label>Faculty <input type="text" name="faculty" maxlength="80" placeholder="e.g. Computer and Mathematical Sciences" required value="<c:out value='${param.faculty}'/>"></label>
        <label>Password (min 6 characters) <input type="password" name="password" minlength="6" required></label>
        <label>I am a
            <select name="role" required>
                <option value="STUDENT" ${param.role == 'STUDENT' ? 'selected' : ''}>Student (need help)</option>
                <option value="TUTOR" ${param.role == 'TUTOR' ? 'selected' : ''}>Peer tutor (give help)</option>
            </select>
        </label>
        <button class="btn" type="submit">Register</button>
    </form>
    <p class="muted">Already registered? <a href="${ctx}/login">Login</a></p>
</div>
<%@ include file="footer.jspf" %>
