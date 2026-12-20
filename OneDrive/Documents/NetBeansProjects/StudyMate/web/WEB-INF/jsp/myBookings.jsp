<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="mybookings"/><c:set var="crumb" value="My Bookings"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow">For curious minds</p>
    <h1>My Bookings</h1>
    <p class="sub">Your requests and sessions, with their latest status and payment.</p>
</div>
<%@ include file="calendar.jspf" %>
<h3 class="section-title">All requests</h3>
<c:if test="${empty bookings}"><div class="card"><p class="empty">You have no bookings yet. <a href="${ctx}/tutors">Find a tutor</a></p></div></c:if>
<c:if test="${not empty bookings}">
<table>
    <tr><th>Tutor</th><th>Subject</th><th>Date</th><th>Time</th><th>Fee</th><th>Status</th><th>Action</th></tr>
    <c:forEach var="b" items="${bookings}">
        <tr>
            <td><c:out value="${b.tutorName}"/></td>
            <td><c:out value="${b.subjectName}"/></td>
            <td>${b.date}</td>
            <td>${b.startTime} - ${b.endTime}</td>
            <td><c:choose><c:when test="${b.amount > 0}">RM <fmt:formatNumber value="${b.amount}" minFractionDigits="2" maxFractionDigits="2"/></c:when><c:otherwise><span class="muted">Free</span></c:otherwise></c:choose></td>
            <td><span class="badge ${b.status}">${b.status}</span>
                <c:if test="${b.paid}"><span class="badge PAID">PAID</span></c:if></td>
            <td class="actions">
                <c:if test="${(b.status == 'APPROVED' || b.status == 'COMPLETED') && !b.paid && b.amount > 0}">
                    <a class="btn small" href="${ctx}/payment?sessionId=${b.bookingId}">Pay now</a>
                </c:if>
                <c:if test="${b.status == 'COMPLETED' && !b.reviewed}"><a class="btn small ghost" href="${ctx}/review?bookingId=${b.bookingId}">Rate</a></c:if>
                <c:if test="${b.reviewed}"><span class="muted">Reviewed</span></c:if>
            </td>
        </tr>
    </c:forEach>
</table>
</c:if>
<%@ include file="footer.jspf" %>
