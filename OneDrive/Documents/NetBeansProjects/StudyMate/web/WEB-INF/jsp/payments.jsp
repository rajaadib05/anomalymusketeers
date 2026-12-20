<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="payments"/><c:set var="crumb" value="Payments"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow"><c:choose><c:when test="${role == 'STUDENT'}">For curious minds</c:when><c:otherwise>For peer mentors</c:otherwise></c:choose></p>
    <h1><c:choose><c:when test="${role == 'STUDENT'}">My Payments</c:when><c:otherwise>My Earnings</c:otherwise></c:choose></h1>
    <p class="sub"><c:choose><c:when test="${role == 'STUDENT'}">Receipts for the sessions you have paid.</c:when><c:otherwise>Payments received from students.</c:otherwise></c:choose></p>
</div>
<div class="stats two">
    <div class="card stat"><span class="chip"><svg class="ic"><use href="#i-card"/></svg></span>
        <p><c:choose><c:when test="${role == 'STUDENT'}">Total paid</c:when><c:otherwise>Total earned</c:otherwise></c:choose></p>
        <strong>RM <fmt:formatNumber value="${paymentTotal}" minFractionDigits="2" maxFractionDigits="2"/></strong></div>
    <div class="card stat"><span class="chip"><svg class="ic"><use href="#i-list"/></svg></span><p>Transactions</p><strong>${payments.size()}</strong></div>
</div>
<h3 class="section-title">Payment history</h3>
<c:if test="${empty payments}"><div class="card"><p class="empty">No payments yet.<c:if test="${role == 'STUDENT'}"> Pay for an approved session from <a href="${ctx}/myBookings">My Bookings</a>.</c:if></p></div></c:if>
<c:if test="${not empty payments}">
<table>
    <tr><th>Date</th><th>Reference</th><th>Session</th><c:if test="${role == 'TUTOR'}"><th>Student</th></c:if><c:if test="${role == 'STUDENT'}"><th>Tutor</th></c:if><th>Method</th><th>Amount</th></tr>
    <c:forEach var="p" items="${payments}">
        <tr>
            <td>${p.paymentDate}</td>
            <td><code><c:out value="${empty p.reference ? '-' : p.reference}"/></code></td>
            <td><c:out value="${p.subjectName}"/><br><small class="muted">${p.sessionDate}</small></td>
            <c:if test="${role == 'TUTOR'}"><td><c:out value="${p.studentName}"/></td></c:if>
            <c:if test="${role == 'STUDENT'}"><td><c:out value="${p.tutorName}"/></td></c:if>
            <td><c:out value="${empty p.method ? '-' : p.method}"/></td>
            <td><strong>RM <fmt:formatNumber value="${p.totalPayment}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
        </tr>
    </c:forEach>
</table>
</c:if>
<%@ include file="footer.jspf" %>
