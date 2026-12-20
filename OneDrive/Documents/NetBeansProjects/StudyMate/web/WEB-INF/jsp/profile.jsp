<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="profile"/><c:set var="crumb" value="My Profile"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow">Your account</p>
    <h1>My Profile</h1>
    <p class="sub">Keep your details up to date<c:if test="${role == 'TUTOR'}"> and tell students what you teach</c:if>.</p>
</div>

<div class="profile-grid">
    <div class="card">
        <h4>Personal details</h4>
        <form method="post" action="${ctx}/profile">
            <input type="hidden" name="action" value="details">
            <label>Full name <input type="text" name="fullName" maxlength="100" required value="<c:out value='${me.fullName}'/>"></label>
            <label>Email <input type="email" name="email" maxlength="100" required value="<c:out value='${me.email}'/>"></label>
            <div class="form-row">
                <label>Contact number <input type="text" name="contactNo" maxlength="20" placeholder="e.g. 012-3456789" value="<c:out value='${me.contactNo}'/>"></label>
                <label>Education level
                    <select name="eduLevel">
                        <option value="">Select...</option>
                        <c:forEach var="e" items="${eduLevels}"><option value="<c:out value='${e}'/>" ${me.eduLevel == e ? 'selected' : ''}><c:out value="${e}"/></option></c:forEach>
                    </select>
                </label>
            </div>
            <label>Faculty <input type="text" name="faculty" maxlength="80" ${role == 'ADMIN' ? '' : 'required'} value="<c:out value='${me.faculty}'/>"></label>
            <label>Role <input type="text" value="${me.role}" disabled></label>

            <c:if test="${role == 'TUTOR'}">
                <hr class="soft">
                <h4>Tutor settings</h4>
                <label>Hourly rate (RM) <input type="text" name="hourlyRate" inputmode="decimal" required value="<fmt:formatNumber value='${tutor.hourlyRate}' minFractionDigits='2' maxFractionDigits='2' groupingUsed='false'/>"></label>
                <p class="hint">Students pay this rate x session hours. Use 0.00 for free sessions.</p>
                <label>Bio (max 500 characters)
                    <textarea name="bio" rows="4" maxlength="500"><c:out value="${tutor.bio}"/></textarea>
                </label>
                <fieldset>
                    <legend>Subjects I can teach</legend>
                    <c:forEach var="s" items="${subjects}">
                        <label class="check"><input type="checkbox" name="subjectId" value="${s.subjectId}" ${mine.contains(s.subjectId) ? 'checked' : ''}><c:out value="${s.subjectName}"/></label>
                    </c:forEach>
                </fieldset>
            </c:if>
            <button class="btn" type="submit">Save changes</button>
        </form>
    </div>

    <div class="card">
        <h4>Change password</h4>
        <form method="post" action="${ctx}/profile">
            <input type="hidden" name="action" value="password">
            <label>Current password <input type="password" name="currentPassword" required autocomplete="current-password"></label>
            <label>New password (min 6 characters) <input type="password" name="newPassword" minlength="6" required autocomplete="new-password"></label>
            <label>Confirm new password <input type="password" name="confirmPassword" minlength="6" required autocomplete="new-password"></label>
            <button class="btn" type="submit">Update password</button>
        </form>
    </div>
</div>
<%@ include file="footer.jspf" %>
