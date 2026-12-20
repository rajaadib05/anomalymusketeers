<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="bookings"/><c:set var="crumb" value="Manage Bookings"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow">For peer mentors</p>
    <h1>Manage Bookings</h1>
    <p class="sub">Approve requests, complete sessions and keep your schedule clear.</p>
</div>
<%@ include file="calendar.jspf" %>
<h3 class="section-title">Booking requests</h3>
<c:if test="${empty bookings}"><div class="card"><p class="empty">No bookings yet.</p></div></c:if>
<c:if test="${not empty bookings}">
<table>
    <tr><th>Student</th><th>Subject</th><th>Date</th><th>Time</th><th>Fee</th><th>Status</th><th>Action</th></tr>
    <c:forEach var="b" items="${bookings}">
        <tr>
            <td><c:out value="${b.studentName}"/></td>
            <td><c:out value="${b.subjectName}"/></td>
            <td>${b.date}</td>
            <td>${b.startTime} - ${b.endTime}</td>
            <td><c:choose><c:when test="${b.amount > 0}">RM <fmt:formatNumber value="${b.amount}" minFractionDigits="2" maxFractionDigits="2"/></c:when><c:otherwise><span class="muted">Free</span></c:otherwise></c:choose></td>
            <td><span class="badge ${b.status}">${b.status}</span>
                <c:if test="${b.paid}"><span class="badge PAID">PAID</span></c:if>
                <c:if test="${!b.paid && b.amount > 0 && (b.status == 'APPROVED' || b.status == 'COMPLETED')}"><span class="badge UNPAID">UNPAID</span></c:if></td>
            <td class="actions">
                <c:if test="${b.status == 'PENDING'}">
                    <form method="post" action="${ctx}/tutor/bookings">
                        <input type="hidden" name="bookingId" value="${b.bookingId}"><input type="hidden" name="status" value="APPROVED">
                        <button class="btn small" type="submit">Approve</button>
                    </form>
                </c:if>
                <c:if test="${b.status == 'APPROVED'}">
                    <form method="post" action="${ctx}/tutor/bookings">
                        <input type="hidden" name="bookingId" value="${b.bookingId}"><input type="hidden" name="status" value="COMPLETED">
                        <button class="btn small" type="submit">Mark completed</button>
                    </form>
                </c:if>
                <c:if test="${b.status == 'PENDING' || b.status == 'APPROVED'}">
                    <form method="post" action="${ctx}/tutor/bookings" data-confirm="Cancel this booking?">
                        <input type="hidden" name="bookingId" value="${b.bookingId}"><input type="hidden" name="status" value="CANCELLED">
                        <button class="btn small danger" type="submit">Cancel</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
</table>
</c:if>
<%@ include file="footer.jspf" %>
