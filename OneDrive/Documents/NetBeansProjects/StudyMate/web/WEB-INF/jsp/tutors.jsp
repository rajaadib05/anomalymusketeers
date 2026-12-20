<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="tutors"/><c:set var="crumb" value="Find Tutors"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow">For curious minds</p>
    <h1>Find Tutors</h1>
    <p class="sub">Search peer tutors by name, faculty or subject.</p>
</div>
<form class="search-bar" method="get" action="${ctx}/tutors">
    <input type="text" name="q" placeholder="Search a tutor or faculty" value="<c:out value='${q}'/>">
    <select name="subjectId">
        <option value="0">All subjects</option>
        <c:forEach var="s" items="${subjects}">
            <option value="${s.subjectId}" ${s.subjectId == subjectId ? 'selected' : ''}><c:out value="${s.subjectName}"/></option>
        </c:forEach>
    </select>
    <button class="btn" type="submit">Search</button>
</form>
<c:if test="${empty tutors}"><div class="card"><p class="empty">No tutors match your search yet. Try another name or subject.</p></div></c:if>
<div class="cards">
    <c:forEach var="t" items="${tutors}">
        <div class="card tutor-card">
            <div class="who">
                <span class="av"><c:out value="${fn:toUpperCase(fn:substring(t.fullName, 0, 1))}"/></span>
                <div><h4><c:out value="${t.fullName}"/></h4><span class="muted"><c:out value="${t.faculty}"/></span></div>
            </div>
            <div class="chips">
                <c:choose>
                    <c:when test="${empty t.subjects}"><span class="muted">No subjects set yet</span></c:when>
                    <c:otherwise><c:forTokens var="sub" items="${t.subjects}" delims=","><span class="chip-s"><c:out value="${fn:trim(sub)}"/></span></c:forTokens></c:otherwise>
                </c:choose>
            </div>
            <p class="rating">
                <c:choose>
                    <c:when test="${t.reviewCount > 0}">&#9733; <fmt:formatNumber value="${t.avgRating}" maxFractionDigits="1"/> <span class="muted">(${t.reviewCount} reviews)</span></c:when>
                    <c:otherwise><span class="muted">No ratings yet</span></c:otherwise>
                </c:choose>
            </p>
            <p class="rate"><c:choose><c:when test="${t.hourlyRate > 0}">RM <fmt:formatNumber value="${t.hourlyRate}" minFractionDigits="2" maxFractionDigits="2"/> <span class="muted">/ hour</span></c:when><c:otherwise>Free sessions</c:otherwise></c:choose></p>
            <a class="btn small" href="${ctx}/tutors?id=${t.tutorId}">View profile</a>
        </div>
    </c:forEach>
</div>
<%@ include file="footer.jspf" %>
