<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="tutors"/><c:set var="crumb" value="Tutor profile"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow"><c:out value="${tutor.faculty}"/></p>
    <h1><c:out value="${tutor.fullName}"/></h1>
    <p class="sub"><c:out value="${empty tutor.bio ? 'This tutor has not written a bio yet.' : tutor.bio}"/></p>
</div>
<div class="card">
    <div class="chips">
        <c:forEach var="s" items="${tutorSubjects}"><span class="chip-s"><c:out value="${s.subjectName}"/></span></c:forEach>
        <c:if test="${empty tutorSubjects}"><span class="muted">No subjects set yet</span></c:if>
    </div>
    <p class="rate"><c:choose><c:when test="${tutor.hourlyRate > 0}">RM <fmt:formatNumber value="${tutor.hourlyRate}" minFractionDigits="2" maxFractionDigits="2"/> <span class="muted">per hour, paid after the tutor approves your request</span></c:when><c:otherwise>Free sessions</c:otherwise></c:choose></p>
    <span class="rating">
        <c:choose>
            <c:when test="${tutor.reviewCount > 0}">&#9733; <fmt:formatNumber value="${tutor.avgRating}" maxFractionDigits="1"/> / 5 <span class="muted">(${tutor.reviewCount} reviews)</span></c:when>
            <c:otherwise><span class="muted">No ratings yet</span></c:otherwise>
        </c:choose>
    </span>
</div>

<div class="grid-2">
    <div class="card">
        <h4>Available time slots</h4>
        <c:if test="${empty slots}"><p class="empty">No upcoming availability.</p></c:if>
        <ul class="plain">
            <c:forEach var="s" items="${slots}"><li>${s.date} &nbsp; ${s.startTime} - ${s.endTime}</li></c:forEach>
        </ul>
    </div>
    <c:if test="${role == 'STUDENT'}">
        <div class="card">
            <h4>Book a session</h4>
            <c:choose>
                <c:when test="${empty tutorSubjects || empty slots}">
                    <p class="empty">Booking opens once the tutor sets subjects and availability.</p>
                </c:when>
                <c:otherwise>
                    <form method="post" action="${ctx}/booking" class="time-check">
                        <input type="hidden" name="tutorId" value="${tutor.tutorId}">
                        <label>Subject
                            <select name="subjectId" required>
                                <c:forEach var="s" items="${tutorSubjects}"><option value="${s.subjectId}"><c:out value="${s.subjectName}"/></option></c:forEach>
                            </select>
                        </label>
                        <label>Date <input type="date" name="date" required></label>
                        <div class="form-row">
                            <label>Start <input type="time" name="start" required></label>
                            <label>End <input type="time" name="end" required></label>
                        </div>
                        <button class="btn" type="submit">Request booking</button>
                    </form>
                    <p class="muted" style="font-size:.8rem">Choose a time inside one of the available slots.</p>
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>
</div>

<h3 class="section-title">Student reviews</h3>
<div class="card">
    <c:if test="${empty reviews}"><p class="empty">No reviews yet.</p></c:if>
    <c:forEach var="r" items="${reviews}">
        <div class="review">
            <span class="rating">&#9733; ${r.rating}/5</span> &middot; <c:out value="${r.subjectName}"/>
            <p style="margin:4px 0"><c:out value="${r.text}"/></p>
            <small class="muted">by <c:out value="${r.studentName}"/></small>
        </div>
    </c:forEach>
</div>
<%@ include file="footer.jspf" %>
